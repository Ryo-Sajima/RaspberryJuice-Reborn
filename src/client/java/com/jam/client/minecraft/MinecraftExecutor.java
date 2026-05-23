package com.jam.client.minecraft;

import net.minecraft.client.Minecraft;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class MinecraftExecutor {

    public static void runOnMinecraftThreadBlocking(Runnable task) {
        Minecraft mc = Minecraft.getInstance();

        CompletableFuture<Void> future = new CompletableFuture<>();

        mc.execute(() -> {
            try {
                task.run();
                future.complete(null);
            } catch (Throwable t) {
                future.completeExceptionally(t);
            }
        });

        try {
            future.get();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);

        } catch (ExecutionException e) {
            Throwable cause = e.getCause();

            if (cause instanceof RuntimeException re) {
                throw re;
            }

            throw new RuntimeException(cause);
        }
    }
}
