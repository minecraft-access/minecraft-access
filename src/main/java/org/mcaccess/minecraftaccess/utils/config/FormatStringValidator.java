package org.mcaccess.minecraftaccess.utils.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.mojang.serialization.DataResult;
import net.blay09.mods.balm.platform.config.schema.ConfigValidator;

import org.mcaccess.minecraftaccess.utils.i18n.Translation;

public final class FormatStringValidator implements ConfigValidator<String> {
    private static final Pattern FORMAT_STRING_PLACEHOLDER = Pattern.compile("%(?<type>[^%])");
    private final char[] placeholders;

    public FormatStringValidator(Field field) {
        Placeholders annotation = field.getAnnotation(Placeholders.class);
        if (annotation == null) {
            throw new IllegalArgumentException("Field " + field.getName() + " is missing @FormatString annotation");
        }
        placeholders = annotation.value();
    }

    @Override
    public DataResult<String> validate(String value) {
        Matcher matcher = FORMAT_STRING_PLACEHOLDER.matcher(value);
        for (char type : placeholders) {
            if (!matcher.find() || !Objects.equals(matcher.group("type"), String.valueOf(type))) {
                return DataResult.error(() -> new Translation("minecraft_access.config.invalid_format_string").getString());
            }
        }
        if (matcher.find()) {
            return DataResult.error(() -> new Translation("minecraft_access.config.invalid_format_string").getString());
        }
        return DataResult.success(value);
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface Placeholders {
        char[] value();
    }
}
