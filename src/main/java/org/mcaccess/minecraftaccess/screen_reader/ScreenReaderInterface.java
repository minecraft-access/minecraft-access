package org.mcaccess.minecraftaccess.screen_reader;

public interface ScreenReaderInterface {
    /**
     * Initializes the available screen reader.
     */
    void initializeScreenReader();

    /**
     * Check whether screen reader is initialized or not.
     *
     * @return Returns true if screen reader is initialized
     */
    boolean isInitialized();

    /**
     * Speaks the given text.
     *
     * @param text      The text to be spoken
     * @param interrupt Specifies whether to skip speaking the previous text or not
     */
    void narrate(String text, boolean interrupt);

    /**
     * Closes the screen reader.
     */
    void closeScreenReader();

    default String formatNarration(String text) {
        // Remove formatting codes
        // ref: https://minecraft.wiki/w/Formatting_codes
        return text.replaceAll("§.", "");
    }
}
