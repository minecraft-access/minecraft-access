package org.mcaccess.minecraftaccess.utils.position;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;

import org.mcaccess.minecraftaccess.utils.NarrationUtils;

/**
 * Functions about getting the camera entity's position, facing direction etc.
 */
public final class PlayerPositionUtils {
    private static final Minecraft CLIENT = Minecraft.getInstance();
    private static final String POSITION_FORMAT = "{x}, {y}, {z}";

    private PlayerPositionUtils() {
    }

    private static Entity getCameraEntity() {
        Entity camera = CLIENT.getCameraEntity();
        if (camera != null) return camera;
        assert CLIENT.player != null;
        return CLIENT.player;
    }

    public static String getNarratableXYZPosition() {
        return POSITION_FORMAT.replace("{x}", getNarratableXPos()).replace("{y}", getNarratableYPos()).replace("{z}", getNarratableZPos());
    }

    public static String getNarratableChunkRelativeXYZPosition() {
        return POSITION_FORMAT.replace("{x}", getNarratableChunkRelativeXPos())
                .replace("{y}", getNarratableChunkRelativeYPos())
                .replace("{z}", getNarratableChunkRelativeZPos());
    }

    public static String getNarratableXPos() {
        return NarrationUtils.narrateNumber(getCameraEntity().position().x) + 'x';
    }

    public static String getNarratableYPos() {
        return NarrationUtils.narrateNumber(getCameraEntity().position().y) + 'y';
    }

    public static String getNarratableZPos() {
        return NarrationUtils.narrateNumber(getCameraEntity().position().z) + 'z';
    }

    public static String getNarratableChunkRelativeXPos() {
        return NarrationUtils.narrateNumber(SectionPos.sectionRelative(getCameraEntity().blockPosition().getX())) + 'x';
    }

    public static String getNarratableChunkRelativeYPos() {
        return NarrationUtils.narrateNumber(SectionPos.sectionRelative(getCameraEntity().blockPosition().getY())) + 'y';
    }

    public static String getNarratableChunkRelativeZPos() {
        return NarrationUtils.narrateNumber(SectionPos.sectionRelative(getCameraEntity().blockPosition().getZ())) + 'z';
    }

    /**
     * @return -90 (head up) ~ 90 (head down)
     */
    public static int getVerticalFacingDirection() {
        return (int) getCameraEntity().getRotationVector().x;
    }

    /**
     * Get the vertical direction in words.
     *
     * @return the vertical direction in words. null on error.
     */
    public static String getVerticalFacingDirectionInWords() {
        int angle = getVerticalFacingDirection();
        if (isBetween(angle, -90, -88)) {
            return I18n.get("minecraft_access.direction.up");
        } else if (isBetween(angle, -87, -3)) {
            return I18n.get("minecraft_access.direction.degrees", NarrationUtils.narrateNumber(-angle)) + ' ' + I18n.get("minecraft_access.direction.up");
        } else if (isBetween(angle, -2, 2)) {
            return I18n.get("minecraft_access.direction.straight");
        } else if (isBetween(angle, 3, 87)) {
            return I18n.get("minecraft_access.direction.degrees", NarrationUtils.narrateNumber(angle)) + ' ' + I18n.get("minecraft_access.direction.down");
        } else if (isBetween(angle, 88, 90)) {
            return I18n.get("minecraft_access.direction.down");
        } else {
            return null;
        }
    }

    public static boolean isBetween(int x, int lower, int upper) {
        return lower <= x && x <= upper;
    }

    public static int getHorizontalFacingDirectionInDegrees() {
        int angle = (int) getCameraEntity().getRotationVector().y;
        return angle % 360;
    }

    public static Orientation getHorizontalFacing() {
        int angle = getHorizontalFacingDirectionInDegrees();
        return Orientation.ofHorizontal(angle);
    }

    public static String getHorizontalFacingDirectionInWords() {
        return I18n.get("minecraft_access.direction." + getHorizontalFacing());
    }
}
