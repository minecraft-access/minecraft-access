package org.mcaccess.minecraftaccess.utils.config;

import java.lang.reflect.Field;

import com.mojang.serialization.DataResult;
import net.blay09.mods.balm.platform.config.schema.ConfigValidator;
import net.minecraft.resources.Identifier;

import org.mcaccess.minecraftaccess.ClientConfig;
import org.mcaccess.minecraftaccess.MainClass;

public final class RegistryValidator implements ConfigValidator<Identifier> {
    private final Class<?> registry;

    public RegistryValidator(Field field) {
        ClientConfig.Registry annotation = field.getAnnotation(ClientConfig.Registry.class);
        if (annotation == null) {
            throw new IllegalArgumentException("Field " + field.getName() + " is missing @Registry annotation");
        }
        registry = annotation.registry();
    }

    @Override
    public DataResult<Identifier> validate(Identifier value) {
        if (!MainClass.registry(registry).containsKey(value)) {
            return DataResult.error(() -> "Invalid registry value: " + value);
        }
        return DataResult.success(value);
    }
}
