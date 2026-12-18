package com.djassafly.ui.util;

import javafx.concurrent.Task;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

public final class Async {
    private Async() {}

    public static <T> void run(Callable<T> work, Consumer<T> ok, Consumer<String> ko) {
        Task<T> task = new Task<>() {
            @Override
            protected T call() throws Exception {
                return work.call();
            }
        };
        task.setOnSucceeded(event -> ok.accept(task.getValue()));
        task.setOnFailed(event -> {
            Throwable error = task.getException();
            ko.accept(error instanceof IllegalStateException && error.getMessage() != null
                    ? error.getMessage()
                    : "Une erreur inattendue est survenue.");
        });
        Thread thread = new Thread(task, "service-call");
        thread.setDaemon(true);
        thread.start();
    }
}
