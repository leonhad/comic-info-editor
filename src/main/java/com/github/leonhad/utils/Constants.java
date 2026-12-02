package com.github.leonhad.utils;

import java.io.IOException;
import java.util.Properties;

public final class Constants {

    public static final String TITLE = "Comic Info Editor";

    public static final String VERSION = loadVersion();

    private static String loadVersion() {
        try (var input = Constants.class.getResourceAsStream("/version.properties")) {
            if (input == null) {
                throw new IllegalStateException("Version resource not found");
            }

            var properties = new Properties();
            properties.load(input);
            var version = properties.getProperty("version");
            if (version == null) {
                throw new IllegalStateException("Version property not found");
            }
            return version;
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Constants() {
        // Not used.
    }
}
