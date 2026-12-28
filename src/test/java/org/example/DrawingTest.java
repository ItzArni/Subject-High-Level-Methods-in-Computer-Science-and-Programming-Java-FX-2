package org.example;

import geometry2d.Circle;
import geometry2d.Rectangle;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DrawingTest {
    private final Drawing drawing = new Drawing(new Random(25));

    private void placeLast(double x, double y) {
        Drawing.Layer top = drawing.layers().getLast();
        drawing.press(top.x() + 20, top.y() + 20);
        drawing.drag(x + 20, y + 20);
        drawing.release();
    }

    @Test
    void circleUsesItsActualOutline() {
        Circle circle = new Circle(10);
        assertFalse(circle.contains(0, 0));
        assertTrue(circle.contains(10, 10));
        assertTrue(circle.contains(20, 10));
        assertFalse(circle.contains(21, 10));
    }

    @Test
    void rectangleIncludesEdges() {
        Rectangle rectangle = new Rectangle(70, 40);
        assertTrue(rectangle.contains(70, 40));
        assertFalse(rectangle.contains(-1, 0));
        assertFalse(rectangle.contains(30, 41));
    }

    @Test
    void newFiguresFitOnCanvas() {
        for (int i = 0; i < 100; i++) {
            drawing.addCircle();
            drawing.addRectangle();
        }
        assertEquals(200, drawing.layers().size());
        for (var layer : drawing.layers()) {
            assertTrue(layer.x() >= 0 && layer.y() >= 0);
            assertTrue(layer.x() + layer.figure().width() <= Drawing.WIDTH);
            assertTrue(layer.y() + layer.figure().height() <= Drawing.HEIGHT);
        }
    }

    @Test
    void liftingOnePreservesTheOrderOfOthers() {
        for (int x : new int[]{10, 220, 430, 640}) {
            drawing.addRectangle();
            placeLast(x, 20);
        }
        var original = drawing.layers();
        drawing.press(230, 30);
        assertEquals(List.of(original.get(0), original.get(2),
                original.get(3), original.get(1)), drawing.layers());
    }

    @Test
    void dragMaintainsGrabOffset() {
        drawing.addRectangle();
        placeLast(100, 100);
        drawing.press(110, 125);
        drawing.drag(250, 225);
        assertEquals(240, drawing.layers().getLast().x(), 1e-8);
        assertEquals(200, drawing.layers().getLast().y(), 1e-8);
    }

    @Test
    void dragStopsAtCanvasEdges() {
        drawing.addRectangle();
        placeLast(100, 100);
        drawing.press(110, 110);
        drawing.drag(-100, -100);
        assertEquals(0, drawing.layers().getLast().x());
        assertEquals(0, drawing.layers().getLast().y());
        drawing.drag(900, 600);
        var layer = drawing.layers().getLast();
        assertEquals(Drawing.WIDTH, layer.x() + layer.figure().width());
        assertEquals(Drawing.HEIGHT, layer.y() + layer.figure().height());
    }

    @Test
    void releaseEndsMovement() {
        drawing.addRectangle();
        placeLast(200, 200);
        var before = drawing.layers();
        drawing.drag(310, 120);
        assertEquals(before, drawing.layers());
    }

    @Test
    void onlyTopFigureChangesColorAtOverlap() {
        drawing.addRectangle();
        placeLast(100, 100);
        drawing.addRectangle();
        placeLast(110, 110);
        var before = drawing.layers();
        drawing.recolor(130, 130);
        var after = drawing.layers();
        assertSame(before.getFirst(), after.getFirst());
        assertSame(before.getLast().figure(), after.getLast().figure());
        assertNotEquals(before.getLast().color(), after.getLast().color());
        assertEquals(before.getLast().x(), after.getLast().x());
        assertEquals(before.getLast().y(), after.getLast().y());
    }

    @Test
    void emptySpaceDoesNotSelectAnything() {
        drawing.addRectangle();
        placeLast(200, 200);
        var before = drawing.layers();
        drawing.press(5, 5);
        drawing.drag(201, 201);
        drawing.recolor(5, 5);
        assertEquals(before, drawing.layers());
    }

    @Test
    void clearCancelsSelection() {
        drawing.addRectangle();
        placeLast(50, 50);
        drawing.press(60, 60);
        drawing.clear();
        drawing.drag(110, 120);
        assertTrue(drawing.layers().isEmpty());
    }
}
