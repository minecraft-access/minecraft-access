package org.mcaccess.minecraftaccess.mixin;

import java.util.ArrayList;
import java.util.List;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.PackCompatibility;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TransferableSelectionList.PackEntry.class)
abstract class PackEntryMixin {
    @Shadow
    @Final
    private PackSelectionModel.Entry pack;

    @ModifyReturnValue(method = "getNarration", at = @At("RETURN"))
    private Component appendPackDetails(Component original) {
        List<Component> parts = new ArrayList<>();
        parts.add(original);

        PackCompatibility compatibility = pack.getCompatibility();
        if (!compatibility.isCompatible()) {
            parts.add(Component.translatable("pack.incompatible"));
            parts.add(compatibility.getDescription());
        }

        Component description = pack.getExtendedDescription();
        if (!description.getString().isBlank()) {
            parts.add(description);
        }

        return CommonComponents.joinForNarration(parts.toArray(Component[]::new));
    }
}
