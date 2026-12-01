package org.mcaccess.minecraftaccess.utils.config;

import java.lang.reflect.Field;

import org.mcaccess.minecraftaccess.ClientConfig;

public final class RegistryOptions {
    public final Class<?> registry;
    public final String i18n;

    public RegistryOptions(Field field) {
        ClientConfig.Registry annotation = field.getAnnotation(ClientConfig.Registry.class);
        if (annotation == null) {
            throw new IllegalArgumentException("Field " + field.getName() + " is missing @Registry annotation");
        }
        registry = annotation.registry();
        i18n = annotation.i18n();
    }
}
