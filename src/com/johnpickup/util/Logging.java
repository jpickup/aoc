package com.johnpickup.util;

public class Logging {
    public static int loggingLevel =0;
    public static void log(int level, String fmt, Object... args) {
        if (level <= loggingLevel) {
            log(fmt, args);
        }
    }
    public static void log(String fmt, Object... args) {
        System.out.printf(fmt, args);
    }

    public void setLoggingLevel(int level) {
        loggingLevel = level;
    }
}
