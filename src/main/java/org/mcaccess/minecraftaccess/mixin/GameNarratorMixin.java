package org.mcaccess.minecraftaccess.mixin;

import com.mojang.text2speech.Narrator;
import net.minecraft.client.GameNarrator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import org.mcaccess.minecraftaccess.MainClass;
import org.mcaccess.minecraftaccess.utils.NarratorDummy;

@Mixin(GameNarrator.class)
abstract class GameNarratorMixin {
    @Redirect(method = "<init>", at = @At(value = "INVOKE", target = "Lcom/mojang/text2speech/Narrator;getNarrator()Lcom/mojang/text2speech/Narrator;"))
    private Narrator redirectGetNarrator() {
        if (MainClass.getScreenReader() != null) {
            return new NarratorDummy();
        }
        return Narrator.getNarrator();
    }

    @Inject(method = "narrateMessage", at = @At("HEAD"), cancellable = true)
    private void narrateMessage(String message, boolean interrupt, CallbackInfo ci) {
        if (MainClass.getScreenReader() != null && MainClass.getScreenReader().isInitialized()) {
            MainClass.getScreenReader().narrate(message, interrupt);
            ci.cancel();
        }
    }
}
