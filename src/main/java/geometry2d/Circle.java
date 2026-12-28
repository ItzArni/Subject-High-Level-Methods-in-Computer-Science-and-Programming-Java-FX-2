package geometry2d;

import javafx.scene.canvas.GraphicsContext;

import exceptions.InvalidDimensionException;

public class Circle implements Figure {
    private final double radius;

    public Circle(double radius) {
        if (!Double.isFinite(radius) || radius <= 0) {
            throw new InvalidDimensionException("Недопустимый радиус");
        }
        this.radius = radius;
    }

    @Override
    public double width() {
        return 2 * radius;
    }

    @Override
    public double height() {
        return 2 * radius;
    }

    @Override
    public boolean contains(double x, double y) {
        double dx = x - radius;
        double dy = y - radius;
        return dx * dx + dy * dy <= radius * radius;
    }

    @Override
    public void draw(GraphicsContext gc, double x, double y) {
        gc.fillOval(x, y, width(), height());
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }

    @Override
    public double perimeter() {
        return 2 * Math.PI * radius;
    }

    @Override
    public String toString() {
        return "Круг с радиусом " + radius;
    }
}
