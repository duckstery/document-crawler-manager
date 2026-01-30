package com.crawler.manager.exceptions;

import com.crawler.manager.Translator;

public class UnableToAdaptException extends Exception {
    /**
     * Constructor
     *
     * @param message
     */
    public UnableToAdaptException() {
        super(Translator.__(Translator.MESSAGE, "data_corrupt"));
    }
}
