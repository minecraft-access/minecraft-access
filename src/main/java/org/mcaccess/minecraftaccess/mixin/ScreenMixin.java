package org.mcaccess.minecraftaccess.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Screen.class)
abstract class ScreenMixin extends AbstractContainerEventHandler {
    @WrapMethod(method = "keyPressed")
    private boolean preserveObjectSelectionListOnDeadEndArrow(KeyEvent event, Operation<Boolean> original) {
        ObjectSelectionList<?> focusedList = isArrowKey(event) ? findFocusedObjectSelectionList() : null;
        if (focusedList == null) {
            return original.call(event);
        }

        return preserveSelectionOnDeadEndArrow(focusedList, event, original);
    }

    @Unique
    private <E extends ObjectSelectionList.Entry<E>> boolean preserveSelectionOnDeadEndArrow(
            ObjectSelectionList<E> list,
            KeyEvent event,
            Operation<Boolean> original
    ) {
        GuiEventListener previousFocused = list.getFocused();
        E previousSelected = list.getSelected();

        boolean handled = original.call(event);
        if (handled || previousFocused == null) {
            return handled;
        }

        if (getCurrentFocusPath() == null && list.getFocused() == null) {
            list.setFocused(previousFocused);
            if (list.getSelected() == null && previousSelected != null) {
                list.setSelected(previousSelected);
            }
        }

        return false;
    }

    @Unique
    private @Nullable ObjectSelectionList<?> findFocusedObjectSelectionList() {
        ComponentPath currentPath = getCurrentFocusPath();
        while (currentPath instanceof ComponentPath.Path(ContainerEventHandler component, ComponentPath childPath)) {
            if (component instanceof ObjectSelectionList<?> list) {
                return list;
            }
            currentPath = childPath;
        }
        return null;
    }

    @Unique
    private static boolean isArrowKey(KeyEvent event) {
        return switch (event.shortcutKey()) {
            case InputConstants.KEYCODE_RIGHT, InputConstants.KEYCODE_LEFT, InputConstants.KEYCODE_DOWN, InputConstants.KEYCODE_UP -> true;
            default -> false;
        };
    }
}
