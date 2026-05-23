package com.jam.client.minecraft;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class EventStore {
    private static final EventStore INSTANCE = new EventStore();
    private final List<JsonObject> chatEvents = new ArrayList<>();

    public static EventStore get() { return INSTANCE; }

    public synchronized void addChatEvent(JsonObject ev) {
        chatEvents.add(ev);
    }

    public synchronized JsonArray drainChatEvents() {
        JsonArray arr = new JsonArray();
        for (JsonObject e : chatEvents) arr.add(e);
        chatEvents.clear();
        return arr;
    }
}
