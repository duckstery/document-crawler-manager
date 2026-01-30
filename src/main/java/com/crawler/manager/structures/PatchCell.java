package com.crawler.manager.structures;

import com.crawler.manager.App;
import com.crawler.manager.Helper;
import com.crawler.manager.Translator;
import com.crawler.manager.controllers.Controller;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TreeCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.text.Font;

import java.util.concurrent.TimeoutException;

/**
 * Cell of Patch
 */
public class PatchCell extends TreeCell<Patch> {

    // ****************************
    // Properties
    // ****************************

    /**
     * Inner Patch
     */
    private Patch item = null;
    /**
     * Check if is selected recently
     */
    private boolean isSelectedRecently = false;

    // ****************************
    // Override
    // ****************************

    @Override
    protected void updateItem(Patch item, boolean empty) {
        super.updateItem(item, empty);

        setText(null);
        // If the cell is empty we don't show anything
        // Otherwise, create specific graphic for cell
        if (isSelectedRecently == selectedProperty().get()) {
            setGraphic(empty ? null : createGraphic(item));
        }
    }

    // ****************************
    // Setup
    // ****************************

    /**
     * Create graphic for PatchCell
     *
     * @param item
     * @return
     */
    private HBox createGraphic(Patch item) {
        // Create cellBox
        HBox cellBox = new HBox(10);
        // Create vBox
        Pane pane = new Pane();
        // Create detail button
        Button infoButton = new Button(Translator.__(Translator.LABEL, "notes"), App.getImageView("info", 24));

        // Setup info button, will show info of Patch
        infoButton.setOnAction(event -> info(item));

        // Make sure Pane will stretch ??? :D ???
        HBox.setHgrow(pane, Priority.ALWAYS);

        // Check if patch is in usage of Monolist
        if (item.isOperating()) {
            cellBox.getChildren().add(App.getImageView("bullet", 30));
        }
        // Setup cellBox
        cellBox.getChildren().addAll(createPatchBox(item), pane, infoButton);
        // Only add install if patch is not in usage of Monolist
        if (!item.isOperating() && !item.isDeprecated()) {
            // Create install button
            Button installButton = new Button(Translator.__(Translator.LABEL, "install"), App.getImageView("install", 24));

            // Setup install button, will install patch
            installButton.setOnAction(event -> install(item));

            cellBox.getChildren().add(installButton);
        }

        // Set cellBox padding
        cellBox.setStyle("-fx-padding: 0 10 0 -10");

        return cellBox;
    }

    /**
     * Create VBox for patch
     *
     * @param item
     * @return
     */
    private HBox createPatchBox(Patch item) {
        return new HBox(
                createLabel("Version: "), createText(item.getVersion()),
                createLabel("Release: "), createText(item.getReleaseDate()),
                createLabel("Status:  "), createChip(item.getStatus())
        );
    }

    /**
     * Create label
     *
     * @param text
     * @return
     */
    private Label createLabel(String text) {
        // Create label
        Label label = new Label(text);

        // Setup
        label.setFont(new Font(13));
        label.setStyle("-fx-font-weight: bolder; -fx-padding: 5 0 0 0");

        return label;
    }

    /**
     * Create text
     *
     * @param text
     * @return
     */
    private Label createText(String text) {
        // Create label
        Label label = new Label(text);

        // Setup
        label.setFont(new Font(13));
        label.setStyle("" +
                "-fx-padding: 5 10 0 0; " +
                "-fx-border-insets: 5 10 0 0; " +
                "-fx-background-insets: 5 10 0 0;" +
                "-fx-underline: true"
        );

        return label;
    }

    /**
     * Create a chip
     *
     * @param status
     * @return
     */
    private Label createChip(String status) {
        // Create label
        Label label = new Label(Translator.__(Translator.LABEL, status));
        // Create style holder
        String style = "" +
                "-fx-background-radius: 5; " +
                "-fx-border-radius: 5; " +
                "-fx-padding: 5 13 0 3; " +
                "-fx-border-insets: 5 10 0 0; " +
                "-fx-background-insets: 5 10 0 0; " +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bolder;";

        if (status.equals("beta")) {
            style += "-fx-background-color: #FEDC56";
        } else if (status.equals("deprecated")) {
            style += "-fx-background-color: #BF0A30";
        } else {
            style += "-fx-background-color: #009150";
        }

        // Setup
        label.setFont(new Font(13));
        label.setStyle(style);

        return label;
    }

    // ****************************
    // Private
    // ****************************

    /**
     * Show patch info (notes)
     *
     * @param item
     */
    private void info(Patch item) {
        Controller.getAlertController().introduce(item);
    }

    /**
     * Install patch
     *
     * @param item
     */
    private void install(Patch item) {
        if (Controller.getAlertController().confirm(Translator.__(Translator.MESSAGE, "install_confirm"))) {
            if (Controller.getAlertController().confirm(Translator.__(Translator.MESSAGE, "install_note"))) {
                // Save item as inner item
                this.item = item;

                Controller.startThread(this::installation, this::postInstallation);
            }
        }
    }

    /**
     * Installation process
     *
     * @throws TimeoutException
     */
    private void installation() throws TimeoutException {
        // Get repository to install the patch
        Controller.getRepository().installPatch(item.getId());

        // Get App hash to indicate if install process is processed normally
        item.checkVersion(Helper.getAppHash());
    }

    /**
     * Post installation logic
     */
    private void postInstallation() {
        if (item.isOperating()) {
            // Install successful
            Controller.reloadTreeView(getTreeView().getRoot());
            // Show info
            if (Controller.getAlertController().confirm(Translator.__(Translator.MESSAGE, "install_info"))) {
                App.shutdownAndOpenMonolist();
            }
        } else {
            // Show error
            Controller.getAlertController().warning(Translator.__(Translator.MESSAGE, "install_warning"));
        }
    }
}
