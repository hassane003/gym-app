package org.example.gym_app.util;

import jakarta.enterprise.inject.spi.CDI;

/**
 * Utility class to access CDI beans from non-CDI managed classes.
 */
public class CdiUtils {

    /**
     * Get a CDI bean by its class.
     */
    public static <T> T getBean(Class<T> clazz) {
        return CDI.current().select(clazz).get();
    }
}

