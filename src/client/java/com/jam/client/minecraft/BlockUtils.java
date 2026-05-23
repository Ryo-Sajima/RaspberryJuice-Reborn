package com.jam.client.minecraft;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.resources.Identifier;

public class BlockUtils {
    public static Block getBlockByName(String name) {
        Identifier id = Identifier.tryParse(name);
        if (id == null) return null;
        return BuiltInRegistries.BLOCK.getValue(id);
    }
}
