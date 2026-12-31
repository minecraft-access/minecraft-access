package org.mcaccess.minecraftaccess.utils;

import java.time.Duration;

import lombok.extern.slf4j.Slf4j;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.time.DurationFormatUtils;

import org.mcaccess.minecraftaccess.utils.i18n.Narratable;
import org.mcaccess.minecraftaccess.utils.i18n.Translation;

/**
 * Translate input objects to narration text.
 */
@Slf4j
public final class NarrationUtils {
    private NarrationUtils() {
    }

    public static Narratable narrateRelativePositionOfPlayerAnd(BlockPos blockPos) {
        Translation.Delimited narration = new Translation.Delimited(' ');
        Entity camera = Minecraft.getInstance().getCameraEntity();
        if (camera == null) return narration;

        Vec3 offset = Vec3.atCenterOf(blockPos).subtract(camera.getX(), camera.getEyeY(), camera.getZ());
        Direction forward = camera.getDirection();
        putDistance(narration, offset, forward, "away", "behind");
        putDistance(narration, offset, Direction.UP, "up", "down");
        putDistance(narration, offset, forward.getClockWise(), "right", "left");
        return narration;
    }

    private static void putDistance(Translation.Delimited narration, Vec3 offset, Direction direction, String positive, String negative) {
        int blocks = (int) offset.dot(direction.getUnitVec3());
        if (blocks == 0) return;
        narration.put(new Translation("minecraft_access.util.position_difference")
                .variant(blocks > 0 ? positive : negative)
                .variable("blocks").put(Math.abs(blocks)));
    }

    public static Narratable narrateCoordinatesOf(BlockPos blockPos) {
        return new Translation.Delimited(' ')
                .put(blockPos.getX())
                .put("x")
                .put(blockPos.getY())
                .put("y")
                .put(blockPos.getZ())
                .put("z");
    }

    /**
     * @return {EffectName} {Amplifier} {Duration}
     */
    public static Narratable narrateEffect(MobEffectInstance effect) {
        Translation.Delimited result = new Translation.Delimited(' ')
                .put(new Translation.Vanilla(effect.getDescriptionId()));

        int amplifier = effect.getAmplifier();
        if (amplifier > 1) {
            result.put(amplifier);
        }

        if (effect.isInfiniteDuration()) {
            result.put(new Translation.Vanilla("effect.duration.infinite"));
        } else {
            // StatusEffectInstance#getDuration returns ticks, so we divide by 20 in order to convert to seconds
            // 1 second = 20 ticks
            Duration d = Duration.ofSeconds(effect.getDuration() / 20);
            // Note: In some languages (like Chinese), the formats of duration and instant are different,
            // while the formatting below is based on a clock instant.
            // It's tolerable rather than introducing several time related I18N keys.
            String fmt = d.toHoursPart() == 0 ? "mm':'ss" : "HH':'mm':'ss";
            result.put(DurationFormatUtils.formatDuration(d.toMillis(), fmt));
        }

        return result;
    }
}
