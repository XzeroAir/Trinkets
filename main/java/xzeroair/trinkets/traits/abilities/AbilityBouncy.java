package xzeroair.trinkets.traits.abilities;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import xzeroair.trinkets.traits.abilities.interfaces.IJumpAbility;
import xzeroair.trinkets.traits.abilities.interfaces.ITickableAbility;
import xzeroair.trinkets.util.TrinketsRegistryNames;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityBouncy;
import xzeroair.trinkets.util.helpers.DebugHelper;
import xzeroair.trinkets.util.helpers.SoundHelper;

import javax.annotation.Nonnull;

public class AbilityBouncy extends Ability implements ITickableAbility, IJumpAbility {

    protected final ConfigAbilityBouncy CONFIG;
    protected float fallingVelocity;
    protected float pendingBounceVelocity;
    protected float lastBounceVelocity;
    protected float pendingFallDistance;
    protected int bounceTraceTicks;

    public AbilityBouncy(ConfigAbilityBouncy config) {
        super(TrinketsRegistryNames.ModAbilities.BOUNCY);
        this.CONFIG = config;
        this.setAbilityEnabled(config.ENABLED);
    }

    @Override
    public void tickAbilityPre(@Nonnull EntityLivingBase entity) {
        if (this.bounceTraceTicks > 0) {
            DebugHelper.info(() -> "[Bouncy/Travel] phase=START side=" + (entity.world.isRemote ? "client" : "server")
                    + " entity=" + entity.getEntityId() + " tick=" + entity.ticksExisted
                    + " position=" + entity.posX + "," + entity.posY + "," + entity.posZ
                    + " velocity=" + entity.motionX + "," + entity.motionY + "," + entity.motionZ
                    + " ground=" + entity.onGround + " collision=" + entity.collidedHorizontally + "," + entity.collidedVertically
                    + " velocityChanged=" + entity.velocityChanged + " fall=" + entity.fallDistance
                    + " bounds=" + entity.getEntityBoundingBox());
        }
        if (this.pendingBounceVelocity > 0F) {
            entity.motionY = this.pendingBounceVelocity;
            entity.onGround = false;
            // Players already bounce locally; a full velocity packet would replace their running momentum.
            if (!(entity instanceof EntityPlayer)) {
                entity.velocityChanged = true;
            }
            DebugHelper.info(() -> "[Bouncy/Launch] side=" + (entity.world.isRemote ? "client" : "server")
                    + " entity=" + entity.getEntityId() + " tick=" + entity.ticksExisted
                    + " position=" + entity.posX + "," + entity.posY + "," + entity.posZ
                    + " velocity=" + entity.motionX + "," + entity.motionY + "," + entity.motionZ
                    + " bounds=" + entity.getEntityBoundingBox());
            SoundHelper.playSound(entity, SoundEvents.ENTITY_SLIME_SQUISH, SoundCategory.PLAYERS, 1.0F, 1.0F);
            this.lastBounceVelocity = this.pendingBounceVelocity;
            this.pendingBounceVelocity = 0F;
            this.fallingVelocity = 0F;
            this.bounceTraceTicks = 8;
        }
    }

    @Override
    public void tickAbility(@Nonnull EntityLivingBase entity) {
        if (this.bounceTraceTicks > 0) {
            this.bounceTraceTicks--;
            DebugHelper.info(() -> "[Bouncy/Travel] phase=END side=" + (entity.world.isRemote ? "client" : "server")
                    + " entity=" + entity.getEntityId() + " tick=" + entity.ticksExisted
                    + " position=" + entity.posX + "," + entity.posY + "," + entity.posZ
                    + " velocity=" + entity.motionX + "," + entity.motionY + "," + entity.motionZ
                    + " ground=" + entity.onGround + " collision=" + entity.collidedHorizontally + "," + entity.collidedVertically
                    + " velocityChanged=" + entity.velocityChanged + " fall=" + entity.fallDistance
                    + " bounds=" + entity.getEntityBoundingBox());
        }
        // Let vanilla report the landing before the next START launches the rebound.
        if (this.pendingBounceVelocity > 0F) {
            return;
        }
        if (entity.onGround) {
            this.fallingVelocity = 0F;
            this.lastBounceVelocity = 0F;
        } else {
            if (entity.motionY < this.fallingVelocity) {
                this.fallingVelocity = (float) entity.motionY;
            }
        }
    }

    @Override
    public boolean fall(EntityLivingBase entity, float distance, float multiplier, boolean cancel) {
        final boolean bounce = this.canBounce(entity, distance, cancel);
        final float bounceVelocity = bounce ? this.getBounceVelocity(distance) : 0F;
        DebugHelper.info(() -> "[Bouncy/Land] side=" + (entity.world.isRemote ? "client" : "server")
                + " entity=" + entity.getEntityId() + " tick=" + entity.ticksExisted
                + " distance=" + distance + " impact=" + this.fallingVelocity
                + " previous=" + this.lastBounceVelocity + " pending=" + this.pendingBounceVelocity
                + " next=" + bounceVelocity
                + " cancelled=" + cancel + " grounded=" + entity.onGround
                + " motionY=" + entity.motionY + " bounds=" + entity.getEntityBoundingBox());
        if (!bounce) {
            this.fallingVelocity = 0F;
            this.pendingBounceVelocity = 0F;
            if (this.lastBounceVelocity > 0F && this.lastBounceVelocity < this.CONFIG.MINIMUM_REPEAT_BOUNCE_VELOCITY) {
                this.lastBounceVelocity = 0F;
            }
            return cancel;
        }
        this.fallingVelocity = 0F;
        this.pendingBounceVelocity = bounceVelocity;
        return cancel;
    }

    @Override
    public float fallDistance(EntityLivingBase entity, float distance) {
        this.pendingFallDistance = distance;
        return distance;
    }

    @Override
    public float fallDamageMultiplier(EntityLivingBase entity, float multiplier) {
        if (!this.canBounce(entity, this.pendingFallDistance, false)) {
            return multiplier;
        }
        return multiplier * this.CONFIG.FALL_DAMAGE_MULTIPLIER;
    }

    protected boolean canBounce(EntityLivingBase entity, float distance, boolean cancel) {
        if (cancel || entity.isSneaking() || distance <= this.CONFIG.MINIMUM_FALL_DISTANCE) {
            return false;
        }
        return (this.lastBounceVelocity <= 0F || this.lastBounceVelocity >= this.CONFIG.MINIMUM_REPEAT_BOUNCE_VELOCITY)
                // A weaker rebound cannot clear a full block; end the bounce instead of playing a tiny hop.
                && this.getBounceVelocity(distance) >= 0.42F;
    }

    protected float getBounceVelocity(float distance) {
        float impactVelocity = -this.fallingVelocity;
        if (impactVelocity <= 0F) {
            impactVelocity = distance * this.CONFIG.FALL_DISTANCE_MULTIPLIER;
        }
        final float baseBounceVelocity = Math.min(impactVelocity * this.CONFIG.BOUNCE_MULTIPLIER, this.CONFIG.MAX_BOUNCE_VELOCITY);
        return baseBounceVelocity * (float) Math.sqrt(1F - this.CONFIG.FALL_DAMAGE_MULTIPLIER);
    }
}
