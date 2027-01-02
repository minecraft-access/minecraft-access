package org.mcaccess.minecraftaccess.mixin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import org.mcaccess.minecraftaccess.ClientConfig;
import org.mcaccess.minecraftaccess.MainClass;
import org.mcaccess.minecraftaccess.utils.i18n.Translation;

/**
 * Narrates the currently selected hotbar item's name and the action bar.
 * Narrates titles
 */
@Mixin(Hud.class)
abstract class HudMixin {
    @Shadow
    private Component title;

    @Shadow
    private Component subtitle;

    @Shadow
    private int overlayMessageTime;

    @Unique
    private String previousActionBarContent = "";

    @WrapWithCondition(
            method = "setNowPlaying",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/GameNarrator;saySystemNow(Lnet/minecraft/network/chat/Component;)V")
    )
    private boolean avoidDoubleNowPlayingNarration(GameNarrator instance, Component message) {
        return false;
    }

    @Inject(method = "setOverlayMessage(Lnet/minecraft/network/chat/Component;Z)V", at = @At("HEAD"))
    private void narrateActionbar(Component string, boolean animate, CallbackInfo ci) {
        ClientConfig config = ClientConfig.getInstance();
        if (config.features.actionBarEnabled) {
            String msg = string.getString();
            if (overlayMessageTime <= 0) previousActionBarContent = "";
            boolean contentChanged = !previousActionBarContent.equals(msg);
            if (contentChanged) {
                if (config.features.onlyNarrateActionBarUpdates) {
                    onlyNarrateChangedParts(msg);
                } else {
                    MainClass.narrate(msg, true);
                }
                previousActionBarContent = msg;
            }
        }
    }

    @Unique
    private void onlyNarrateChangedParts(String msg) {
        List<String> parts = new ArrayList<>(Arrays.asList(splitToParts(msg)));
        for (String previous : splitToParts(previousActionBarContent)) {
            parts.remove(previous);
        }
        Translation.Delimited narration = new Translation.Delimited();
        parts.forEach(narration::put);
        narration.narrate(true);
    }

    @Inject(method = "setTitle", at = @At("TAIL"))
    private void setTitleMixin(Component title, CallbackInfo ci) {
        MainClass.narrate(title.getString(), true);
        if (subtitle != null) MainClass.narrate(subtitle.getString(), false);
    }

    @Inject(method = "setSubtitle", at = @At("HEAD"))
    private void setSubtitleMixin(Component subtitle, CallbackInfo ci) {
        if (title != null && this.subtitle == null) MainClass.narrate(subtitle.getString(), false);
    }

    @Unique
    private String[] splitToParts(String msg) {
        return msg.strip().split("\\s{2,}|,\\s+|\\s*\\|\\s*");
    }
}
