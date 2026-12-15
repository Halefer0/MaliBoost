package dev.halefer.maliboost;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public final class MaliBoost implements ModInitializer {
    public static final String MOD_ID = "maliboost";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final List<String> COMPATIBLE_OPTIMIZERS = List.of(
            "sodium", "lithium", "starlight", "ferritecore",
            "c2me", "entityculling", "iris", "indium",
            "enhanced_block_entities", "dynamicfps"
    );

    @Override
    public void onInitialize() {
        LOGGER.info("MaliBoost 1.0.0 initialized for Minecraft 1.20.1.");
        for (String modId : COMPATIBLE_OPTIMIZERS) {
            if (FabricLoader.getInstance().isModLoaded(modId)) {
                LOGGER.info("Detected {}. MaliBoost will avoid replacing its rendering/tick optimizations.", modId);
            }
        }
    }
}
