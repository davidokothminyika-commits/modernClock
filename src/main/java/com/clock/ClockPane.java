package com.clock;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.shape.*;
import javafx.scene.transform.Rotate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Analog face with a smooth second hand, plus digital time
public class ClockPane extends VBox {
    private static final double C = 130;
    private final Rotate hour = new Rotate(0, C, C);
    private final Rotate minute = new Rotate(0, C, C);
    private final Rotate second = new Rotate(0, C, C);
    private final Arc ring = new Arc(C, C, 126, 126, 90, 0);
    private final Label time = new Label();
    private final Label date = new Label();

    public ClockPane() {
        super(14);
        setAlignment(Pos.CENTER);

        Pane face = new Pane();
        face.setMinSize(2 * C, 2 * C);
        face.setMaxSize(2 * C, 2 * C);

        Circle dial = new Circle(C, C, 118);
        dial.getStyleClass().add("dial");
        ring.getStyleClass().add("ring");
        face.getChildren().addAll(dial, ring);

        for (int i = 0; i < 12; i++) {
            Line tick = new Line(C, 22, C, i % 3 == 0 ? 36 : 29);
            tick.getStyleClass().add("tick");
            tick.getTransforms().add(new Rotate(i * 30, C, C));
            face.getChildren().add(tick);
        }
        Circle pin = new Circle(C, C, 6);
        pin.getStyleClass().add("pin");
        face.getChildren().addAll(hand(60, "hour-hand", hour),
                hand(85, "minute-hand", minute),
                hand(98, "second-hand", second), pin);

        time.getStyleClass().add("big-time");
        date.getStyleClass().add("muted");
        getChildren().addAll(face, time, date);
    }

    private Line hand(double length, String style, Rotate rotate) {
        Line line = new Line(C, C, C, C - length);
        line.getStyleClass().add(style);
        line.getTransforms().add(rotate);
        return line;
    }

    public void update() {
        LocalDateTime now = LocalDateTime.now();
        double s = now.getSecond() + now.getNano() / 1e9;
        double m = now.getMinute() + s / 60;
        second.setAngle(s * 6);
        minute.setAngle(m * 6);
        hour.setAngle((now.getHour() % 12 + m / 60) * 30);
        ring.setLength(-s * 6);
        time.setText(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        date.setText(now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")));
    }
}
