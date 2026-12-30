package dev.cpvpboost;

import dev.cpvpboost.mixin.ClientInvoker;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class CpvpBoost implements ClientModInitializer {
    public static int level = 1; // 1 = normal (5/sec), 2..6 = 10..30 attempts per second
    private int useCharge, attackCharge;

    @Override
    public void onInitializeClient() {
        load();
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("cpvpboost.txt");
    }

    private static void load() {
        try {
            level = Math.max(1, Math.min(6, Integer.parseInt(Files.readString(file()).trim())));
        } catch (IOException | NumberFormatException e) {
            level = 1;
        }
    }

    public static void setLevel(int value) {
        level = value;
        try {
            Files.writeString(file(), Integer.toString(value));
        } catch (IOException e) {
            System.err.println("CPvP Boost could not save: " + e.getMessage());
        }
    }

    private void tick(MinecraftClient client) {
        if (level == 1 || client.player == null || client.world == null || client.currentScreen != null) {
            useCharge = attackCharge = 0;
            return;
        }
        ClientInvoker invoker = (ClientInvoker) client;
        int rate = level * 5; // 20 ticks per second; above 20/sec some ticks fire twice

        if (client.options.useKey.isPressed() && !client.player.isUsingItem() && isPvpUse(client)) {
            invoker.cpvp$setUseCooldown(4); // stop vanilla repeating on top of ours
            useCharge += rate;
            while (useCharge >= 20) {
                useCharge -= 20;
                invoker.cpvp$use();
                invoker.cpvp$setUseCooldown(4);
            }
        } else {
            useCharge = 0;
        }

        if (client.options.attackKey.isPressed()
                && client.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof EndCrystalEntity
                && !hit.getEntity().isRemoved()) {
            attackCharge += rate;
            if (attackCharge >= 20) {
                attackCharge %= 20;
                invoker.cpvp$attack();
            }
        } else {
            attackCharge = 19; // next crystal is hit on the first tick it is targeted
        }
    }

    private boolean isPvpUse(MinecraftClient client) {
        var stack = client.player.getMainHandStack();
        if (stack.isOf(Items.END_CRYSTAL) || stack.isOf(Items.RESPAWN_ANCHOR) || stack.isOf(Items.GLOWSTONE)) return true;
        return client.crosshairTarget instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK
                && client.world.getBlockState(hit.getBlockPos()).isOf(Blocks.RESPAWN_ANCHOR);
    }
}
