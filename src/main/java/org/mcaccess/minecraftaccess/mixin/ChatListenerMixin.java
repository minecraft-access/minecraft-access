package org.mcaccess.minecraftaccess.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChatListener.class)
abstract class ChatListenerMixin {
    @WrapWithCondition(
            method = "handleOverlay",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/GameNarrator;saySystemQueued(Lnet/minecraft/network/chat/Component;)V")
    )
    private boolean suppressVanillaActionBarNarration(GameNarrator instance, Component message) {
        return false;
    }
}
