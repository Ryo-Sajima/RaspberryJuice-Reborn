package com.jam.client.command;

import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GetPlayerEntityIdCommand {
    private static final Logger LOGGER = LoggerFactory.getLogger("raspberryjuice_reborn");

    public JsonObject execute(JsonObject args) {
        String name = args.has("name") ? args.get("name").getAsString() : null;
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && name != null) {
                String playerName = mc.player.getName().getString();
                JsonObject resp = new JsonObject();
                if (playerName != null && playerName.equals(name)) {
                    resp.addProperty("status", "ok");
                    resp.addProperty("result", mc.player.getId());
                } else {
                    resp.addProperty("status", "ok");
                    resp.addProperty("result", -1);
                }
                return resp;
            }
            JsonObject resp = new JsonObject();
            resp.addProperty("status", "ok");
            resp.addProperty("result", -1);
            return resp;
        } catch (Exception e) {
            JsonObject resp = new JsonObject();
            resp.addProperty("status", "error");
            resp.addProperty("message", e.getMessage());
            return resp;
        }
    }
}
