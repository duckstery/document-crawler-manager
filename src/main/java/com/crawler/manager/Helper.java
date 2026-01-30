package com.crawler.manager;

import org.apache.commons.lang3.StringUtils;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Collection;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Helper {
    /**
     * Separator pattern
     */
    public static final String SEPARATOR_REGEX = "[\\\\/]";
    /**
     * Separator at first pattern
     */
    private static final Pattern SEPARATOR_AT_FIRST_REGEX = Pattern.compile("^" + SEPARATOR_REGEX + "+", Pattern.CASE_INSENSITIVE);
    /**
     * Flag to check if current OS is Windows
     */
    private static final boolean isWindows = System.getProperty("os.name").toUpperCase().contains("WIN");

    /**
     * Construct a path from bunch of segment
     * If a segment is blank, remove it
     *
     * @param segment
     * @return
     */
    public static String constructPath(String ...segment) {
        // Create output holder
        String output = Arrays
                .stream(segment)
                .filter(StringUtils::isNotBlank)
                .map(s -> StringUtils.strip(s, File.separator))
                .collect(Collectors.joining(File.separator));

        // Special treat for non Windows machine
        if (!isWindows()) {
            output = File.separator + output;
        }

        return output;
    }

    /**
     * Get current working directory
     *
     * @return
     */
    public static String getCurrentDirectory() {
        return Paths.get("").toAbsolutePath().toString();
    }

    /**
     * Digest current App to get the hash
     *
     * @return
     */
    public static String getAppHash() {
        // Create holder
        String hash = "";

        try {
            // Create path to operating file
            Path operatingFilePath = Paths.get(constructPath(getCurrentDirectory(), Repository.getLocalOperatingFile()));
            // Check if path exist. Else, return empty string to indicate that the operating file is deleted or corrupted
            if (Files.exists(operatingFilePath, LinkOption.NOFOLLOW_LINKS)) {
                // Digest the file at path
                byte[] messageDigest = MessageDigest
                        .getInstance("SHA-512")
                        .digest(Files.readAllBytes(operatingFilePath));

                // Convert byte array into signum representation
                BigInteger no = new BigInteger(1, messageDigest);

                // Convert message digest into hex value and append 0 to make it 32bit
                hash = StringUtils.leftPad(no.toString(16), 32, "0");
            }
        } catch (NoSuchAlgorithmException e) {
            // This should not happen
            e.printStackTrace();
        } catch (IOException e) {
            // Neither do this
            e.printStackTrace();
        }

        return hash;
    }

    /**
     * Open an address
     */
    public static void open(String address) throws IOException, URISyntaxException {
        if (isWindows()) {
            // If this File instance exist, open by File Explorer
            openLogic(address);
        } else {
            // Special treatment for non Windows machine
            EventQueue.invokeLater(() -> {
                try {
                    openLogic(address);
                } catch (IOException | URISyntaxException e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }

    /**
     * Check if string is empty
     *
     * @param string
     * @return
     */
    public static boolean isCollectionEmpty(Collection collection) {
        return collection == null || collection.isEmpty();
    }

    /**
     * Check if current OS is Windows
     *
     * @return
     */
    public static boolean isWindows() {
        return isWindows;
    }

    /**
     * Get user dir
     * 
     * @return
     */
    public static String getUserDir() {
        // Default user dir for Windows
        String dir = System.getenv("APPDATA");

        // Adapt for Linux
        // Must use Wine to run
        if (!isWindows()) {
            dir = File.separator + constructPath(System.getProperty("user.home"), ".monolist");
        }

        return dir;
    }

    // ****************************
    // Private
    // ****************************

    /**
     * Open logic
     *
     * @param address
     * @throws IOException
     * @throws URISyntaxException
     */
    private static void openLogic(String address) throws IOException, URISyntaxException {
        // If this File instance exist, open by File Explorer
        if (new File(address).exists()) {
            // Open
            Desktop.getDesktop().open(new File(address));
        } else if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            // If is ticket hyperlink, open default browser
            Desktop.getDesktop().browse(new URI(address));
        }
    }
}
