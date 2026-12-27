package net.shirojr.summiters.item;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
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
import org.jetbrains.annotations.Nullable;
import org.joml.Math;

import java.util.Optional;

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
        if (hookPos == null) {
            stack.remove(SummitersDataComponents.POS);
            return;
        }
        stack.set(SummitersDataComponents.POS, hookPos);
    }

    public static Optional<Vec3> getValidHookPos(Level level, LivingEntity user, ItemStack stack) {
        BlockHitResult hitResult = clip(level, user, getModifiedMaxHookDistance(stack) + 0.01);
        if (hitResult.getType() != HitResult.Type.BLOCK) return Optional.empty();
        Vec3 hitPos = hitResult.getLocation();
        BlockState blockState = level.getBlockState(BlockPos.containing(hitPos));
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

    public static double getModifiedMaxHookDistance(ItemStack stack) {
        double maxHookDistance = getMaxHookDistance(stack);
        //TODO: enchantments
        return maxHookDistance;
    }

    public static double getHookDistance(ItemStack stack) {
        return stack.getOrDefault(SummitersDataComponents.RADIUS, -1.0);
    }

    public static void setHookDistance(ItemStack stack, double distance) {
        double maxDistance = getModifiedMaxHookDistance(stack);
        if (distance <= 0 || maxDistance <= 0) {
            stack.remove(SummitersDataComponents.RADIUS);
            return;
        }
        stack.set(SummitersDataComponents.RADIUS, Math.min(distance, maxDistance));
    }

    public static int getItemDamagePerUse(ItemStack stack) {
        return 1;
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

    public static int getAlpinistEnchantmentLevel(ItemStack stack) {
        //TODO: add enchantments
        return 0;
    }

    public static double getNormalizedSoaringEnchantmentLevel(ItemStack stack) {
        //TODO: add enchantments
        return 0;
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
    // endregion

    // region logic
    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockState state = context.getClickedBlockState();
        if (!state.is(SummitersTags.BlockTags.ALLOWS_CLIMBING)) {
            return super.useOn(context);
        }
        ItemStack stack = context.getItemInHand();
        if (!stack.has(SummitersDataComponents.USAGE_TICKS)) {
            return super.useOn(context);
        }
        Player player = context.getPlayer();
        if (getUsageTicks(stack) <= 0 || player == null) {
            if (player != null) {
                player.sendOverlayMessage(Component.translatable("error.summiters.on_cooldown"));
            }
            return super.useOn(context);
        }
        Level level = context.getLevel();
        Optional<Vec3> validHookPos = getValidHookPos(level, player, stack);
        if (validHookPos.isEmpty()) return super.useOn(context);

        setHookPos(stack, validHookPos.get());
        setHookDistance(stack, validHookPos.get().distanceTo(player.getEyePosition()));
        //TODO: particles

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

            serverPlayer.syncVelocity = true;
            serverPlayer.fallDistance = 0;
            for (ServerPlayer target : PlayerLookup.tracking(serverPlayer)) {
                //TODO: send movement update packet?
            }
        }
        return super.useOn(context);
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack itemStack, int ticksRemaining) {
        super.onUseTick(level, livingEntity, itemStack, ticksRemaining);
        Optional<Vec3> optHookPos = getHookPos(itemStack);
        double hookDistance = getHookDistance(itemStack);
        double maxHookDistance = getModifiedMaxHookDistance(itemStack);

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

        boolean outOfRange = newEyePos.distanceToSqr(hookPos) > maxHookDistance * maxHookDistance;
        if (outOfRange) {
            livingEntity.stopUsingItem();
            return;
        }
        if (isHookObstructed(level, livingEntity, hookPos, newEyePos) && getAlpinistEnchantmentLevel(itemStack) <= 0) {
            livingEntity.stopUsingItem();
            return;
        }

        if (livingEntity instanceof ServerPlayer serverPlayer) {
            setUsageTicks(itemStack, this.getUseDuration(itemStack, livingEntity) - ticksRemaining);
            if (getAlpinistEnchantmentLevel(itemStack) <= 0) {
                serverPlayer.setDeltaMovement(velocity); //FIXME: is this velocity change?
                for (ServerPlayer target : PlayerLookup.tracking(serverPlayer)) {
                    //TODO: sync velocity changes
                    //target.connection.send();
                }
            }
        }
    }

    @Override
    public boolean releaseUsing(ItemStack itemStack, Level level, LivingEntity entity, int remainingTime) {
        double maxDistance = getModifiedMaxHookDistance(itemStack);
        BlockHitResult hitResult = clip(level, entity, maxDistance);
        if (level instanceof ServerLevel serverLevel) {
            getHookPos(itemStack).ifPresent(pos -> {
                serverLevel.playSound(null, pos.x, pos.y, pos.z, SummitersSounds.METAL_RELEASE, SoundSource.BLOCKS, 1f, 1f);
                playBlockBreakSound(serverLevel, hitResult.getBlockPos(), 1f, 1f);
            });
        }
        setHookPos(itemStack, null);
        setHookDistance(itemStack, -1);
        setUsageTicks(itemStack, -1);
        itemStack.hurtAndBreak(getItemDamagePerUse(itemStack), entity, entity.getUsedItemHand().asEquipmentSlot());

        //TODO: particles

        if (level instanceof ServerLevel) {
            double scaledDamping = Math.lerp(getNormalizedSoaringEnchantmentLevel(itemStack), 0.3, 1);
            //TODO: velocity syncing

            // handleVelocityModification(user, entity -> entity.setVelocity(user.getVelocity().multiply(scaledDamping)), false);
        }

        int alpinistLevel = getAlpinistEnchantmentLevel(itemStack);
        if (alpinistLevel > 0 && entity instanceof ServerPlayer player) {
            player.fallDistance = 0;
            if (!player.isSteppingCarefully()) {
                //TODO: velocity syncing

                // handleVelocityModification(player, entity -> entity.addVelocity(0, 0.4 + alpinistLevel * 0.1, 0), false);
            }
        }

        //TODO: entity.clearActiveItem();
        if (entity instanceof Player player) {
            int cooldown = 2;
            if (remainingTime <= 1) {
                cooldown = this.getUseDuration(itemStack, entity) / 2;
            } else if (remainingTime > this.getUseDuration(itemStack, entity) - getEarlyReleasePunishmentTicks(itemStack)) {
                cooldown = remainingTime / 4;
            }
            player.getCooldowns().addCooldown(itemStack, cooldown);
        }

        return super.releaseUsing(itemStack, level, entity, remainingTime);
    }
    // endregion
}
