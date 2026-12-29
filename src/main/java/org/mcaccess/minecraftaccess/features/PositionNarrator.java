package org.mcaccess.minecraftaccess.features;

import com.mojang.blaze3d.platform.InputConstants;
import net.blay09.mods.balm.client.platform.module.BalmClientModule;
import net.blay09.mods.kuma.api.InputBinding;
import net.blay09.mods.kuma.api.KeyModifier;
import net.blay09.mods.kuma.api.KeyModifiers;
import net.blay09.mods.kuma.api.Kuma;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

import org.mcaccess.minecraftaccess.MainClass;
import org.mcaccess.minecraftaccess.utils.KeyMappingCategories;
import org.mcaccess.minecraftaccess.utils.position.PlayerPositionUtils;

/**
 * Adds key bindings to narrate the player's position.<br><br>
 * Keybindings and combinations:<br>
 * 1. Narrate Player Position Key (default: V) = Narrates the player's x y and z position.<br>
 * 2. Left Alt + X = Narrates only the x position.<br>
 * 3. Left Alt + C = Narrates only the y position.<br>
 * 4. Left Alt + Z = Narrates only the z position.<br>
 * Holding Control with any of these keys gives the chunk-relative version.<br>
 */
public class PositionNarrator implements BalmClientModule {
    @Override
    public @NotNull Identifier getId() {
        return Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "position_narrator");
    }

    @Override
    public void initialize() {
        // narrate position
        Kuma.createKeyMapping(Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "player_position.narrate_player_position"))
                .withDefault(InputBinding.key(InputConstants.KEY_V))
                .overrideCategory(KeyMappingCategories.PLAYER_POSITION)
                .handleWorldInput(_ -> {
                    MainClass.narrate(PlayerPositionUtils.getNarratableXYZPosition(), true);
                    return true;
                })
                .build();

        Kuma.createKeyMapping(Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "player_position.narrate_chunk_relative_player_position"))
                .withDefault(InputBinding.key(InputConstants.KEY_V, KeyModifiers.of(KeyModifier.CONTROL)))
                .overrideCategory(KeyMappingCategories.PLAYER_POSITION)
                .handleWorldInput(_ -> {
                    MainClass.narrate(PlayerPositionUtils.getNarratableChunkRelativeXYZPosition(), true);
                    return true;
                })
                .build();

        // x coordinate
        Kuma.createKeyMapping(Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "player_position.narrate_coordinate/x"))
                .withDefault(InputBinding.key(InputConstants.KEY_X, KeyModifiers.of(KeyModifier.ALT)))
                .overrideCategory(KeyMappingCategories.PLAYER_POSITION)
                .handleWorldInput(_ -> {
                    MainClass.narrate(PlayerPositionUtils.getNarratableXPos(), true);
                    return true;
                })
                .build();

        Kuma.createKeyMapping(Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "player_position.narrate_chunk_relative_coordinate/x"))
                .withDefault(InputBinding.key(InputConstants.KEY_X, KeyModifiers.of(KeyModifier.CONTROL, KeyModifier.ALT)))
                .overrideCategory(KeyMappingCategories.PLAYER_POSITION)
                .handleWorldInput(_ -> {
                    MainClass.narrate(PlayerPositionUtils.getNarratableChunkRelativeXPos(), true);
                    return true;
                })
                .build();

        // y coordinate
        Kuma.createKeyMapping(Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "player_position.narrate_coordinate/y"))
                .withDefault(InputBinding.key(InputConstants.KEY_C, KeyModifiers.of(KeyModifier.ALT)))
                .overrideCategory(KeyMappingCategories.PLAYER_POSITION)
                .handleWorldInput(_ -> {
                    MainClass.narrate(PlayerPositionUtils.getNarratableYPos(), true);
                    return true;
                })
                .build();

        Kuma.createKeyMapping(Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "player_position.narrate_chunk_relative_coordinate/y"))
                .withDefault(InputBinding.key(InputConstants.KEY_C, KeyModifiers.of(KeyModifier.CONTROL, KeyModifier.ALT)))
                .overrideCategory(KeyMappingCategories.PLAYER_POSITION)
                .handleWorldInput(_ -> {
                    MainClass.narrate(PlayerPositionUtils.getNarratableChunkRelativeYPos(), true);
                    return true;
                })
                .build();

        // z coordinate
        Kuma.createKeyMapping(Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "player_position.narrate_coordinate/z"))
                .withDefault(InputBinding.key(InputConstants.KEY_Z, KeyModifiers.of(KeyModifier.ALT)))
                .overrideCategory(KeyMappingCategories.PLAYER_POSITION)
                .handleWorldInput(_ -> {
                    MainClass.narrate(PlayerPositionUtils.getNarratableZPos(), true);
                    return true;
                })
                .build();

        Kuma.createKeyMapping(Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "player_position.narrate_chunk_relative_coordinate/z"))
                .withDefault(InputBinding.key(InputConstants.KEY_Z, KeyModifiers.of(KeyModifier.CONTROL, KeyModifier.ALT)))
                .overrideCategory(KeyMappingCategories.PLAYER_POSITION)
                .handleWorldInput(_ -> {
                    MainClass.narrate(PlayerPositionUtils.getNarratableChunkRelativeZPos(), true);
                    return true;
                })
                .build();
    }
}
