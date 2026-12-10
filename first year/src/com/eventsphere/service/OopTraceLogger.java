package com.eventsphere.service;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Thread-safe live tracer for OOP runtime behavior (constructor chaining,
 * dynamic method dispatch, final template checks, and interface audit logs).
 * Both the CLI and the Swing OOP Inspector subscribe to this stream.
 */
public final class OopTraceLogger {
    private static final OopTraceLogger INSTANCE = new OopTraceLogger();
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final List<String> entries = new CopyOnWriteArrayList<>();
    private final List<Consumer<String>> listeners = new CopyOnWriteArrayList<>();
    private volatile boolean mirrorToStdout = false;

    private OopTraceLogger() {}

    public static OopTraceLogger getInstance() {
        return INSTANCE;
    }

    public void setMirrorToStdout(boolean mirrorToStdout) {
        this.mirrorToStdout = mirrorToStdout;
    }

    public void log(String category, String message) {
        String formatted = "[" + LocalTime.now().format(TIME_FMT) + "] [" + category + "] " + message;
        entries.add(formatted);
        if (entries.size() > 500) {
            entries.remove(0);
        }
        if (mirrorToStdout) {
            System.out.println(formatted);
        }
        for (Consumer<String> listener : listeners) {
            listener.accept(formatted);
        }
    }

    public void addListener(Consumer<String> listener) {
        listeners.add(listener);
    }

    public void removeListener(Consumer<String> listener) {
        listeners.remove(listener);
    }

    public List<String> getEntries() {
        return Collections.unmodifiableList(new ArrayList<>(entries));
    }

    public void clear() {
        entries.clear();
    }
}
