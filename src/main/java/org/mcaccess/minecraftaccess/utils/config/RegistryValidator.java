package org.mcaccess.minecraftaccess.utils.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;

import com.mojang.serialization.DataResult;
import net.blay09.mods.balm.platform.config.schema.ConfigValidator;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

import org.mcaccess.minecraftaccess.MainClass;

public final class RegistryValidator implements ConfigValidator<Identifier> {
    private final Class<?> registry;

    public RegistryValidator(Field field) {
        Registry annotation = field.getAnnotation(Registry.class);
        if (annotation == null) {
            throw new IllegalArgumentException("Field " + field.getName() + " is missing @Registry annotation");
        }
        registry = annotation.registry();
    }

    @Override
    public @NotNull DataResult<Identifier> validate(@NotNull Identifier value) {
        if (!MainClass.registry(registry).containsKey(value)) {
            return DataResult.error(() -> "Invalid registry value: " + value);
        }
        return DataResult.success(value);
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface Registry {
        Class<?> registry();

        String i18n();
    }
}
