package com.crawler.manager.exceptions;

/**
 * Exception thrown when another instance is open while opening a different instance
 */
public class MultipleInstanceException extends Exception {
    /**
     * Constructor
     */
    public MultipleInstanceException() {
        super();
    }
}
