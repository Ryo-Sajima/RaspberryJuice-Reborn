package com.jam;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RaspberryJuiceRebornMod implements ModInitializer {
    public static final String MOD_ID = "raspberryjuice_reborn";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("RaspberryJuice Reborn initialized");
    }
}
