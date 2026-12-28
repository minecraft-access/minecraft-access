package org.mcaccess.minecraftaccess.features;

import java.util.Optional;

import com.mojang.blaze3d.platform.InputConstants;
import net.blay09.mods.balm.client.platform.module.BalmClientModule;
import net.blay09.mods.balm.client.platform.util.SessionLocal;
import net.blay09.mods.kuma.api.InputBinding;
import net.blay09.mods.kuma.api.KeyModifier;
import net.blay09.mods.kuma.api.KeyModifiers;
import net.blay09.mods.kuma.api.Kuma;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.TestBlock;
import net.minecraft.world.level.block.state.properties.TestBlockMode;
import org.apache.commons.lang3.math.Fraction;
import org.jetbrains.annotations.NotNull;

import org.mcaccess.minecraftaccess.ClientConfig;
import org.mcaccess.minecraftaccess.MainClass;
import org.mcaccess.minecraftaccess.utils.KeyMappingCategories;
import org.mcaccess.minecraftaccess.utils.events.ClientPlayingTick;
import org.mcaccess.minecraftaccess.utils.events.ServerChangeDetector;
import org.mcaccess.minecraftaccess.utils.i18n.Narratable;
import org.mcaccess.minecraftaccess.utils.i18n.Translation;
import org.mcaccess.minecraftaccess.utils.i18n.Untranslated;

public class NarrateHeldItem implements BalmClientModule {
    private ServerChangeDetector<String> previousItemName = new ServerChangeDetector<>();
    private ServerChangeDetector<Integer> previousItemCount = new ServerChangeDetector<>();
    private ServerChangeDetector<Integer> previousSelectedSlot = new ServerChangeDetector<>();

    @Override
    public @NotNull Identifier getId() {
        return Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "narrate_held_item");
    }

    @Override
    public void initialize() {
        ClientPlayingTick.AFTER.register(this::tick);

        Kuma.createKeyMapping(Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "other.narrate_held_item/mainhand"))
                .withDefault(InputBinding.key(InputConstants.KEY_GRAVE))
                .overrideCategory(KeyMappingCategories.OTHER)
                .handleScreenInput(event -> {
                    if (!(event.screen() instanceof AbstractContainerScreen)) return false;
                    MainClass.narrate(I18n.get("minecraft_access.inventory_controls.dragging",
                            getItemName(Minecraft.getInstance().player.containerMenu.getCarried(), true).getString()), false);
                    return true;
                })
                .handleWorldInput(_ -> {
                    narrateHand(false);
                    return true;
                })
                .build();

        Kuma.createKeyMapping(Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "other.narrate_held_item/offhand"))
                .withDefault(InputBinding.key(InputConstants.KEY_GRAVE, KeyModifiers.of(KeyModifier.ALT)))
                .overrideCategory(KeyMappingCategories.OTHER)
                .handleWorldInput(_ -> {
                    narrateHand(true);
                    return true;
                })
                .build();
    }

    private void tick(Minecraft client, Player player, Level level) {
        if (player.isSpectator()) return;

        ItemStack currentItemStack = player.getMainHandItem();
        int selectedSlot = player.getInventory().getSelectedSlot();
        Narratable baseItemName = getItemName(currentItemStack, false);
        int itemCount = currentItemStack.getCount();

        boolean nameChanged = previousItemName.update(baseItemName.getString());
        boolean countChanged = previousItemCount.update(itemCount);
        boolean slotChanged = previousSelectedSlot.update(selectedSlot);

        if (nameChanged || slotChanged) {
            new Translation("minecraft_access.other.selected")
                    .variable("item").put(getItemName(currentItemStack, true))
                    .narrate(true);
        } else if (countChanged && ClientConfig.getInstance().features.narrateHeldItemsCountWhenChanged) {
            Untranslated.FORMATTER.put(itemCount).narrate(true);
        }
    }

    public static Narratable getItemName(ItemStack itemStack, boolean addCount) {
        if (itemStack.isEmpty()) {
            return new Translation("minecraft_access.inventory_controls.empty_slot").variable("item").put("");
        }

        Translation.Delimited itemName = new Translation.Delimited();
        itemName.put(itemStack.getHoverName());

        Optional.ofNullable(itemStack.get(DataComponents.JUKEBOX_PLAYABLE))
                .flatMap(jukeboxPlayable -> jukeboxPlayable.song().unwrapKey())
                .ifPresent(discNumber -> itemName.put("jukebox_song", discNumber));

        Translation.Delimited fullName = new Translation.Delimited(' ');
        if (addCount && itemStack.getCount() != 1) {
            fullName.put(itemStack.getCount());
        }
        fullName.put(itemName);

        Optional.ofNullable(itemStack.get(DataComponents.BLOCK_STATE))
                .map(blockState -> blockState.get(LightBlock.LEVEL))
                .ifPresent(fullName::put);

        if (itemStack.is(Items.TEST_BLOCK)) {
            TestBlockMode mode = Optional.ofNullable(itemStack.get(DataComponents.BLOCK_STATE))
                    .map(blockState -> blockState.get(TestBlock.MODE))
                    .orElse(TestBlockMode.START);
            fullName.put(mode.getDisplayName());
        }

        if (itemStack.has(DataComponents.BUNDLE_CONTENTS)) {
            itemStack.get(DataComponents.BUNDLE_CONTENTS).weight().result().ifPresent(fraction ->
                    fullName.put(fraction.multiplyBy(Fraction.getFraction(64, 1)).getNumerator() + "/64"));
        }

        return fullName;
    }

    private void narrateHand(boolean hasAltDown) {
        LocalPlayer player = Minecraft.getInstance().player;
        assert player != null;
        if (player.isSpectator()) return;

        Translation.Vanilla hand = new Translation.Vanilla(hasAltDown ? "minecraft_access.other.offhand" : "options.mainHand");
        Narratable heldItemName = getItemName(hasAltDown ? player.getOffhandItem() : player.getMainHandItem(), true);

        new Translation.Delimited(Untranslated.FORMATTER.put(": "))
                .put(hand)
                .put(heldItemName)
                .narrate(false);
    }
}
