package com.jam.client.command;

import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CameraCommand {
    private static final Logger LOGGER = LoggerFactory.getLogger("raspberryjuice_reborn");

    public JsonObject dispatch(String subcmd, JsonObject args) {
        // For now: stub implementations that return ok
        JsonObject resp = new JsonObject();
        resp.addProperty("status", "ok");
        resp.add("result", new JsonObject());
        LOGGER.info("camera command called: " + subcmd);
        return resp;
    }
}
