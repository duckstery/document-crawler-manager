package com.crawler.manager.controllers.common;

import com.crawler.manager.App;
import com.crawler.manager.Helper;
import com.crawler.manager.Translator;
import com.crawler.manager.structures.Patch;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Optional;

public class AlertController {
    // ****************************
    // Public API
    // ****************************

    /**
     * Constructor
     */
    public AlertController() {
    }

    /**
     * Show error alert
     *
     * @param content
     */
    public void error(String content) {
        // Create Alert
        Alert alert = createBasicAlert(Alert.AlertType.ERROR, "ERROR", content);

        // Show alert
        alert.showAndWait();
    }

    /**
     * Show info error
     *
     * @param content
     */
    public void info(String content) {
        // Create Alert
        Alert alert = createBasicAlert(Alert.AlertType.INFORMATION, "INFORMATION", content);

        // Show alert
        alert.showAndWait();
    }

    /**
     * Show warning alert
     *
     * @param content
     */
    public void warning(String content) {
        // Create Alert
        Alert alert = createBasicAlert(Alert.AlertType.WARNING, "WARNING", content);

        // Show alert
        alert.showAndWait();
    }

    /**
     * Show confirm alert
     *
     * @param content
     * @return
     */
    public boolean confirm(String content) {
        // Create content and setup
        Label label = new Label(content);
        label.setWrapText(true);

        // Create alert and setup
        Alert alert = createBasicAlert(Alert.AlertType.CONFIRMATION, Translator.__(Translator.LABEL, "notice"), null);
        alert.getDialogPane().setContent(label);

        Optional<ButtonType> option = alert.showAndWait();

        return option.get().equals(ButtonType.OK);
    }

    /**
     * Properly force close an Alert
     *
     * @param alert
     */
    public void forceClose(Alert alert) {
        // Clear on close event
        alert.setOnCloseRequest(null);
        alert.getDialogPane().getScene().getWindow().setOnCloseRequest(null);

        // Close
        alert.close();
    }

    /**
     * Hang alert for reading
     *
     * @return
     */
    public Alert waitFor(Thread thread) {
        // Create Alert
        Alert waitingAlert = createBasicAlert(Alert.AlertType.NONE, Translator.__(Translator.MESSAGE, "wait_a_sec"), null);
        // Add cancel button
        waitingAlert.getButtonTypes().add(new ButtonType(Translator.__(Translator.LABEL, "cancel"), ButtonBar.ButtonData.CANCEL_CLOSE));
        // Setup content
        waitingAlert.getDialogPane().setContent(createContentForWaitingAlert());
        // Setup on close request when closing with CANCEL button
        waitingAlert.setOnCloseRequest(event -> commonWaitingAlertOnCloseHandler(event, thread));
        // Setup on close request when closing with X button
        waitingAlert.getDialogPane().getScene().getWindow().setOnCloseRequest(event -> commonWaitingAlertOnCloseHandler(event, thread));
        // Show the waiting alert
        waitingAlert.show();

        return waitingAlert;
    }

    /**
     * Introduce all notes of patch
     *
     * @param patch
     */
    public void introduce(Patch patch) {
        // Create Alert
        Alert alert = createBasicAlert(Alert.AlertType.NONE, "INFORMATION", null);
        // Add cancel button
        alert.getButtonTypes().add(new ButtonType(Translator.__(Translator.LABEL, "cancel"), ButtonBar.ButtonData.CANCEL_CLOSE));
        // Add content
        alert.getDialogPane().setContent(new VBox(createHeaderForIntroductionAlert(patch), createContentForIntroductionAlert(patch)));

        alert.show();
    }

    /**
     * Create basic alert object
     *
     * @param type
     * @param title
     * @param contentText
     * @return
     */
    private Alert createBasicAlert(Alert.AlertType type, String title, String contentText) {
        // Create alert
        Alert alert = new Alert(type);

        // Setup alert
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(contentText);
        alert.initOwner(App.getWindow());

        // Set graphic based on type
        if (Alert.AlertType.INFORMATION.equals(type) || Alert.AlertType.CONFIRMATION.equals(type)) {
            alert.setGraphic(App.getImageView("info"));
        } else if (Alert.AlertType.ERROR.equals(type)) {
            alert.setGraphic(App.getImageView("wrong"));
        } else if (Alert.AlertType.WARNING.equals(type)) {
            alert.setGraphic(App.getImageView("warning"));
        }

        return alert;
    }

    /**
     * Create content for waiting alert
     *
     * @return
     */
    private VBox createContentForWaitingAlert() {
        // Create progress bar
        ProgressBar progressBar = new ProgressBar();

        progressBar.setProgress(ProgressIndicator.INDETERMINATE_PROGRESS);
        progressBar.setPrefWidth(498);
        progressBar.setStyle("-fx-accent: #f1d338");

        return new VBox(
                new Label(Translator.__(Translator.MESSAGE, "wait")),
                new Label(),
                progressBar
        );
    }

    /**
     * Create header for waiting alert
     *
     * @return
     */
    private HBox createHeaderForIntroductionAlert(Patch patch) {
        // Create Label and setup
        Label label = new Label(Translator.__(Translator.MESSAGE, "patch_note_title", patch.getVersion()));
        label.setFont(new Font(13));
        label.setStyle("-fx-underline: true; -fx-padding: 0 0 0 5; -fx-font-weight: bolder");

        // Create empty pane
        Pane pane = new Pane();

        // Create button and setup event handler
        Button sourceButton = new Button(Translator.__(Translator.LABEL, "source"), App.getImageView("source", 16));
        sourceButton.setOnAction(event -> {
            try {
                Helper.open(patch.getAddress());
            } catch (IOException | URISyntaxException e) {
                throw new RuntimeException(e);
            }
        });

        // Create HBox and setup
        HBox.setHgrow(pane, Priority.ALWAYS);
        HBox hBox = new HBox(App.getImageView("info", 24), label, pane, sourceButton);
        hBox.setStyle("-fx-padding: 0 0 0 -13");

        return hBox;
    }

    /**
     * Create content for waiting alert
     *
     * @return
     */
    private VBox createContentForIntroductionAlert(Patch patch) {
        // Create notes box and setup
        VBox notesBox = new VBox(craftNotes(patch));
        notesBox.setStyle("" +
                "-fx-background-color: white;" +
                "-fx-border-radius: 10;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 15"
        );

        // Create VBox and setup
        VBox vBox = new VBox(notesBox);
        vBox.setStyle("-fx-padding: 10 0 0 -13");
        vBox.setPrefWidth(498);

        return vBox;
    }

    /**
     * Create box that contain notes
     *
     * @param patch
     * @return
     */
    private Node[] craftNotes(Patch patch) {
        // Create output holder
        ArrayList<Node> nodes = new ArrayList<>();

        // Group of features
        nodes.addAll(craftNoteGroup("features", patch.getFeatures()));
        // Group of adjustments
        nodes.addAll(craftNoteGroup("adjustments", patch.getAdjustments()));
        // Group of fixes
        nodes.addAll(craftNoteGroup("fixes", patch.getFixes()));

        return nodes.toArray(new Node[0]);
    }

    /**
     * Craft group of notes into nodes array
     * @param group
     * @return
     */
    private ArrayList<Node> craftNoteGroup(String key, ArrayList<String> group) {
        // Create output holder
        ArrayList<Node> nodes = new ArrayList<>();

        // Only craft if group is not empty
        if (!Helper.isCollectionEmpty(group)) {
            // Create title
            nodes.add(craftNoteLine(key, key.toUpperCase(), true));

            // Iterate through each note
            for (String note : group) {
                // Craft line of note and setup
                HBox line = craftNoteLine("note_bullet", note, false);
                line.setStyle("-fx-padding: 0 0 0 30");

                // Add line to nodes
                nodes.add(line);
            }
        }

        return nodes;
    }

    /**
     * Craft a line of note
     *
     * @param key
     * @param text
     * @param isBold
     * @return
     */
    private HBox craftNoteLine(String key, String text, boolean isBold) {
        // Create style string
        String style = "-fx-padding: 0 0 2 10;";
        if (isBold) {
            style += "-fx-font-weight: bolder";
        }

        // Create Label and setup
        Label label = new Label(text);
        label.setFont(new Font(13));
        label.setStyle(style);

        // Create HBox
        return new HBox(App.getImageView(key, 16), label);
    }

    /**
     * Create common waiting alert on close handler
     *
     * @param event
     * @param thread
     */
    private void commonWaitingAlertOnCloseHandler(Event event, Thread thread) {
        try {
            // Hanging agency for confirmation
            thread.suspend();

            // Show confirm alert
            if (confirm(Translator.__(Translator.MESSAGE, "confirm"))) {
                // If confirmed, tell agency to stop all it's Workers
                thread.interrupt();
            } else {
                // Else, tell agency to continue Workers session
                thread.resume();
                event.consume();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
