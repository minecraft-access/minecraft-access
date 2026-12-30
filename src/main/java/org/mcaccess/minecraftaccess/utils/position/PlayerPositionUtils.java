package org.mcaccess.minecraftaccess.utils.position;

import net.minecraft.client.Minecraft;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;

import org.mcaccess.minecraftaccess.utils.NarrationUtils;
import org.mcaccess.minecraftaccess.utils.i18n.Translation;
import org.mcaccess.minecraftaccess.utils.i18n.Untranslated;

/**
 * Functions about getting the camera entity's position, facing direction etc.
 */
public final class PlayerPositionUtils {
    private static final Minecraft CLIENT = Minecraft.getInstance();

    private PlayerPositionUtils() {
    }

    private static Entity getCameraEntity() {
        Entity camera = CLIENT.getCameraEntity();
        if (camera != null) return camera;
        assert CLIENT.player != null;
        return CLIENT.player;
    }

    public static Translation.Delimited getNarratableXYZPosition() {
        return new Translation.Delimited()
                .put(getNarratableXPos())
                .put(getNarratableYPos())
                .put(getNarratableZPos());
    }

    public static Translation.Delimited getNarratableXPos() {
        return new Translation.Delimited(Untranslated.FORMATTER.put(""))
                .put(getCameraEntity().position().x)
                .put("x");
    }

    public static Translation.Delimited getNarratableYPos() {
        return new Translation.Delimited(Untranslated.FORMATTER.put(""))
                .put(getCameraEntity().position().y)
                .put("y");
    }

    public static Translation.Delimited getNarratableZPos() {
        return new Translation.Delimited(Untranslated.FORMATTER.put(""))
                .put(getCameraEntity().position().z)
                .put("z");
    }

    public static Translation.Delimited getNarratableChunkRelativeXYZPosition() {
        return new Translation.Delimited()
                .put(getNarratableChunkRelativeXPos())
                .put(getNarratableChunkRelativeYPos())
                .put(getNarratableChunkRelativeZPos());
    }

    public static Translation.Delimited getNarratableChunkRelativeXPos() {
        return new Translation.Delimited(Untranslated.FORMATTER.put(""))
                .put(SectionPos.sectionRelative(getCameraEntity().blockPosition().getX()))
                .put("x");
    }

    public static Translation.Delimited getNarratableChunkRelativeYPos() {
        return new Translation.Delimited(Untranslated.FORMATTER.put(""))
                .put(SectionPos.sectionRelative(getCameraEntity().blockPosition().getY()))
                .put("y");
    }

    public static Translation.Delimited getNarratableChunkRelativeZPos() {
        return new Translation.Delimited(Untranslated.FORMATTER.put(""))
                .put(SectionPos.sectionRelative(getCameraEntity().blockPosition().getZ()))
                .put("z");
    }

    public static Translation getVerticalFacingDirectionInWords() {
        int angle = Math.round(getCameraEntity().getRotationVector().x);
        if (Math.abs(angle) >= 88) {
            return new Translation("minecraft_access.direction").variant(angle > 0 ? "down" : "up");
        } else if (Math.abs(angle) >= 3) {
            return new Translation("minecraft_access.direction.degrees")
                    .variable("degrees").put(Math.abs(angle))
                    .variable("direction").put(new Translation("minecraft_access.direction").variant(angle > 0 ? "down" : "up"));
        } else {
            return new Translation("minecraft_access.direction").variant("straight");
        }
    }

    public static Orientation getHorizontalFacing() {
        return Orientation.ofHorizontal((int) getCameraEntity().getRotationVector().y % 360);
    }

    public static Translation.Unmodifiable getHorizontalFacingDirectionInWords() {
        return new Translation("minecraft_access.direction")
                .variant(getHorizontalFacing().toString())
                .unmodifiableView();
    }
}
