package org.example;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.util.Objects;
import java.util.Random;

public class DrawingApp extends Application {
    private final Drawing drawing = new Drawing(new Random());
    private final Canvas canvas = new Canvas(Drawing.WIDTH, Drawing.HEIGHT);
    private final Label count = new Label();

    @Override
    public void start(Stage stage) {
        Label title = new Label("Фигуры");
        title.getStyleClass().add("title");
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        Button circle = button("Круг", "circle", drawing::addCircle);
        Button rectangle = button("Прямоугольник", "rectangle", drawing::addRectangle);
        Button clear = button("Очистить", "clear", drawing::clear);
        HBox bar = new HBox(10, title, space, circle, rectangle, clear);
        bar.setAlignment(Pos.CENTER_LEFT);
        count.getStyleClass().add("count");
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Label help = new Label("Левая кнопка — переместить      Правая кнопка — изменить цвет");
        HBox footer = new HBox(help, gap, count);
        footer.setAlignment(Pos.CENTER_LEFT);
        VBox root = new VBox(16, bar, canvas, footer);
        Scene scene = new Scene(root);
        scene.getStylesheets().add(Objects.requireNonNull(
                getClass().getResource("/style.css")).toExternalForm());
        bindMouse();
        redraw();
        stage.setTitle("JavaFX 2 | Геометрические фигуры");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    private Button button(String text, String id, Runnable action) {
        Button button = new Button(text);
        button.setId(id);
        button.setOnAction(event -> {
            action.run();
            redraw();
        });
        return button;
    }

    private void bindMouse() {
        canvas.setOnMousePressed(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                drawing.press(event.getX(), event.getY());
                canvas.setCursor(Cursor.CLOSED_HAND);
            } else if (event.getButton() == MouseButton.SECONDARY) {
                drawing.recolor(event.getX(), event.getY());
            }
            redraw();
        });
        canvas.setOnMouseDragged(event -> {
            if (event.isPrimaryButtonDown()) {
                drawing.drag(event.getX(), event.getY());
                redraw();
            }
        });
        canvas.setOnMouseReleased(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                drawing.release();
                canvas.setCursor(Cursor.DEFAULT);
            }
        });
    }

    private void redraw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setFill(Color.web("#dce4ef"));
        for (int x = 10; x < canvas.getWidth(); x += 20) {
            for (int y = 10; y < canvas.getHeight(); y += 20) {
                gc.fillOval(x, y, 2, 2);
            }
        }
        var layers = drawing.layers();
        for (Drawing.Layer layer : layers) {
            gc.setFill(layer.color());
            layer.figure().draw(gc, layer.x(), layer.y());
        }
        count.setText("Фигур на холсте: " + layers.size());
    }
}
