package com.jam.client.network;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.jam.client.command.CommandDispatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClientHandler implements Runnable {
    private static final Logger LOGGER = LoggerFactory.getLogger("raspberryjuice_reborn");
    private final Socket client;
    private final Gson gson;
    private final CommandDispatcher dispatcher;

    public ClientHandler(Socket client, Gson gson) {
        this.client = client;
        this.gson = gson;
        this.dispatcher = new CommandDispatcher(gson);
    }

    @Override
    public void run() {
        String clientAddr = client.getRemoteSocketAddress() != null ? client.getRemoteSocketAddress().toString() : "unknown";
        LOGGER.info("Starting handler for client " + clientAddr);
        try (BufferedReader r = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter w = new BufferedWriter(new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                LOGGER.info("RaspberryJuice Reborn received: " + line);
                JsonObject request;
                try {
                    request = gson.fromJson(line, JsonObject.class);
                } catch (JsonSyntaxException ex) {
                    LOGGER.warn("Invalid JSON: " + line, ex);
                    sendError(w, "invalid json");
                    continue;
                }
                try {
                    JsonObject resp = dispatcher.dispatch(request);
                    w.write(gson.toJson(resp));
                    w.write('\n');
                    w.flush();
                } catch (Exception e) {
                    LOGGER.error("Dispatch error", e);
                    sendError(w, "internal error");
                }
            }
        } catch (IOException e) {
            LOGGER.error("client handler error", e);
        } finally {
            try { client.close(); } catch (IOException ignored) {}
            LOGGER.info("Handler for client " + clientAddr + " terminated");
        }
    }

    private void sendError(BufferedWriter w, String message) {
        try {
            JsonObject resp = new JsonObject();
            resp.addProperty("status", "error");
            resp.addProperty("message", message);
            w.write(gson.toJson(resp));
            w.write('\n');
            w.flush();
        } catch (IOException e) {
            LOGGER.error("failed to send error", e);
        }
    }
}
