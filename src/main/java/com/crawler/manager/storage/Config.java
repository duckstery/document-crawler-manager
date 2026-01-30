package com.crawler.manager.storage;

import com.crawler.manager.App;
import org.apache.commons.io.FileUtils;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Configuration class for write, read config
 */
public class Config extends Storage {
    // Config file location
    private static String configFile = null;
    // Open control flag
    private static boolean isInstantiated = false;
    // Configuration map
    private static HashMap<String, String> configMap = new HashMap<>();
    // Temporary configuration map
    private static HashMap<String, String> tempConfigMap = new HashMap<>();

    /**
     * Get a configuration
     *
     * @param key
     */
    public static String get(String key) {
        // Create holder
        String value;

        // Check if temporary configuration map contains key
        if (tempConfigMap.containsKey(key)) {
            value = tempConfigMap.get(key);
        } else {
            value = configMap.get(key);
        }

        return value;
    }

    /**
     * Safe get a configuration. If not exist, return default
     *
     * @param key
     * @param defaultValue
     */
    public static String get(String key, String defaultValue) {
        // Create holder
        String value = get(key);

        return value == null ? defaultValue : value;
    }

    /**
     * Set a configuration
     *
     * @param key
     * @param value
     */
    public static String set(String key, String value) {
        // Replace if key exist, else put it in
        return tempConfigMap.containsKey(key) ? tempConfigMap.replace(key, value) : tempConfigMap.put(key, value);
    }

    /**
     * Check if a key's value is meaningful
     *
     * @param key
     * @return
     */
    public static boolean isSet(String key) {
        // Check if value is null
        return get(key, null) != null;
    }

    /**
     * Check if config is modified
     *
     * @return
     */
    public static boolean isModified() {
        // If tempConfigMap is not empty, so it's modified
        return !tempConfigMap.isEmpty();
    }

    /**
     * Instantiate config file
     */
    public static void open() {
        // Get current directory
        configFile = useFile("config.cfg");
        // Set flag
        isInstantiated = true;

        try {
            // Create file instance
            File file = new File(configFile);
            if (!file.exists()) {
                // Copy config.cfg to file
                FileUtils.copyURLToFile(App.class.getResource("config.cfg"), file);
            }

            // Read config file
            read();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Clear temp config, no need to read the file
     */
    public static void flush() {
        // Clear temp config
        tempConfigMap.clear();
    }

    /**
     * Read configuration from path
     */
    public static void read() {
        try {
            // Check if config is instantiated
            if (!isInstantiated) {
                return;
            }

            // Create File Reader
            FileReader fr = new FileReader(configFile);
            // Create Buffered Reader
            BufferedReader br = new BufferedReader(fr);

            // Read lines
            for (String line; (line = br.readLine()) != null; ) {
                // Split key and value pair
                String[] pair = line.split("=");
                // Add to hashmap
                configMap.put(pair[0], pair.length == 1 ? null : pair[1]);
            }

            // Clear temp
            tempConfigMap.clear();

            // Close resources
            br.close();
            fr.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Write config to file
     */
    public static void write() {
        try {
            // Check if config is instantiated
            if (!isInstantiated) {
                return;
            }

            // Create FileWriter
            FileWriter fw = new FileWriter(configFile, false);
            // Create Buffered Reader
            BufferedWriter bw = new BufferedWriter(fw);

            // Merge temp and main map
            for (Map.Entry<String, String> entry: tempConfigMap.entrySet()) {
                if (configMap.containsKey(entry.getKey())) {
                    // If contain key, replace it
                    configMap.replace(entry.getKey(), entry.getValue());
                } else {
                    // Else, put it in
                    configMap.put(entry.getKey(), entry.getValue());
                }
            }

            // Iterate through map
            for (Map.Entry<String, String> entry : configMap.entrySet()) {
                // Write line
                bw.write(entry.getKey() + "=" + entry.getValue());
                // Append new line
                bw.newLine();
            }

            // Flush reader
            bw.flush();
            // Close resources
            bw.close();
            fw.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Print map to screen
     */
    public static void printMain() {
        // Iterate through map
        for (Map.Entry<String, String> entry : configMap.entrySet()) {
            // Print
            System.out.println(entry.getKey() + " => " + entry.getValue());
        }
    }

    /**
     * Print map to screen
     */
    public static void printTemp() {
        // Iterate through map
        for (Map.Entry<String, String> entry : tempConfigMap.entrySet()) {
            // Print
            System.out.println(entry.getKey() + " => " + entry.getValue());
        }
    }
}
