package com.jam.client.command;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CommandDispatcher {
    private static final Logger LOGGER = LoggerFactory.getLogger("raspberryjuice_reborn");
    private final Gson gson;

    public CommandDispatcher(Gson gson) {
        this.gson = gson;
    }

    public JsonObject dispatch(JsonObject request) {
        JsonObject resp = new JsonObject();
        try {
            if (request == null || !request.has("cmd")) {
                resp.addProperty("status", "error");
                resp.addProperty("message", "no cmd");
                return resp;
            }
            String cmd = request.get("cmd").getAsString();
            JsonObject args = request.has("args") ? request.getAsJsonObject("args") : new JsonObject();
            // compatibility: allow top-level message for postToChat
            if (request.has("message") && !args.has("message")) {
                args.addProperty("message", request.get("message").getAsString());
            }
            // support hierarchical commands like player.getPos, entity.*, camera.*, events.*
            if (cmd.startsWith("player.")) {
                String sub = cmd.substring("player.".length());
                return new PlayerCommand().dispatch(sub, args);
            }
            if (cmd.startsWith("entity.")) {
                String sub = cmd.substring("entity.".length());
                return new EntityCommand().dispatch(sub, args);
            }
            if (cmd.startsWith("camera.")) {
                String sub = cmd.substring("camera.".length());
                return new CameraCommand().dispatch(sub, args);
            }
            if (cmd.startsWith("events.")) {
                String sub = cmd.substring("events.".length());
                return new EventsCommand().dispatch(sub, args);
            }
            switch (cmd) {
                case "postToChat":
                    return new ChatCommand().execute(args);
                case "setBlock":
                    return new SetBlockCommand().execute(args);
                case "getBlock":
                    return new GetBlockCommand().execute(args);
                case "setBlocks":
                    return new SetBlocksCommand().execute(args);
                case "getBlocks":
                    return new GetBlocksCommand().execute(args);
                case "getBlockWithData":
                    return new GetBlockWithDataCommand().execute(args);
                case "getHeight":
                    return new GetHeightCommand().execute(args);
                case "getPlayerEntityIds":
                    return new GetPlayerEntityIdsCommand().execute(args);
                case "getPlayerEntityId":
                    return new GetPlayerEntityIdCommand().execute(args);
                default:
                    resp.addProperty("status", "error");
                    resp.addProperty("message", "unknown cmd");
                    return resp;
            }
        } catch (Exception e) {
            LOGGER.error("dispatch failed", e);
            resp.addProperty("status", "error");
            // Do not expose raw Java exception messages to clients; return a
            // generic error message and log the detailed exception on the server.
            resp.addProperty("message", "internal server error");
            return resp;
        }
    }
}
