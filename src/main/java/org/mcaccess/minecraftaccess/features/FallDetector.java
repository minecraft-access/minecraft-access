package org.mcaccess.minecraftaccess.features;

import java.time.Clock;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

import lombok.extern.slf4j.Slf4j;
import net.blay09.mods.balm.client.platform.module.BalmClientModule;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import org.mcaccess.minecraftaccess.ClientConfig;
import org.mcaccess.minecraftaccess.MainClass;
import org.mcaccess.minecraftaccess.utils.events.ClientPlayingTick;

@Slf4j
public class FallDetector implements BalmClientModule {
    private final Clock clock;
    private long previousTimeInMillis;
    private int count;

    public FallDetector() {
        clock = Clock.systemDefaultZone();
        previousTimeInMillis = clock.millis();
    }

    @Override
    public @NotNull Identifier getId() {
        return Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "fall_detector");
    }

    @Override
    public void initialize() {
        ClientPlayingTick.AFTER.register(this::tick);
    }

    private void tick(Minecraft client, Player player, Level level) {
        ClientConfig.FallDetector config = ClientConfig.getInstance().fallDetector;
        if (!config.enabled) return;

        if (client.gui.screen() != null) return;
        Entity camera = client.getCameraEntity();
        if (camera == null) return;
        if (!camera.onGround()) return;
        if (camera.isUnderWater()) return;
        if (camera.isSwimming()) return;
        if (camera.isVisuallySwimming()) return;

        long currentTimeInMillis = clock.millis();
        if (currentTimeInMillis - previousTimeInMillis < config.delay) return;
        previousTimeInMillis = currentTimeInMillis;

        log.trace("Searching for fall in nearby area...");
        searchNearbyPositions(camera.blockPosition());
        log.trace("Searching ended");
    }

    private void searchNearbyPositions(BlockPos center) {

        Queue<BlockPos> toSearch = new LinkedList<>();
        Set<BlockPos> searched = new HashSet<>();
        int[] dirX = new int[]{-1, 0, 1, 0};
        int[] dirZ = new int[]{0, 1, 0, -1};
        count = 0;

        toSearch.add(center);
        searched.add(center);

        while (!toSearch.isEmpty()) {
            BlockPos item = toSearch.poll();
            playOnFall(item);

            for (int i = 0; i < 4; i++) {
                BlockPos dir = new BlockPos(item.getX() + dirX[i], item.getY(), item.getZ() + dirZ[i]);

                if (isValid(dir, center, searched)) {
                    toSearch.add(dir);
                    searched.add(dir);
                }
            }
        }
    }

    private boolean isValid(BlockPos dir, BlockPos center, Set<BlockPos> searched) {
        int range = ClientConfig.getInstance().fallDetector.range;
        if (Math.abs(dir.getX() - center.getX()) > range) {
            return false;
        }

        if (Math.abs(dir.getZ() - center.getZ()) > range) {
            return false;
        }

        //noinspection RedundantIfStatement
        if (searched.contains(dir)) {
            return false;
        }

        return true;
    }

    private void playOnFall(BlockPos toCheck) {
        assert Minecraft.getInstance().level != null;
        if (!Minecraft.getInstance().level.getBlockState(toCheck).isAir()) return;

        ClientConfig.FallDetector config = ClientConfig.getInstance().fallDetector;
        if (getDepth(toCheck, config.depth) < config.depth) return;

        ++count;
        log.debug("{}) Found qualified fall position: x:{} y:{} z:{}", count, toCheck.getX(), toCheck.getY(), toCheck.getZ());
        Minecraft.getInstance().level.playLocalSound(toCheck, SoundEvents.ANVIL.hitSound().orElseThrow(), SoundSource.BLOCKS, config.volume, 1.0f, true);
    }

    private int getDepth(BlockPos blockPos, int maxDepth) {
        if (maxDepth <= 0) {
            return 0;
        }

        assert Minecraft.getInstance().level != null;
        if (!(Minecraft.getInstance().level.getBlockState(blockPos).isAir())) return 0;

        return 1 + getDepth(blockPos.below(), maxDepth - 1);
    }
}
