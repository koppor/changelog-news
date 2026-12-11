package io.github.koppor.changelognews;

import java.io.File;
import java.util.List;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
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
    private static String iconFile;
    private static Runnable onShown = () -> { };
    private static Answer answer = Answer.CONTINUE;

    /// The image file whose picture becomes the icon of the window.
    static void useIcon(String file) {
        iconFile = file;
    }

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
        Button proceed = new Button(Message.CONTINUE.format());
        proceed.setDefaultButton(true);
        proceed.setOnAction(_ -> stage.close());
        Button cancel = new Button(Message.CANCEL.format());
        cancel.setCancelButton(true);
        cancel.setOnAction(_ -> {
            answer = Answer.CANCEL;
            stage.close();
        });
        HBox buttons = new HBox(8, cancel, proceed);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        buttons.setPadding(new Insets(12, 16, 12, 16));
        buttons.getStyleClass().add("actions");
        BorderPane root = new BorderPane(new NewsView(news, url -> getHostServices().showDocument(url)));
        root.setBottom(buttons);
        Scene scene = new Scene(root, 900, 650);
        scene.getStylesheets().add(NewsWindow.class.getResource("news.css").toExternalForm());
        stage.setTitle(title);
        stage.setScene(scene);
        if (iconFile != null) {
            // `File` and `Image` report a bad path without throwing: an exception here would exit 1, which means "Cancel".
            Image icon = new Image(new File(iconFile).toURI().toString());
            if (icon.isError()) {
                System.err.println(Message.CANNOT_LOAD_ICON.format(iconFile, icon.getException().getMessage()));
            } else {
                stage.getIcons().add(icon);
            }
        }
        // This window is a gate: the calling script waits for it, so a window that opens behind the others reads
        // as a hang. Windows does not let a process that is not in the foreground raise itself, and `toFront`
        // alone is ignored there; always-on-top is what lifts it, and fitting for the seconds this gate lives.
        stage.setAlwaysOnTop(true);
        stage.show();
        stage.toFront();
        stage.requestFocus();
        // Otherwise the first link in the news has the focus, and Enter or Space would open it.
        proceed.requestFocus();
        onShown.run();
    }
}
