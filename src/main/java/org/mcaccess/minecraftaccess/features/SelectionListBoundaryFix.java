package org.mcaccess.minecraftaccess.features;

import com.mojang.blaze3d.platform.InputConstants;
import net.blay09.mods.balm.client.platform.event.callback.ScreenCallback;
import net.blay09.mods.balm.client.platform.module.BalmClientModule;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.mcaccess.minecraftaccess.MainClass;

/**
 * Prevents dead-end arrow key presses in an {@link ObjectSelectionList} from clearing focus and selection
 * when no other widget exists in that direction on the screen.
 */
public class SelectionListBoundaryFix implements BalmClientModule {
    private @Nullable FocusedListState<?> pendingState;

    @Override
    public @NotNull Identifier getId() {
        return Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "selection_list_boundary_fix");
    }

    @Override
    public void initialize() {
        ScreenCallback.Init.Before.EVENT.register(_ -> pendingState = null);
        ScreenCallback.KeyPress.Before.EVENT.register((screen, event) -> {
            beforeKeyPressed(screen, event);
            return false;
        });
        ScreenCallback.KeyPress.After.EVENT.register(this::afterKeyPressed);
    }

    private void beforeKeyPressed(Screen screen, KeyEvent event) {
        pendingState = null;
        if (!isArrowKey(event)) {
            return;
        }

        ObjectSelectionList<?> focusedList = findFocusedObjectSelectionList(screen);
        if (focusedList != null) {
            pendingState = FocusedListState.capture(screen, focusedList);
        }
    }

    private void afterKeyPressed(Screen screen, KeyEvent event) {
        FocusedListState<?> state = pendingState;
        pendingState = null;
        if (state == null || state.screen() != screen) {
            return;
        }

        if (screen.getCurrentFocusPath() == null && state.list().getFocused() == null) {
            state.restore();
        }
    }

    private static @Nullable ObjectSelectionList<?> findFocusedObjectSelectionList(Screen screen) {
        ComponentPath currentPath = screen.getCurrentFocusPath();
        while (currentPath instanceof ComponentPath.Path(ContainerEventHandler component, ComponentPath childPath)) {
            if (component instanceof ObjectSelectionList<?> list) {
                return list;
            }
            currentPath = childPath;
        }
        return null;
    }

    private static boolean isArrowKey(KeyEvent event) {
        return switch (event.shortcutKey()) {
            case InputConstants.KEYCODE_RIGHT, InputConstants.KEYCODE_LEFT, InputConstants.KEYCODE_DOWN, InputConstants.KEYCODE_UP -> true;
            default -> false;
        };
    }

    private record FocusedListState<E extends ObjectSelectionList.Entry<E>>(
            Screen screen,
            ObjectSelectionList<E> list,
            GuiEventListener focused,
            @Nullable E selected
    ) {
        private static <E extends ObjectSelectionList.Entry<E>> @Nullable FocusedListState<E> capture(
                Screen screen,
                ObjectSelectionList<E> list
        ) {
            GuiEventListener focused = list.getFocused();
            return focused != null ? new FocusedListState<>(screen, list, focused, list.getSelected()) : null;
        }

        private void restore() {
            list.setFocused(focused);
            if (list.getSelected() == null && selected != null) {
                list.setSelected(selected);
            }
        }
    }
}
