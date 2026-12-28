package org.mcaccess.minecraftaccess.mixin;

import java.util.List;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.suggestion.Suggestion;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.AbstractCommandBlockEditScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import org.mcaccess.minecraftaccess.ClientConfig;
import org.mcaccess.minecraftaccess.MainClass;
import org.mcaccess.minecraftaccess.utils.i18n.Translation;

/**
 * Since text modifying narrations are suppressed in {@link EditBoxMixin},
 * manually narrate (command) suggestions (in {@link AbstractCommandBlockEditScreen} and {@link ChatScreen}).
 */
@Mixin(CommandSuggestions.SuggestionsList.class)
abstract class SuggestionsListMixin {
    @Shadow
    private int lastNarratedEntry;

    @Shadow
    private int current;

    @Shadow
    @Final
    private List<Suggestion> suggestionList;

    @Inject(method = "getNarrationMessage", at = @At("HEAD"), cancellable = true)
    private void simplifySuggestionNarration(CallbackInfoReturnable<Component> cir) {
        lastNarratedEntry = current;
        Suggestion suggestion = suggestionList.get(current);
        Message message = suggestion.getTooltip();

        String format = ClientConfig.getInstance().general.commandSuggestionNarratorFormat;
        Translation.Delimited item = new Translation.Delimited(' ')
                .put(format.formatted(current + 1, suggestionList.size(), suggestion.getText()));

        if (message != null) {
            item.put(message.getString());
        }

        cir.setReturnValue(new Translation("minecraft_access.other.selected")
                .variable("item").put(item)
                .toComponent());
        cir.cancel();
    }

    @Inject(method = "useSuggestion", at = @At("HEAD"))
    private void narrateCompletion(CallbackInfo ci) {
        String selected = suggestionList.get(current).getText();
        MainClass.narrate(selected, true);
    }

    @Inject(
            method = "<init>",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/CommandSuggestions$SuggestionsList;select(I)V")
    )
    private void narrateFirstSuggestionWhenSuggestionsAreShown(CallbackInfo ci) {
        lastNarratedEntry = -1;
    }
}
