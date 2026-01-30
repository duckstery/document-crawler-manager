package com.crawler.manager.storage;

import com.crawler.manager.App;
import com.crawler.manager.exceptions.MultipleInstanceException;
import javafx.application.Platform;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.*;

public class Locker extends Storage {
    // ****************************
    // Properties
    // ****************************

    /**
     * Lock file
     */
    private static final Path LOCK_FILE = Paths.get(useFile("lock"));
    /**
     * File Channel
     */
    private static FileChannel channel;
    /**
     * File Lock. To prevent another instance open
     */
    private static FileLock lock;
    /**
     * Watcher Thread
     */
    private static Thread watcherThread;

    // ****************************
    // Public API
    // ****************************

    /**
     * Lock app
     * Only allow 1 instance off this app to be opened
     *
     * @throws MultipleInstanceException
     */
    public static void lock() throws MultipleInstanceException {
        try {
            // Open a file channel
            // StandardOpenOption.DELETE_ON_CLOSE will cause a bug in Linux and disable this functionality
            channel = FileChannel.open(LOCK_FILE, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            // Lock the file to prevent multiple instance
            lock = channel.tryLock();

            if (lock == null) {
                throw new MultipleInstanceException();
            } else {
                // Lock the file from delete operation
                watchForLockDeletion();
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new MultipleInstanceException();
        }
    }

    /**
     * Release the lock
     *
     * @throws IOException
     */
    public static void release() {
        try {
            if (watcherThread != null && watcherThread.isAlive()) {
                watcherThread.interrupt();
            }
            if (lock != null && lock.isValid()) {
                lock.release();
            }
            if (channel != null && channel.isOpen()) {
                channel.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ****************************
    // Private
    // ****************************

    /**
     * Watch if the lock is deleted, create a new one
     */
    private static void watchForLockDeletion() {
        watcherThread = new Thread(() -> {
            try (WatchService watchService = FileSystems.getDefault().newWatchService()) {
                // Register the watchService to this file
                WatchKey watchKey = LOCK_FILE.getParent().register(watchService, StandardWatchEventKinds.ENTRY_DELETE);

                // Just block the Thread until a deletion is occurred
                // If a deletion is occurred, rerun the lock logic and create new Thread to hold the Watcher
                for (WatchEvent<?> event : watchService.take().pollEvents()) {
                    // Check if the entry is DELETE
                    if (event.kind() == StandardWatchEventKinds.ENTRY_DELETE) {
                        // Check if the deleted entry context is "lock", it means the lock is accidentally deleted
                        if (event.context() != null && event.context().toString().equals("lock")) {
                            // Try to acquire new lock
                            lock();
                        }
                    }
                }
            } catch (InterruptedException | IOException e) {
                e.printStackTrace();
            } catch (ClosedWatchServiceException e) {
                System.out.println("Watcher closed!");
            } catch (MultipleInstanceException e) {
                // Acquire new Lock
                // Kill the app if the lock cannot be acquired
                Platform.runLater(App::kill);
            }
        });

        watcherThread.start();
    }
}
