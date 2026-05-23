package com.jam.client.command;

import com.google.gson.JsonObject;
import com.jam.client.minecraft.MinecraftExecutor;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GetHeightCommand {
    private static final Logger LOGGER = LoggerFactory.getLogger("raspberryjuice_reborn");

    public JsonObject execute(JsonObject args) {
        int x = args.get("x").getAsInt();
        int z = args.get("z").getAsInt();
        final int[] holder = new int[1];
        try {
            MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
                Minecraft mc = Minecraft.getInstance();
                MinecraftServer server = mc.getSingleplayerServer();
                if (server == null) throw new RuntimeException("server not found");
                ServerLevel level = server.overworld();
                // scan from top down to find first non-air block
                int top = 319; // safe upper bound for modern worlds
                for (int y = top; y >= 0; y--) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!level.getBlockState(pos).isAir()) {
                        holder[0] = y;
                        return;
                    }
                }
                holder[0] = 0;
            });
            JsonObject resp = new JsonObject();
            resp.addProperty("status", "ok");
            resp.addProperty("result", holder[0]);
            return resp;
        } catch (Exception e) {
            LOGGER.error("getHeight failed", e);
            JsonObject resp = new JsonObject();
            resp.addProperty("status", "error");
            resp.addProperty("message", e.getMessage());
            return resp;
        }
    }
}
