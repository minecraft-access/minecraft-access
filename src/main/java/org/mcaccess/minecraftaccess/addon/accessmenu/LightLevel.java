package org.mcaccess.minecraftaccess.addon.accessmenu;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import org.mcaccess.minecraftaccess.api.AccessMenuFunction;
import org.mcaccess.minecraftaccess.utils.i18n.Translation;

public class LightLevel implements AccessMenuFunction {
    @Override
    public void execute() {
        Entity camera = Minecraft.getInstance().getCameraEntity();
        if (camera == null) return;
        if (Minecraft.getInstance().level == null) return;

        new Translation("minecraft_access.access_menu.light_level")
                .variable("level").put(Minecraft.getInstance().level.getMaxLocalRawBrightness(camera.blockPosition()))
                .narrate(true);
    }
}
