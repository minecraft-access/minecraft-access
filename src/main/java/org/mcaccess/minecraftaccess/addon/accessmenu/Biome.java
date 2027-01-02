package org.mcaccess.minecraftaccess.addon.accessmenu;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;

import org.mcaccess.minecraftaccess.ClientConfig;
import org.mcaccess.minecraftaccess.api.AccessMenuFunction;
import org.mcaccess.minecraftaccess.features.BiomeIndicator;
import org.mcaccess.minecraftaccess.utils.i18n.Translation;

public class Biome implements AccessMenuFunction {
    @Override
    public void execute() {
        Holder<?> biome = BiomeIndicator.getCurrentBiome();
        if (biome == null) {
            return;
        }

        new Translation("minecraft_access.biome.current")
                .variant("with_dimension", ClientConfig.getInstance().features.alwaysNarrateDimensionInBiomeIndicator)
                .variable("biome").put("biome", biome)
                .variable("dimension").put("dimension", Minecraft.getInstance().level.dimension())
                .narrate(false);
    }
}
