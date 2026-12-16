package com.example.joinfx;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod(JoinFX.MOD_ID)
public final class JoinFX {
    public static final String MOD_ID = "joinfx";
    private static final int DURATION_TICKS = 100;
    private final Map<UUID, Integer> activeEffects = new ConcurrentHashMap<>();

    public JoinFX() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            activeEffects.put(player.getUUID(), 0);
        }
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        activeEffects.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || activeEffects.isEmpty()) return;

        for (Map.Entry<UUID, Integer> entry : activeEffects.entrySet()) {
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            int age = entry.getValue();
            if (player == null || age >= DURATION_TICKS) {
                activeEffects.remove(entry.getKey());
                continue;
            }

            ServerLevel level = player.serverLevel();
            double progress = age / (double) DURATION_TICKS;
            double radius = 0.55 + 0.12 * Math.sin(progress * Math.PI);
            double height = 1.9 * progress;

            for (int i = 0; i < 6; i++) {
                double angle = age * 0.19 + i * (Math.PI * 2.0 / 6.0);
                double x = player.getX() + Math.cos(angle) * radius;
                double y = player.getY() + 0.15 + height + (i % 2) * 0.12;
                double z = player.getZ() + Math.sin(angle) * radius;
                level.sendParticles(ParticleTypes.CHERRY_LEAVES, x, y, z, 1, 0, 0, 0, 0);
            }
            activeEffects.replace(entry.getKey(), age + 1);
        }
    }
}
