package ru.jobplatform.ui;

import javax.swing.SwingUtilities;

/** Executes blocking work off the Swing event thread. */
public class DbTask<T> extends Thread {
    public interface Work<T> { T run() throws Exception; }
    public interface Callback<T> {
        void success(T value);
        void failure(Exception error);
    }

    private final Work<T> work;
    private final Callback<T> callback;

    public DbTask(String name, Work<T> work, Callback<T> callback) {
        super(name);
        this.work = work;
        this.callback = callback;
        setDaemon(true);
    }

    @Override public void run() {
        try {
            final T result = work.run();
            SwingUtilities.invokeLater(() -> callback.success(result));
        } catch (final Exception error) {
            SwingUtilities.invokeLater(() -> callback.failure(error));
        }
    }
}
