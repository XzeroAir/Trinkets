package xzeroair.trinkets.traits.abilities;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.magic.MagicStats;
import xzeroair.trinkets.client.keybinds.ModKeyBindings;
import xzeroair.trinkets.traits.abilities.base.AbilityRaceSpecific;
import xzeroair.trinkets.traits.abilities.interfaces.ITickableAbility;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.TrinketsRegistryNames;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityStampede;
import xzeroair.trinkets.util.handlers.Counter;
import xzeroair.trinkets.util.helpers.*;

import javax.annotation.Nonnull;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;

public class AbilityStampede extends AbilityRaceSpecific implements ITickableAbility {

    protected ConfigAbilityStampede CONFIG;
    protected boolean USE_AFFINITY;

    protected int maxChargeTicks;
    protected double minVelocity, maxVelocity, baseKnockback, baseYKnockback;
    protected float minDamage, maxDamage, cost;

    public AbilityStampede() {
        this(TrinketsConfig.SERVER.ABILITIES.STAMPEDE);
    }

    public AbilityStampede(ConfigAbilityStampede config) {
        super(TrinketsRegistryNames.ModAbilities.STAMPEDE);
        this.USE_AFFINITY = config.USE_AFFINITY;
        this.CONFIG = config;
        this.setAbilityEnabled(config.ENABLED);
        this.maxChargeTicks = config.CHARGE_TIME;
        this.cost = config.ATTACK_COST;
        this.minDamage = 1F;
        this.maxDamage = config.ATTACK_DAMAGE;
        this.minVelocity = config.VELOCITY_MIN;
        this.maxVelocity = config.VELOCITY_MAX;
        this.baseKnockback = 0.6D;
        this.baseYKnockback = 0.3D;
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected String addCustomDescriptionTags(TranslationHelper helper, String key, int rendMod, int renderID, int compatID) {
        final TranslationHelper.KeyEntry key1 = new TranslationHelper.KeyBindEntry("rkey", ModKeyBindings.RACE_ABILITY.getDisplayName());
        final TranslationHelper.KeyEntry key2 = new TranslationHelper.KeyBindEntry("auxkb", ModKeyBindings.AUX_KEY.getDisplayName());
        return helper.formatAddVariables(key, renderID, key1, key2);
    }

    private final Set<Entity> hitEntities = new HashSet<>();

    protected boolean charging;
    protected int traceTicks;
    protected int maxDashTicks = 20;
    protected int maxIdleTicks = 3;
    protected double minDashSpeed = 0.1D;
    protected double contactMargin = 0.1D;
    protected int dashTicks, idleTicks;
    protected double chargeCurve, maxDashStep;
    protected AxisAlignedBB chargeBox;
    protected Vec3d chargeDirection;
    protected World chargeWorld;
    protected BiConsumer<Entity, Double> chargeHit;

    @Override
    public void tickAbility(EntityLivingBase entity) {
        if (this.traceTicks > 0) {
            this.traceTicks--;
            DebugHelper.info(() -> "[Stampede/Travel] side=" + (entity.world.isRemote ? "client" : "server")
                    + " entity=" + entity + " tick=" + entity.ticksExisted
                    + " position=" + entity.posX + "," + entity.posY + "," + entity.posZ
                    + " motion=" + entity.motionX + "," + entity.motionY + "," + entity.motionZ
                    + " yaw=" + entity.rotationYaw + " charging=" + this.charging
                    + " grounded=" + entity.onGround + " horizontalCollision=" + entity.collidedHorizontally
                    + " size=" + entity.width + "," + entity.height + " box=" + entity.getEntityBoundingBox()
                    + " intersectingBoxes=" + entity.world.getCollisionBoxes(entity, entity.getEntityBoundingBox())
                    .size());
        }
        if (!EntityHelper.isServerWorld(entity) || this.dashTicks <= 0) {
            return;
        }
        if (!this.isAbilityEnabled() || !entity.isEntityAlive() || entity.isRiding() || entity.world != this.chargeWorld) {
            this.resetCharge();
            return;
        }
        AxisAlignedBB current = entity.getEntityBoundingBox();
        Vec3d movement = Kinetics.getBoxCenter(current).subtract(Kinetics.getBoxCenter(this.chargeBox));
        if (movement.lengthSquared() > this.maxDashStep * this.maxDashStep) {
            // A teleport must not turn the intervening space into a charge hit.
            this.resetCharge();
            return;
        }
        this.dashTicks--;
        if (movement.x * movement.x + movement.z * movement.z >= this.minDashSpeed * this.minDashSpeed) {
            this.idleTicks = 0;
            this.handleChargeTick(entity, this.chargeCurve, this.chargeHit);
        } else {
            this.chargeBox = current;
            this.idleTicks++;
        }
        if (this.dashTicks <= 0 || this.idleTicks >= this.maxIdleTicks || entity.collidedHorizontally) {
            this.resetCharge();
        }
    }

    @Override
    public void onAbilityRemoved(EntityLivingBase entity) {
        this.charging = false;
        this.traceTicks = 0;
        this.resetCharge();
    }

    public void handleChargeTick(EntityLivingBase player, double curve, BiConsumer<Entity, Double> consumer) {
        if (!EntityHelper.isServerWorld(player) || this.chargeBox == null) {
            return;
        }
        AxisAlignedBB previous = this.chargeBox;
        AxisAlignedBB current = player.getEntityBoundingBox();
        this.chargeBox = current;
        Vec3d movement = Kinetics.getBoxCenter(current).subtract(Kinetics.getBoxCenter(previous));
        this.chargeDirection = new Vec3d(movement.x, 0D, movement.z).normalize();
        AxisAlignedBB swept = previous.union(current).grow(this.contactMargin);

        List<Entity> nearby = player.world.getEntitiesWithinAABBExcludingEntity(player, swept);
        final boolean pvpEnabled = TargetingPredicates.isPvpEnabled(player.world, player);

        for (Entity target : nearby) {
            if (this.chargeBox == null || !player.isEntityAlive()) {
                break;
            }
            if (!this.canChargeHit(player, target, pvpEnabled) ||
                    Kinetics.getSweptContactPoint(previous, current, target.getEntityBoundingBox()
                            .grow(this.contactMargin)) == null) {
                continue;
            }
            if (!this.hitEntities.contains(target)) {
                this.hitEntities.add(target);
                this.applyChargeHit(player, target, curve, consumer);
            }
        }
    }

    private boolean canChargeHit(EntityLivingBase player, Entity target, boolean pvpEnabled) {
        if (!TargetingPredicates.isCombatTarget(target, pvpEnabled) || target.world != player.world) {
            return false;
        }
        return this.hasChargeLineOfSight(player, target);
    }

    private boolean hasChargeLineOfSight(EntityLivingBase player, Entity target) {
        final AxisAlignedBB targetBox = target.getEntityBoundingBox();
        final Vec3d start = new Vec3d(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        final Vec3d end = new Vec3d((targetBox.minX + targetBox.maxX) * 0.5D, (targetBox.minY + targetBox.maxY) * 0.5D, (targetBox.minZ + targetBox.maxZ) * 0.5D);
        final RayTraceResult result = player.world.rayTraceBlocks(start, end, false, true, false);
        return result == null;
    }

    private void applyChargeHit(EntityLivingBase player, Entity target, double curve, BiConsumer<Entity, Double> consumer) {
        Vec3d direction = this.chargeDirection;
        if (consumer != null) {
            consumer.accept(target, curve);
        }
        Kinetics.applyImpulse(target, direction, this.baseKnockback * curve, this.baseYKnockback * curve);
    }

    public void applyChargedPush(@Nonnull EntityLivingBase player, int chargeTicks, int maxChargeTicks, double minVelocity, double maxVelocity, BiConsumer<Entity, Double> consumer) {

        this.resetCharge();
        player.motionX = 0D;
        player.motionZ = 0D;
        // Replace horizontal launch speed without canceling gravity or a jump.
        Kinetics.applyChargedPush(player, chargeTicks, maxChargeTicks, minVelocity, maxVelocity);
        this.traceTicks = DebugHelper.isEnabled(DebugHelper.Mode.INFO) ? 8 : 0;
        if (this.traceTicks > 0) {
            DebugHelper.info(() -> "[Stampede/Launch] side=" + (player.world.isRemote ? "client" : "server")
                    + " entity=" + player + " tick=" + player.ticksExisted
                    + " position=" + player.posX + "," + player.posY + "," + player.posZ
                    + " motion=" + player.motionX + "," + player.motionY + "," + player.motionZ
                    + " yaw=" + player.rotationYaw + " charge=" + chargeTicks + "/" + maxChargeTicks
                    + " velocityRange=" + minVelocity + "," + maxVelocity
                    + " grounded=" + player.onGround + " horizontalCollision=" + player.collidedHorizontally
                    + " size=" + player.width + "," + player.height + " box=" + player.getEntityBoundingBox());
        }
        if (EntityHelper.isServerWorld(player)) {
            this.chargeCurve = Kinetics.getChargeCurve(chargeTicks, maxChargeTicks);
            this.chargeBox = player.getEntityBoundingBox();
            this.chargeWorld = player.world;
            this.chargeDirection = Kinetics.getHorizontalDirection(player);
            this.maxDashStep = Math.max(1D, Math.sqrt(player.motionX * player.motionX + player.motionZ * player.motionZ)) * 2D;
            this.dashTicks = this.maxDashTicks;
            this.chargeHit = consumer;
        }
    }

    public void resetCharge() {
        this.dashTicks = 0;
        this.idleTicks = 0;
        this.chargeBox = null;
        this.chargeWorld = null;
        this.chargeDirection = null;
        this.chargeHit = null;
        if (!this.hitEntities.isEmpty()) {
            this.hitEntities.clear();
        }
    }

    private double prev_posx;
    private double prev_posy;
    private double prev_posz;

    public void startVec(EntityLivingBase player) {
        this.prev_posx = player.posX;
        this.prev_posy = player.posY;
        this.prev_posz = player.posZ;
    }

    public Vec3d lastVec() {
        return new Vec3d(this.prev_posx, this.prev_posy, this.prev_posz);
    }

    protected boolean prepareCharge(EntityLivingBase entity, MagicStats magic, boolean def, boolean aux) {
        this.reset(entity);
        if (aux) {
            return false;
        }
        final double pct = Math.min(MathHelper.pct(magic.getMana(), 0, this.cost), 1D);
        final int length = Math.min((int) (this.maxChargeTicks * pct), this.maxChargeTicks);
        final Counter counter = this.tickHandler.getCounter("heldCounter", length, false, true, false, true, false);
        counter.resetTick();
        counter.setLength(length);
        this.startVec(entity);
        if (pct < 0.10D) {
            StringUtils.sendStatusMessageToPlayer(entity, "No MP", true);
            return false;
        }
        this.charging = true;
        return def;
    }

    protected boolean charge(EntityLivingBase entity, MagicStats magic, boolean def, boolean aux) {
        if (aux) {
            this.reset(entity);
            return false;
        }
        if (!this.charging) {
            return def;
        }
        final float mp = magic.getMana();
        final Counter counter = this.tickHandler.getCounter("heldCounter");
        final int tick = counter.getTick();
        final float multi = (float) MathHelper.pct(tick, 0, counter.getLength());
        final float realCost = (float) (this.cost * (MathHelper.pct(tick, 0, this.maxChargeTicks)));
        final World world = entity.getEntityWorld();
        if (!counter.Tick()) {
            if ((entity instanceof EntityPlayer) && EntityHelper.isClientWorld(world)) {
                if (entity.ticksExisted % 4 == 0) {
                    world.playSound((EntityPlayer) entity, entity.getPosition(), SoundEvents.ENTITY_POLAR_BEAR_STEP, SoundCategory.PLAYERS, 0.3F, (float) StringUtils.getAccurateDouble((Math.min(0.4F + (0.6F * multi), 1F))));
                }
                entity.setVelocity(0, entity.motionY, 0);
                entity.setPosition(this.prev_posx, entity.posY, this.prev_posz);
                entity.velocityChanged = true;
            }
            magic.syncManaCostToHud(realCost, false, this.USE_AFFINITY);
            if (magic.getManaCost(realCost, this.USE_AFFINITY) == mp) {
                return this.doCharge(entity, magic, def, false);
            }
        } else {
            if ((entity instanceof EntityPlayer) && EntityHelper.isClientWorld(world)) {
                world.playSound((EntityPlayer) entity, entity.getPosition(), SoundEvents.ENTITY_ZOMBIE_PIG_ANGRY, SoundCategory.PLAYERS, 0.4F, 0.2F);
            }
            magic.syncManaCostToHud(realCost, false, this.USE_AFFINITY);
            // Finish here; stopping the input alone does not dispatch a release.
            return this.doCharge(entity, magic, def, false);
        }
        return def;
    }

    protected boolean doCharge(EntityLivingBase entity, MagicStats magic, boolean def, boolean aux) {
        if (aux) {
            this.reset(entity);
            return false;
        }
        if (!this.charging) {
            return def;
        }
        final Counter counter = this.tickHandler.getCounter("heldCounter");
        final int tick = counter.getTick();
        final float multi = (float) MathHelper.pct(tick, 0, this.maxChargeTicks);
        final float realCost = (float) StringUtils.getAccurateDouble(this.cost * multi);
        if (tick > (counter.getLength() * 0.1)) {
            if (magic.spendMana(realCost, this.USE_AFFINITY)) {
                double groundMulti = this.getAbilityHolder()
                                             .getHandler()
                                             .getParentProperties()
                                             .isGrounded() ? 1D : 0.25D;
                this.reset(entity);
                this.applyChargedPush(entity, tick, this.maxChargeTicks, this.minVelocity * groundMulti, this.maxVelocity * groundMulti, (e, d) -> {
                    float damage = (float) (this.minDamage + (this.maxDamage - this.minDamage) * d);
                    if (entity instanceof EntityPlayer) {
                        e.attackEntityFrom(DamageSource.causePlayerDamage((EntityPlayer) entity), damage);
                    } else {
                        e.attackEntityFrom(DamageSource.FLY_INTO_WALL, damage);
                    }
                });
                return true;
            }
        }
        this.reset(entity);
        return def;
    }

    protected void reset(Entity entity) {
        this.charging = false;
        final Counter counter = this.tickHandler.getCounter("heldCounter");
        if (counter != null) {
            counter.resetTick();
            counter.setLength(this.maxChargeTicks);
        }
        this.resetCharge();
        if (entity instanceof EntityLivingBase) {
            Capabilities.getMagicStats(entity, magic -> magic.syncManaCostToHud(0));
        }
    }

    @Override
    public boolean onKeyPress(Entity entity, boolean Aux) {
        return Capabilities.getMagicStats(entity, true, (magic, ret) -> this.prepareCharge((EntityLivingBase) entity, magic, ret, Aux));
    }

    @Override
    public boolean onKeyDown(Entity entity, boolean Aux) {
        return Capabilities.getMagicStats(entity, true, (magic, ret) -> this.charge((EntityLivingBase) entity, magic, ret, Aux));
    }

    @Override
    public boolean onKeyRelease(Entity entity, boolean Aux) {
        return Capabilities.getMagicStats(entity, true, (magic, ret) -> this.doCharge((EntityLivingBase) entity, magic, ret, Aux));
    }

    @Override
    public void loadDataCache(NBTTagCompound tag) {
        if (tag != null && tag.hasKey("USE_AFFINITY", 1)) {
            this.USE_AFFINITY = tag.getBoolean("USE_AFFINITY");
        }
    }

    @Override
    public NBTTagCompound sendAbilityData() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setBoolean("USE_AFFINITY", this.USE_AFFINITY);
        return tag;
    }
}
