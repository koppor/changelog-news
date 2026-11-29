package io.github.koppor.changelognews;

import java.util.List;

import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;

import javafx.application.Application;
import javafx.application.ColorScheme;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/// The window: the news, "Cancel" and "Continue".
public final class NewsWindow extends Application {

    /// What closing the window means to the caller.
    enum Answer { CONTINUE, CANCEL }

    // Application.launch instantiates the class by reflection: the news reach the window through these fields.
    private static News news = new News(List.of());
    private static String title = "";
    private static Runnable onShown = () -> { };
    private static Answer answer = Answer.CONTINUE;

    /// Shows `news`, runs `onShown` once the window is on screen and waits until it is closed.
    static Answer show(News news, String title, Runnable onShown) {
        NewsWindow.news = news;
        NewsWindow.title = title;
        NewsWindow.onShown = onShown;
        Application.launch(NewsWindow.class);
        return answer;
    }

    @Override
    public void start(Stage stage) {
        // Follows the desktop's light or dark mode.
        Application.setUserAgentStylesheet(Platform.getPreferences().getColorScheme() == ColorScheme.DARK
                ? new PrimerDark().getUserAgentStylesheet()
                : new PrimerLight().getUserAgentStylesheet());
        Button proceed = new Button("Continue");
        proceed.setDefaultButton(true);
        proceed.getStyleClass().add("accent");
        proceed.setOnAction(_ -> stage.close());
        Button cancel = new Button("Cancel");
        cancel.setCancelButton(true);
        cancel.setOnAction(_ -> {
            answer = Answer.CANCEL;
            stage.close();
        });
        HBox buttons = new HBox(8, cancel, proceed);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        buttons.setPadding(new Insets(12, 16, 12, 16));
        buttons.getStyleClass().add("button-bar");
        BorderPane root = new BorderPane(new NewsView(news, url -> getHostServices().showDocument(url)));
        root.setBottom(buttons);
        Scene scene = new Scene(root, 900, 650);
        scene.getStylesheets().add(NewsWindow.class.getResource("/news.css").toExternalForm());
        stage.setTitle(title);
        stage.setScene(scene);
        // This window is a gate: the calling script waits for it, so a window that opens behind the others reads
        // as a hang. Windows does not let a process that is not in the foreground raise itself, and `toFront`
        // alone is ignored there; always-on-top is what lifts it, and fitting for the seconds this gate lives.
        stage.setAlwaysOnTop(true);
        stage.show();
        stage.toFront();
        stage.requestFocus();
        onShown.run();
    }
}
