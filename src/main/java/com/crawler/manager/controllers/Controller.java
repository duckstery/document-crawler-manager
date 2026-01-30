package com.crawler.manager.controllers;

import com.crawler.manager.*;
import com.crawler.manager.concurrency.Job;
import com.crawler.manager.controllers.common.AlertController;
import com.crawler.manager.exceptions.SomeException;
import com.crawler.manager.structures.Patch;
import com.crawler.manager.structures.PatchCell;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.concurrent.WorkerStateEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.input.KeyCode;

import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.TimeoutException;

public class Controller {

    // ****************************
    // JavaFX Elements
    // ****************************

    @FXML
    private TreeView<Patch> patchTree;
    @FXML
    private TextField versionText;

    // ****************************
    // Other resources
    // ****************************

    /**
     * Alert controller
     */
    private static AlertController alertController = new AlertController();
    /**
     * Patch repository handler
     */
    private static Repository repository;
    /**
     * Patch list
     */
    private static ArrayList<Patch> patchList;
    /**
     * Thread
     */
    private static Thread thread;
    /**
     * Flag to check if operating file is corrupted
     */
    private boolean isCorrupted = true;

    // ****************************
    // Public
    // ****************************

    /**
     * Just get the repository
     */
    public static Repository getRepository() {
        return repository;
    }

    /**
     * Get alert controller
     *
     * @return
     */
    public static AlertController getAlertController() {
        return alertController;
    }

    /**
     * Start a thread. Since Google Range is not working, there is no reason to apply Agency
     *
     * @param job
     */
    public static void startThread(Job job) {
        startThread(job, null);
    }

    /**
     * Start a thread but with succeeded hook
     *
     * @param job
     * @param onSucceededJob
     */
    public static void startThread(Job job, Job onSucceededJob) {
        // Create task
        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                // Execute job
                job.call();
                return null;
            }
        };
        // Create thread
        thread = new Thread(task);
        // Create waiting alert
        Alert alert = alertController.waitFor(thread);

        // Setup thread
        task.setOnSucceeded(wse -> {
            // Modify thread
            thread = null;
            // Close alert
            alertController.forceClose(alert);

            // Call job hook after close the alert
            if (Objects.nonNull(onSucceededJob)) {
                try {
                    onSucceededJob.call();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        task.setOnFailed(wse -> {
            // Stop the thread
            try {
                thread.interrupt();
            } catch (Exception e) {
                // Do nothing
            }
            // Clear thread
            thread = null;
            // On Thread Failed event handler
            onThreadFailed(wse);
            // Close alert
            alertController.forceClose(alert);
        });

        // Execute task
        thread.start();
    }

    /**
     * Reload tree view with new items
     */
    public static void reloadTreeView(TreeItem<Patch> root) {
        // Remove all TreeItem that does not contained in items
        root.getChildren().clear();

        // Push each item into tree
        for (Patch patch : patchList) {
            root.getChildren().add(new TreeItem<>(patch));
        }
    }

    // ****************************
    // Private
    // ****************************

    /**
     * Initialize
     */
    @FXML
    private void initialize() throws Exception {
        // Create repository
        repository = new Repository();

        // Add event when press enter in ticket ID TextField
        versionText.setOnKeyPressed(event -> {
            // Execute onSearch if enter is pressed
            if (event.getCode().equals(KeyCode.ENTER)) {
                try {
                    onSearch();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        });

        // Setup
        setupTreeView();
    }

    /**
     * Setup list view
     */
    private void setupTreeView() {
        patchTree.setCellFactory(e -> new PatchCell());
        patchTree.setEditable(false);
        patchTree.setShowRoot(false);
        patchTree.setRoot(new TreeItem<>(new Patch()));

        // Retrieve all patches information (after App is shown)
        App.getStage().setOnShown(event -> startThread(this::refreshList));
    }

    /**
     * Refresh list
     *
     * @throws Exception
     */
    private void refreshList() throws Exception {
        // Get App hash
        String hash = Helper.getAppHash();
        // Get patch list
        patchList = repository.getPatches();

        // Clear TreeView
        patchTree.getRoot().getChildren().clear();
        // Get all patches from Drive and iterate through each patch
        for (Patch patch : patchList) {
            // Check if patch is operating
            patch.checkVersion(hash);
            // Add item to tree
            patchTree.getRoot().getChildren().add(new TreeItem<>(patch));
            // If app hash match any, consider not corrupted
            if (patch.isOperating()) {
                isCorrupted = false;
            }
        }

        // Handle app corruption
        Platform.runLater(this::handleCorruption);
    }

    /**
     * Check if corruption is occurred and handle it
     */
    private void handleCorruption() {
        // Determine corruption by flag. If true, handle it. Otherwise, app is healthy
        if (isCorrupted) {
            // Alert user about corruption
            alertController.warning(Translator.__(Translator.MESSAGE, "app_corrupted"));
        }
    }

    /**
     * On thread failed handler
     *
     * @param wse
     */
    private static void onThreadFailed(WorkerStateEvent wse) {
        // Call Log to log exception
        try {
            // Throw exception to re-catch
            throw wse.getSource().getException();
        } catch (ThreadDeath e) {
            System.out.println("ThreadDeath");
        } catch (SomeException e) {
            alertController.warning(e.getMessage());
        } catch (InterruptedException e) {
            alertController.warning(Translator.__(Translator.MESSAGE, "thread_terminated"));
        } catch (TimeoutException e) {
            // Show alert if not by force
            alertController.warning(Translator.__(Translator.MESSAGE, "timeout"));
        } catch (Throwable e) {
            Log.showExceptionAlert(e);
        }
    }

    // ****************************
    // Handler
    // ****************************

    /**
     * On search event handler
     */
    @FXML
    protected void onSearch() {
        // Get text
        String criterion = versionText.getText().trim();

        // Clear TreeView
        patchTree.getRoot().getChildren().clear();

        // Iterate through each patch and add the matched one
        if (patchList != null) {
            for (Patch patch : patchList) {
                if (patch.getVersion().contains(criterion) || criterion.isBlank()) {
                    // Add item to tree
                    patchTree.getRoot().getChildren().add(new TreeItem<>(patch));
                }
            }
        }
    }

    /**
     * On refresh event handler
     */
    @FXML
    protected void onRefresh() {
        startThread(this::refreshList);
    }
}
