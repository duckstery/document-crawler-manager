package com.crawler.manager.storage;

import com.crawler.manager.Helper;

import java.io.File;

public class Storage {
    /**
     * Storage prefix
     */
    protected static String storagePrefix = Helper.getUserDir() + File.separator + "Monolist"; //System.getProperty("user.dir");

    /**
     * Try to create storage folder
     */
    public static void open() {
        // Create File
        File folder = new File(storagePrefix);

        try {
            if (!folder.exists()) {
                folder.mkdir();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Safely concat filename to storage prefix
     *
     * @param filename
     * @return
     */
    protected static String useFile(String filename) {
        return storagePrefix + File.separator + filename;
    }
}
