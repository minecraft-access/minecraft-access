package org.mcaccess.minecraftaccess.addon.accessmenu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.Entity;

import org.mcaccess.minecraftaccess.MainClass;
import org.mcaccess.minecraftaccess.api.AccessMenuFunction;
import org.mcaccess.minecraftaccess.utils.NarrationUtils;

public class LightLevel implements AccessMenuFunction {
    @Override
    public void execute() {
        Entity camera = Minecraft.getInstance().getCameraEntity();
        if (camera == null) return;
        if (Minecraft.getInstance().level == null) return;

        int light = Minecraft.getInstance().level.getMaxLocalRawBrightness(camera.blockPosition());
        MainClass.narrate(I18n.get("minecraft_access.access_menu.light_level", NarrationUtils.narrateNumber(light)), true);
    }
}
