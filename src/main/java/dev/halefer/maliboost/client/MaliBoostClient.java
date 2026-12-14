package dev.halefer.maliboost.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.Locale;

public final class MaliBoostClient implements ClientModInitializer {
    private static final long SAMPLE_INTERVAL_NS = 1_000_000_000L;
    private static final int HISTORY_SIZE = 120;

    private static KeyBinding toggleHud;
    private static boolean hudVisible = true;

    // Fixed-size history: no per-frame object creation.
    private static final double[] frameIntervalsMs = new double[HISTORY_SIZE];
    private static int historyCount;
    private static int historyWriteIndex;
    private static long lastFrameAt;
    private static long sampleStartedAt = System.nanoTime();
    private static long framesInSample;
    private static long stutterFrames;
    private static String cachedHudText = "MaliBoost | collecting frame pacing data...";

    @Override
    public void onInitializeClient() {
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
        });

        HudRenderCallback.EVENT.register((matrices, tickDelta) -> {
            updateMetrics();
            if (!hudVisible) {
                return;
            }

            MinecraftClient client = MinecraftClient.getInstance();
            client.textRenderer.drawWithShadow(
                    matrices,
                    cachedHudText,
                    5.0F,
                    5.0F,
                    0xFFFFFFFF
            );
        });
    }

    private static void updateMetrics() {
        long now = System.nanoTime();
        if (lastFrameAt != 0L) {
            double intervalMs = (now - lastFrameAt) / 1_000_000.0D;
            if (intervalMs > 0.0D && intervalMs < 1000.0D) {
                frameIntervalsMs[historyWriteIndex] = intervalMs;
                historyWriteIndex = (historyWriteIndex + 1) % HISTORY_SIZE;
                if (historyCount < HISTORY_SIZE) {
                    historyCount++;
                }
                // A frame taking over 1.5 refresh periods is a pacing hitch,
                // not proof of a missed display presentation.
                if (intervalMs > 25.0D) {
                    stutterFrames++;
                }
            }
        }
        lastFrameAt = now;
        framesInSample++;

        long elapsed = now - sampleStartedAt;
        if (elapsed < SAMPLE_INTERVAL_NS) {
            return;
        }

        double seconds = elapsed / 1_000_000_000.0D;
        int fps = (int) Math.round(framesInSample / seconds);
        double averageMs = historyCount == 0 ? 0.0D : averageInterval();
        double onePercentLow = calculateOnePercentLow();

        Runtime runtime = Runtime.getRuntime();
        long usedBytes = runtime.totalMemory() - runtime.freeMemory();
        long maxBytes = runtime.maxMemory();
        int heapPercent = maxBytes <= 0L ? 0 : (int) Math.min(100L, usedBytes * 100L / maxBytes);

        cachedHudText = String.format(
                Locale.ROOT,
                "MaliBoost | %d FPS | %.1f ms | 1%% low %d | Hitches %d | Heap %d%%",
                fps,
                averageMs,
                onePercentLow,
                stutterFrames,
                heapPercent
        );

        framesInSample = 0L;
        stutterFrames = 0L;
        sampleStartedAt = now;
    }

    private static double averageInterval() {
        double total = 0.0D;
        for (int i = 0; i < historyCount; i++) {
            total += frameIntervalsMs[i];
        }
        return total / historyCount;
    }

    private static int calculateOnePercentLow() {
        if (historyCount < 10) {
            return 0;
        }

        double[] sorted = Arrays.copyOf(frameIntervalsMs, historyCount);
        Arrays.sort(sorted);
        int slowFrameCount = Math.max(1, (int) Math.ceil(sorted.length * 0.01D));
        double slowestAverageMs = 0.0D;
        for (int i = sorted.length - slowFrameCount; i < sorted.length; i++) {
            slowestAverageMs += sorted[i];
        }
        slowestAverageMs /= slowFrameCount;
        return slowestAverageMs <= 0.0D ? 0 : (int) Math.floor(1000.0D / slowestAverageMs);
    }
}
