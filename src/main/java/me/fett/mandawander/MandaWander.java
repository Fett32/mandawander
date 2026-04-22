package me.fett.mandawander;

import me.fett.mandawander.config.MandaWanderConfig;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MandaWander implements ModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("mandawander");

    @Override
    public void onInitialize() {
        MandaWanderConfig.load();
        LOG.info(
            "MandaWander loaded — maxHorizontal={}, maxVertical={}, scope={}",
            MandaWanderConfig.get().maxHorizontal,
            MandaWanderConfig.get().maxVertical,
            MandaWanderConfig.get().scope
        );
    }
}
