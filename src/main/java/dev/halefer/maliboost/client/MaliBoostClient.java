package dev.halefer.maliboost.client;

import dev.halefer.maliboost.MaliBoost;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

public final class MaliBoostClient implements ClientModInitializer {
    private static final long SAMPLE_NS = 1_000_000_000L;
    private static final long PRIORITY_REFRESH_NS = 10_000_000_000L;
    private static final int HISTORY_SIZE = 120;
    private static final double[] FRAME_MS = new double[HISTORY_SIZE];

    private static KeyBinding toggleHud;
    private static boolean hudVisible;
    private static boolean monitorEnabled = true;
    private static int requestedPriority = 7;
    private static int historyCount;
    private static int writeIndex;
    private static long lastFrameNs;
    private static long sampleStartNs = System.nanoTime();
    private static long lastPriorityRefreshNs;
    private static long frames;
    private static long hitches;
    private static String hudText = "MaliBoost: collecting frame timings";

    @Override
    public void onInitializeClient() {
        loadConfig();
        applyClientThreadPriority();

        toggleHud = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.maliboost.toggle_hud",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F8,
                "category.maliboost"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHud.wasPressed()) {
                hudVisible = !hudVisible;
            }
            long now = System.nanoTime();
            if (now - lastPriorityRefreshNs >= PRIORITY_REFRESH_NS) {
                applyClientThreadPriority();
            }
        });

        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            sampleFrame();
            if (hudVisible && monitorEnabled) {
                drawContext.drawTextWithShadow(
                        MinecraftClient.getInstance().textRenderer,
                        hudText,
                        5,
                        5,
                        0xFFFFFF
                );
            }
        });

        MaliBoost.LOGGER.info(
                "CPU scheduling enabled: client thread priority {}. Frame monitor {}. Press F8 to toggle HUD.",
                requestedPriority,
                monitorEnabled ? "enabled" : "disabled"
        );
    }

    private static void loadConfig() {
        Path config = FabricLoader.getInstance().getConfigDir().resolve("maliboost.properties");
        Properties properties = new Properties();
        if (Files.exists(config)) {
            try (var input = Files.newInputStream(config)) {
                properties.load(input);
            } catch (IOException exception) {
                MaliBoost.LOGGER.warn("Could not read maliboost.properties; using defaults.", exception);
            }
        } else {
            properties.setProperty("client-thread-priority", "7");
            properties.setProperty("frame-monitor", "true");
            try {
                Files.createDirectories(config.getParent());
                try (var output = Files.newOutputStream(config)) {
                    properties.store(output, "MaliBoost 1.0.0 settings");
                }
            } catch (IOException exception) {
                MaliBoost.LOGGER.warn("Could not create maliboost.properties; using defaults.", exception);
            }
        }

        try {
            requestedPriority = Math.max(Thread.MIN_PRIORITY,
                    Math.min(Thread.MAX_PRIORITY, Integer.parseInt(
                            properties.getProperty("client-thread-priority", "7").trim())));
        } catch (NumberFormatException ignored) {
            requestedPriority = 7;
        }
        monitorEnabled = Boolean.parseBoolean(properties.getProperty("frame-monitor", "true"));
        hudVisible = monitorEnabled;
    }

    private static void applyClientThreadPriority() {
        Thread clientThread = Thread.currentThread();
        try {
            int current = clientThread.getPriority();
            if (current != requestedPriority) {
                clientThread.setPriority(requestedPriority);
            }
        } catch (SecurityException exception) {
            MaliBoost.LOGGER.warn("The runtime denied client-thread priority adjustment; continuing safely.");
        }
        lastPriorityRefreshNs = System.nanoTime();
    }

    private static void sampleFrame() {
        long now = System.nanoTime();
        if (lastFrameNs != 0L) {
            double interval = (now - lastFrameNs) / 1_000_000.0D;
            if (interval > 0.0D && interval < 1000.0D) {
                FRAME_MS[writeIndex] = interval;
                writeIndex = (writeIndex + 1) % HISTORY_SIZE;
                if (historyCount < HISTORY_SIZE) historyCount++;
                if (interval > 25.0D) hitches++;
            }
        }
        lastFrameNs = now;
        frames++;

        long elapsed = now - sampleStartNs;
        if (elapsed < SAMPLE_NS) return;

        int fps = (int) Math.round(frames * 1_000_000_000.0D / elapsed);
        double avg = averageFrameTime();
        int low = estimateOnePercentLow();
        hudText = String.format(Locale.ROOT,
                "MaliBoost | %d FPS | %.1f ms | 1%% low %d | hitches %d",
                fps, avg, low, hitches);

        frames = 0L;
        hitches = 0L;
        sampleStartNs = now;
    }

    private static double averageFrameTime() {
        if (historyCount == 0) return 0.0D;
        double sum = 0.0D;
        for (int i = 0; i < historyCount; i++) sum += FRAME_MS[i];
        return sum / historyCount;
    }

    // Fixed-size selection: avoids allocating/sorting a new array every second.
    private static int estimateOnePercentLow() {
        if (historyCount < 20) return 0;
        double slowest = 0.0D;
        double secondSlowest = 0.0D;
        for (int i = 0; i < historyCount; i++) {
            double value = FRAME_MS[i];
            if (value >= slowest) {
                secondSlowest = slowest;
                slowest = value;
            } else if (value > secondSlowest) {
                secondSlowest = value;
            }
        }
        double tailAverage = (slowest + secondSlowest) * 0.5D;
        return tailAverage <= 0.0D ? 0 : (int) (1000.0D / tailAverage);
    }
}
