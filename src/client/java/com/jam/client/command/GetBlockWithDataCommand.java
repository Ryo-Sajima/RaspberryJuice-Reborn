package com.jam.client.command;

import com.google.gson.JsonObject;
import com.jam.client.minecraft.MinecraftExecutor;
import com.jam.client.minecraft.WorldUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GetBlockWithDataCommand {
    private static final Logger LOGGER = LoggerFactory.getLogger("raspberryjuice_reborn");

    public JsonObject execute(JsonObject args) {
        int x = args.get("x").getAsInt();
        int y = args.get("y").getAsInt();
        int z = args.get("z").getAsInt();
        final String[] holder = new String[1];
        try {
            MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
                holder[0] = WorldUtils.getBlock(x, y, z);
            });
            JsonObject result = new JsonObject();
            result.addProperty("id", holder[0]);
            result.addProperty("data", 0);
            JsonObject resp = new JsonObject();
            resp.addProperty("status", "ok");
            resp.add("result", result);
            return resp;
        } catch (Exception e) {
            LOGGER.error("getBlockWithData failed", e);
            JsonObject resp = new JsonObject();
            resp.addProperty("status", "error");
            resp.addProperty("message", e.getMessage());
            return resp;
        }
    }
}
