package org.mcaccess.minecraftaccess.utils.config;

import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.List;

import net.blay09.mods.balm.client.platform.config.ConfigControl;
import net.blay09.mods.balm.client.platform.config.screen.BalmConfigScreen;
import net.blay09.mods.balm.client.platform.config.screen.list.BalmConfigListEditorScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import org.mcaccess.minecraftaccess.MainClass;

public final class ConfigControls {
    public static final ConfigControl<Identifier> REGISTRY_CONTROL =
            ConfigControl.<Identifier>builder()
                    .element((binding, context) -> {
                        RegistryOptions options = binding.options(RegistryOptions.class)
                                .orElseThrow(() -> new IllegalStateException("Missing RegistryOptions for property " + binding.property().name()));
                        List<Identifier> values = MainClass.registry(options.registry).keySet().stream()
                                .sorted(Comparator.comparing(key -> I18n.get(key.toLanguageKey(options.i18n))))
                                .toList();
                        return CycleButton.builder(value -> Component.translatable(value.toLanguageKey(options.i18n)), binding.get())
                                .withValues(values)
                                .displayOnlyValue()
                                .create(0, 0, context.entryWidth(), context.entryHeight(), context.label(binding.property()),
                                        (_, value) -> binding.set(value));
                    })
                    .build();

    public static final ConfigControl<List<Identifier>> REGISTRY_LIST_CONTROL =
            ConfigControl.<List<Identifier>>builder()
                    .element((binding, context) -> {
                        RegistryOptions options = binding.options(RegistryOptions.class)
                                .orElseThrow(() -> new IllegalStateException("Missing RegistryOptions for property " + binding.property().name()));
                        Component label = context.label(binding.property());
                        Component message = Component.translatable("gui.balm.configuration.list.items", binding.get().size());
                        return Button.builder(message, _ -> {
                            if (Minecraft.getInstance().gui.screen() instanceof BalmConfigScreen screen) {
                                Minecraft.getInstance().gui.setScreen(
                                                BalmConfigListEditorScreen.builder(screen, screen, binding)
                                                        .customizeLabels(id -> Component.translatable(id.toLanguageKey(options.i18n)))
                                                        .build()
                                );
                            }
                        })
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
