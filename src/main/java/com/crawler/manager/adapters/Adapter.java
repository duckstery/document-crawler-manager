package com.crawler.manager.adapters;

import com.crawler.manager.Helper;
import com.crawler.manager.exceptions.UnableToAdaptException;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.nio.charset.StandardCharsets;

/**
 * Provide tool ability to adapt when upgrade patching tool with new version
 * Some resources outside jar file will not automatically upgrade when patching
 * Adapter will try to adapt those resources to fit App usage
 */
public class Adapter {
    public static void adapt() {
        try {
            // Create version File instance
            File versionFile = new File(Helper.constructPath(Helper.getUserDir(), "Monolist", "version"));
            // Create version holder
            String version = "0.0.0";

            if (versionFile.exists()) {
                // If versionFile exist, try to read version
                version = FileUtils.readFileToString(versionFile, StandardCharsets.UTF_8);
            }

            // Adapt for 2.0.0
            version = V2_0_0.adapt();

            // From above 2.0.0, version must be provided to adapt method
        } catch (UnableToAdaptException e) {
            System.out.println("Unable to adapt");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
