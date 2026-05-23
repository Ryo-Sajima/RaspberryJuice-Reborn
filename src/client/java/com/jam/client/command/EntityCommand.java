package com.jam.client.command;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.jam.client.minecraft.MinecraftExecutor;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EntityCommand {
    private static final Logger LOGGER = LoggerFactory.getLogger("raspberryjuice_reborn");

    public JsonObject dispatch(String subcmd, JsonObject args) {
        switch (subcmd) {
            case "getPos":
                return getPos(args);
            case "setPos":
                return setPos(args);
            case "getTilePos":
                return getTilePos(args);
            case "setTilePos":
                return setTilePos(args);
            case "getRotation":
                return getRotation(args);
            case "getPitch":
                return getPitch(args);
            case "getDirection":
                return getDirection(args);
            default:
                JsonObject resp = new JsonObject();
                resp.addProperty("status", "error");
                resp.addProperty("message", "unknown entity cmd");
                return resp;
        }
    }

    private JsonObject getPos(JsonObject args) {
        int id = args.get("entityId").getAsInt();
        final double[] pos = new double[3];
        MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
            Minecraft mc = Minecraft.getInstance();
            Entity e = mc.level.getEntity(id);
            if (e != null) {
                pos[0] = e.getX(); pos[1] = e.getY(); pos[2] = e.getZ();
            } else {
                // try player
                if (mc.player != null && mc.player.getId() == id) {
                    pos[0] = mc.player.getX(); pos[1] = mc.player.getY(); pos[2] = mc.player.getZ();
                }
            }
        });
        JsonArray arr = new JsonArray(); arr.add(pos[0]); arr.add(pos[1]); arr.add(pos[2]);
        JsonObject resp = new JsonObject(); resp.addProperty("status", "ok"); resp.add("result", arr);
        return resp;
    }

    private JsonObject setPos(JsonObject args) {
        int id = args.get("entityId").getAsInt();
        double x = args.get("x").getAsDouble();
        double y = args.get("y").getAsDouble();
        double z = args.get("z").getAsDouble();
        MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.player.getId() == id) {
                mc.player.setPos(x, y, z);
            } else {
                Entity e = mc.level.getEntity(id);
                if (e != null) {
                    e.setPos(x, y, z);
                }
            }
        });
        JsonObject resp = new JsonObject(); resp.addProperty("status", "ok"); resp.add("result", new JsonObject());
        return resp;
    }


    private JsonObject getRotation(JsonObject args) {
        int id = args.get("entityId").getAsInt();
        final double[] rot = new double[1];
        MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
            Minecraft mc = Minecraft.getInstance();
            Entity e = mc.level.getEntity(id);
            if (e != null) rot[0] = e.getYRot();
            else if (mc.player != null && mc.player.getId() == id) rot[0] = mc.player.getYRot();
            else rot[0] = 0;
        });
        JsonObject resp = new JsonObject(); resp.addProperty("status", "ok"); resp.addProperty("result", rot[0]); return resp;
    }

    private JsonObject getPitch(JsonObject args) {
        int id = args.get("entityId").getAsInt();
        final double[] rot = new double[1];
        MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
            Minecraft mc = Minecraft.getInstance();
            Entity e = mc.level.getEntity(id);
            if (e != null) rot[0] = e.getXRot();
            else if (mc.player != null && mc.player.getId() == id) rot[0] = mc.player.getXRot();
            else rot[0] = 0;
        });
        JsonObject resp = new JsonObject(); resp.addProperty("status", "ok"); resp.addProperty("result", rot[0]); return resp;
    }

    private JsonObject getDirection(JsonObject args) {
        int id = args.get("entityId").getAsInt();
        final double[] dir = new double[3];
        MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
            Minecraft mc = Minecraft.getInstance();
            Entity e = mc.level.getEntity(id);
            double yaw = 0, pitch = 0;
            if (e != null) {
                yaw = e.getYRot(); pitch = e.getXRot();
            } else if (mc.player != null && mc.player.getId() == id) {
                yaw = mc.player.getYRot(); pitch = mc.player.getXRot();
            }
            double yawR = Math.toRadians(yaw);
            double pitchR = Math.toRadians(pitch);
            dir[0] = -Math.sin(yawR) * Math.cos(pitchR);
            dir[1] = -Math.sin(pitchR);
            dir[2] = Math.cos(yawR) * Math.cos(pitchR);
        });
        JsonArray arr = new JsonArray(); arr.add(dir[0]); arr.add(dir[1]); arr.add(dir[2]);
        JsonObject resp = new JsonObject(); resp.addProperty("status", "ok"); resp.add("result", arr); return resp;
    }

    private JsonObject getTilePos(JsonObject args) {
        int id = args.get("entityId").getAsInt();
        final int[] pos = new int[3];
        MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
            Minecraft mc = Minecraft.getInstance();
            Entity e = mc.level.getEntity(id);
            if (e != null) {
                pos[0] = e.blockPosition().getX(); pos[1] = e.blockPosition().getY(); pos[2] = e.blockPosition().getZ();
            } else if (mc.player != null && mc.player.getId() == id) {
                pos[0] = mc.player.blockPosition().getX(); pos[1] = mc.player.blockPosition().getY(); pos[2] = mc.player.blockPosition().getZ();
            }
        });
        JsonArray arr = new JsonArray(); arr.add(pos[0]); arr.add(pos[1]); arr.add(pos[2]);
        JsonObject resp = new JsonObject(); resp.addProperty("status", "ok"); resp.add("result", arr);
        return resp;
    }

    private JsonObject setTilePos(JsonObject args) {
        int id = args.get("entityId").getAsInt();
        int x = args.get("x").getAsInt();
        int y = args.get("y").getAsInt();
        int z = args.get("z").getAsInt();
        MinecraftExecutor.runOnMinecraftThreadBlocking(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.player.getId() == id) {
                mc.player.teleportTo(x + 0.5, y, z + 0.5);
            } else {
                Entity e = mc.level.getEntity(id);
                if (e != null) {
                    e.setPos(x + 0.5, y, z + 0.5);
                }
            }
        });
        JsonObject resp = new JsonObject(); resp.addProperty("status", "ok"); resp.add("result", new JsonObject());
        return resp;
    }


}
