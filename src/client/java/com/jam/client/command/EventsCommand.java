package com.jam.client.command;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EventsCommand {
    private static final Logger LOGGER = LoggerFactory.getLogger("raspberryjuice_reborn");

    public JsonObject dispatch(String subcmd, JsonObject args) {
        JsonObject resp = new JsonObject();
        switch (subcmd) {
            case "pollBlockHits":
            case "pollChatPosts":
                // return recorded chat events
                JsonArray arr = com.jam.client.minecraft.EventStore.get().drainChatEvents();
                resp.addProperty("status", "ok");
                resp.add("result", arr);
                return resp;
            case "clearAll":
                resp.addProperty("status", "ok");
                resp.add("result", new JsonObject());
                return resp;
            default:
                resp.addProperty("status", "error");
                resp.addProperty("message", "unknown events cmd");
                return resp;
        }
    }
}
