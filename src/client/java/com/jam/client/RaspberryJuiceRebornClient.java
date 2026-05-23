package com.jam.client;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.jam.client.network.BridgeServer;

public class RaspberryJuiceRebornClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("raspberryjuice_reborn");
    private BridgeServer server;

    @Override
    public void onInitializeClient() {
        LOGGER.info("RaspberryJuice Reborn starting");
        server = new BridgeServer(4712);
        server.start();
        LOGGER.info("RaspberryJuice Reborn server started");
    }
}
