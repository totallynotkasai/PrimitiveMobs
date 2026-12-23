package net.daveyx0.primitivemobs.entity.passive;

import net.daveyx0.primitivemobs.config.PMConfig;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import javax.annotation.Nullable;

public class DodoEntity extends Chicken {
    private static final Item[] BREEDING_ITEMS = {
            Items.COCOA_BEANS, Items.BEETROOT_SEEDS, Items.BROWN_MUSHROOM, Items.RED_MUSHROOM,
            Items.PUMPKIN_SEEDS, Items.MELON_SEEDS, Items.WHEAT_SEEDS, Items.APPLE,
            Items.BEETROOT, Items.CARROT, Items.MELON_SLICE, Items.WHEAT, Items.SUGAR_CANE, Items.POTATO
    };

    private int timeUntilNextMycelium;
    private int timeUntilNextDodoEgg;

    public DodoEntity(EntityType<? extends DodoEntity> type, Level level) {
        super(type, level);
        this.timeUntilNextMycelium = this.random.nextInt(6000) + 6000;
        this.timeUntilNextDodoEgg = this.random.nextInt(10000) + 10000;
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Chicken.createAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        ItemStack desired = this.getMainHandItem();
        if (!desired.isEmpty()) {
            return stack.is(desired.getItem());
        }
        return stack.is(Items.WHEAT_SEEDS) || stack.is(Items.MELON_SEEDS) || stack.is(Items.BROWN_MUSHROOM);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            if (this.isInLove()) {
                this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            } else if (this.getMainHandItem().isEmpty()) {
                this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(BREEDING_ITEMS[this.random.nextInt(BREEDING_ITEMS.length)]));
            }

            if (!this.isBaby() && PMConfig.DODO_MYCELIUM.get() && --this.timeUntilNextMycelium <= 0) {
                BlockPos below = this.blockPosition().below();
                if (this.level().getBlockState(below).is(Blocks.GRASS_BLOCK)) {
                    this.level().setBlockAndUpdate(below, Blocks.MYCELIUM.defaultBlockState());
                    this.playSound(SoundEvents.GRASS_BREAK, 1.0F, 1.0F);
                }
                this.timeUntilNextMycelium = this.random.nextInt(6000) + 6000;
            }

            if (!this.isBaby() && --this.timeUntilNextDodoEgg <= 0) {
                this.playSound(SoundEvents.CHICKEN_EGG, 1.0F, 0.7F + this.random.nextFloat() * 0.2F);
                this.spawnAtLocation(PMRegistry.DODO_EGG.get());
                this.timeUntilNextDodoEgg = this.random.nextInt(10000) + 10000;
            }
            // Suppress vanilla chicken egg laying
            this.eggTime = 12000;
        }
    }

    @Override
    public float getVoicePitch() {
        return this.isBaby() ? super.getVoicePitch() : 0.65F + (this.random.nextFloat() - this.random.nextFloat()) * 0.15F;
    }

    @Nullable
    @Override
    public DodoEntity getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return PMRegistry.DODO.get().create(level);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DodoEggTime", timeUntilNextDodoEgg);
        tag.putInt("MyceliumTime", timeUntilNextMycelium);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("DodoEggTime")) {
            timeUntilNextDodoEgg = tag.getInt("DodoEggTime");
        }
        if (tag.contains("MyceliumTime")) {
            timeUntilNextMycelium = tag.getInt("MyceliumTime");
        }
    }
}
