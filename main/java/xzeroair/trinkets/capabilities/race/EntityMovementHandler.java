package xzeroair.trinkets.capabilities.race;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import xzeroair.trinkets.attributes.FlyingAttribute;
import xzeroair.trinkets.attributes.JumpAttribute;
import xzeroair.trinkets.attributes.UpdatingAttribute;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.helpers.StringUtils;

import javax.annotation.Nonnull;
import java.util.UUID;

/** Applies movement attributes and keeps the entity's movement samples across race changes. */
public class EntityMovementHandler {

    protected final EntityProperties properties;
    protected float stepHeightPrev = 0.6F;
    protected float stepHeightLast = Float.NaN;
    protected float stepHeightOffset;
    protected float flySpeedLast = Float.NaN;
    protected double prev_posx;
    protected double prev_posy;
    protected double prev_posz;
    private final UpdatingAttribute swimmingStepHeight = new UpdatingAttribute("Swimming step suppression", UUID.fromString("80ef0e11-590e-4a1f-9d8d-d48c2d7b9935"), JumpAttribute.stepHeight).setSavedInNBT(false);

    public EntityMovementHandler(EntityProperties properties) {
        this.properties = properties;
    }

    // Keep step-height changes made by other mods.
    public void updateStepHeight() {
        final IAttributeInstance attribute = this.properties.getEntity().getEntityAttribute(JumpAttribute.stepHeight);
        if (attribute == null) {
            return;
        }
        final boolean hadSwimmingModifier = attribute.getModifier(this.swimmingStepHeight.uuid) != null;
        if (this.properties.getRaceHandler().isSwimming()) {
            this.swimmingStepHeight.addModifier(this.properties.getEntity(), -1D, 2);
        } else {
            UpdatingAttribute.removeModifier(this.properties.getEntity(), attribute, this.swimmingStepHeight.uuid);
        }
        if (attribute.getModifiers().isEmpty() && !hadSwimmingModifier) {
            // Attribute sync can remove the last modifier without running our teardown.
            // Restore only our last write; leave a later change from another mod alone.
            if (this.properties.getEntity().stepHeight == this.stepHeightLast) {
                this.properties.getEntity().stepHeight = (float) attribute.getBaseValue() + this.stepHeightOffset;
            }
            this.stepHeightLast = Float.NaN;
            return;
        }
        // Process the final removal too, so an otherwise modifier-free player regains normal stepping.
        if (!attribute.getModifiers().isEmpty() || hadSwimmingModifier) {
            final float defaultStepHeight = (float) attribute.getBaseValue();
            final float attributeStepHeight = (float) attribute.getAttributeValue();
            final float currentStepHeight = this.properties.getEntity().stepHeight;
            this.properties.getEntity().stepHeight = defaultStepHeight;
            this.stepHeightOffset = 0F;
            if ((currentStepHeight - this.properties.getEntity().stepHeight) == 0F) {
                this.properties.getEntity().stepHeight = attributeStepHeight;
                this.stepHeightPrev = defaultStepHeight;
            } else if (((currentStepHeight - this.properties.getEntity().stepHeight) - attributeStepHeight) == -defaultStepHeight) {
                this.properties.getEntity().stepHeight = attributeStepHeight;
                this.stepHeightPrev = defaultStepHeight;
            } else {
                final float stepP = this.stepHeightPrev;
                this.stepHeightPrev = currentStepHeight;
                if (((attributeStepHeight - defaultStepHeight) + currentStepHeight) == ((attributeStepHeight - defaultStepHeight) + stepP)) {
                    this.properties.getEntity().stepHeight = (attributeStepHeight - defaultStepHeight) + this.stepHeightPrev;
                    this.stepHeightOffset = this.stepHeightPrev - defaultStepHeight;
                }
            }
            this.stepHeightLast = this.properties.getEntity().stepHeight;
        }
    }

    public void resetStepHeight() {
        final IAttributeInstance stepHeight = this.properties.getEntity()
                .getAttributeMap()
                .getAttributeInstance(JumpAttribute.stepHeight);
        if ((stepHeight != null)) {
            this.stepHeightLast = Float.NaN;
            if (this.properties.getEntity().stepHeight != stepHeight.getBaseValue()) {
                this.properties.getEntity().stepHeight = (float) stepHeight.getBaseValue();
            }
        }
    }

    public void updateFlightSpeed() {
        if (this.properties.getEntity() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) this.properties.getEntity();
            if (player.isCreative() || player.isSpectator()) {
                this.flySpeedLast = Float.NaN;
                return;
            }
            final IAttributeInstance attribute = player.getAttributeMap()
                    .getAttributeInstance(FlyingAttribute.Fly_Speed);
            if (attribute != null) {
                if (EntityHelper.isClientWorld(player)) {
                    final float flySpeed = player.capabilities.getFlySpeed();
                    if (attribute.getModifiers().isEmpty()) {
                        // Retire our last write without undoing a later abilities packet or mod change.
                        if (flySpeed == this.flySpeedLast) {
                            player.capabilities.setFlySpeed((float) attribute.getBaseValue());
                        }
                        this.flySpeedLast = Float.NaN;
                        return;
                    }
                    float newSpeed = (float) StringUtils.getAccurateDouble(attribute.getAttributeValue());
                    if (flySpeed != newSpeed) {
                        player.capabilities.setFlySpeed(newSpeed);
                    }
                    this.flySpeedLast = newSpeed;
                }
            }
        }
    }

    public void setPreviousPosition(@Nonnull EntityLivingBase entity) {
        this.prev_posx = entity.posX;
        this.prev_posy = entity.posY;
        this.prev_posz = entity.posZ;
    }

    public Vec3d getPreviousPosition() {
        return new Vec3d(this.prev_posx, this.prev_posy, this.prev_posz);
    }

    public double sampleSpeed(@Nonnull EntityLivingBase entity) {
        final Vec3d currentPosVec = new Vec3d(entity.posX, entity.posY, entity.posZ);
        final double distanceTraveled = this.getPreviousPosition().distanceTo(currentPosVec);

        this.setPreviousPosition(entity);

        return distanceTraveled;
    }

    public double getHorizontalSpeed() {
        final EntityLivingBase entity = this.properties.getEntity();
        final double x = entity.posX - entity.prevPosX;
        final double z = entity.posZ - entity.prevPosZ;
        return Math.sqrt((x * x) + (z * z));
    }
}
