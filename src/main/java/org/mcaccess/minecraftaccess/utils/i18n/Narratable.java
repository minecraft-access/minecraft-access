package org.mcaccess.minecraftaccess.utils.i18n;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import org.mcaccess.minecraftaccess.MainClass;

public interface Narratable {
    @Contract(pure = true)
    @NotNull String getString();

    default void narrate(boolean interrupt) {
        MainClass.narrate(getString(), interrupt);
    }

    @Contract(pure = true)
    default @NotNull Component toComponent() {
        return MutableComponent.create(new NarratableContents(this));
    }
}
