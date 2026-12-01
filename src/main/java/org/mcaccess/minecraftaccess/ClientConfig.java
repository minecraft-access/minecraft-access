package org.mcaccess.minecraftaccess;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.mojang.serialization.DataResult;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.client.BalmClientRegistrars;
import net.blay09.mods.balm.client.platform.config.ConfigControl;
import net.blay09.mods.balm.client.platform.config.screen.BalmConfigScreen;
import net.blay09.mods.balm.client.platform.config.screen.list.BalmConfigListEditorScreen;
import net.blay09.mods.balm.platform.config.BalmConfig;
import net.blay09.mods.balm.platform.config.reflection.Comment;
import net.blay09.mods.balm.platform.config.reflection.Config;
import net.blay09.mods.balm.platform.config.reflection.CustomControl;
import net.blay09.mods.balm.platform.config.reflection.NestedType;
import net.blay09.mods.balm.platform.config.reflection.ValidateWith;
import net.blay09.mods.balm.platform.config.schema.ConfigValidator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.StringRepresentable;

import org.mcaccess.minecraftaccess.api.AccessMenuFunction;
import org.mcaccess.minecraftaccess.api.Status;
import org.mcaccess.minecraftaccess.api.WorldNarrator;

@Config(value = MainClass.MOD_ID, type = "client")
public class ClientConfig {
    public General general = new General();
    public Features features = new Features();
    public SpeechSettings speechSettings = new SpeechSettings();
    public CameraControls cameraControls = new CameraControls();
    public InventoryControls inventoryControls = new InventoryControls();
    public MouseSimulation mouseSimulation = new MouseSimulation();
    public POI poi = new POI();
    public POIBlocks poiBlocks = new POIBlocks();
    public POIEntities poiEntities = new POIEntities();
    public POILocking poiLocking = new POILocking();
    public POIMarking poiMarking = new POIMarking();
    public PlayerWarnings playerWarnings = new PlayerWarnings();
    public DurabilityWarnings durabilityWarnings = new DurabilityWarnings();
    public FallDetector fallDetector = new FallDetector();
    public NarrateCrosshair narrateCrosshair = new NarrateCrosshair();
    public NarrateCrosshairFilter narrateCrosshairFilter = new NarrateCrosshairFilter();
    public NarrateCrosshairRelativePositionSoundCue narrateCrosshairRelativePositionSoundCue = new NarrateCrosshairRelativePositionSoundCue();
    public AccessMenu accessMenu = new AccessMenu();
    public AccessMenuFluidDetector accessMenuFluidDetector = new AccessMenuFluidDetector();
    public AccessMenuShortcutBar accessMenuShortcutBar = new AccessMenuShortcutBar();

    public static ClientConfig getInstance() {
        return Objects.requireNonNullElseGet(Balm.config().getActiveConfig(ClientConfig.class), ClientConfig::new);
    }

    static void init(BalmClientRegistrars registrars) {
        registrars.customConfigControls(controls -> {
            controls.register("registry", registryControl());
            controls.register("registry_list", registryListControl());
        });
        Balm.config().registerConfig(ClientConfig.class);
        Balm.config().setPreferredConfigScreen(MainClass.MOD_ID, BalmConfig.BALM_NESTED_CONFIG_SCREEN_PROVIDER_ID);
    }

    private static ConfigControl<Identifier> registryControl() {
        return ConfigControl.<Identifier>builder()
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
    }

    private static ConfigControl<List<Identifier>> registryListControl() {
        return ConfigControl.<List<Identifier>>builder()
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
    }

    public static class General {
        public boolean menuFixEnabled = true;
        @Comment("Format: '%d', '%d', '%s'")
        @FormatString({'d', 'd', 's'})
        @ValidateWith(FormatStringValidator.class)
        public String commandSuggestionNarratorFormat = "%dx%d %s";
        public boolean use12HourTimeFormat = false;
        public boolean debugMode = false;
        public int multipleClickSpeedMilliseconds = 750;
    }

    public static class Features {
        public boolean actionBarEnabled = true;
        public boolean onlyNarrateActionBarUpdates = false;
        public boolean biomeIndicatorEnabled = true;
        public boolean alwaysNarrateDimensionInBiomeIndicator = false;
        public boolean timeIndicatorEnabled = true;
        public boolean xpIndicatorEnabled = true;
        public boolean facingDirectionEnabled = true;
        public boolean crouchAndSprintCues = true;
        public PickedUpItemNarration pickedUpItemNarration = PickedUpItemNarration.WHEN_FISHING;
        public boolean narrateHeldItemsCountWhenChanged = true;
        public boolean playNewChatMessageSound = true;

        public enum PickedUpItemNarration implements StringRepresentable {
            ALWAYS,
            WHEN_FISHING,
            NEVER;

            @Override
            public String getSerializedName() {
                return name().toLowerCase(Locale.ROOT);
            }
        }
    }

    public static class SpeechSettings {
        public float speechRate = 50;
        public boolean narrateHints = true;
    }

    public static class CameraControls {
        public float normalRotatingAngle = 22.5f;
        public float modifiedRotatingAngle = 11.25f;
    }

    public static class InventoryControls {
        public boolean enabled = true;
        public boolean autoOpenRecipeBook = true;
        @Comment("Format: '%d', '%d'")
        @FormatString({'d', 'd'})
        @ValidateWith(FormatStringValidator.class)
        public String rowAndColumnFormat = "%dx%d";
        public boolean narrateFocusedSlotChanges = true;
        public int delayMilliseconds = 150;
    }

    public static class MouseSimulation {
        public int scrollDelayMilliseconds = 150;
    }

    public static class POI {
        public boolean narrateDistance = true;
    }

    public static class POIBlocks {
        public boolean enabled = true;
        public boolean detectFluidBlocks = true;
        public int range = 24;
        public boolean playSound = true;
        public float volume = 0.25f;
        public boolean playSoundForOtherBlocks = true;
        public int delay = 3000;
    }

    public static class POIEntities {
        public boolean enabled = true;
        public int range = 24;
        public boolean playSound = true;
        public float volume = 0.25f;
        public int delay = 3000;
    }

    public static class POILocking {
        public boolean autoLockEyeOfEnderEntity = true;
        public boolean aimAssistEnabled = true;
        public boolean aimAssistAudioCuesEnabled = true;
        public float aimAssistAudioCuesVolume = 0.5f;
    }

    public static class POIMarking {
        public boolean suppressOtherWhenEnabled = true;
    }

    public static class PlayerWarnings {
        public boolean enabled = true;
        public boolean playSound = true;
        public double firstHealthThreshold = 6;
        public double secondHealthThreshold = 3;
        public double hungerThreshold = 3;
        public double airThreshold = 5;
        public double frostThreshold = 30;
        @NestedType(Identifier.class)
        @Registry(registry = Status.class, i18n = "status")
        @CustomControl(value = "registry_list", options = RegistryOptions.class)
        @ValidateWith(RegistryValidator.class)
        public List<Identifier> statuses = List.of(
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "health"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "hunger"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "armour"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "air"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "frost"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "game_mode"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "durability/main_hand"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "durability/offhand"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "durability/head"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "durability/chest"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "durability/legs"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "durability/feet")
        );
    }

    public static class DurabilityWarnings {
        public boolean enableHeldItems = true;
        public boolean enableWornArmor = true;
        public int firstThreshold = 10;
        public int secondThreshold = 3;
    }

    public static class FallDetector {
        public boolean enabled = true;
        public int range = 6;
        public int depth = 4;
        public float volume = 0.25f;
        public int delay = 2500;
    }

    public static class NarrateCrosshair {
        public boolean enabled = true;
        @Registry(registry = WorldNarrator.class, i18n = "narrator")
        @CustomControl(value = "registry", options = RegistryOptions.class)
        @ValidateWith(RegistryValidator.class)
        public Identifier narrator = Identifier.fromNamespaceAndPath(MainClass.MOD_ID, (Balm.platform().isModLoaded("jade") && !Balm.platform().isDevelopmentEnvironment()) ? "jade" : "minecraft_access");
        public boolean narrateBlockFace = true;
        public boolean disableNarratingConsecutiveBlocks = false;
        public long repetitionInterval = 0;
        public boolean narrateAdditionalEntityPoses = true;
    }

    public static class NarrateCrosshairFilter {
        public boolean enabled = false;
        public boolean whitelist = true;
        public boolean fuzzy = true;
        public TargetMode targetMode = TargetMode.BLOCK;
        @NestedType(String.class)
        public List<String> targets = List.of("slab", "planks", "block", "stone", "sign");

        public enum TargetMode implements StringRepresentable {
            ALL,
            ENTITY,
            BLOCK;

            @Override
            public String getSerializedName() {
                return name().toLowerCase(Locale.ROOT);
            }

            public boolean filterBlocks() {
                return this == ALL || this == BLOCK;
            }

            public boolean filterEntities() {
                return this == ALL || this == ENTITY;
            }
        }
    }

    public static class NarrateCrosshairRelativePositionSoundCue {
        public boolean enabled = true;
        public float minSoundVolume = 0.25f;
        public float maxSoundVolume = 0.4f;
    }

    public static class AccessMenu {
        public boolean enabled = true;
        @NestedType(Identifier.class)
        @Registry(registry = AccessMenuFunction.class, i18n = "access_menu_function")
        @CustomControl(value = "registry_list", options = RegistryOptions.class)
        @ValidateWith(RegistryValidator.class)
        public List<Identifier> functions = List.of(
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "narrate_target"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "target_position"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "light_level"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "find_water"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "find_lava"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "biome"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "time"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "xp"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "refresh_screen_reader"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "config"),
                Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "weather")
        );
    }

    public static class AccessMenuFluidDetector {
        public float volume = 0.25f;
        public int range = 100;
    }

    public static class AccessMenuShortcutBar {
        @Registry(registry = AccessMenuFunction.class, i18n = "access_menu_function")
        @CustomControl(value = "registry", options = RegistryOptions.class)
        @ValidateWith(RegistryValidator.class)
        public Identifier key1 = Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "narrate_target");
        @Registry(registry = AccessMenuFunction.class, i18n = "access_menu_function")
        @CustomControl(value = "registry", options = RegistryOptions.class)
        @ValidateWith(RegistryValidator.class)
        public Identifier key2 = Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "target_position");
        @Registry(registry = AccessMenuFunction.class, i18n = "access_menu_function")
        @CustomControl(value = "registry", options = RegistryOptions.class)
        @ValidateWith(RegistryValidator.class)
        public Identifier key3 = Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "light_level");
        @Registry(registry = AccessMenuFunction.class, i18n = "access_menu_function")
        @CustomControl(value = "registry", options = RegistryOptions.class)
        @ValidateWith(RegistryValidator.class)
        public Identifier key4 = Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "find_water");
        @Registry(registry = AccessMenuFunction.class, i18n = "access_menu_function")
        @CustomControl(value = "registry", options = RegistryOptions.class)
        @ValidateWith(RegistryValidator.class)
        public Identifier key5 = Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "find_lava");
        @Registry(registry = AccessMenuFunction.class, i18n = "access_menu_function")
        @CustomControl(value = "registry", options = RegistryOptions.class)
        @ValidateWith(RegistryValidator.class)
        public Identifier key6 = Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "biome");
        @Registry(registry = AccessMenuFunction.class, i18n = "access_menu_function")
        @CustomControl(value = "registry", options = RegistryOptions.class)
        @ValidateWith(RegistryValidator.class)
        public Identifier key7 = Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "time");
        @Registry(registry = AccessMenuFunction.class, i18n = "access_menu_function")
        @CustomControl(value = "registry", options = RegistryOptions.class)
        @ValidateWith(RegistryValidator.class)
        public Identifier key8 = Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "xp");
        @Registry(registry = AccessMenuFunction.class, i18n = "access_menu_function")
        @CustomControl(value = "registry", options = RegistryOptions.class)
        @ValidateWith(RegistryValidator.class)
        public Identifier key9 = Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "refresh_screen_reader");
        @Registry(registry = AccessMenuFunction.class, i18n = "access_menu_function")
        @CustomControl(value = "registry", options = RegistryOptions.class)
        @ValidateWith(RegistryValidator.class)
        public Identifier key0 = Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "config");
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface FormatString {
        char[] value();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface Registry {
        Class<?> registry();

        String i18n();
    }

    public static final class RegistryOptions {
        private final Class<?> registry;
        private final String i18n;

        public RegistryOptions(Field field) {
            Registry annotation = field.getAnnotation(Registry.class);
            if (annotation == null) {
                throw new IllegalArgumentException("Field " + field.getName() + " is missing @Registry annotation");
            }
            registry = annotation.registry();
            i18n = annotation.i18n();
        }
    }

    public static final class FormatStringValidator implements ConfigValidator<String> {
        private static final Pattern FORMAT_STRING_PLACEHOLDER = Pattern.compile("%(?<type>[^%])");
        private final char[] placeholders;

        public FormatStringValidator(Field field) {
            FormatString annotation = field.getAnnotation(FormatString.class);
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
                    return DataResult.error(() -> I18n.get("minecraft_access.config.invalid_format_string"));
                }
            }
            if (matcher.find()) {
                return DataResult.error(() -> I18n.get("minecraft_access.config.invalid_format_string"));
            }
            return DataResult.success(value);
        }
    }

    public static final class RegistryValidator implements ConfigValidator<Identifier> {
        private final Class<?> registry;

        public RegistryValidator(Field field) {
            Registry annotation = field.getAnnotation(Registry.class);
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
}
