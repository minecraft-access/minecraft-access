package org.mcaccess.minecraftaccess.utils.i18n;

import java.text.DecimalFormat;
import java.util.function.Supplier;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class Formatter<T> {
    abstract T apply(@Nullable Supplier<@NotNull String> value);

    public final T put(@NotNull String value) {
        return apply(() -> value);
    }

    public final T put(char value) {
        return put(String.valueOf(value));
    }

    public final T put(long value) {
        return value >= 0
                ? put(String.valueOf(value))
                : put(new Translation("minecraft_access.format.negative").variable("number").put(String.valueOf(-value)));
    }

    public final T put(double value) {
        DecimalFormat df = new DecimalFormat();
        double rounded = Math.round(value * 10.0) / 10.0;
        return rounded >= 0
                ? put(df.format(rounded))
                : put(new Translation("minecraft_access.format.negative").variable("number").put(df.format(-rounded)));
    }

    public final T put(@NotNull Component value) {
        return apply(value::getString);
    }

    public final T put(@NotNull FormattedCharSequence value) {
        StringBuilder builder = new StringBuilder();
        value.accept((_, _, codePoint) -> {
            builder.appendCodePoint(codePoint);
            return true;
        });
        return put(builder.toString());
    }

    public final T put(@NotNull Narratable value) {
        return apply(value::getString);
    }

    public final T put(@NotNull String type, @NotNull Identifier identifier) {
        return put(new Translation.Vanilla(type, identifier));
    }

    public final T put(@NotNull String type, @NotNull ResourceKey<?> key) {
        return put(new Translation.Vanilla(type, key));
    }

    public final T put(@NotNull String type, @NotNull Holder<?> holder) {
        return apply(Translation.Vanilla.fromHolder(type, holder)
                .<Supplier<String>>map(translation -> translation::getString)
                .orElse(null));
    }

    public final T putIfNotBlank(@NotNull String value) {
        return value.isBlank() ? apply(null) : put(value);
    }
}
