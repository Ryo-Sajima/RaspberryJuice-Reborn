package com.jam.client.command;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GetPlayerEntityIdsCommand {
    private static final Logger LOGGER = LoggerFactory.getLogger("raspberryjuice_reborn");

    public JsonObject execute(JsonObject args) {
        final int[] idHolder = new int[1];
        try {
            // run on client thread
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.player != null) {
                idHolder[0] = mc.player.getId();
            } else {
                idHolder[0] = -1;
            }
            JsonArray arr = new JsonArray();
            if (idHolder[0] != -1) arr.add(idHolder[0]);
            JsonObject resp = new JsonObject();
            resp.addProperty("status", "ok");
            resp.add("result", arr);
            return resp;
        } catch (Exception e) {
                JsonObject resp = new JsonObject();
                resp.addProperty("status", "error");
            resp.addProperty("message", e.getMessage());
                return resp;
        }
    }
}
