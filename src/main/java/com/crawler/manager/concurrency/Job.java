package com.crawler.manager.concurrency;

/**
 * Define an interface for Worker Job
 */
public interface Job {
    // ****************************
    // Must be overridden
    // ****************************

    /**
     * Callback logic
     *
     * @throws Exception
     */
    void call() throws Exception;
}
