## Task 2 – Dependencies

![Current design](uml-current.png)

### Modules in the current system

* **Model:** `Movable`, `Car`, `Volvo`, `Saab`
* **Controller:** `CarController` (with inner class `TimerListener`)
* **View:** `CarView`, `DrawPanel`
* **Start-up / tests:** `CarApplication`, `CarTest`

### Which dependencies are necessary?

* `Car` implements `Movable`, `Volvo` and `Saab` extend `Car` – this is the abstraction from Assignment 1 and gives reuse of all the shared car code.
* **Controller → model** (`CarController → Car`): in MVC the controller must change the model when a button is pressed.
* **View → controller** (`CarView → CarController`): the buttons have to tell *someone* that they were pressed. Some dependency between view and controller is needed, but only in **one** direction.
* **The view must be able to read the model** (positions and model names) so it can draw the cars.
* `CarApplication → everything`: someone has to create the objects and connect them. That is the job of the `main` class, so these dependencies are fine.
* `CarTest → Volvo, Saab`: tests must know what they test.

### Which classes depend on each other even though they shouldn't?

1. **`CarController` ↔ `CarView` is a cycle.** The view calls `carC.gas(...)`, and the controller calls `frame.drawPanel...`. Neither class can be understood, tested or replaced without the other. A cycle is the strongest kind of coupling.
2. **`CarController` → `DrawPanel`.** The controller reaches *through* the view: `frame.drawPanel.moveit(...)`, `frame.drawPanel.getWidth()`, `frame.drawPanel.getCarWidth(car)`. This breaks the **Law of Demeter** ("only talk to your direct friends"). The controller knows how the view is built inside, so if we rename or move `drawPanel`, the controller breaks.
3. **The model rules depend on the view.** Collision with the walls (`checkCollision`) is a rule of the simulation, but it needs the **picture size** from `DrawPanel` and the panel size from Swing. The rules of the "world" should not depend on how it happens to be drawn.
4. **`CarController` → `Saab`** (concrete class). `setTurboOn/Off` use `instanceof Saab` and a cast. The controller depends on a concrete car model instead of on an abstraction.

### Are there dependencies that are stronger than necessary?

* `CarController` keeps a reference to the **whole `CarView`** (a `JFrame`), but it only needs "please redraw" and "how big is the world". That is a stronger dependency than necessary – a small interface would be enough.
* `CarView` depends on the **concrete `CarController` class**, not on an interface with the 8 commands it actually uses.
* `DrawPanel` stores a `Map<Car, Point>` with positions, although the `Car` objects already know their positions. The controller has to copy positions into the panel (`moveit`) every tick. This is extra coupling and **duplicated state**.
* Many fields in `CarView` (`carC`, `drawPanel`, `gasAmount`, all buttons) are package-private, so other classes in the package can use them directly. This is what makes `frame.drawPanel` possible – weaker **encapsulation** than needed.

### Cohesion and coupling summary

* **Coupling is high** between the GUI classes: cycle, Law of Demeter violation, controller depends on view internals.
* **Cohesion is low** in `CarController`: it mixes timing, simulation rules, user commands and repainting (see Task 3).
* The **model (`Car`, `Volvo`, `Saab`) has good cohesion and low coupling**: it does not know about Swing at all, and only depends on `Movable` and `java.awt.Color`.

### Dependency Inversion Principle (DIP)

DIP says: *high-level modules should not depend on low-level details; both should depend on abstractions.*

* Good: `CarController` and `DrawPanel` mostly use the abstraction `Car`, not `Volvo`/`Saab`.
* Violations:
  * `CarController` depends on the concrete `Saab` for turbo.
  * `CarController` depends on the concrete Swing classes `CarView` and `DrawPanel` (and even on their image sizes). The application logic depends on GUI details – the opposite of what DIP wants.
  * `CarView` depends on the concrete `CarController`.

  ### Other design principles that are violated

* **Open/Closed Principle (OCP).** To add a new car with a turbo (e.g. a Saab 9-3), we must **modify** `CarController` (`instanceof`). The code is not closed for modification. (We already fixed the same problem in `DrawPanel` by loading pictures by model name.)
* **Law of Demeter.** `frame.drawPanel.getCarWidth(car)` (see above).
* **Single Responsibility Principle / Separation of Concerns.** See Task 3.
* **DRY (Don't Repeat Yourself).** `CarController` has eight methods that all look the same: "loop over all cars and call X".
* **Encapsulation / information hiding.** Package-private fields in `CarView`.
* **Liskov Substitution Principle** is *not* violated: every `Car` subclass can be used where a `Car` is expected.

---

## Task 3 – Responsibilities (SoC and SRP)

**SRP (Single Responsibility Principle):** a class should have only **one reason to change**.
**SoC (Separation of Concerns):** keep different jobs (car rules, drawing, buttons, timer) in different classes.

| Class | What it does | Reasons to change | Follows SRP? |
|---|---|---|---|
| `Movable` | Says what "can move" means | If moving changes | ✅ Yes |
| `Car` | Speed, engine, position, direction | If car rules change | ✅ Mostly |
| `Volvo`, `Saab` | Their own speed (Saab: turbo) | If that car changes | ✅ Yes |
| `CarController` | Runs the timer, moves cars, checks walls, handles buttons, repaints the view, keeps the list of cars | Timer, wall rules, new button, new car type, view changes, car list – **6 reasons** | ❌ No |
| `CarView` | Builds the window and buttons | If the window or buttons change | ✅ Yes |
| `DrawPanel` | Draws cars, loads pictures, stores positions, gives car sizes | Drawing, pictures, positions, collision – **4 reasons** | ❌ No |
| `CarApplication` | Creates all objects and connects them | If we add cars or connect things differently | ✅ Yes |
| `CarTest` | Tests the cars | If car behaviour changes | ✅ Yes |

**Summary:** Most classes are fine. `CarController` and `DrawPanel` do too many jobs, so they break SRP and SoC.

### Which classes should we split?

**1. Split `CarController` into three classes:**

| New class | Its one job |
|---|---|
| `CarWorld` | Keeps the cars and the wall rules (this is model work) |
| `SimulationClock` | Runs the timer and tells the world to move the cars |
| `CarController` | Only handles button presses |

**2. Split `DrawPanel` into two classes:**

| New class | Its one job |
|---|---|
| `DrawPanel` | Only draws the cars |
| `CarImages` | Only loads the pictures |

**3. Move direction out of `Car`** into a small `Direction` enum (`NORTH`, `EAST`, `SOUTH`, `WEST`). Then `Car` doesn't need the "+1 / +3 % 4" maths.

### Should any classes be fused?

No whole classes need to be fused. But some **data** is in two places and should be in one:

* **Car positions** are stored in `Car` *and* in `DrawPanel`. They should only be in `Car`.
* **Car size** for the wall check comes from the picture in `DrawPanel`. It should be in the model (`CarWorld`).

---

## Task 4 – New design

![New design](uml-new-design.png)

**This design is only a proposal. We did not build it in code** (the task says not to).

### The classes in the new design

**Model – the cars and the rules (no Swing):**

| Class | Its one job |
|---|---|
| `Movable` | Same as before: something that can move and turn |
| `Car` | Speed, engine, position and direction of one car |
| `Volvo`, `Saab` | Their own speed. `Saab` also implements `Turbo` |
| `Turbo` *(interface)* | "This car has a turbo": `setTurboOn()`, `setTurboOff()` |
| `Direction` *(enum)* | `NORTH`, `EAST`, `SOUTH`, `WEST` and how to turn |
| `CarWorld` | Keeps all cars, moves them each step, keeps them inside the walls |
| `WorldListener` *(interface)* | Lets the world say "I changed, please redraw" |

**Controller – the buttons and the timer:**

| Class | Its one job |
|---|---|
| `CarCommands` *(interface)* | The 8 things a user can do (gas, brake, turn, …) |
| `CarController` | Implements `CarCommands` and passes each command to `CarWorld` |
| `SimulationClock` | Runs the timer and calls `world.step()` 20 times per second |

**View – the window (Swing):**

| Class | Its one job |
|---|---|
| `CarView` | Builds the window and buttons. Redraws when the world changes |
| `DrawPanel` | Draws the cars |
| `CarImages` | Loads the car pictures |

**Start-up:** `CarApplication` creates all objects and connects them.

### Why is this an improvement?

| Design principle | Before (old design) | After (new design) |
|---|---|---|
| **No cycles / low coupling** | `CarController` and `CarView` depend on each other | All arrows go one way: view → controller → model |
| **Separation of Concerns** | Wall rules are in the controller and use picture sizes from the view | Wall rules are in `CarWorld` (the model). Timer, buttons and drawing each have their own class |
| **Single Responsibility** | `CarController` had 6 reasons to change | Each class has one job |
| **Dependency Inversion** | Classes depend on concrete classes (`CarView`, `CarController`, `Saab`) | Classes depend on interfaces (`CarCommands`, `WorldListener`, `Turbo`) |
| **Open/Closed** | A new turbo car means editing `CarController` | A new turbo car just `implements Turbo` – no old code changes |
| **Law of Demeter** | `frame.drawPanel.getCarWidth(car)` | Each class only talks to objects it holds directly |
| **No duplicated data** | Positions stored in `Car` and in `DrawPanel` | Positions only in `Car` |
| **Easy to test** | Wall rules can't be tested without opening a window | `CarWorld.step()` can be tested without any window |

### What is still not perfect

No design is perfect. These are the weak spots we know about:

* **`CarWorld` still uses `instanceof Turbo`** to find turbo cars. That is better than `instanceof Saab`, because `Turbo` is an interface. But a perfect design would not need `instanceof` at all.
* **`CarApplication` knows every class.** That is OK – the start-up class is the one place that is allowed to create and connect everything.
* **`Car` still uses `java.awt.Color`**, so the model has a small link to AWT (Java's graphics library).
