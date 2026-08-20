package org.mcaccess.minecraftaccess.utils.system;

import lombok.extern.slf4j.Slf4j;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;

import org.mcaccess.prism.Backend;
import org.mcaccess.prism.Context;
import org.mcaccess.prism.Prism;
import org.mcaccess.prism.PrismException;

@Slf4j
public final class ScreenReaderController {
    private static Context context;
    private static Backend activeBackend;

    private ScreenReaderController() {
    }

    public static void initialize() {
        if (!Prism.isAvailable()) {
            log.error("PRISM native libraries are not available on this system");
            return;
        }

        try {
            if (context == null || context.isClosed()) {
                context = Prism.createContext();
            }

            activeBackend = context.createBest();
            log.info("PRISM v{} initialized with backend: {}", Prism.getCompileVersionString(), activeBackend.getName());
        } catch (PrismException e) {
            log.error("Failed to initialize PRISM screen reader", e);
        }
    }

    public static boolean isInitialized() {
        return context != null && !context.isClosed() && activeBackend != null && !activeBackend.isClosed();
    }

    public static void refresh(boolean closeOpenedScreen) {
        log.info("Refreshing PRISM screen reader");

        if (activeBackend != null) {
            try {
                activeBackend.close();
            } catch (PrismException e) {
                log.warn("Error while closing previous backend during refresh", e);
            } finally {
                activeBackend = null;
            }
        }

        if (context == null || context.isClosed()) {
            initialize();
        } else {
            try {
                activeBackend = context.createBest();
                log.info("PRISM backend switched to: {}", activeBackend.getName());
            } catch (PrismException e) {
                log.warn("Could not acquire a PRISM backend during refresh", e);
            }
        }

        if (closeOpenedScreen && Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.clientSideCloseContainer();
        }

        narrate(I18n.get("minecraft_access.access_menu.screen_reader_refreshed"), true);
    }

    public static void narrate(String text, boolean interrupt) {
        if (!isInitialized()) {
            log.warn("Cannot narrate; PRISM is not initialized");
            return;
        }

        String cleanedText = formatNarration(text);
        if (cleanedText.isBlank()) {
            log.warn("The narration of string \"{}\" with interrupt={} was suppressed", text, interrupt);
            return;
        }

        try {
            activeBackend.speak(cleanedText, interrupt);
        } catch (PrismException e) {
            log.error("PRISM failed to narrate text. Attempting refresh", e);
            refresh(false);
        }
    }

    public static void close() {
        if (activeBackend != null) {
            try {
                activeBackend.close();
            } catch (PrismException e) {
                log.warn("Error closing PRISM backend", e);
            } finally {
                activeBackend = null;
            }
        }

        if (context != null) {
            try {
                context.close();
            } catch (PrismException e) {
                log.warn("Error closing PRISM context", e);
            } finally {
                context = null;
            }
        }
    }

    public static String formatNarration(String text) {
        if (text == null) {
            return "";
        }
        // Strip Minecraft formatting codes
        return text.replaceAll("§.", "");
    }
}
