package com.crawler.manager;

import java.util.Locale;
import java.util.ResourceBundle;

public class Translator {
    /**
     * Bundle basename
     */
    private static String baseName = "com.crawler.manager.locales.locale";
    /**
     * Determine localization
     */
    private static Locale locale = new Locale("en", "US");
    /**
     * Resource Bundle
     */
    private static ResourceBundle bundle = ResourceBundle.getBundle(baseName);
    /**
     * Debug mode
     */
    private static boolean isDebug = false;

    //*********************
    //  Constant
    //*********************

    /**
     * Type LABEL
     */
    public static final Integer LABEL = 1;
    /**
     * Type MESSAGE
     */
    public static final Integer MESSAGE = 2;
    /**
     * Supported language
     */
    public static final String[][] SUPPORTED_LANGUAGES = {
        {"en_US", "English"},
//        {"vi_VN", "Tiếng Việt"},
        {"ja_JP", "日本語"},
    };

    /**
     * Get locale
     *
     * @return
     */
    public static String getLocale() {
        return locale.toString();
    }

    /**
     * Set locale
     *
     * @param language
     */
    public static void setLocale(String language) {
        // Create holder
        String[] lang;

        // Retrive both language code and country code
        lang = language.split("_");
        // Set locale
        locale = new Locale(lang[0], lang[1]);
        // Set new bundle
        bundle = ResourceBundle.getBundle(baseName, locale);
    }

    /**
     * Get active language
     *
     * @return
     */
    public static String[] getActiveLanguage() {
        // Get selected language
        String activeLanguage = getLocale();

        // Iterate through SUPPORTED_LANGUAGES
        for (String[] language : SUPPORTED_LANGUAGES) {
            if (activeLanguage.equals(language[0])) {
                return language;
            }
        }

        return null;
    }

    /**
     * Get bundle for auto localization
     *
     * @return
     */
    public static ResourceBundle getBundle() {
        return bundle;
    }

    /**
     * Translate by key
     *
     * @param key
     * @return
     */
    public static String __(String key) {
        // Create holder
        String translated;

        // Check if is in debug mode
        if (isDebug) {
            // No try catch
            translated = bundle.getString(key);
        } else {
            // Try catch
            try {
                // Get translated
                translated = bundle.getString(key);
            } catch (Throwable t) {
                // Set message empty
                translated = "";
            }
        }

        return translated;
    }

    /**
     * Translate by type and key
     *
     * @param type
     * @param key
     * @return
     */
    public static String __(Integer type, String key) {
        // Create holder
        String prefix = "";

        // Check translation type
        if (type == LABEL) {
            prefix = "label";
        } else if (type == MESSAGE) {
            prefix = "message";
        }

        return __(prefix + "." + key);
    }

    /**
     * Translate by type, key and attr
     *
     * @param type
     * @param key
     * @param attr
     * @return
     */
    public static String __(Integer type, String key, String fill) {
        // Translate key and replace :attr with translated attr
        return __(type, key).replaceAll(":attr", fill);
    }
}
