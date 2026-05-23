package com.jam.client.minecraft;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import java.util.StringJoiner;

public class WorldUtils {
    public static void setBlock(int x, int y, int z, String blockName) {
        Minecraft mc = Minecraft.getInstance();
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) throw new RuntimeException("server not found");
        ServerLevel level = server.overworld();
        // support propertyized names, e.g. "minecraft:stone_slab[type=double]"
        String base = blockName;
        String props = null;
        int pstart = blockName.indexOf('[');
        if (pstart >= 0) {
            int pend = blockName.lastIndexOf(']');
            if (pend > pstart) {
                props = blockName.substring(pstart + 1, pend);
                base = blockName.substring(0, pstart);
            }
        }

        Identifier id = Identifier.tryParse(base);

        if (id == null) {
            throw new RuntimeException("invalid block id");
        }

        if (!BuiltInRegistries.BLOCK.containsKey(id)) {
            throw new RuntimeException("block not found: " + id);
        }

        Block block = BuiltInRegistries.BLOCK.getValue(id);

        System.out.println(block);
        System.out.println(BuiltInRegistries.BLOCK.getKey(block));

        BlockState state = block.defaultBlockState();
        if (props != null && !props.isEmpty()) {
            StateDefinition<Block, BlockState> def = block.getStateDefinition();
            String[] parts = props.split(",");
            for (String part : parts) {
                String[] kv = part.split("=", 2);
                if (kv.length != 2) throw new RuntimeException("invalid property spec: " + part);
                String key = kv[0].trim();
                String val = kv[1].trim();

                Property<?> prop = def.getProperty(key);

                if (prop == null) {
                    throw new RuntimeException(
                            "unknown property: " + key);
                }

                Object parsedValue = prop.getValue(val)
                        .orElseThrow(() -> new RuntimeException(
                                "invalid value '" + val +
                                        "' for property " + key));

                @SuppressWarnings("rawtypes")
                Property rawProp = (Property) prop;

                @SuppressWarnings("rawtypes")
                Comparable rawVal = (Comparable) parsedValue;

                @SuppressWarnings("unchecked")
                BlockState newState = state.setValue(rawProp, rawVal);

                state = newState;
            }
        }

        level.setBlock(new BlockPos(x, y, z), state, 3);
    }

    public static String getBlock(int x, int y, int z) {
        Minecraft mc = Minecraft.getInstance();
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) throw new RuntimeException("server not found");
        ServerLevel level = server.overworld();
        BlockState state = level.getBlockState(new BlockPos(x, y, z));
        Block block = state.getBlock();
        Identifier id = BuiltInRegistries.BLOCK.getKey(block);
        if (id == null) return "";
        String base = id.toString();
        StateDefinition<Block, BlockState> def = block.getStateDefinition();
        StringJoiner sj = new StringJoiner(",", "[", "]");
        boolean any = false;
        for (Property<?> prop : def.getProperties()) {
            Object v = state.getValue(prop);
            String sval;
            try {
                @SuppressWarnings({"rawtypes", "unchecked"})
                Comparable cv = (Comparable) v;
                @SuppressWarnings({"rawtypes", "unchecked"})
                Property raw = (Property) prop;
                sval = raw.getName(cv);
            } catch (Throwable t) {
                sval = v == null ? "null" : v.toString();
            }
            sj.add(prop.getName() + "=" + sval);
            any = true;
        }
        return any ? base + sj.toString() : base;
    }
}
