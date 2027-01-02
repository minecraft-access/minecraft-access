package org.mcaccess.minecraftaccess.addon.worldnarrators;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

import lombok.extern.slf4j.Slf4j;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.panda.Panda;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.GlowLichenBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.entity.ListBackedContainer;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import org.mcaccess.minecraftaccess.ClientConfig;
import org.mcaccess.minecraftaccess.api.WorldNarrator;
import org.mcaccess.minecraftaccess.features.NarrateHeldItem;
import org.mcaccess.minecraftaccess.utils.PlayerUtils;
import org.mcaccess.minecraftaccess.utils.i18n.Narratable;
import org.mcaccess.minecraftaccess.utils.i18n.Translation;
import org.mcaccess.minecraftaccess.utils.i18n.Untranslated;

@Slf4j
public class MinecraftAccess implements WorldNarrator {
    private static final Map<IntegerProperty, Integer> CROP_AGE_PROPERTIES = Map.of(
            BlockStateProperties.AGE_1, 1,
            BlockStateProperties.AGE_2, 2,
            BlockStateProperties.AGE_3, 3,
            BlockStateProperties.AGE_4, 4,
            BlockStateProperties.AGE_5, 5,
            BlockStateProperties.AGE_7, 7,
            BlockStateProperties.AGE_15, 15,
            BlockStateProperties.AGE_25, 25
    );

    @Override
    public @NotNull HitResult rayCast() {
        LocalPlayer player = Minecraft.getInstance().player;
        assert player != null;
        return PlayerUtils.crosshairTarget(Math.min(player.blockInteractionRange(), player.entityInteractionRange()));
    }

    @Override
    public @Nullable String narrate(@NotNull HitResult rayCast) {
        return switch (rayCast()) {
            case BlockHitResult blockHitResult -> {
                Narratable side = ClientConfig.getInstance().narrateCrosshair.narrateBlockFace
                        ? new Translation("minecraft_access.direction").variant(blockHitResult.getDirection().getName())
                        : null;
                yield narrateBlock(blockHitResult.getBlockPos(), side).getString();
            }
            case EntityHitResult entityHitResult -> narrate(entityHitResult.getEntity());
            default -> throw new IllegalStateException("Unexpected value: " + rayCast());
        };
    }

    @Override
    public @NotNull String narrate(@NotNull BlockPos block) {
        return narrateBlock(block, null).getString();
    }

    @Override
    public @NotNull String narrate(@NotNull Entity entity) {
        return narrateEntity(entity).getString();
    }

    private static @NotNull Narratable narrateEntity(Entity entity) {
        // When the entity is named, this value is its custom name,
        // otherwise it is its type.
        Narratable nameOrType = Untranslated.FORMATTER.put(entity.getName());
        Narratable type = entity.hasCustomName() ? new Translation.Vanilla(entity.getType().getDescriptionId()) : nameOrType;

        Narratable variant = getVariantInfo(entity);
        if (variant != null) {
            type = new Translation("minecraft_access.entity.variant")
                    .variable("variant").put(variant)
                    .variable("animal").put(type);
        }

        // Add its type in front of its name if it has been renamed with name tag,
        // so even if there are two different types of entities that named the same name,
        // the mod can make the player tell the difference:
        // "Cat Neko", "Dog Neko"... where "Neko" is the entity's name and "Cat" or "Dog" is its type
        Narratable text = entity.hasCustomName() ? new Translation.Delimited(' ').put(type).put(nameOrType) : type;

        Translation.Delimited equipments = new Translation.Delimited();

        if (ClientConfig.getInstance().narrateCrosshair.narrateAdditionalEntityPoses) {
            String poseName = entity.getPose().getSerializedName().toLowerCase();
            if (!Objects.equals(poseName, "standing") && !Objects.equals(poseName, "sitting")) {
                Translation pose = new Translation("minecraft_access.entity.pose").variant(poseName);
                if (pose.exists()) {
                    text = pose.variable("entity").put(text);
                } else {
                    log.warn("Unhandled pose found: {} for additional pose narration in Narration Utils", poseName);
                }
            }
        }

        boolean entityIsSitting = switch (entity) {
            case Fox fox -> fox.isSitting();
            case Panda panda -> panda.isSitting();
            case Camel camel -> camel.isCamelSitting();
            case TamableAnimal tamableAnimal -> tamableAnimal.isInSittingPose();
            default -> Objects.equals(entity.getPose().getSerializedName().toLowerCase(), "sitting");
        };

        if (entity instanceof TamableAnimal tamableAnimal && tamableAnimal.isTame()) {
            text = new Translation("minecraft_access.entity.state").variant("tamed").variable("entity").put(text);
        }

        if (entityIsSitting) {
            text = new Translation("minecraft_access.entity.pose").variant("sitting").variable("entity").put(text);
        }

        if (entity instanceof Mob mob && mob.isBaby()) {
            text = new Translation("minecraft_access.entity.state").variant("baby").variable("entity").put(text);
        }

        if (entity instanceof Leashable leashable && leashable.isLeashed()) {
            text = new Translation("minecraft_access.entity.state").variant("leashed").variable("entity").put(text);
        }

        text = switch (entity) {
            case Sheep sheep -> getSheepInfo(sheep, text);
            case ZombieVillager zombieVillager when zombieVillager.isConverting() ->
                    new Translation("minecraft_access.entity.state").variant("curing").variable("entity").put(text);
            case Display.ItemDisplay itemDisplay when itemDisplay.itemRenderState() != null -> {
                @SuppressWarnings("DataFlowIssue")
                Narratable itemName = NarrateHeldItem.getItemName(itemDisplay.itemRenderState().itemStack(), true);
                yield new Translation("minecraft_access.entity.display").variant("item").variable("item").put(itemName);
            }
            case Display.TextDisplay textDisplay when textDisplay.textRenderState() != null -> //noinspection DataFlowIssue
                    Untranslated.FORMATTER.put(textDisplay.textRenderState().text());
            case Display.BlockDisplay blockDisplay when blockDisplay.blockRenderState() != null -> {
                @SuppressWarnings("DataFlowIssue")
                Block ghostBlock = blockDisplay.blockRenderState().blockState().getBlock();
                yield new Translation("minecraft_access.entity.display").variant("block").variable("block").put(ghostBlock.getName());
            }
            case ItemFrame frame -> new Translation("minecraft_access.entity.equipped")
                    .variable("entity").put(text)
                    .variable("equipments").put(NarrateHeldItem.getItemName(frame.getItem(), true));
            case ItemEntity item when item.onGround() -> new Translation("minecraft_access.entity.dropped_item")
                    .variable("item").put(NarrateHeldItem.getItemName(item.getItem(), true));
            case AbstractArrow arrow when arrow.pickup == AbstractArrow.Pickup.ALLOWED -> new Translation("minecraft_access.entity.dropped_item")
                    .variable("item").put(NarrateHeldItem.getItemName(arrow.getPickupItemStackOrigin(), true));
            default -> text;
        };

        if (entity instanceof LivingEntity livingEntity) {
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                ItemStack equipment = livingEntity.getItemBySlot(slot);
                if (equipment.isEmpty()) continue;
                equipments.put(equipment.getHoverName());
            }

            DyeColor collarColor = switch (entity) {
                case Cat cat when cat.isTame() -> cat.getCollarColor();
                case Wolf wolf when wolf.isTame() -> wolf.getCollarColor();
                default -> null;
            };
            if (collarColor != null) {
                equipments.put(new Translation("minecraft_access.entity.collar")
                        .variable("color").put(new Translation.Vanilla("color.minecraft." + collarColor.getName())));
            }
        }

        if (!equipments.isEmpty()) {
            text = new Translation("minecraft_access.entity.equipped")
                    .variable("entity").put(text)
                    .variable("equipments").put(equipments);
        }

        return text;
    }

    /**
     * Get variant text of wolf, cat, axolotl.
     */
    private static @Nullable Narratable getVariantInfo(Entity animal) {
        return switch (animal) {
            case Cat cat -> new Translation("minecraft_access.entity.cat.variant")
                    .variant(cat.getVariant().unwrapKey()
                            .map(ResourceKey::identifier)
                            .map(Identifier::toShortLanguageKey)
                            .orElse("other"));
            case Wolf wolf -> new Translation("minecraft_access.entity.wolf.variant")
                    .variant(Optional.ofNullable(wolf.get(DataComponents.WOLF_VARIANT))
                            .flatMap(Holder::unwrapKey)
                            .map(ResourceKey::identifier)
                            .map(Identifier::toShortLanguageKey)
                            .orElse("other"));
            case Axolotl axolotl -> new Translation("minecraft_access.entity.axolotl.variant")
                    .variant(axolotl.getVariant().getName());
            default -> null;
        };
    }

    private static Narratable getSheepInfo(Sheep sheep, Narratable currentQuery) {
        Narratable color = new Translation.Vanilla("color.minecraft." + sheep.getColor().getName());
        Narratable shearable = new Translation("minecraft_access.entity.state")
                .variant(sheep.readyForShearing() ? "shearable" : "sheared")
                .variable("entity").put(currentQuery);
        return new Translation("minecraft_access.entity.variant")
                .variable("variant").put(color)
                .variable("animal").put(shearable);
    }

    /**
     * @param blockPos block position (in the client world)
     * @param side     if side is provided, then the invoker is ReadCrosshair
     */
    private static Narratable narrateBlock(BlockPos blockPos, @Nullable Narratable side) {
        Minecraft client = Minecraft.getInstance();

        assert client.level != null;
        BlockState blockState = client.level.getBlockState(blockPos);
        Block block = blockState.getBlock();
        BlockEntity blockEntity = client.level.getBlockEntity(blockPos);

        if (blockState.is(Blocks.WATER) || blockState.is(Blocks.LAVA)) {
            return narrateFluidBlock(blockPos);
        }

        Translation.Delimited nameAndSide = new Translation.Delimited(' ').put(block.getName());
        if (side != null) {
            nameAndSide.put(side);
        }
        Narratable narration = nameAndSide;

        if (blockEntity != null) {
            if (blockState.is(BlockTags.ALL_SIGNS)) {
                narration = getSignInfo((SignBlockEntity) blockEntity, client.player, narration);
            } else {
                switch (blockEntity) {
                    case BeehiveBlockEntity beehiveBlockEntity -> narration = getBeehiveInfo(beehiveBlockEntity, blockState, narration);
                    case SpawnerBlockEntity spawner -> {
                        Entity entity = spawner.getSpawner().getOrCreateDisplayEntity(client.level, blockPos);
                        narration = new Translation("minecraft_access.block.spawner")
                                .variant("empty", entity == null)
                                .variable("entity").put(entity != null ? Objects.requireNonNull(entity.getDisplayName()) : Component.empty())
                                .variable("block").put(narration);
                    }
                    case CampfireBlockEntity campfire -> narration = getVisibleItems(campfire.getItems(), narration);
                    case ListBackedContainer listBacked -> narration = getVisibleItems(listBacked.getItems(), narration);
                    default -> {
                    }
                }
            }
        }

        narration = getCropsInfo(block, blockState, narration);

        if (block instanceof FarmlandBlock && blockState.getValue(FarmlandBlock.MOISTURE) == FarmlandBlock.MAX_MOISTURE) {
            narration = new Translation("minecraft_access.block.state").variant("wet").variable("block").put(narration);
        } else if (block instanceof EndPortalFrameBlock) {
            if (blockState.getValue(EndPortalFrameBlock.HAS_EYE)) {
                narration = new Translation("minecraft_access.block.end_portal_frame")
                        .variant("filled")
                        .variable("block").put(narration);
            } else {
                narration = new Translation("minecraft_access.block.end_portal_frame")
                        .variant("empty")
                        .variable("block").put(narration);
            }
        }

        narration = getRedstoneRelatedInfo(client.level, blockPos, block, blockState, narration);

        if (client.level.getFluidState(blockPos).is(Fluids.WATER)) {
            narration = new Translation("minecraft_access.block.state").variant("waterlogged")
                    .variable("block").put(narration);
        }

        return narration;
    }

    private static Narratable getSignInfo(SignBlockEntity signEntity, LocalPlayer player, Narratable narration) {
        SignTextSlot slot = signEntity.getSlotPlayerIsFacing(player);

        Translation.Delimited content = new Translation.Delimited();
        signEntity.getText(slot).getMessages(Minecraft.getInstance().isTextFilteringEnabled()).stream()
                .map(Component::getString)
                .map(String::trim)
                .filter(Predicate.not(String::isBlank))
                .forEach(content::put);
        return new Translation("minecraft_access.block.sign.content")
                .variant(slot == SignTextSlot.FRONT ? "front" : "back")
                .variable("sign").put(narration)
                .variable("content").put(content);
    }

    private static Narratable getVisibleItems(List<ItemStack> itemList, Narratable narration) {
        Translation.Delimited items = new Translation.Delimited();
        for (ItemStack item : itemList) {
            if (!item.isEmpty()) {
                items.put(item.getItemName());
            }
        }
        if (!items.isEmpty()) {
            return new Translation("minecraft_access.block.contents")
                    .variable("block").put(narration)
                    .variable("items").put(items);
        }
        return narration;
    }

    private static @NotNull Narratable getRedstoneRelatedInfo(
            ClientLevel world,
            BlockPos blockPos,
            Block block,
            BlockState blockState,
            Narratable currentNarration
    ) {
        boolean isEmittingPower = world.hasSignal(blockPos, Direction.DOWN);
        boolean isReceivingPower = world.hasNeighborSignal(blockPos);

        Narratable narration = switch (block) {
            case PistonBaseBlock _, ObserverBlock _, DispenserBlock _ ->
                    getFacingInfo(blockState.getValue(BlockStateProperties.FACING), currentNarration);
            case HopperBlock _ -> getFacingInfo(blockState.getValue(HopperBlock.FACING), currentNarration);
            case RedstoneWireBlock _ -> getRedstoneWireInfo(blockState, blockPos, currentNarration);
            case ComparatorBlock _ -> new Translation("minecraft_access.block.comparator")
                    .variable("block").put(currentNarration)
                    .variable("direction").put(new Translation("minecraft_access.direction")
                            .variant(blockState.getValue(ComparatorBlock.FACING).getOpposite().getName()))
                    .variable("mode").put(new Translation("minecraft_access.block.comparator.mode")
                            .variant(blockState.getValue(ComparatorBlock.MODE).getSerializedName()));
            case RepeaterBlock _ -> new Translation("minecraft_access.block.repeater")
                    .variable("block").put(currentNarration)
                    .variable("direction").put(new Translation("minecraft_access.direction")
                            .variant(blockState.getValue(RepeaterBlock.FACING).getOpposite().getName()))
                    .variable("delay").put(blockState.getValue(RepeaterBlock.DELAY));
            default -> currentNarration;
        };

        String state = switch (block) {
            case RedstoneWireBlock _ -> null;
            case RepeaterBlock _ -> blockState.getValue(RepeaterBlock.LOCKED) ? "locked" : null;
            case HopperBlock _ -> isReceivingPower ? "locked" : null;
            case ObserverBlock _ -> isEmittingPower ? "powered" : null;
            case GlowLichenBlock _, RedstoneLampBlock _, RedstoneTorchBlock _, LeverBlock _, ButtonBlock _ ->
                    isReceivingPower || isEmittingPower ? "powered" : null;
            case DoorBlock door when door.isOpen(blockState) -> "opened";
            case FenceGateBlock _ when blockState.getValue(FenceGateBlock.OPEN) -> "opened";
            default -> isReceivingPower ? "powered" : null;
        };
        return state == null ? narration : new Translation("minecraft_access.block.state").variant(state).variable("block").put(narration);
    }

    private static Narratable getFacingInfo(Direction facing, Narratable currentNarration) {
        return new Translation("minecraft_access.block.facing")
                .variable("block").put(currentNarration)
                .variable("direction").put(new Translation("minecraft_access.direction").variant(facing.getName()));
    }

    private static @NotNull Narratable getRedstoneWireInfo(BlockState blockState, BlockPos pos, Narratable currentNarration) {
        Narratable narration = currentNarration;
        int powerLevel = blockState.getValue(RedstoneWireBlock.POWER);
        if (powerLevel > 0) {
            narration = new Translation("minecraft_access.block.redstone_wire.power")
                    .variable("block").put(narration)
                    .variable("power").put(powerLevel);
        }

        List<Narratable> connectedDirections = Direction.Plane.HORIZONTAL.stream().map(direction -> {
            Narratable directionName = new Translation("minecraft_access.direction").variant(direction.getName());

            switch (blockState.getValue(RedstoneWireBlock.PROPERTY_BY_DIRECTION.get(direction))) {
                case UP -> {
                    return new Translation.Delimited(' ')
                            .put(directionName)
                            .put(new Translation("minecraft_access.direction").variant("up"));
                }
                case SIDE -> {
                    return directionName;
                }
                default -> {
                    return null;
                }
            }
        }).filter(Objects::nonNull).toList();
        if (connectedDirections.isEmpty()) return narration;

        // Unconnected redstone dust now has all direction block states set to "side" since 20w18a (before 1.16)
        // https://minecraft.wiki/w/Redstone_Dust
        // So here is an additional check to see if the redstone wire is really connected to all directions
        if (connectedDirections.size() == 4) {
            // If two redstone wires are connected, they're at one of three relative positions: [side, side down, side up].
            // Take one sample relative position (x+1) then check if any block at [-1,0,1] height is also redstone wire.
            boolean result = BlockPos.betweenClosedStream(pos.offset(1, -1, 0), pos.offset(1, 1, 0))
                    .anyMatch(blockPos -> {
                        assert Minecraft.getInstance().level != null;
                        return Minecraft.getInstance().level.getBlockState(blockPos).getBlock() instanceof RedstoneWireBlock;
                    });
            // If there's no redstone wire on x+1 side,
            // then current wire is not connected to that side,
            // so it's not connected to all directions.
            if (!result) return narration;
        }

        Translation.Delimited directionsNarration = new Translation.Delimited();
        connectedDirections.forEach(directionsNarration::put);
        return new Translation("minecraft_access.block.redstone_wire.connection")
                .variable("block").put(narration)
                .variable("connections").put(directionsNarration);
    }

    private static @NotNull Narratable getBeehiveInfo(BeehiveBlockEntity blockEntity, BlockState blockState, Narratable currentNarration) {
        Narratable narration = currentNarration;
        boolean isSmoked = blockEntity.isSedated();
        int honeyLevel = blockState.getValue(BeehiveBlock.HONEY_LEVEL);
        Direction facingDirection = blockState.getValue(BeehiveBlock.FACING);

        if (isSmoked) {
            narration = new Translation("minecraft_access.block.state").variant("smoked")
                    .variable("block").put(narration);
        }

        if (honeyLevel > 0) {
            narration = new Translation("minecraft_access.block.beehive.honey_level")
                    .variable("block").put(narration)
                    .variable("level").put(honeyLevel);
        }

        return getFacingInfo(facingDirection, narration);
    }

    private static @NotNull Narratable getCropsInfo(Block block, BlockState blockState, Narratable narration) {
        if (block instanceof CropBlock crop) {
            return addCropGrowth(narration, crop.getAge(blockState), crop.getMaxAge());
        }

        // There are some growable blocks that are not crop blocks like the Torch Flower crop
        if (block instanceof BonemealableBlock || block instanceof VegetationBlock) {
            Optional<Map.Entry<IntegerProperty, Integer>> ageProperty = CROP_AGE_PROPERTIES.entrySet().stream()
                    .filter(entry -> blockState.hasProperty(entry.getKey()))
                    .findFirst();

            if (ageProperty.isPresent()) {
                return addCropGrowth(narration, blockState.getValue(ageProperty.get().getKey()), ageProperty.get().getValue());
            }
        }

        // No growth information found
        return narration;
    }

    private static @NotNull Narratable addCropGrowth(Narratable narration, int age, int maxAge) {
        if (age == maxAge) {
            return new Translation("minecraft_access.block.growth").variant("mature").variable("block").put(narration);
        }
        float growth = (float) age / maxAge;
        return new Translation("minecraft_access.block.growth")
                .variable("block").put(narration)
                .variable("percent").put((int) (growth * 100));
    }

    /**
     * @param pos fluid position (in the client world)
     */
    private static Narratable narrateFluidBlock(BlockPos pos) {
        assert Minecraft.getInstance().level != null;
        FluidState fluidState = Minecraft.getInstance().level.getFluidState(pos);
        Translation.Delimited translatedName = new Translation.Delimited().put("block", fluidState.typeHolder());
        Narratable fluidName = translatedName;
        if (!fluidState.isSource() && !translatedName.isEmpty()) {
            fluidName = new Translation("minecraft_access.block.fluid.flowing").variable("fluid").put(translatedName);
        }
        int level = fluidState.getAmount();
        Translation.Delimited narration = new Translation.Delimited().put(fluidName);
        if (level < 8) {
            narration.put(new Translation("minecraft_access.block.fluid.level").variable("level").put(level));
        }
        return narration;
    }
}
