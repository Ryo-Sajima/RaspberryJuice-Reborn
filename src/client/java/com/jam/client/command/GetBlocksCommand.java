package com.jam.client.command;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.jam.client.minecraft.MinecraftExecutor;
import com.jam.client.minecraft.WorldUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GetBlocksCommand {
    private static final Logger LOGGER = LoggerFactory.getLogger("raspberryjuice_reborn");

    public JsonObject execute(JsonObject args) {
        int x0 = args.get("x0").getAsInt();
        int y0 = args.get("y0").getAsInt();
        int z0 = args.get("z0").getAsInt();
        int x1 = args.get("x1").getAsInt();
        int y1 = args.get("y1").getAsInt();
        int z1 = args.get("z1").getAsInt();
        final JsonArray arr = new JsonArray();
        try {
            MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
                int xmin = Math.min(x0, x1);
                int xmax = Math.max(x0, x1);
                int ymin = Math.min(y0, y1);
                int ymax = Math.max(y0, y1);
                int zmin = Math.min(z0, z1);
                int zmax = Math.max(z0, z1);
                for (int x = xmin; x <= xmax; x++) {
                    for (int y = ymin; y <= ymax; y++) {
                        for (int z = zmin; z <= zmax; z++) {
                            String id = WorldUtils.getBlock(x, y, z);
                            arr.add(id);
                        }
                    }
                }
            });
            JsonObject resp = new JsonObject();
            resp.addProperty("status", "ok");
            resp.add("result", arr);
            return resp;
        } catch (Exception e) {
            LOGGER.error("getBlocks failed", e);
            JsonObject resp = new JsonObject();
            resp.addProperty("status", "error");
            resp.addProperty("message", e.getMessage());
            return resp;
        }
    }
}
