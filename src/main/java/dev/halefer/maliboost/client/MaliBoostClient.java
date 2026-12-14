package dev.halefer.maliboost.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class MaliBoostClient implements ClientModInitializer {
    private static final long SAMPLE_INTERVAL_NS = 1_000_000_000L;

    private static KeyBinding toggleHud;
    private static boolean hudVisible = true;

    private static long sampleStartedAt = System.nanoTime();
    private static long framesInSample;
    private static String cachedHudText = "MaliBoost | collecting metrics...";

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
            if (!hudVisible) {
                return;
            }

            updateMetrics();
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
        framesInSample++;
        long now = System.nanoTime();
        long elapsed = now - sampleStartedAt;

        if (elapsed < SAMPLE_INTERVAL_NS) {
            return;
        }

        double seconds = elapsed / 1_000_000_000.0D;
        int fps = (int) Math.round(framesInSample / seconds);
        double frameTimeMs = framesInSample == 0
                ? 0.0D
                : (elapsed / 1_000_000.0D) / framesInSample;

        Runtime runtime = Runtime.getRuntime();
        long usedBytes = runtime.totalMemory() - runtime.freeMemory();
        long maxBytes = runtime.maxMemory();
        int heapPercent = maxBytes <= 0L ? 0 : (int) Math.min(100L, usedBytes * 100L / maxBytes);

        cachedHudText = String.format(
                java.util.Locale.ROOT,
                "MaliBoost | %d FPS | %.2f ms | Heap %d%%",
                fps,
                frameTimeMs,
                heapPercent
        );

        framesInSample = 0L;
        sampleStartedAt = now;
    }
}
