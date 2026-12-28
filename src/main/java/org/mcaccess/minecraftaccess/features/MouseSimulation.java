package org.mcaccess.minecraftaccess.features;

import com.mojang.blaze3d.platform.InputConstants;
import net.blay09.mods.balm.client.platform.event.callback.ClientTickCallback;
import net.blay09.mods.balm.client.platform.module.BalmClientModule;
import net.blay09.mods.kuma.api.InputBinding;
import net.blay09.mods.kuma.api.Kuma;
import net.blay09.mods.kuma.api.ManagedKeyMapping;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

import org.mcaccess.minecraftaccess.ClientConfig;
import org.mcaccess.minecraftaccess.MainClass;
import org.mcaccess.minecraftaccess.utils.KeyMappingCategories;

/**
 * Replicate mouse button and scroll wheel functionality on the keyboard
 * without rebinding vanilla controls off of the mouse.
 */
public class MouseSimulation implements BalmClientModule {
    private ManagedKeyMapping keyLeftMouseButton;
    private ManagedKeyMapping keyRightMouseButton;
    private ManagedKeyMapping keyScrollUp;
    private ManagedKeyMapping keyScrollDown;

    private boolean leftDown = false;
    private boolean rightDown = false;

    private long lastScrollUpTime = 0;
    private long lastScrollDownTime = 0;

    private static void pressMouseButton(int mouseButton) {
        InputConstants.Key mouseKey = InputConstants.Type.MOUSE.getOrCreate(mouseButton);
        KeyMapping.set(mouseKey, true);
        KeyMapping.click(mouseKey);
    }

    private static void releaseMouseButton(int mouseButton) {
        KeyMapping.set(InputConstants.Type.MOUSE.getOrCreate(mouseButton), false);
    }

    private static void scrollWorld(double yOffset) {
        Minecraft client = Minecraft.getInstance();
        client.mouseHandler.onScroll(client.getWindow().handle(), 0.0, yOffset);
    }

    @Override
    public @NotNull Identifier getId() {
        return Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "mouse_simulation");
    }

    @Override
    public void initialize() {
        ClientTickCallback.AFTER.register(this::tick);

        // Mouse Button Keys
        keyLeftMouseButton = Kuma.createKeyMapping(Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "mouse_simulation.button/left"))
                .withDefault(InputBinding.key(InputConstants.KEY_LBRACKET))
                .overrideCategory(KeyMappingCategories.MOUSE_SIMULATION)
                .handleWorldInput(event -> {
                    if (Minecraft.getInstance().gui.overlay() != null) {
                        return false;
                    }
                    if (event.keyMapping().isDown() && !leftDown) {
                        pressMouseButton(InputConstants.MOUSE_BUTTON_LEFT);
                        leftDown = true;
                    } else if (!event.keyMapping().isDown() && leftDown) {
                        releaseMouseButton(InputConstants.MOUSE_BUTTON_LEFT);
                        leftDown = false;
                    }
                    return true;
                })
                .build();

        Kuma.createKeyMapping(Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "mouse_simulation.button/middle"))
                .withDefault(InputBinding.key(InputConstants.KEY_BACKSLASH))
                .overrideCategory(KeyMappingCategories.MOUSE_SIMULATION)
                .handleWorldInput(event -> {
                    if (Minecraft.getInstance().gui.overlay() != null) {
                        return false;
                    }
                    if (event.keyMapping().isDown()) {
                        KeyMapping.click(InputConstants.Type.MOUSE.getOrCreate(InputConstants.MOUSE_BUTTON_MIDDLE));
                    }
                    return true;
                })
                .build();

        keyRightMouseButton = Kuma.createKeyMapping(Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "mouse_simulation.button/right"))
                .withDefault(InputBinding.key(InputConstants.KEY_RBRACKET))
                .overrideCategory(KeyMappingCategories.MOUSE_SIMULATION)
                .handleWorldInput(event -> {
                    if (Minecraft.getInstance().gui.overlay() != null) {
                        return false;
                    }
                    if (event.keyMapping().isDown() && !rightDown) {
                        pressMouseButton(InputConstants.MOUSE_BUTTON_RIGHT);
                        rightDown = true;
                    } else if (!event.keyMapping().isDown() && rightDown) {
                        releaseMouseButton(InputConstants.MOUSE_BUTTON_RIGHT);
                        rightDown = false;
                    }
                    return true;
                })
                .build();

        // Mouse Scrolling Keys
        keyScrollUp = Kuma.createKeyMapping(Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "mouse_simulation.scroll/up"))
                .withDefault(InputBinding.key(InputConstants.KEY_SEMICOLON))
                .enableKeyRepeat()
                .overrideCategory(KeyMappingCategories.MOUSE_SIMULATION)
                .handleWorldInput(event -> {
                    if (event.keyMapping().isDown() && canScroll(lastScrollUpTime)) {
                        scrollWorld(1.0);
                        lastScrollUpTime = System.currentTimeMillis();
                    }
                    return true;
                })
                .build();

        keyScrollDown = Kuma.createKeyMapping(Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "mouse_simulation.scroll/down"))
                .withDefault(InputBinding.key(InputConstants.KEY_APOSTROPHE))
                .enableKeyRepeat()
                .overrideCategory(KeyMappingCategories.MOUSE_SIMULATION)
                .handleWorldInput(event -> {
                    if (event.keyMapping().isDown() && canScroll(lastScrollDownTime)) {
                        scrollWorld(-1.0);
                        lastScrollDownTime = System.currentTimeMillis();
                    }
                    return true;
                })
                .build();
    }

    // Handle release for held mouse buttons and repeat for held scroll keys in-world.
    private void tick(Minecraft client) {
        boolean inWorld = client.gui.screen() == null && client.gui.overlay() == null;
        if (leftDown && !(inWorld && keyLeftMouseButton.isActiveAndDown())) {
            releaseMouseButton(InputConstants.MOUSE_BUTTON_LEFT);
            leftDown = false;
        }
        if (rightDown && !(inWorld && keyRightMouseButton.isActiveAndDown())) {
            releaseMouseButton(InputConstants.MOUSE_BUTTON_RIGHT);
            rightDown = false;
        }

        if (inWorld) {
            if (keyScrollUp.isActiveAndDown() && canScroll(lastScrollUpTime)) {
                scrollWorld(1.0);
                lastScrollUpTime = System.currentTimeMillis();
            }
            if (keyScrollDown.isActiveAndDown() && canScroll(lastScrollDownTime)) {
                scrollWorld(-1.0);
                lastScrollDownTime = System.currentTimeMillis();
            }
        }
    }

    /**
     * Check if enough time has passed for scrolling.
     *
     * @param lastScrollTime timestamp in milliseconds of the last scroll
     * @return {@code true} if the scroll delay has elapsed
     */
    private boolean canScroll(long lastScrollTime) {
        return System.currentTimeMillis() - lastScrollTime >= ClientConfig.getInstance().mouseSimulation.scrollDelayMilliseconds;
    }
}
