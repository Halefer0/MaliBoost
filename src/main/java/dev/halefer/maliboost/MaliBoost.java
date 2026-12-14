package dev.halefer.maliboost;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public final class MaliBoost implements ModInitializer {
    public static final String MOD_ID = "maliboost";
    public static final Logger LOGGER = LoggerFactory.getLogger("MaliBoost");

    private static final List<String> OPTIMIZATION_MODS = List.of(
            "sodium", "lithium", "starlight", "ferritecore", "c2me",
            "entityculling", "iris", "indium", "enhanced_block_entities", "dynamicfps"
    );

    @Override
    public void onInitialize() {
        FabricLoader loader = FabricLoader.getInstance();
        String version = loader.getModContainer(MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");

        LOGGER.info("MaliBoost {} initialized for Minecraft 1.17.1.", version);
        for (String modId : OPTIMIZATION_MODS) {
            if (loader.isModLoaded(modId)) {
                LOGGER.info("Detected optional optimization mod: {}. No overlapping feature is being replaced.", modId);
            }
        }
        LOGGER.info("Compatibility scan complete. No rendering or gameplay settings have been changed.");
    }
}
