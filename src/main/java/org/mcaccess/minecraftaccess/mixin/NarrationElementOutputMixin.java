package org.mcaccess.minecraftaccess.mixin;

import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationThunk;
import net.minecraft.client.gui.narration.ScreenNarrationCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import org.mcaccess.minecraftaccess.ClientConfig;
import org.mcaccess.minecraftaccess.utils.i18n.Translation;

/**
 * The {@link ScreenNarrationCollector.Output} class is the only one implementation of {@link NarrationElementOutput}.
 */
@Mixin(targets = "net.minecraft.client.gui.narration.ScreenNarrationCollector$Output")
abstract class NarrationElementOutputMixin {
    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void removePositionAndUsageNarrations(NarratedElementType type, NarrationThunk<?> contents, CallbackInfo ci) {
        if (type == NarratedElementType.USAGE) {
            StringBuilder textBuilder = new StringBuilder();
            contents.getText(textBuilder::append);
            if (textBuilder.toString().contains(new Translation.Vanilla("narrator.screen.usage").getString())) {
                ci.cancel();
                return;
            }
        }

        if (!ClientConfig.getInstance().speechSettings.narrateHints) {
            if (type == NarratedElementType.POSITION || type == NarratedElementType.USAGE) {
                ci.cancel();
            }
        }
    }
}
