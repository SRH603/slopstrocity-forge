package dev.ploats.slopstrocity.content.entity.base;

import dev.ploats.slopstrocity.network.SlopstrocityNetwork;
import dev.ploats.slopstrocity.network.s2c.AnimationPlayPayload;
import dev.ploats.slopstrocity.network.s2c.AnimationStopPayload;
import it.unimi.dsi.fastutil.ints.IntObjectImmutablePair;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public abstract class AnimatableHurtingProjectile extends AbstractHurtingProjectile implements WrappedAnimatable {
    public static final double DEFAULT_ACCELERATION_POWER = 0.1D;
    private static final String ACCELERATION_POWER_KEY = "acceleration_power";
    private final Object2ObjectOpenHashMap<String, IntObjectImmutablePair<AnimationState>> cachedAnimationStates = new Object2ObjectOpenHashMap<>();
    private boolean requiresServerAnimTicking = true;
    public double accelerationPower = DEFAULT_ACCELERATION_POWER;

    protected AnimatableHurtingProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, Level level) {
        super(entityType, level);

        setNoGravity(false);
    }

    protected AnimatableHurtingProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, double x, double y, double z, Level level) {
        super(entityType, level);

        setPos(x, y, z);
    }

    public AnimatableHurtingProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, double x, double y, double z, Vec3 movement, Level level) {
        super(entityType, level);

        moveTo(x, y, z, getYRot(), getXRot());
        reapplyPosition();
        assignDirectionalMovement(movement, accelerationPower);
    }

    public AnimatableHurtingProjectile(EntityType<? extends AbstractHurtingProjectile> entityType, LivingEntity owner, Vec3 movement, Level level) {
        this(entityType, owner.getX(), owner.getY(), owner.getZ(), movement, level);

        setOwner(owner);
        setRot(owner.getYRot(), owner.getXRot());
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public float getPickRadius() {
        return 0.0F;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return !isInvulnerableTo(source);
    }

    public void assignDirectionalMovement(Vec3 movement, double accelerationPower) {
        setDeltaMovement(movement.normalize().scale(accelerationPower));

        this.hasImpulse = true;
    }

    protected double getDefaultGravity() {
        return 0.0D;
    }

    public double getGravity() {
        return isNoGravity() ? 0.0D : getDefaultGravity();
    }

    protected void applyGravity() {
        double gravity = getGravity();

        if (gravity != 0.0D) setDeltaMovement(getDeltaMovement().add(0.0D, -gravity, 0.0D));
    }

    private void alignPowerWithHeading() {
        Vec3 power = getDeltaMovement().normalize().scale(accelerationPower);

        this.xPower = power.x;
        this.yPower = power.y;
        this.zPower = power.z;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);

        compound.putDouble(ACCELERATION_POWER_KEY, accelerationPower);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);

        if (compound.contains(ACCELERATION_POWER_KEY, Tag.TAG_DOUBLE)) this.accelerationPower = compound.getDouble(ACCELERATION_POWER_KEY);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        Entity owner = getOwner();

        return new ClientboundAddEntityPacket(getId(), getUUID(), getX(), getY(), getZ(), getXRot(), getYRot(), getType(), owner == null ? 0 : owner.getId(), getDeltaMovement(), 0.0D);
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);

        setDeltaMovement(new Vec3(packet.getXa(), packet.getYa(), packet.getZa()));
    }

    protected abstract void tickClientAnimations();
    protected abstract void tickServerAnimations();

    protected abstract void tickGeneralClient();

    @Override
    public boolean requiresServerAnimationTicking() {
        return requiresServerAnimTicking;
    }

    @Override
    public AnimationState wrapState(String animationName, int tickDuration) {
        return cachedAnimationStates.computeIfAbsent(animationName, v -> IntObjectImmutablePair.of(tickDuration, new AnimationState())).right();
    }

    @Override
    public void playAnimation(String animationStateName, boolean forcePose) {
        IntObjectImmutablePair<AnimationState> targetAnim = getCachedAnimationStates().getOrDefault(animationStateName, null);

        if (targetAnim == null) return;
        if (!level().isClientSide()) {
            targetAnim.second().startIfStopped(tickCount);

            SlopstrocityNetwork.sendToPlayersTrackingEntityAndSelf(this, new AnimationPlayPayload(getId(), animationStateName, forcePose));
        }
        if (targetAnim.right() != null) { // Extra guard check
            if (forcePose) getCachedAnimationStates().keySet().stream().filter(animName -> !animName.equals(animationStateName)).forEach(this::stopAnimation);

            targetAnim.right().startIfStopped(tickCount);
        }
    }

    @Override
    public void stopAnimation(String animationStateName) {
        IntObjectImmutablePair<AnimationState> targetAnim = getCachedAnimationStates().getOrDefault(animationStateName, null);

        if (targetAnim == null) return;
        if (!level().isClientSide()) SlopstrocityNetwork.sendToPlayersTrackingEntityAndSelf(this, new AnimationStopPayload(getId(), animationStateName));
        if (targetAnim.right() != null) targetAnim.right().stop(); // Extra guard check
    }

    @Override
    public void playAnimation(AnimationState animationState, boolean forcePose) { // TODO Make this work again at some point (equality check go brrr)
        String associatedKey = getCachedAnimationStates().keySet().stream().filter(animStateName -> animationState != null && animationState == getCachedAnimationStates().get(animStateName).right()).findFirst().orElse(null);

        if (associatedKey == null) return;
        if (!level().isClientSide()) SlopstrocityNetwork.sendToPlayersTrackingEntityAndSelf(this, new AnimationPlayPayload(getId(), associatedKey, forcePose));
        if (forcePose) getCachedAnimationStates().keySet().stream().filter(animName -> !animName.equals(associatedKey)).forEach(this::stopAnimation); // Extra guard check

        animationState.startIfStopped(tickCount);
    }

    @Override
    public void stopAnimation(AnimationState animationState) {
        String associatedKey = getCachedAnimationStates().keySet().stream().filter(animStateName -> animationState != null && animationState == getCachedAnimationStates().get(animStateName).right()).findFirst().orElse(null);

        if (associatedKey == null) return;
        if (!level().isClientSide()) SlopstrocityNetwork.sendToPlayersTrackingEntityAndSelf(this, new AnimationStopPayload(getId(), associatedKey));

        animationState.stop(); // Extra guard check
    }

    @Override
    public Object2ObjectOpenHashMap<String, IntObjectImmutablePair<AnimationState>> getCachedAnimationStates() {
        return cachedAnimationStates;
    }

    public boolean isStuck() {
        double dx = getX() - xo;
        double dz = getZ() - zo;
        double dxSqr = dx * dx;
        double dzSqr = dz * dz;

        return dxSqr + dzSqr < getMovementThreshold();
    }

    public boolean isMoving() {
        return !isStuck();
    }

    public double getMovementThreshold() {
        return 2.500000277905201E-7;
    }

    @Override
    public void tick() {
        if (level().isClientSide()) {
            tickClientAnimations();
            tickGeneralClient();
        } else {
            if (requiresServerAnimationTicking()) {
                if (cachedAnimationStates.entrySet().stream().noneMatch(curEntry -> curEntry.getValue().leftInt() > 0)) this.requiresServerAnimTicking = false;

                cachedAnimationStates.entrySet()
                        .stream()
                        .filter(curEntry -> curEntry.getValue().leftInt() > 0 && curEntry.getValue().right().isStarted())
                        .peek(curEntry -> {
                            if (curEntry.getValue().right().getAccumulatedTime() / 1000L * 20 >= curEntry.getValue().leftInt()) stopAnimation(curEntry.getKey());
                        })
                        .forEach(curEntry -> curEntry.getValue().right().updateTime(tickCount, 1.0F));
            }

            tickServerAnimations();
        }

        applyGravity();
        alignPowerWithHeading();

        super.tick();
    }

    public void handleInitialMovement(Entity shooter, double xOffset, double yOffset, double zOffset) {
        handleInitialMovement(shooter, xOffset, yOffset, zOffset, true);
    }

    public void handleInitialMovement(Entity shooter, double xOffset, double yOffset, double zOffset, boolean affectPower) { // Needed to avoid unnecessary constructor-imposed updates in AbstractHurtingProjectile
        reapplyPosition();

        if (affectPower) {
            double totalOffsetDelta = Math.sqrt(xOffset * xOffset + yOffset * yOffset + zOffset * zOffset);

            if (totalOffsetDelta != 0.0D) {
                this.accelerationPower = totalOffsetDelta * 0.1D;
            }
        }

        moveTo(shooter.getX(), shooter.getEyeY(), shooter.getZ(), shooter.getYRot(), shooter.getXRot());
        setOwner(shooter);
        setRot(shooter.getYRot(), shooter.getXRot());

    }
}