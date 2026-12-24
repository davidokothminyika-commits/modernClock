package com.clock;

import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.FileChooser;
import java.io.File;
import java.util.prefs.Preferences;
import javafx.util.Duration;
import java.awt.Toolkit;
import java.time.*;
import java.time.format.DateTimeFormatter;

public class AlarmPane extends VBox {
    private static final DateTimeFormatter HM = DateTimeFormatter.ofPattern("HH:mm");
    private final StackPane root;
    private final Label status = new Label("No alarm set");
    private final Button clear = new Button("Clear");
    private LocalDateTime target;
    private final Preferences prefs = Preferences.userNodeForPackage(AlarmPane.class);
    private final Label songLabel = new Label();
    private File song;

    public AlarmPane(StackPane root) {
        super(22);
        this.root = root;
        setAlignment(Pos.CENTER);

        LocalTime next = LocalTime.now().plusMinutes(1);
        Spinner<Integer> h = spinner(23, next.getHour());
        Spinner<Integer> m = spinner(59, next.getMinute());
        Label colon = new Label(":");
        colon.getStyleClass().add("big-time");
        HBox picker = new HBox(10, h, colon, m);
        picker.setAlignment(Pos.CENTER);

        Button set = new Button("Set alarm");
        set.getStyleClass().add("primary");
        set.setOnAction(e -> {
            LocalDateTime t = LocalDate.now().atTime(h.getValue(), m.getValue());
            if (!t.isAfter(LocalDateTime.now())) t = t.plusDays(1);
            schedule(t);
        });
        clear.setDisable(true);
        clear.setOnAction(e -> {
            target = null;
            clear.setDisable(true);
            status.setText("No alarm set");
        });
        HBox buttons = new HBox(10, set, clear);
        buttons.setAlignment(Pos.CENTER);
        status.getStyleClass().add("muted");

        String saved = prefs.get("song", null);
        if (saved != null && new File(saved).isFile()) song = new File(saved);
        showSong();
        songLabel.getStyleClass().add("muted");
        songLabel.setMaxWidth(340);

        Button choose = new Button("Choose song");
        choose.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Choose alarm song");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                    "Audio files", "*.mp3", "*.wav", "*.m4a", "*.aif", "*.aiff"));
            File file = chooser.showOpenDialog(getScene().getWindow());
            if (file == null) return;
            song = file;
            prefs.put("song", file.getAbsolutePath());
            showSong();
        });
        Button useBeep = new Button("Use beep");
        useBeep.setOnAction(e -> {
            song = null;
            prefs.remove("song");
            showSong();
        });
        HBox songButtons = new HBox(10, choose, useBeep);
        songButtons.setAlignment(Pos.CENTER);
        getChildren().addAll(picker, buttons, status, songLabel, songButtons);
    }

    private void showSong() {
        songLabel.setText("Sound: " + (song == null ? "Beep" : song.getName()));
    }

    // Returns null if the song cannot be played, so the alarm can beep instead
    private MediaPlayer createPlayer(Runnable fallback) {
        if (song == null || !song.isFile()) return null;
        try {
            MediaPlayer player = new MediaPlayer(new Media(song.toURI().toString()));
            player.setCycleCount(MediaPlayer.INDEFINITE);
            player.setOnError(fallback);
            return player;
        } catch (RuntimeException ex) {
            return null;
        }
    }

    private Spinner<Integer> spinner(int max, int value) {
        SpinnerValueFactory<Integer> f = new SpinnerValueFactory.IntegerSpinnerValueFactory(0, max, value);
        f.setWrapAround(true);
        Spinner<Integer> s = new Spinner<>(f);
        s.getStyleClass().add(Spinner.STYLE_CLASS_SPLIT_ARROWS_VERTICAL);
        s.setPrefWidth(90);
        return s;
    }

    private void schedule(LocalDateTime t) {
        target = t;
        clear.setDisable(false);
        status.setText("Alarm set for " + t.format(HM));
    }

    public void update() {
        if (target != null && !LocalDateTime.now().isBefore(target)) {
            target = null;
            clear.setDisable(true);
            status.setText("No alarm set");
            ring();
        }
    }

    // Full-window overlay with a shaking card and repeating beep
    private void ring() {
        Label title = new Label("Time's up!");
        title.getStyleClass().add("big-time");
        Button snooze = new Button("Snooze 5 min");
        Button stop = new Button("Stop");
        stop.getStyleClass().add("primary");
        VBox card = new VBox(18, title, snooze, stop);
        card.getStyleClass().add("card");
        card.setAlignment(Pos.CENTER);
        card.setMaxSize(300, 220);
        StackPane overlay = new StackPane(card);
        overlay.getStyleClass().add("overlay");
        root.getChildren().add(overlay);

        TranslateTransition shake = new TranslateTransition(Duration.millis(80), card);
        shake.setFromX(-7);
        shake.setToX(7);
        shake.setAutoReverse(true);
        shake.setCycleCount(Animation.INDEFINITE);
        shake.play();

        Timeline beep = new Timeline(
                new KeyFrame(Duration.ZERO, e -> Toolkit.getDefaultToolkit().beep()),
                new KeyFrame(Duration.seconds(1)));
        beep.setCycleCount(Animation.INDEFINITE);
        MediaPlayer player = createPlayer(beep::play);
        if (player == null) beep.play();
        else player.play();

        Runnable close = () -> {
            shake.stop();
            beep.stop();
            if (player != null) player.dispose();
            root.getChildren().remove(overlay);
        };
        stop.setOnAction(e -> close.run());
        snooze.setOnAction(e -> {
            close.run();
            schedule(LocalDateTime.now().plusMinutes(5));
        });
    }
}
