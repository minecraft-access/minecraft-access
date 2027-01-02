package org.mcaccess.minecraftaccess.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import org.mcaccess.minecraftaccess.utils.i18n.Translation;

@Mixin(WinScreen.class)
abstract class WinScreenMixin {
    @ModifyReturnValue(method = "getNarrationMessage", at = @At("RETURN"))
    private Component addCreditsTip(Component original) {
        return new Translation.Delimited()
                .put(new Translation("minecraft_access.credits_screen.started_tip"))
                .put(original)
                .toComponent();
    }
}
