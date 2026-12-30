package org.mcaccess.minecraftaccess.utils.config;

import java.lang.reflect.Field;
import java.util.List;

import net.blay09.mods.balm.client.platform.config.ConfigControl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import org.mcaccess.minecraftaccess.utils.i18n.Translation;

public final class ConfigControls {
    public static final ConfigControl<Identifier> REGISTRY_CONTROL =
            ConfigControl.<Identifier>builder()
                    .element((binding, context) -> {
                        RegistryOptions options = binding.options(RegistryOptions.class)
                                .orElseThrow(() -> new IllegalStateException("Missing RegistryOptions for property " + binding.property().name()));
                        Component label = context.label(binding.property());
                        Component message = Component.translatable(binding.get().toLanguageKey(options.i18n()));
                        return Button.builder(message, _ -> Minecraft.getInstance().gui.setScreen(
                                        new RegistrySingleSelect(Minecraft.getInstance().gui.screen(), label, binding, options)
                                ))
                                .width(context.entryWidth())
                                .createNarration(it -> CommonComponents.joinForNarration(label, it.get()))
                                .build();
                    })
                    .build();

    public static final ConfigControl<List<Identifier>> REGISTRY_LIST_CONTROL =
            ConfigControl.<List<Identifier>>builder()
                    .element((binding, context) -> {
                        RegistryOptions options = binding.options(RegistryOptions.class)
                                .orElseThrow(() -> new IllegalStateException("Missing RegistryOptions for property " + binding.property().name()));
                        Component label = context.label(binding.property());
                        Component message = new Translation("minecraft_access.other.selected")
                                .variable("item").put(binding.get().size())
                                .toComponent();
                        return Button.builder(message, _ -> Minecraft.getInstance().gui.setScreen(
                                        new RegistryReorderable(Minecraft.getInstance().gui.screen(), label, binding, options)
                                ))
                                .width(context.entryWidth())
                                .createNarration(it -> CommonComponents.joinForNarration(label, it.get()))
                                .build();
                    })
                    .build();

    private ConfigControls() {
    }

    public record RegistryOptions(Class<?> registry, String i18n) {
        public RegistryOptions(Field field) {
            RegistryValidator.Registry annotation = field.getAnnotation(RegistryValidator.Registry.class);
            if (annotation == null) {
                throw new IllegalArgumentException("Field " + field.getName() + " is missing @Registry annotation");
            }
            this(annotation.registry(), annotation.i18n());
        }
    }
}
