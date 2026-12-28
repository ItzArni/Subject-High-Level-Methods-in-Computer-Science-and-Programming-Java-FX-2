package geometry2d;

import javafx.scene.canvas.GraphicsContext;

import exceptions.InvalidDimensionException;

public class Rectangle implements Figure {
    private final double width;
    private final double height;

    public Rectangle(double width, double height) {
        if (!Double.isFinite(width) || !Double.isFinite(height)
                || width <= 0 || height <= 0) {
            throw new InvalidDimensionException("Недопустимая сторона");
        }
        this.width = width;
        this.height = height;
    }

    @Override
    public double width() {
        return width;
    }

    @Override
    public double height() {
        return height;
    }

    @Override
    public boolean contains(double x, double y) {
        return x >= 0 && y >= 0 && x <= width && y <= height;
    }

    @Override
    public void draw(GraphicsContext gc, double x, double y) {
        gc.fillRect(x, y, width(), height());
    }

    @Override
    public double area() {
        return width * height;
    }

    @Override
    public double perimeter() {
        return 2 * (width + height);
    }

    @Override
    public String toString() {
        return "Прямоугольник " + width + " x " + height;
    }
}
