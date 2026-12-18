package com.djassafly.ui;

import com.djassafly.ui.nav.Route;
import com.djassafly.ui.nav.SceneManager;
import com.djassafly.ui.theme.Theme;
import javafx.application.Application;
import javafx.scene.control.Alert;
import app.util.DataSeeder;
import app.util.Database;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;

public final class MainApp extends Application {
    @Override
    public void start(Stage stage) {
        System.out.println("Charset.defaultCharset=" + java.nio.charset.Charset.defaultCharset());
        System.out.println("file.encoding=" + System.getProperty("file.encoding"));
        System.out.println("native.encoding=" + System.getProperty("native.encoding"));
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        double width = Math.max(Theme.MIN_WIDTH,
                Math.min(Theme.WINDOW_WIDTH, bounds.getWidth() * 0.95));
        double height = Math.max(Theme.MIN_HEIGHT,
                Math.min(Theme.WINDOW_HEIGHT, bounds.getHeight() * 0.95));

        Scene scene = new Scene(new StackPane(), width, height);
        scene.getStylesheets().add(getClass().getResource("/css/theme.css").toExternalForm());
        scene.getStylesheets().add(getClass().getResource("/css/components.css").toExternalForm());
        scene.getStylesheets().add(getClass().getResource("/css/auth.css").toExternalForm());
        scene.getStylesheets().add(getClass().getResource("/css/dashboard.css").toExternalForm());

        stage.setScene(scene);
        stage.setTitle("Djassafly");
        stage.getIcons().add(createIcon());
        stage.setResizable(false);
        stage.setMaximized(false);
        stage.setFullScreen(false);
        stage.setMinWidth(Theme.MIN_WIDTH);
        stage.setMinHeight(Theme.MIN_HEIGHT);
        stage.setWidth(width);
        stage.setHeight(height);
        stage.show();
        stage.centerOnScreen();

        try (var ignored = Database.getConnection()) {
            DataSeeder.seed();
        } catch (Exception exception) {
            new Alert(Alert.AlertType.ERROR,
                    "Impossible de joindre PostgreSQL : vérifiez que le service tourne, "
                            + "le mot de passe dans config.properties et la base djassafly.\n"
                            + exception.getMessage()).show();
        }

        new SceneManager(stage, scene).show(Route.LOGIN);
    }

    private Image createIcon() {
        WritableImage image = new WritableImage(64, 64);
        PixelWriter writer = image.getPixelWriter();
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                writer.setColor(x, y, (x + y) % 2 == 0
                        ? Color.web(Theme.PRIMARY) : Color.web(Theme.ACCENT));
            }
        }
        return image;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
