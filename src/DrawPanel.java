import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.*;

// This panel represents the animated part of the view with the car images.
// It works for any number of cars: each car is drawn with the picture
// "pics/<modelName>.jpg" at the position it was last moved to.
public class DrawPanel extends JPanel {

    // Where each car should be drawn (kept in insertion order)
    private final Map<Car, Point> carPoints = new LinkedHashMap<>();
    // Images are loaded once per model and then reused
    private final Map<String, BufferedImage> images = new HashMap<>();

    // Initializes the panel
    public DrawPanel(int x, int y) {
        this.setDoubleBuffered(true);
        this.setPreferredSize(new Dimension(x, y));
        this.setBackground(Color.green);
    }

    void moveit(Car car, int x, int y) {
        carPoints.put(car, new Point(x, y));
    }

    public int getCarWidth(Car car) {
        return imageFor(car).getWidth();
    }

    public int getCarHeight(Car car) {
        return imageFor(car).getHeight();
    }

    private BufferedImage imageFor(Car car) {
        return images.computeIfAbsent(car.getModelName(), DrawPanel::loadImage);
    }

    private static BufferedImage loadImage(String modelName) {
        String path = "pics/" + modelName + ".jpg";
        try (InputStream in = DrawPanel.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Could not find image " + path);
            }
            return ImageIO.read(in);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read image " + path, e);
        }
    }

    // This method is called each time the panel updates/refreshes/repaints itself
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (Map.Entry<Car, Point> entry : carPoints.entrySet()) {
            Point p = entry.getValue();
            g.drawImage(imageFor(entry.getKey()), p.x, p.y, null);
        }
    }
}