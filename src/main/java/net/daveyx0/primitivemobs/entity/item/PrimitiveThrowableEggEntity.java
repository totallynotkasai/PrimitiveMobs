package net.daveyx0.primitivemobs.entity.item;

import net.daveyx0.primitivemobs.entity.TameablePrimitiveMob;
import net.daveyx0.primitivemobs.registry.PMRegistry;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class PrimitiveThrowableEggEntity extends ThrowableItemProjectile {
    private ResourceLocation spawnEntityId = ResourceLocation.withDefaultNamespace("chicken");
    private int spawnChance = 1;

    public PrimitiveThrowableEggEntity(EntityType<? extends PrimitiveThrowableEggEntity> type, Level level) {
        super(type, level);
    }

    public PrimitiveThrowableEggEntity(EntityType<? extends PrimitiveThrowableEggEntity> type, Level level,
                                       LivingEntity shooter, EntityType<?> spawnType, int spawnChance) {
        super(type, shooter, level);
        this.spawnEntityId = BuiltInRegistries.ENTITY_TYPE.getKey(spawnType);
        this.spawnChance = Math.max(1, spawnChance);
    }

    public PrimitiveThrowableEggEntity(EntityType<? extends PrimitiveThrowableEggEntity> type, Level level,
                                       double x, double y, double z, EntityType<?> spawnType, int spawnChance) {
        super(type, x, y, z, level);
        this.spawnEntityId = BuiltInRegistries.ENTITY_TYPE.getKey(spawnType);
        this.spawnChance = Math.max(1, spawnChance);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.EGG;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        result.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()), 0.0F);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            if (this.random.nextInt(Math.max(1, spawnChance)) == 0) {
                spawnHatchedEntity();
            }
            this.level().broadcastEntityEvent(this, (byte) 3);
            this.discard();
        }
    }

    protected void spawnHatchedEntity() {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(spawnEntityId).orElse(null);
        if (type == null) {
            return;
        }
        Entity created = type.create(this.level());
        if (!(created instanceof Mob mob)) {
            return;
        }
        mob.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), 0.0F);
        if (mob instanceof AgeableMob ageable) {
            ageable.setAge(-24000);
        }
        if (mob instanceof TameablePrimitiveMob tameable && this.getOwner() instanceof Player player) {
            tameable.tameFor(player);
        }
        this.level().addFreshEntity(mob);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 3) {
            for (int i = 0; i < 8; i++) {
                this.level().addParticle(new ItemParticleOption(ParticleTypes.ITEM, this.getItem()),
                        this.getX(), this.getY(), this.getZ(),
                        (this.random.nextFloat() - 0.5D) * 0.08D,
                        (this.random.nextFloat() - 0.5D) * 0.08D,
                        (this.random.nextFloat() - 0.5D) * 0.08D);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("SpawnEntity", spawnEntityId.toString());
        tag.putInt("SpawnChance", spawnChance);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("SpawnEntity")) {
            this.spawnEntityId = ResourceLocation.parse(tag.getString("SpawnEntity"));
        }
        if (tag.contains("SpawnChance")) {
            this.spawnChance = Math.max(1, tag.getInt("SpawnChance"));
        }
    }

    public static PrimitiveThrowableEggEntity createForShooter(Level level, LivingEntity shooter, EntityType<?> spawnType, int spawnChance, Item displayItem) {
        PrimitiveThrowableEggEntity egg = new PrimitiveThrowableEggEntity(PMRegistry.PRIMITIVE_EGG.get(), level, shooter, spawnType, spawnChance);
        egg.setItem(displayItem.getDefaultInstance());
        return egg;
    }

    public static PrimitiveThrowableEggEntity createAtPosition(Level level, double x, double y, double z, EntityType<?> spawnType, int spawnChance, Item displayItem) {
        PrimitiveThrowableEggEntity egg = new PrimitiveThrowableEggEntity(PMRegistry.PRIMITIVE_EGG.get(), level, x, y, z, spawnType, spawnChance);
        egg.setItem(displayItem.getDefaultInstance());
        return egg;
    }
}
