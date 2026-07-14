package net.crbn.phireworksreignited.firework;

import net.crbn.phireworksreignited.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class LauncherFireworkEntity extends Projectile implements ItemSupplier {
    private static final int MAXIMUM_LIFETIME = 200;
    private static final EntityDataAccessor<ItemStack> FIREWORK_ITEM =
            SynchedEntityData.defineId(LauncherFireworkEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Float> TARGET_Y =
            SynchedEntityData.defineId(LauncherFireworkEntity.class, EntityDataSerializers.FLOAT);

    private int life;

    public LauncherFireworkEntity(EntityType<? extends LauncherFireworkEntity> type, Level level) {
        super(type, level);
    }

    public LauncherFireworkEntity(Level level, double x, double y, double z, ItemStack firework, double targetY) {
        this(ModEntities.LAUNCHER_FIREWORK.get(), level);
        this.setPos(x, y, z);
        this.entityData.set(FIREWORK_ITEM, firework.copyWithCount(1));
        this.entityData.set(TARGET_Y, (float) targetY);
        this.setDeltaMovement(this.random.triangle(0.0, 0.002297), 0.05, this.random.triangle(0.0, 0.002297));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(FIREWORK_ITEM, new ItemStack(Items.FIREWORK_ROCKET));
        builder.define(TARGET_Y, 0.0F);
    }

    @Override
    public void tick() {
        super.tick();
        double horizontalAcceleration = this.horizontalCollision ? 1.0 : 1.15;
        this.setDeltaMovement(this.getDeltaMovement().multiply(horizontalAcceleration, 1.0, horizontalAcceleration).add(0.0, 0.04, 0.0));
        Vec3 movement = this.getDeltaMovement();
        this.move(MoverType.SELF, movement);
        this.setDeltaMovement(movement);

        HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (!this.noPhysics) {
            this.hitTargetOrDeflectSelf(hitResult);
            this.hasImpulse = true;
        }
        this.updateRotation();

        if (this.life == 0 && !this.isSilent()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.AMBIENT, 3.0F, 1.0F);
        }

        this.life++;
        if (this.level().isClientSide) {
            if (this.getY() >= this.targetY()) {
                this.setPos(this.getX(), this.targetY(), this.getZ());
            }
            this.level().addParticle(ParticleTypes.FIREWORK, this.getX(), this.getY(), this.getZ(),
                    this.random.nextGaussian() * 0.05, -this.getDeltaMovement().y * 0.5,
                    this.random.nextGaussian() * 0.05);
        } else if (this.getY() >= this.targetY()) {
            this.setPos(this.getX(), this.targetY(), this.getZ());
            this.explode();
        } else if (this.life >= MAXIMUM_LIFETIME) {
            this.explode();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        if (result.getType() == HitResult.Type.MISS || !net.neoforged.neoforge.event.EventHooks.onProjectileImpact(this, result)) {
            super.onHit(result);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide) {
            this.explode();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        BlockPos hitPos = result.getBlockPos();
        this.level().getBlockState(hitPos).entityInside(this.level(), hitPos, this);
        if (!this.level().isClientSide) {
            this.explode();
        }
        super.onHitBlock(result);
    }

    private void explode() {
        if (this.isRemoved()) {
            return;
        }
        this.level().broadcastEntityEvent(this, (byte) 17);
        this.gameEvent(GameEvent.EXPLODE, this.getOwner());
        this.dealExplosionDamage();
        this.discard();
    }

    private void dealExplosionDamage() {
        List<FireworkExplosion> explosions = this.getExplosions();
        if (explosions.isEmpty()) {
            return;
        }

        float baseDamage = 5.0F + explosions.size() * 2.0F;
        Vec3 origin = this.position();
        DamageSource damageSource = this.damageSources().source(DamageTypes.FIREWORKS, this, this.getOwner());
        for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(5.0))) {
            if (this.distanceToSqr(entity) > 25.0 || !hasLineOfSight(origin, entity)) {
                continue;
            }
            float distanceScale = (float) Math.sqrt((5.0 - this.distanceTo(entity)) / 5.0);
            entity.hurt(damageSource, baseDamage * distanceScale);
        }
    }

    private boolean hasLineOfSight(Vec3 origin, LivingEntity entity) {
        for (int sample = 0; sample < 2; sample++) {
            Vec3 destination = new Vec3(entity.getX(), entity.getY(0.5 * sample), entity.getZ());
            HitResult hit = this.level().clip(new ClipContext(origin, destination,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (hit.getType() == HitResult.Type.MISS) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 17 && this.level().isClientSide) {
            Vec3 movement = this.getDeltaMovement();
            this.level().createFireworks(this.getX(), this.getY(), this.getZ(),
                    movement.x, movement.y, movement.z, this.getExplosions());
        }
        super.handleEntityEvent(id);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Life", this.life);
        tag.putFloat("TargetY", this.entityData.get(TARGET_Y));
        tag.put("FireworkItem", this.getItem().save(this.registryAccess()));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.life = tag.getInt("Life");
        this.entityData.set(TARGET_Y, tag.getFloat("TargetY"));
        if (tag.contains("FireworkItem", CompoundTag.TAG_COMPOUND)) {
            this.entityData.set(FIREWORK_ITEM,
                    ItemStack.parse(this.registryAccess(), tag.getCompound("FireworkItem"))
                            .orElseGet(() -> new ItemStack(Items.FIREWORK_ROCKET)));
        }
    }

    private List<FireworkExplosion> getExplosions() {
        Fireworks fireworks = this.getItem().get(DataComponents.FIREWORKS);
        return fireworks == null ? List.of() : fireworks.explosions();
    }

    private double targetY() {
        return this.entityData.get(TARGET_Y);
    }

    @Override
    public ItemStack getItem() {
        return this.entityData.get(FIREWORK_ITEM);
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 4096.0;
    }
}
