package com.crawler.manager;

import com.crawler.manager.adapters.Adapter;
import com.crawler.manager.exceptions.MultipleInstanceException;
import com.crawler.manager.storage.Config;
import com.crawler.manager.storage.Locker;
import com.crawler.manager.storage.Storage;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.Objects;

public class App extends Application {
    /**
     * Scene
     */
    private static Scene scene;
    /**
     * Stage
     */
    private static Stage stage;

    @Override
    public void start(Stage stage) throws Exception {
        // Only allow to open application 1
        try {
            // Open storage
            Storage.open();
            // Lock the application
            Locker.lock();
        } catch (MultipleInstanceException e) {
            // Show warning
            showDuplicateWarning();
            // Return immediately
            return;
        }

        Thread.setDefaultUncaughtExceptionHandler(Log::handleException);
        Application.setUserAgentStylesheet(Application.STYLESHEET_MODENA);
        Runtime.getRuntime().addShutdownHook(new Thread(App::shutdownApp));

        // Load app
        loadApp();
        // Bind stage
        bindStage(stage);

        scene = new Scene(loadFXML("app"));
        stage.setScene(scene);
        stage.setResizable(false);
        stage.setTitle("Monolist manager");
        stage.getIcons().add(new Image(Objects.requireNonNull(App.class.getResourceAsStream("/com/crawler/manager/images/book.png"))));
        stage.show();
    }

    @Override
    public void stop() {
        // Write only if App is close
        closeApp();
    }

    /**
     * Get ImageView with extension
     *
     * @param name
     * @param ext
     * @return
     */
    public static ImageView getImageView(String name, String ext) {
        return new ImageView(new Image(Objects.requireNonNull(App.class.getResourceAsStream("/com/crawler/manager/images/" + name + "." + ext))));
    }

    /**
     * Get ImageView with size
     *
     * @param name
     * @param size
     * @return
     */
    public static ImageView getImageView(String name, double size) {
        // Create holder
        ImageView imageView = getImageView(name, "png");

        // Set size
        imageView.setFitHeight(size);
        imageView.setFitWidth(size);

        return imageView;
    }

    /**
     * Get ImageView
     *
     * @param name
     * @return
     */
    public static ImageView getImageView(String name) {
        return getImageView(name, "png");
    }

    /**
     * Get current window
     *
     * @return Window instance
     */
    public static Window getWindow() {
        return scene.getWindow();
    }

    /**
     * Get current window
     *
     * @return Window instance
     */
    public static Stage getStage() {
        return stage;
    }

    public static void main(String[] args) {
        launch();

        Platform.exit();
        System.exit(1);
    }

    /**
     * Kill the app
     */
    public static void kill() {
        // Create alert
        Alert alert = new Alert(Alert.AlertType.ERROR);

        // Setup alert
        alert.setTitle("ERROR");
        alert.setHeaderText(null);
        alert.setContentText(Translator.__(Translator.MESSAGE, "locking_error"));
        alert.initOwner(getWindow());
        // Set graphic based on type
        alert.setGraphic(App.getImageView("wrong"));
        alert.showAndWait();

        Platform.exit();
        System.exit(1);
    }

    /**
     * Shutdown the app and open Monolist after that
     */
    public static void shutdownAndOpenMonolist() {
        // Close the app
        Platform.exit();
        System.exit(1);
    }

    /**
     * Load fxml file
     *
     * @param fxml
     * @return
     * @throws IOException
     */
    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        fxmlLoader.setResources(Translator.getBundle());

        return fxmlLoader.load();
    }

    /**
     * Load instances for App
     */
    private static void loadApp() {
        // Adapt before doing anything
        Adapter.adapt();
        // Open Config
        Config.open();

        // Set locale
        Translator.setLocale(Config.get("LOCALE", "en_US"));
    }

    /**
     * Close all instances for App
     */
    private static void closeApp() {
        // Release lock
        Locker.release();
    }

    /**
     * Shutdown app hook
     */
    private static void shutdownApp() {
        // Common close app hook logic
        closeApp();

        try {
            if (Helper.isWindows()) {
                Runtime.getRuntime().exec("cmd /c run.vbs");
            } else {
                Runtime.getRuntime().exec("./run && sleep 3");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Bind stage to class
     *
     * @param primaryStage
     */
    private static void bindStage(Stage primaryStage) {
        stage = primaryStage;
    }

    /**
     * Show warning about duplicate instance
     */
    private static void showDuplicateWarning() {
        // Create alert
        Alert alert = new Alert(Alert.AlertType.WARNING);

        // Setup alert
        alert.setTitle("WARNING");
        alert.setHeaderText(null);
        alert.setContentText(Translator.__(Translator.MESSAGE, "duplicate_instance"));

        // Set graphic based on type
        alert.setGraphic(App.getImageView("warning"));
        alert.show();
    }
}