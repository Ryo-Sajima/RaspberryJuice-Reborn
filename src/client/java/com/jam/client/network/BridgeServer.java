package com.jam.client.network;

import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Simple TCP server that accepts connections and delegates to ClientHandler.
 */
public class BridgeServer {
    private static final Logger LOGGER = LoggerFactory.getLogger("raspberryjuice_reborn");
    private final int port;
    private ServerSocket serverSocket;
    private final ExecutorService acceptorExecutor = Executors.newSingleThreadExecutor(r -> new Thread(r, "raspberryjuice_reborn-server"));
    private final ExecutorService clientExecutor = Executors.newCachedThreadPool(r -> new Thread(r, "raspberryjuice_reborn-client"));
    private final Gson gson = new Gson();
    private volatile boolean running = false;

    public BridgeServer(int port) {
        this.port = port;
    }

    public void start() {
        running = true;
        acceptorExecutor.submit(() -> {
            try {
                serverSocket = new ServerSocket();
                serverSocket.setReuseAddress(true);
                serverSocket.bind(new InetSocketAddress("127.0.0.1", port));
                LOGGER.info("RaspberryJuice Reborn listening on 127.0.0.1:" + port);
                while (running && !Thread.currentThread().isInterrupted()) {
                    try {
                        Socket client = serverSocket.accept();
                        LOGGER.info("Accepted connection from " + client.getRemoteSocketAddress());
                        clientExecutor.submit(new ClientHandler(client, gson));
                    } catch (IOException e) {
                        LOGGER.error("accept failed", e);
                    }
                }
            } catch (IOException e) {
                LOGGER.error("bridge server failed to start", e);
            }
        });
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException e) {
            LOGGER.warn("failed to close server socket", e);
        }
        acceptorExecutor.shutdownNow();
        clientExecutor.shutdownNow();
    }
}
