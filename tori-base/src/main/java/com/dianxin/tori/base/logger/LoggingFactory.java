package com.dianxin.tori.base.logger;

import java.util.Objects;

/**
 * Centralized logger factory for Tori Server.
 * <br>
 * All supported logging APIs should route to Log4j2 Core.
 *
 * @since 27.0
 */
@SuppressWarnings("unused")
public class LoggingFactory {
    private LoggingFactory() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Creates an SLF4J logger.
     */
    public static org.slf4j.Logger getSlf4jLogger(Class<?> type) {
        return org.slf4j.LoggerFactory.getLogger(Objects.requireNonNull(type, "type"));
    }

    /**
     * Creates an SLF4J logger by name.
     */
    public static org.slf4j.Logger getSlf4jLogger(String name) {
        return org.slf4j.LoggerFactory.getLogger(Objects.requireNonNull(name, "name"));
    }

    /**
     * Creates a Log4j2 logger.
     */
    public static org.apache.logging.log4j.Logger getLog4j2Logger(Class<?> type) {
        return org.apache.logging.log4j.LogManager.getLogger(Objects.requireNonNull(type, "type"));
    }

    /**
     * Creates a Log4j2 logger by name.
     */
    public static org.apache.logging.log4j.Logger getLog4j2Logger(String name) {
        return org.apache.logging.log4j.LogManager.getLogger(Objects.requireNonNull(name, "name"));
    }

    /**
     * Creates a Java Util Logging logger.
     */
    public static java.util.logging.Logger getJulLogger(Class<?> type
    ) {
        return java.util.logging.Logger.getLogger(Objects.requireNonNull(type, "type").getName());
    }

    /**
     * Creates a Java Util Logging logger by name.
     */
    public static java.util.logging.Logger getJulLogger(String name) {
        return java.util.logging.Logger.getLogger(Objects.requireNonNull(name, "name"));
    }
}
