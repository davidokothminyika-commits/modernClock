package com.clock;

import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

public class StopwatchPane extends VBox {
    private final Label display = new Label("00:00.00");
    private final ListView<String> laps = new ListView<>();
    private boolean running;
    private long startNanos, savedNanos;

    public StopwatchPane() {
        super(18);
        setAlignment(Pos.CENTER);
        display.getStyleClass().add("stopwatch");

        Button start = new Button("Start");
        start.getStyleClass().add("primary");
        Button lap = new Button("Lap");
        Button reset = new Button("Reset");
        lap.setDisable(true);

        start.setOnAction(e -> {
            if (running) savedNanos = elapsed();
            else startNanos = System.nanoTime();
            running = !running;
            start.setText(running ? "Pause" : "Resume");
            lap.setDisable(!running);
            pop(display);
        });
        lap.setOnAction(e -> laps.getItems().add(0,
                "Lap " + (laps.getItems().size() + 1) + "     " + format(elapsed())));
        reset.setOnAction(e -> {
            running = false;
            savedNanos = 0;
            laps.getItems().clear();
            display.setText(format(0));
            start.setText("Start");
            lap.setDisable(true);
        });

        HBox controls = new HBox(10, start, lap, reset);
        controls.setAlignment(Pos.CENTER);
        laps.setPlaceholder(new Label("Press Lap to record a split"));
        laps.setMaxHeight(220);
        getChildren().addAll(display, controls, laps);
    }

    private void pop(Label node) {
        ScaleTransition t = new ScaleTransition(Duration.millis(120), node);
        t.setFromX(1);
        t.setFromY(1);
        t.setToX(1.08);
        t.setToY(1.08);
        t.setAutoReverse(true);
        t.setCycleCount(2);
        t.playFromStart();
    }

    private long elapsed() {
        return savedNanos + (running ? System.nanoTime() - startNanos : 0);
    }

    private static String format(long nanos) {
        long cs = nanos / 10_000_000;
        return String.format("%02d:%02d.%02d", cs / 6000, cs / 100 % 60, cs % 100);
    }

    public void update() {
        if (running) display.setText(format(elapsed()));
    }
}
