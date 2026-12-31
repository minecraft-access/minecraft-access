package org.mcaccess.minecraftaccess.features.point_of_interest;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.blay09.mods.balm.client.platform.event.callback.ClientLifecycleCallback;
import net.blay09.mods.balm.client.platform.module.BalmClientModule;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.mcaccess.minecraftaccess.ClientConfig;
import org.mcaccess.minecraftaccess.MainClass;
import org.mcaccess.minecraftaccess.utils.condition.Interval;
import org.mcaccess.minecraftaccess.utils.events.ClientPlayingTick;

/**
 * Scans the area for entities, groups them and plays a sound at their location.
 */
@Slf4j
class POIEntities implements BalmClientModule {
    private final Interval interval = Interval.defaultDelay();

    private @Nullable Entity markedEntity = null;

    private final POIGroup<Entity> markedGroup = new POIGroup<>(
            "minecraft_access.point_of_interest.group.marked_entity",
            new POIGroup.Sound(SoundEvents.ITEM_PICKUP, -5.0f),
            e -> markedEntity != null && markedEntity.getClass().isInstance(e)
    );

    private final POIGroup<Entity> otherEntitiesGroup = new POIGroup<>(
            "minecraft_access.point_of_interest.group.other_entities",
            _ -> true
    );

    @SuppressWarnings("unchecked")
    final POIGroup<Entity>[] groups = Stream.of(List.of(markedGroup), BuiltinEntityPOIGroups.ALL, List.of(otherEntitiesGroup))
            .flatMap(Collection::stream).toArray(POIGroup[]::new);

    @Getter
    private List<Entity> lastScanResults = new ArrayList<>();

    POIEntities() {
        interval.setDelay(ClientConfig.getInstance().poiEntities.delay, Interval.Unit.MILLISECOND);
    }

    @Override
    public @NotNull Identifier getId() {
        return Identifier.fromNamespaceAndPath(MainClass.MOD_ID, "poi/entities");
    }

    @Override
    public void initialize() {
        ClientPlayingTick.AFTER.register(this::tick);
        ClientLifecycleCallback.ConnectedToServer.EVENT.register(_ -> {
            markedEntity = null;
            lastScanResults = new ArrayList<>();
        });
    }

    private void tick(Minecraft client, Player player, Level level) {
        Object currentMarkedObject = MainClass.poiManager.poiMarking.getMarkedObject().value;
        if (currentMarkedObject instanceof Entity entity) {
            markedEntity = entity;
        } else {
            markedEntity = null;
        }

        ClientConfig.POIEntities config = ClientConfig.getInstance().poiEntities;
        interval.setDelay(config.delay, Interval.Unit.MILLISECOND);

        if (!config.enabled) return;
        if (!interval.isReady()) return;

        if (client.gui.screen() != null) return; //Prevent running if any screen is opened

        log.trace("POIEntities started");
        scanEntitiesAroundPlayer();
        playerSoundAtFoundPOI(MainClass.poiManager.poiMarking.getMarkedObject().value != null);
        log.trace("POIEntities ended");
    }

    private void scanEntitiesAroundPlayer() {
        // initialize
        List<Entity> currentScanResults = new ArrayList<>();
        for (POIGroup<Entity> group : groups) {
            group.clear();
        }

        Entity camera = Minecraft.getInstance().getCameraEntity();
        if (camera == null) return;
        int range = ClientConfig.getInstance().poiEntities.range;
        AABB scanBox = camera.getBoundingBox().inflate(range, range, range);
        assert Minecraft.getInstance().level != null;
        List<Entity> entities = Minecraft.getInstance().level.getEntities(camera, scanBox);

        for (Entity entity : entities) {
            if (entity == Minecraft.getInstance().player) continue;
            for (POIGroup<Entity> group : groups) {
                if (group.addIfQualified(entity)) {
                    currentScanResults.add(entity);
                    break;
                }
            }
        }

        lastScanResults = currentScanResults;
    }

    private void playerSoundAtFoundPOI(boolean isMarking) {
        ClientConfig.POIEntities config = ClientConfig.getInstance().poiEntities;
        if (config.volume == 0.0f) return;
        Function<Entity, Vec3> mapper = e -> Vec3.atCenterOf(e.blockPosition());
        if (isMarking && ClientConfig.getInstance().poiMarking.suppressOtherWhenEnabled) {
            markedGroup.playSoundForGroupItems(mapper, config.volume);
        } else if (config.playSound) {
            for (POIGroup<Entity> group : groups) {
                group.playSoundForGroupItems(mapper, config.volume);
            }
        }
    }
}
