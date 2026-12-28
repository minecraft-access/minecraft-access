package org.mcaccess.minecraftaccess.utils.ui;

import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/**
 * Preparing {@link Component}s for {@link NarrationElementOutput}.
 */
public class NarrationMessages {
    /**
     * "{TYPE} %s out of %s" narration.
     *
     * @param position  zero-based index of the current element
     * @param totalSize total number of elements
     * @param type      element type whose translation key is used
     */
    public record Position(int position, int totalSize, Type type) {
        public Component toComponent() {
            return Component.translatable(type.translationKey, position + 1, totalSize);
        }

        /**
         * "narrator.position.*" keys in original game's lang files.
         */
        public enum Type {
            TAB("narrator.position.tab");

            private final String translationKey;

            Type(String translationKey) {
                this.translationKey = translationKey;
            }
        }
    }
}
