package br.usmp.vexbotoptimizer;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Server-side diagnostic companion for VexBot testing.
 *
 * This first release measures tick duration and online player count.
 * It does not alter VexBot internals or claim to make 2,000 bots lag-free.
 */
public final class VexBotOptimizer implements ModInitializer {
    private static final Logger LOGGER = Logger.getLogger("VexBotOptimizer");
    private static final long REPORT_INTERVAL_NS = 10_000_000_000L;

    private long lastTickStartNs;
    private long windowStartNs;
    private long accumulatedTickNs;
    private int ticksInWindow;
    private long reportIntervalNs = REPORT_INTERVAL_NS;
    private double warningMs = 50.0;

    @Override
    public void onInitialize() {
        loadConfig();
        long now = System.nanoTime();
        lastTickStartNs = now;
        windowStartNs = now;

        ServerTickEvents.START_SERVER_TICK.register(this::onStartTick);
        ServerTickEvents.END_SERVER_TICK.register(this::onEndTick);

        LOGGER.info("VexBot Optimizer iniciado: monitor de TPS e jogadores ativo.");
    }

    private void onStartTick(MinecraftServer server) {
        lastTickStartNs = System.nanoTime();
    }

    private void onEndTick(MinecraftServer server) {
        long now = System.nanoTime();
        long duration = Math.max(0L, now - lastTickStartNs);
        accumulatedTickNs += duration;
        ticksInWindow++;

        if (now - windowStartNs >= reportIntervalNs && ticksInWindow > 0) {
            double averageMs = (accumulatedTickNs / (double) ticksInWindow) / 1_000_000.0;
            double estimatedTps = averageMs <= 0.0 ? 20.0 : Math.min(20.0, 1000.0 / averageMs);
            int onlinePlayers = server.getPlayerList().getPlayers().size();

            LOGGER.info(String.format(
                "Diagnostico: media_tick=%.2fms, TPS_estimado=%.1f, jogadores_online=%d",
                averageMs, estimatedTps, onlinePlayers
            ));

            if (averageMs > warningMs) {
                LOGGER.warning(String.format(
                    "Tick acima do limite configurado (%.1fms > %.1fms).",
                    averageMs, warningMs
                ));
            }

            accumulatedTickNs = 0L;
            ticksInWindow = 0;
            windowStartNs = now;
        }
    }

    private void loadConfig() {
        Path directory = FabricLoader.getInstance().getConfigDir().resolve("vexbotoptimizer");
        Path configFile = directory.resolve("config.properties");
        Properties properties = new Properties();

        try {
            Files.createDirectories(directory);
            if (Files.notExists(configFile)) {
                properties.setProperty("report-interval-seconds", "10");
                properties.setProperty("warning-tick-ms", "50");
                try (var writer = Files.newBufferedWriter(configFile)) {
                    properties.store(writer, "VexBot Optimizer settings");
                }
            }

            try (var reader = Files.newBufferedReader(configFile)) {
                properties.load(reader);
            }

            int seconds = Integer.parseInt(properties.getProperty("report-interval-seconds", "10"));
            reportIntervalNs = Math.max(5, Math.min(120, seconds)) * 1_000_000_000L;
            warningMs = Double.parseDouble(properties.getProperty("warning-tick-ms", "50"));
            if (!Double.isFinite(warningMs) || warningMs < 1.0) {
                warningMs = 50.0;
            }
        } catch (IOException | NumberFormatException exception) {
            LOGGER.warning("Nao foi possivel ler config.properties; usando padroes. " + exception.getMessage());
        }
    }
}
