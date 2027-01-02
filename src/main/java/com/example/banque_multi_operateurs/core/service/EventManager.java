package com.example.banque_multi_operateurs.core.service;

import java.util.ArrayList;
import java.util.List;

public final class EventManager {

    private static EventManager instance;

    private final List<String> events = new ArrayList<>();
    private boolean open = true;

    private EventManager() {
    }

    public static synchronized EventManager getInstance() {
        if (instance == null) {
            instance = new EventManager();
        }
        return instance;
    }

    public synchronized void publish(String event) {
        if (!this.open) {
            throw new IllegalStateException("The event manager is closed");
        }
        this.events.add(event);
    }

    public synchronized List<String> getEvents() {
        return List.copyOf(this.events);
    }

    public synchronized boolean isOpen() {
        return this.open;
    }

    public synchronized void close() {
        if (!this.open) {
            return;
        }
        this.open = false;
        this.events.clear();
        forgetInstance();
    }

    private static synchronized void forgetInstance() {
        instance = null;
    }
}
