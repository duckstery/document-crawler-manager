package com.crawler.manager.adapters;

import com.crawler.manager.Helper;
import com.crawler.manager.exceptions.UnableToAdaptException;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Version 2.0.0 adapter
 * <p>
 * Note: This version will initiate version file. So there will be no version file at this point
 * <p>
 * Intention:
 * <li>1 Change App name from Crawler to Monolist (Change folder in AppData too)</li>
 * <li>2 Change DocumentItem path format: <ROOT_FOLDER>/ => <CONTAINER_FOLDER>/<ROOT_FOLDER></li>
 * <li>3 Apply Adapter mechanism and version file to indicate App version</li>
 */
public class V2_0_0 {
    /**
     * Validate if adapter is allowable to adapt
     */
    protected static boolean validate() {
        // Create origin File instance
        File originFile = new File(Helper.constructPath(Helper.getUserDir(), "Crawler"));

        // If Crawler folder is still exist in AppData, App version is below 2.0.0
        return originFile.exists();
    }

    /**
     * 2.0.0 adapter's adapt logic
     */
    public static String adapt() throws UnableToAdaptException {
        // Validate if adapt process should be occurred
        if (!validate()) {
            return "2.0.0";
        }

        try {
            //**************************
            // Resolve intention 1
            //**************************
            executeIntention1();

            //**************************
            // Resolve intention 2
            //**************************
            executeIntention2();

            //**************************
            // Resolve intention 2
            //**************************
            executeIntention3();
        } catch (Exception e) {
            e.printStackTrace();

            throw new UnableToAdaptException();
        }

        return "2.0.0";
    }

    /**
     * Change App name from Crawler to Monolist (Change folder in AppData too)
     */
    private static void executeIntention1() throws IOException {
        // Create origin File instance
        File originFile = new File(Helper.constructPath(Helper.getUserDir(), "Crawler"));
        // Create dest File instance
        File destFile = new File(Helper.constructPath(Helper.getUserDir(), "Monolist"));

        // If destFile is not exist, copy originFile to destFile
        if (!destFile.exists()) {
            // Copy instead of rename encase someone is using originFile
            FileUtils.copyDirectory(originFile, destFile);
        }

        // Try to delete originFile
        FileUtils.deleteDirectory(originFile);
    }

    /**
     * Change DocumentItem path format: <ROOT_FOLDER>/ => <PREFIX_FOLDER>/<ROOT_FOLDER></li>
     */
    private static void executeIntention2() throws IOException {
        // Get item file
        File itemFile = new File(Helper.constructPath(Helper.getUserDir(), "Monolist", "item.json"));
        // If item file exist, change it format
        if (itemFile.exists()) {
            // Get file content
            String content = FileUtils.readFileToString(itemFile, StandardCharsets.UTF_8);

            // Replace all path segment after monolith_document_dev into <PREFIX_FOLDER>
            content = content.replaceAll("[^\"]*[^\"\\\\]{1}(?=[\\\\/]{1,2}monolith_document_dev)", "");
            // Replace all path that start with <ROOT_FOLDER>\\monolith_document_dev or [localPath]\\monolith_document_dev
            content = content.replaceAll("monolith_document_dev(?=[\\\\/]{1,2}1-Project Document)", "");
            // Remove relativePath
            content = content.replaceAll("\\n\\s*\"relativeAddress\".*", "");
            // Clear all content of literal document
            content = content.replace("(Vietnamese) Version: ", "");
            content = content.replace("(Japanese) Version: ", "");

            FileUtils.writeStringToFile(itemFile, content, StandardCharsets.UTF_8);
        }
    }

    /**
     * Apply Adapter mechanism and version file to indicate App version
     */
    private static void executeIntention3() throws IOException {
        // Get item file
        File versionFile = new File(Helper.constructPath(Helper.getUserDir(), "Monolist", "version"));
        // Create file
        if (versionFile.createNewFile()) {
            FileUtils.writeStringToFile(versionFile, "2.0.0", StandardCharsets.UTF_8);
        }
    }
}
