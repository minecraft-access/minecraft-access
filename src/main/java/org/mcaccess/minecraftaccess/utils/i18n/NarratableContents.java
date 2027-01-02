package org.mcaccess.minecraftaccess.utils.i18n;

import java.util.Optional;

import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.PlainTextContents;
import org.jetbrains.annotations.NotNull;

record NarratableContents(@NotNull Narratable narratable) implements PlainTextContents {
    @Override
    public @NotNull String text() {
        return narratable.getString();
    }

    @Override
    public <T> @NotNull Optional<T> visitUnbounded(FormattedText.@NotNull ContentConsumer<T> output) {
        return output.accept(text());
    }

    @Override
    public <T> @NotNull Optional<T> visitUnbounded(FormattedText.@NotNull StyledContentConsumer<T> output, @NotNull Style style) {
        return output.accept(style, text());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof NarratableContents contents && text().equals(contents.text());
    }

    @Override
    public int hashCode() {
        return text().hashCode();
    }
}
