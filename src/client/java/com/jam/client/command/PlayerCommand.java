package com.jam.client.command;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.jam.client.minecraft.MinecraftExecutor;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PlayerCommand {
    private static final Logger LOGGER = LoggerFactory.getLogger("raspberryjuice_reborn");

    public JsonObject dispatch(String subcmd, JsonObject args) {
        switch (subcmd) {
            case "getPos":
                return getPos();
            case "setPos":
                return setPos(args);
            case "getTilePos":
                return getTilePos();
            case "setTilePos":
                return setTilePos(args);
            case "getRotation":
                return getRotation();
            case "getPitch":
                return getPitch();
            case "getDirection":
                return getDirection();
            default:
                JsonObject resp = new JsonObject();
                resp.addProperty("status", "error");
                resp.addProperty("message", "unknown player cmd");
                return resp;
        }
    }

    private JsonObject getPos() {
        final double[] pos = new double[3];
        MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
            Minecraft mc = Minecraft.getInstance();
            pos[0] = mc.player.getX();
            pos[1] = mc.player.getY();
            pos[2] = mc.player.getZ();
        });
        JsonArray arr = new JsonArray();
        arr.add(pos[0]); arr.add(pos[1]); arr.add(pos[2]);
        JsonObject resp = new JsonObject();
        resp.addProperty("status", "ok");
        resp.add("result", arr);
        return resp;
    }

    private JsonObject setPos(JsonObject args) {
        double x = args.get("x").getAsDouble();
        double y = args.get("y").getAsDouble();
        double z = args.get("z").getAsDouble();
        MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
            Minecraft mc = Minecraft.getInstance();
            mc.player.setPos(x, y, z);
        });
        JsonObject resp = new JsonObject();
        resp.addProperty("status", "ok");
        resp.add("result", new JsonObject());
        return resp;
    }

    private JsonObject getTilePos() {
        final int[] pos = new int[3];
        MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
            Minecraft mc = Minecraft.getInstance();
            pos[0] = mc.player.blockPosition().getX();
            pos[1] = mc.player.blockPosition().getY();
            pos[2] = mc.player.blockPosition().getZ();
        });
        JsonArray arr = new JsonArray();
        arr.add(pos[0]); arr.add(pos[1]); arr.add(pos[2]);
        JsonObject resp = new JsonObject();
        resp.addProperty("status", "ok");
        resp.add("result", arr);
        return resp;
    }

    private JsonObject setTilePos(JsonObject args) {
        int x = args.get("x").getAsInt();
        int y = args.get("y").getAsInt();
        int z = args.get("z").getAsInt();
        MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
            Minecraft mc = Minecraft.getInstance();
            mc.player.teleportTo(x + 0.5, y, z + 0.5);
        });
        JsonObject resp = new JsonObject();
        resp.addProperty("status", "ok");
        resp.add("result", new JsonObject());
        return resp;
    }

    private JsonObject getRotation() {
        final double[] rot = new double[1];
        MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) rot[0] = mc.player.getYRot();
            else rot[0] = 0;
        });
        JsonObject resp = new JsonObject();
        resp.addProperty("status", "ok");
        resp.addProperty("result", rot[0]);
        return resp;
    }

    private JsonObject getPitch() {
        final double[] rot = new double[1];
        MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) rot[0] = mc.player.getXRot();
            else rot[0] = 0;
        });
        JsonObject resp = new JsonObject();
        resp.addProperty("status", "ok");
        resp.addProperty("result", rot[0]);
        return resp;
    }

    private JsonObject getDirection() {
        final double[] dir = new double[3];
        MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
                double yaw = Math.toRadians(mc.player.getYRot());
                double pitch = Math.toRadians(mc.player.getXRot());
                double x = -Math.sin(yaw) * Math.cos(pitch);
                double y = -Math.sin(pitch);
                double z = Math.cos(yaw) * Math.cos(pitch);
                dir[0] = x; dir[1] = y; dir[2] = z;
                return;
            }
            dir[0] = dir[1] = dir[2] = 0;
        });
        JsonArray arr = new JsonArray(); arr.add(dir[0]); arr.add(dir[1]); arr.add(dir[2]);
        JsonObject resp = new JsonObject();
        resp.addProperty("status", "ok");
        resp.add("result", arr);
        return resp;
    }
}
