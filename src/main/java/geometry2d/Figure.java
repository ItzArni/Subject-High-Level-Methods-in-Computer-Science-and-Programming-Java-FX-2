package geometry2d;

import javafx.scene.canvas.GraphicsContext;

public interface Figure {
    double area();
    double perimeter();

    double width();
    double height();
    boolean contains(double x, double y);
    void draw(GraphicsContext gc, double x, double y);
}
