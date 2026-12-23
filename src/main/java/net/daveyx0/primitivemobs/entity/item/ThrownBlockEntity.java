package net.daveyx0.primitivemobs.entity.item;

import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.List;

public class ThrownBlockEntity extends Entity {
    private static final EntityDataAccessor<BlockState> DATA_BLOCK_STATE =
            SynchedEntityData.defineId(ThrownBlockEntity.class, EntityDataSerializers.BLOCK_STATE);

    @Nullable
    private LivingEntity owner;

    public ThrownBlockEntity(EntityType<? extends ThrownBlockEntity> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    public ThrownBlockEntity(Level level, double x, double y, double z, @Nullable LivingEntity owner, BlockState state) {
        this(PMRegistry.THROWN_BLOCK.get(), level);
        this.setPos(x, y, z);
        this.owner = owner;
        this.setBlockState(state);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_BLOCK_STATE, Blocks.COBBLESTONE.defaultBlockState());
    }

    public BlockState getBlockState() {
        return this.entityData.get(DATA_BLOCK_STATE);
    }

    public void setBlockState(BlockState state) {
        this.entityData.set(DATA_BLOCK_STATE, state);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04D;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public void tick() {
        this.applyGravity();
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.98D));

        if (!this.level().isClientSide) {
            List<Entity> hits = this.level().getEntities(this, this.getBoundingBox().inflate(0.6D),
                    e -> e instanceof LivingEntity && e != owner && e.isAlive());
            if (!hits.isEmpty() || this.onGround() || this.horizontalCollision || this.tickCount > 120) {
                for (Entity entity : hits) {
                    entity.hurt(this.damageSources().thrown(this, owner != null ? owner : this), 10.0F);
                }
                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockState()),
                            this.getX(), this.getY() + 0.5D, this.getZ(),
                            24, 0.5D, 0.4D, 0.5D, 0.2D);
                }
                this.discard();
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("BlockState", NbtUtils.writeBlockState(getBlockState()));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("BlockState")) {
            setBlockState(NbtUtils.readBlockState(this.level().holderLookup(Registries.BLOCK), tag.getCompound("BlockState")));
        }
    }
}
