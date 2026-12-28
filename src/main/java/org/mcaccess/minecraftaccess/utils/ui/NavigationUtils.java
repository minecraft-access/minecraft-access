package org.mcaccess.minecraftaccess.utils.ui;

import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.jetbrains.annotations.Nullable;

public final class NavigationUtils {
    private NavigationUtils() {
    }

    /**
     * Only for vertical navigation.
     *
     * @param event the focus navigation event
     * @return true if Tab backward or Arrow up, otherwise false
     */
    public static boolean isDirectionBackward(FocusNavigationEvent event) {
        if (event instanceof FocusNavigationEvent.ArrowNavigation(ScreenDirection direction, ScreenRectangle _)) {
            return direction == ScreenDirection.UP;
        } else if (event instanceof FocusNavigationEvent.TabNavigation(boolean forward)) {
            return !forward;
        }
        return false;
    }

    /**
     * Recursively find the focus path.
     * Ignoring focusable children and returning early with an incomplete path may cause unexpected navigation behavior.
     *
     * @param root  from input component
     * @param event original event
     * @return to the deepest focusable child
     */
    public static @Nullable ComponentPath getFocusPathStartFrom(GuiEventListener root, FocusNavigationEvent event) {
        // thankfully, the original method already been recursive style
        return root instanceof ContainerEventHandler container ? container.nextFocusPath(event) : ComponentPath.leaf(root);
    }

    public static void clearFocus(GuiEventListener component) {
        if (component instanceof ContainerEventHandler container) {
            container.setFocused(null);
        } else {
            component.setFocused(false);
        }
    }
}
