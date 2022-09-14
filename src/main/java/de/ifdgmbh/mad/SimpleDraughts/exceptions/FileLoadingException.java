package de.ifdgmbh.mad.SimpleDraughts.exceptions;

import java.io.Serial;

public class FileLoadingException extends Exception {
    @Serial
    private static final long serialVersionUID = 1L;

    public FileLoadingException(String fileName) {
        super("Failed to load necessary game file: " + fileName + "...");
    }
}
