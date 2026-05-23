package com.jam.client.command;

import com.google.gson.JsonObject;
import com.jam.client.minecraft.MinecraftExecutor;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ChatCommand {
    private static final Logger LOGGER = LoggerFactory.getLogger("raspberryjuice_reborn");

    public JsonObject execute(JsonObject args) {
        String message = args.has("message") ? args.get("message").getAsString() : "";
        try {
            MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) {
                    mc.player.sendSystemMessage(Component.literal(message));
                }
            });
            // record chat event for pollChatPosts
            JsonObject ev = new JsonObject();
            ev.addProperty("type", "chat");
            ev.addProperty("message", message);
            com.jam.client.minecraft.EventStore.get().addChatEvent(ev);
            JsonObject resp = new JsonObject();
            resp.addProperty("status", "ok");
            resp.add("result", new JsonObject());
            return resp;
        } catch (Exception e) {
                LOGGER.error("postToChat failed", e);
            JsonObject resp = new JsonObject();
            resp.addProperty("status", "error");
            resp.addProperty("message", e.getMessage());
            return resp;
        }
    }
}
