package net.shirojr.summiters.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.shirojr.summiters.init.SummitersDataComponents;
import net.shirojr.summiters.init.SummitersSounds;
import net.shirojr.summiters.init.SummitersTags;
import net.shirojr.summiters.util.PlayerLookupUtil;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public class ClimbingPickaxeItem extends Item {
    public ClimbingPickaxeItem(Properties properties) {
        super(properties);
    }

    // region getters & setters and utility
    public static Optional<Vec3> getHookPos(ItemStack stack) {
        if (!stack.has(SummitersDataComponents.POS)) return Optional.empty();
        return Optional.of(stack.getOrDefault(SummitersDataComponents.POS, Vec3.ZERO));
    }

    public static void setHookPos(ItemStack stack, @Nullable Vec3 hookPos) {
        if (Objects.equals(hookPos, getHookPos(stack).orElse(null))) return;
        if (hookPos == null) {
            stack.remove(SummitersDataComponents.POS);
            return;
        }
        stack.set(SummitersDataComponents.POS, hookPos);
    }

    public static Optional<Vec3> getValidHookPos(Level level, LivingEntity user, ItemStack stack) {
        BlockHitResult hitResult = clip(level, user, getModifiedMaxHookDistance(stack, user.getRandom()) + 0.01);
        if (hitResult.getType() != HitResult.Type.BLOCK) return Optional.empty();
        Vec3 hitPos = hitResult.getLocation();
        BlockState blockState = level.getBlockState(hitResult.getBlockPos());
        if (!blockState.is(SummitersTags.BlockTags.ALLOWS_CLIMBING)) return Optional.empty();
        return Optional.of(hitPos);
    }

    public static int getEarlyReleasePunishmentTicks(ItemStack stack) {
        return Math.max(0, stack.getOrDefault(SummitersDataComponents.PUNISHMENT_TICKS, 0));
    }

    public static int getUsageTicks(ItemStack stack) {
        return stack.getOrDefault(SummitersDataComponents.USAGE_TICKS, -1);
    }

    public static void setUsageTicks(ItemStack stack, int ticks) {
        if (ticks == getUsageTicks(stack)) return;
        if (ticks < 0) {
            stack.remove(SummitersDataComponents.USAGE_TICKS);
            return;
        }
        stack.set(SummitersDataComponents.USAGE_TICKS, Math.clamp(ticks, -1, getMaxUsageTicks(stack)));
    }

    public static int getMaxUsageTicks(ItemStack stack) {
        return stack.getOrDefault(SummitersDataComponents.MAX_USAGE_TICKS, -1);
    }

    @Override
    public int getUseDuration(ItemStack itemStack, LivingEntity user) {
        return itemStack.getOrDefault(SummitersDataComponents.MAX_USAGE_TICKS, 0);
    }

    public static double getMaxHookDistance(ItemStack stack) {
        return stack.getOrDefault(SummitersDataComponents.MAX_RADIUS, -1.0);
    }

    public static double getModifiedMaxHookDistance(ItemStack stack, RandomSource random) {
        double maxHookDistance = getMaxHookDistance(stack);
        if (getAlpinistLaunchVelocity(stack, random) > 0) maxHookDistance += 0.5;
        return maxHookDistance;
    }

    public static double getHookDistance(ItemStack stack) {
        return stack.getOrDefault(SummitersDataComponents.RADIUS, -1.0);
    }

    public static void setHookDistance(ItemStack stack, double distance) {
        if (getHookDistance(stack) == distance) return;
        if (distance <= 0) {
            stack.remove(SummitersDataComponents.RADIUS);
            return;
        }
        stack.set(SummitersDataComponents.RADIUS, distance);
    }

    @SuppressWarnings("unused")
    public static int getItemDamagePerUse(ItemStack stack) {
        return 1;
    }

    public static boolean hasClimbNbtData(ItemStack stack) {
        return stack.has(SummitersDataComponents.POS) || stack.has(SummitersDataComponents.USAGE_TICKS) || stack.has(SummitersDataComponents.RADIUS);
    }

    public static void clearClimbData(ItemStack stack) {
        if (!hasClimbNbtData(stack)) return;
        setUsageTicks(stack, 0);
        setHookDistance(stack, 0);
        setHookPos(stack, null);
    }
    // endregion

    // region utility
    private static boolean isHookObstructed(Level level, LivingEntity user, Vec3 hookPos, Vec3 fromEyePos) {
        BlockHitResult hitResult = level.clip(new ClipContext(fromEyePos, hookPos, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, user));
        return hitResult.getType() == HitResult.Type.BLOCK && hitResult.getLocation().distanceToSqr(hookPos) > 0.01;
    }

    private static BlockHitResult clip(Level level, LivingEntity entity, double distance) {
        Vec3 start = entity.getEyePosition();
        Vec3 end = start.add(entity.getViewVector(1f).scale(distance));
        ClipContext clipContext = new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, entity);
        return level.clip(clipContext);
    }

    private static float getEffectiveEnchantmentValue(ItemStack stack, DataComponentType<EnchantmentValueEffect> type, RandomSource random) {
        float value = 0;
        for (var entry : stack.getEnchantments().entrySet()) {
            EnchantmentValueEffect effect = entry.getKey().value().effects().get(type);
            if (effect != null) {
                value = effect.process(entry.getIntValue(), random, value);
            }
        }
        return value;
    }

    private static float getAlpinistLaunchVelocity(ItemStack stack, RandomSource random) {
        return getEffectiveEnchantmentValue(stack, SummitersDataComponents.ALPINE, random);
    }

    public static double getNormalizedSoaringStrength(ItemStack stack, RandomSource random) {
        return Math.clamp(getEffectiveEnchantmentValue(stack, SummitersDataComponents.SOAR, random), 0f, 1f);
    }

    public static void playBlockBreakSound(ServerLevel level, BlockPos pos, float volume, float pitch) {
        BlockState state = level.getBlockState(pos);
        Optional<Holder<BlockSoundSet>> blockSoundSetHolder = state.getSoundsAsHolder(level);
        BlockSoundSet blockSoundSet = blockSoundSetHolder.map(Holder::value).orElse(BlockSoundSet.EMPTY);
        Optional<Holder<SoundEvent>> soundHolder = blockSoundSet.breakSound();
        soundHolder.ifPresent(soundEventHolder ->
                level.playSound(null, pos, soundEventHolder, SoundSource.BLOCKS, volume, pitch)
        );
    }

    private static void applyMovement(LivingEntity entity, Consumer<LivingEntity> velocityChanger, boolean resetFall) {
        if (entity.level().isClientSide()) return;
        velocityChanger.accept(entity);
        entity.needsSync = true;
        if (resetFall) {
            entity.resetFallDistance();
        }
        ClientboundSetEntityMotionPacket packet = new ClientboundSetEntityMotionPacket(entity);
        PlayerLookupUtil.trackingAndSelf(entity).forEach(target -> target.connection.send(packet));
    }

    private void unhook(ItemStack stack, Level level, LivingEntity user, int remainingTime) {
        double maxDistance = getModifiedMaxHookDistance(stack, user.getRandom());
        BlockHitResult hitResult = clip(level, user, maxDistance);
        if (level instanceof ServerLevel serverLevel) {
            double scaledDamping = Math.lerp(0.3, 1, getNormalizedSoaringStrength(stack, user.getRandom()));
            if (user instanceof ServerPlayer player) {
                float alpinistLaunchVelocity = getAlpinistLaunchVelocity(stack, user.getRandom());
                if (alpinistLaunchVelocity > 0) {
                    player.fallDistance = 0;
                    if (!player.isSteppingCarefully()) {
                        applyMovement(player, entity -> entity.setDeltaMovement(0, alpinistLaunchVelocity, 0), false);
                    }
                } else {
                    applyMovement(user, entity -> entity.setDeltaMovement(user.getDeltaMovement().scale(scaledDamping)), false);
                }
            }
            Optional<Vec3> hookPos = getHookPos(stack);
            hookPos.ifPresent(pos -> {
                Vec3 shift = pos.subtract(user.getEyePosition()).normalize().scale(0.001);
                serverLevel.playSound(null, BlockPos.containing(pos.add(shift)), SummitersSounds.METAL_RELEASE, SoundSource.BLOCKS, 1f, 1f);
                playBlockBreakSound(serverLevel, BlockPos.containing(hookPos.get()), 1f, 1f);
            });
        }
        setHookPos(stack, null);
        setHookDistance(stack, -1);
        setUsageTicks(stack, 0);

        createParticles(level, hitResult);

        user.stopUsingItem();
        if (user instanceof Player player) {
            int cooldown = 2;
            if (remainingTime <= 1) {
                cooldown = this.getUseDuration(stack, user) / 2;
            } else if (remainingTime > this.getUseDuration(stack, user) - getEarlyReleasePunishmentTicks(stack)) {
                cooldown = remainingTime / 4;
            }
            player.getCooldowns().addCooldown(stack, cooldown);
        }
        stack.hurtAndBreak(getItemDamagePerUse(stack), user, user.getUsedItemHand().asEquipmentSlot());
    }
    // endregion

    // region logic
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hitResult = clip(level, player, getModifiedMaxHookDistance(stack, player.getRandom()));
        if (player.isPassenger()) {
            return super.use(level, player, hand);
        }
        if (hitResult.getType() != HitResult.Type.BLOCK) return super.use(level, player, hand);
        BlockState state = level.getBlockState(hitResult.getBlockPos());
        if (!state.is(SummitersTags.BlockTags.ALLOWS_CLIMBING)) {
            return super.use(level, player, hand);
        }
        if (getNormalizedSoaringStrength(stack, level.getRandom()) <= 0 && player.isFallFlying()) {
            return super.use(level, player, hand);
        }
        if (!stack.has(SummitersDataComponents.USAGE_TICKS)) {
            return super.use(level, player, hand);
        }
        if (getUsageTicks(stack) > 0) {
            player.sendOverlayMessage(Component.translatable("error.summiters.on_cooldown"));
            return super.use(level, player, hand);
        }
        Optional<Vec3> validHookPos = getValidHookPos(level, player, stack);
        if (validHookPos.isEmpty()) return super.use(level, player, hand);

        setHookPos(stack, validHookPos.get());
        setHookDistance(stack, validHookPos.get().distanceTo(player.getEyePosition()));

        createParticles(level, hitResult);

        if (player instanceof ServerPlayer serverPlayer) {
            Optional<Holder<BlockSoundSet>> blockSoundSetHolder = state.getSoundsAsHolder(level);
            BlockSoundSet blockSoundSet = blockSoundSetHolder.map(Holder::value).orElse(BlockSoundSet.EMPTY);
            Optional<Holder<SoundEvent>> soundHolder = blockSoundSet.breakSound();
            soundHolder.ifPresent(soundEventHolder ->
                    serverPlayer.level().playSound(
                            null,
                            BlockPos.containing(validHookPos.get()),
                            soundEventHolder,
                            SoundSource.BLOCKS,
                            1f, 1f
                    )
            );

            applyMovement(player, entity -> entity.setDeltaMovement(0, 0, 0), false);
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack itemStack, int ticksRemaining) {
        super.onUseTick(level, livingEntity, itemStack, ticksRemaining);
        Optional<Vec3> optHookPos = getHookPos(itemStack);
        double hookDistance = getHookDistance(itemStack);
        double maxHookDistance = getModifiedMaxHookDistance(itemStack, livingEntity.getRandom());

        if (optHookPos.isEmpty() || hookDistance <= 0 || maxHookDistance <= 0) {
            livingEntity.stopUsingItem();
            return;
        }
        //TODO: Climbing Prevention zone

        Vec3 hookPos = optHookPos.get();
        Vec3 oldPos = livingEntity.position();
        Vec3 lookAngle = livingEntity.getLookAngle();
        Vec3 newEyePos = hookPos.subtract(lookAngle.scale(hookDistance));
        Vec3 newPos = newEyePos.subtract(0, livingEntity.getEyeHeight(), 0);
        Vec3 velocity = newPos.subtract(oldPos);

        double limit = maxHookDistance + 0.5f;
        if (livingEntity.getEyePosition().distanceToSqr(hookPos) > limit * limit) {
            livingEntity.releaseUsingItem();
            return;
        }
        boolean hasAlpinist = getAlpinistLaunchVelocity(itemStack, livingEntity.getRandom()) > 0;

        if (!hasAlpinist && isHookObstructed(level, livingEntity, hookPos, newEyePos)) {
            livingEntity.releaseUsingItem();
            return;
        }

        if (level instanceof ServerLevel) {
            setUsageTicks(itemStack, this.getUseDuration(itemStack, livingEntity) - ticksRemaining);
            applyMovement(livingEntity, entity -> {
                if (hasAlpinist) entity.setDeltaMovement(Vec3.ZERO);
                else entity.setDeltaMovement(velocity);
            }, true);
        }
    }

    @Override
    public void inventoryTick(ItemStack itemStack, ServerLevel level, Entity owner, @org.jspecify.annotations.Nullable EquipmentSlot slot) {
        super.inventoryTick(itemStack, level, owner, slot);
        if (owner instanceof LivingEntity living && living.getUseItem() == itemStack) return;
        clearClimbData(itemStack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack itemStack, Level level, LivingEntity entity) {
        unhook(itemStack, level, entity, 0);
        return super.finishUsingItem(itemStack, level, entity);
    }

    @Override
    public boolean releaseUsing(ItemStack itemStack, Level level, LivingEntity user, int remainingTime) {
        unhook(itemStack, level, user, remainingTime);
        return super.releaseUsing(itemStack, level, user, remainingTime);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getUsageTicks(stack) > 0;
    }

    @Override
    public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
        List<DataComponentType<?>> ignored = List.of(SummitersDataComponents.POS, SummitersDataComponents.RADIUS, SummitersDataComponents.USAGE_TICKS);
        DataComponentMap oldComponents = oldStack.getComponents();
        DataComponentMap newComponents = newStack.getComponents();
        for (DataComponentType<?> entry : oldComponents.keySet()) {
            if (ignored.contains(entry)) continue;
            if (!Objects.equals(oldComponents.get(entry), newComponents.get(entry))) {
                return true;
            }
        }

        for (DataComponentType<?> entry : newComponents.keySet()) {
            if (ignored.contains(entry)) continue;
            if (!Objects.equals(oldComponents.get(entry), newComponents.get(entry))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        int hookedDuration = getUsageTicks(stack);
        if (hookedDuration <= 0) {
            return super.getBarColor(stack);
        }
        float hue = hookedDuration < getEarlyReleasePunishmentTicks(stack) ? 0 : 0.3f;
        return Mth.hsvToRgb(hue, 1f, 1f);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int maxUseTime = getMaxUsageTicks(stack);
        int hookedDuration = getUsageTicks(stack);
        if (hookedDuration <= 0) {
            return super.getBarWidth(stack);
        }
        float normalized = Math.clamp(((float) hookedDuration) / maxUseTime, 0f, 1f);
        return Math.round(normalized * 13);
    }

    @Override
    public float getDestroySpeed(ItemStack itemStack, BlockState state) {
        float original = super.getDestroySpeed(itemStack, state);
        return original <= 1f ? original : original * 0.5f;
    }

/*    @Override
    public boolean useOnRelease(ItemStack itemStack) {
        return true;
    }*/

    private static void createParticles(Level level, @Nullable BlockHitResult hitResult) {
        if (hitResult == null || !level.isClientSide() || hitResult.getType() != HitResult.Type.BLOCK) return;
        RandomSource random = level.getRandom();
        BlockState state = level.getBlockState(hitResult.getBlockPos());
        Vec3 spawnPos = hitResult.getLocation();
        Direction direction = hitResult.getDirection();
        Vec3i directionVec = direction.getUnitVec3i();
        double sprayDirectionMultiplier = 0.5;
        int rolls = random.nextInt(40) + 20;
        for (int i = 0; i < rolls; i++) {
            level.addParticle(
                    new BlockParticleOption(ParticleTypes.BLOCK, state),
                    spawnPos.x, spawnPos.y, spawnPos.z,
                    directionVec.getX() * sprayDirectionMultiplier,
                    directionVec.getY() * sprayDirectionMultiplier,
                    directionVec.getZ() * sprayDirectionMultiplier
            );
        }
    }
    // endregion
}
