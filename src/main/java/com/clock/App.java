package com.clock;

import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

public class App extends Application {
    @Override
    public void start(Stage stage) {
        StackPane root = new StackPane();
        root.getStyleClass().add("app");

        ClockPane clock = new ClockPane();
        AlarmPane alarm = new AlarmPane(root);
        StopwatchPane stopwatch = new StopwatchPane();

        StackPane content = new StackPane(clock);
        VBox.setVgrow(content, Priority.ALWAYS);

        ToggleGroup group = new ToggleGroup();
        HBox nav = new HBox(6,
                tab("Clock", clock, content, group),
                tab("Alarm", alarm, content, group),
                tab("Stopwatch", stopwatch, content, group));
        nav.setAlignment(Pos.CENTER);
        group.getToggles().get(0).setSelected(true);

        Button theme = new Button("Light mode");
        theme.getStyleClass().add("link");
        theme.setOnAction(e -> {
            boolean light = !root.getStyleClass().remove("light");
            if (light) root.getStyleClass().add("light");
            theme.setText(light ? "Dark mode" : "Light mode");
        });

        VBox main = new VBox(12, theme, content, nav);
        main.setAlignment(Pos.TOP_RIGHT);
        main.setPadding(new Insets(16));
        root.getChildren().add(main);

        new AnimationTimer() {
            @Override
            public void handle(long now) {
                clock.update();
                alarm.update();
                stopwatch.update();
            }
        }.start();

        Scene scene = new Scene(root, 420, 620);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        stage.setTitle("Modern Clock");
        stage.setMinWidth(400);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();
    }

    // Navigation button that fades and slides its page in
    private ToggleButton tab(String name, Region page, StackPane content, ToggleGroup group) {
        ToggleButton button = new ToggleButton(name);
        button.setToggleGroup(group);
        button.setOnAction(e -> {
            button.setSelected(true);
            if (content.getChildren().contains(page)) return;
            content.getChildren().setAll(page);
            FadeTransition fade = new FadeTransition(Duration.millis(300), page);
            fade.setFromValue(0);
            fade.setToValue(1);
            TranslateTransition slide = new TranslateTransition(Duration.millis(300), page);
            slide.setFromX(40);
            slide.setToX(0);
            new ParallelTransition(fade, slide).play();
        });
        return button;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
