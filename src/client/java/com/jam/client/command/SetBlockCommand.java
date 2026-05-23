package com.jam.client.command;

import com.google.gson.JsonObject;
import com.jam.client.minecraft.MinecraftExecutor;
import com.jam.client.minecraft.WorldUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SetBlockCommand {
    private static final Logger LOGGER = LoggerFactory.getLogger("raspberryjuice_reborn");

    public JsonObject execute(JsonObject args) {
        int x = args.get("x").getAsInt();
        int y = args.get("y").getAsInt();
        int z = args.get("z").getAsInt();
        String blockName = args.get("block").getAsString();
        try {
            MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
                WorldUtils.setBlock(x, y, z, blockName);
            });

            JsonObject result = new JsonObject();
            result.addProperty("x", x);
            result.addProperty("y", y);
            result.addProperty("z", z);

            JsonObject resp = new JsonObject();
            resp.addProperty("status", "ok");
            resp.add("result", result);

            return resp;

        } catch (Exception e) {
            LOGGER.error("setBlock failed", e);

            JsonObject resp = new JsonObject();
            resp.addProperty("status", "error");
            resp.addProperty("message", e.getMessage());

            return resp;
        }
    }
}
