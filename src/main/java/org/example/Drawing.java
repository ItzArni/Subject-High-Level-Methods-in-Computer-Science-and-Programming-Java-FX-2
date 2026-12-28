package org.example;

import geometry2d.Circle;
import geometry2d.Figure;
import geometry2d.Rectangle;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class Drawing {
    record Layer(Figure figure, double x, double y, Color color) {
        boolean contains(double mouseX, double mouseY) {
            return figure.contains(mouseX - x, mouseY - y);
        }
    }

    static final int WIDTH = 840;
    static final int HEIGHT = 430;
    private final List<Layer> layers = new ArrayList<>();
    private final Random random;
    private boolean dragging;
    private double offsetX;
    private double offsetY;

    Drawing(Random random) {
        this.random = random;
    }

    List<Layer> layers() {
        return List.copyOf(layers);
    }

    void addCircle() {
        add(new Circle(random.nextInt(28, 86)));
    }

    void addRectangle() {
        add(new Rectangle(random.nextInt(75, 196), random.nextInt(48, 146)));
    }

    private Color randomColor() {
        return Color.hsb(random.nextInt(360), 0.72, 0.85);
    }

    private void add(Figure figure) {
        release();
        double x = random.nextDouble(WIDTH - figure.width());
        double y = random.nextDouble(HEIGHT - figure.height());
        layers.add(new Layer(figure, x, y, randomColor()));
    }

    // Последняя фигура в списке рисуется поверх всех остальных.
    private int find(double x, double y) {
        for (int i = layers.size() - 1; i >= 0; i--) {
            if (layers.get(i).contains(x, y)) {
                return i;
            }
        }
        return -1;
    }

    void press(double x, double y) {
        int index = find(x, y);
        dragging = index >= 0;
        if (dragging) {
            Layer selected = layers.remove(index);
            layers.add(selected);
            offsetX = x - selected.x();
            offsetY = y - selected.y();
        }
    }

    void drag(double x, double y) {
        if (!dragging) {
            return;
        }
        Layer top = layers.getLast();
        Figure figure = top.figure();
        double left = Math.clamp(x - offsetX, 0, WIDTH - figure.width());
        double upper = Math.clamp(y - offsetY, 0, HEIGHT - figure.height());
        layers.set(layers.size() - 1, new Layer(figure, left, upper, top.color()));
    }

    void release() {
        dragging = false;
    }

    void recolor(double x, double y) {
        int index = find(x, y);
        if (index >= 0) {
            Layer old = layers.get(index);
            Color color;
            do {
                color = randomColor();
            } while (old.color().equals(color));
            layers.set(index, new Layer(old.figure(), old.x(), old.y(), color));
        }
    }

    void clear() {
        release();
        layers.clear();
    }
}
