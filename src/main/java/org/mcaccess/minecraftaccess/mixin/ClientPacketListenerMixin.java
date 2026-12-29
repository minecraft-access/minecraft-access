package org.mcaccess.minecraftaccess.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.TickablePacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.FishingRodItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import org.mcaccess.minecraftaccess.ClientConfig;
import org.mcaccess.minecraftaccess.MainClass;

@Slf4j
@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin implements TickablePacketListener, ClientGamePacketListener {
    @Shadow
    private ClientLevel level;

    @Inject(method = "handleTakeItemEntity", at = @At("HEAD"))
    private void handleTakeItemEntity(ClientboundTakeItemEntityPacket packet, CallbackInfo ci) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null) return;

        PacketUtils.ensureRunningOnSameThread(packet, this, client.packetProcessor());
        ClientConfig.Features config = ClientConfig.getInstance().features;
        if (config.pickedUpItemNarration == ClientConfig.Features.PickedUpItemNarration.ALWAYS
                || config.pickedUpItemNarration == ClientConfig.Features.PickedUpItemNarration.WHEN_FISHING
                && player.getMainHandItem().getItem() instanceof FishingRodItem) {
            int cId = packet.playerId();
            int pId = player.getId();
            // Is this item picked by "me" or other players?
            if (cId == pId) {
                Entity entity = level.getEntity(packet.itemId());
                // This item might be an ExperienceOrbEntity and we don't want to narrate this sort of thing.
                if (entity instanceof ItemEntity itemEntity) {
                    String name = I18n.get(itemEntity.getItem().getItem().getDescriptionId());
                    log.debug("Fishing harvest: {}", name);
                    // Have observed this narrate will interrupt adventure achievement, level up notification or so,
                    // it should be at low priority.
                    MainClass.narrate(I18n.get("minecraft_access.other.picked_up_item", name), false);
                }
            }
        }
    }

    @WrapWithCondition(
            method = "handleSetEntityPassengersPacket",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/GameNarrator;saySystemNow(Lnet/minecraft/network/chat/Component;)V")
    )
    private boolean suppressVanillaMountHintNarration(GameNarrator instance, Component message) {
        return false;
    }
}
