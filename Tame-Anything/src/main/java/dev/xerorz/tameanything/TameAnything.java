package dev.xerorz.tameanything;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Main entry point. Gameplay implementation is tracked in the project README. */
public final class TameAnything implements ModInitializer {
    public static final String MOD_ID = "tame_anything";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Tame Anything initialising. This project is under active development.");
    }
}
