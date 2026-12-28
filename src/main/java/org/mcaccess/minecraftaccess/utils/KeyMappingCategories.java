package org.mcaccess.minecraftaccess.utils;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

import org.mcaccess.minecraftaccess.MainClass;

public final class KeyMappingCategories {
    public static final KeyMapping.Category ACCESS_MENU_FUNCTIONS = register("access_menu_functions");
    public static final KeyMapping.Category CAMERA_CONTROLS = register("camera_controls");
    public static final KeyMapping.Category INVENTORY_CONTROLS = register("inventory_controls");
    public static final KeyMapping.Category MOUSE_SIMULATION = register("mouse_simulation");
    public static final KeyMapping.Category OBJECT_TRACKER = register("object_tracker");
    public static final KeyMapping.Category OTHER = register("other");
    public static final KeyMapping.Category PLAYER_POSITION = register("player_position");
    public static final KeyMapping.Category PLAYER_STATUS = register("player_status");

    private KeyMappingCategories() {
    }

    private static KeyMapping.Category register(String path) {
        return KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MainClass.MOD_ID, path));
    }
}
