package org.mcaccess.minecraftaccess.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Mixin(ObjectSelectionList.class)
abstract class ObjectSelectionListMixin {
    @WrapWithCondition(
            method = "nextFocusPath",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/ObjectSelectionList;"
                            + "setFocused(Lnet/minecraft/client/gui/components/events/GuiEventListener;)V"
            )
    )
    private boolean keepFocusOnArrowBoundary(ObjectSelectionList<?> instance, GuiEventListener focused) {
        return false;
    }

    @WrapWithCondition(
            method = "nextFocusPath",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/ObjectSelectionList;"
                            + "setSelected(Lnet/minecraft/client/gui/components/AbstractSelectionList$Entry;)V"
            )
    )
    private boolean keepSelectionOnArrowBoundary(ObjectSelectionList<?> instance, @Coerce GuiEventListener selected) {
        return false;
    }
}
