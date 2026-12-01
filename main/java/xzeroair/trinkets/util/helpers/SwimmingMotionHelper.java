package xzeroair.trinkets.util.helpers;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.init.Enchantments;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import xzeroair.trinkets.attributes.UpdatingAttribute;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.capabilities.race.KeybindHandler;
import xzeroair.trinkets.traits.abilities.interfaces.IAbilityInterface;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.TrinketsRegistryNames;

public final class SwimmingMotionHelper {

    public static final double BUOYANCY = 0.02D;
    // Leave more than vanilla's 0.003 motion cutoff so sinking can restart from rest.
    private static final double NORMAL_BUOYANCY = 0.016D;
    // Only restricted Strider combinations use this budget, not ordinary configured boosts.
    protected static double stackingLimit = 8D;

    private SwimmingMotionHelper() {
    }

    /** Limits our positive contribution only for an equipped Strider whose stacking is disabled. */
    public static double getSwimmingScale(EntityLivingBase entity, UpdatingAttribute attribute, double amount) {
        if (amount <= 0D) {
            return 1D;
        }
        int depthLevel = EnchantmentHelper.getDepthStriderModifier(entity);
        boolean limitDepth = !TrinketsConfig.SERVER.MISC.DEPTH_STACKS && depthLevel > 0;
        Enchantment underwater = Enchantment.getEnchantmentByLocation("somanyenchantments:underwaterstrider");
        boolean limitUnderwater = !TrinketsConfig.SERVER.MISC.STRIDER_STACKS && underwater != null && EnchantmentHelper.getMaxEnchantmentLevel(underwater, entity) > 0;
        if (!limitDepth && !limitUnderwater) {
            return 1D;
        }
        final IAttributeInstance swimming = entity.getEntityAttribute(EntityLivingBase.SWIM_SPEED);
        if (swimming == null) {
            return 1D;
        }
        double base = swimming.getBaseValue();
        double added = 1D;
        double multiplied = 1D;
        // Exclude this item's previous amount so repeated refreshes cannot feed back into the curve.
        for (AttributeModifier modifier : swimming.getModifiers()) {
            if (modifier.getID().equals(attribute.uuid)) {
                continue;
            }
            if (modifier.getOperation() == 0) {
                base += modifier.getAmount();
            } else if (modifier.getOperation() == 1) {
                added += modifier.getAmount();
            } else {
                multiplied *= 1D + modifier.getAmount();
            }
        }
        double without = base * added * multiplied;
        double coefficient = attribute.operation == 0 ? added * multiplied : attribute.operation == 1 ? base * multiplied : without;
        if (without <= 0D || coefficient <= 0D) {
            return 1D;
        }
        double depth = limitDepth ? 1D + 0.667D * depthLevel : 1D;
        // Depth Strider acts in movement code; other mods' boosts are already in this attribute.
        double current = without * depth;
        if (current <= 1D) {
            return 1D;
        }
        double available = stackingLimit - current;
        if (available <= 0D) {
            return 0D;
        }
        double increase = current * amount * coefficient / without;
        // Use only the remaining room. Never counteract another mod with a negative correction.
        return Math.min(available / increase, 1D);
    }

    public static void apply(EntityLivingBase entity, KeybindHandler keybindHandler, boolean classicLookControls) {
        apply(entity, keybindHandler, classicLookControls, 1D);
    }

    public static void apply(EntityLivingBase entity, KeybindHandler keybindHandler, boolean classicLookControls, double thrustProgress) {
        final Vec3d look = entity.getLookVec();
        double strafe = 0D;
        if (keybindHandler.isMovementInputDown(KeybindHandler.keyEnum.LEFT)) {
            strafe++;
        }
        if (keybindHandler.isMovementInputDown(KeybindHandler.keyEnum.RIGHT)) {
            strafe--;
        }
        final double speedScale = 1D / Math.sqrt(1D + (strafe * strafe));
        final double swimmingSpeed = getSwimmingSpeed(entity) * thrustProgress * speedScale;
        double verticalMotion = BUOYANCY * thrustProgress;
        if (classicLookControls) {
            verticalMotion += MathHelper.clamp(look.y, -0.25D, 0.25D) * thrustProgress;
        } else {
            verticalMotion += look.y * swimmingSpeed;
        }
        if (keybindHandler.isMovementInputDown(KeybindHandler.keyEnum.JUMP)) {
            verticalMotion += swimmingSpeed;
        } else if (keybindHandler.isMovementInputDown(KeybindHandler.keyEnum.SNEAK)) {
            verticalMotion -= swimmingSpeed + (BUOYANCY * thrustProgress);
        }
        final double yaw = entity.rotationYaw * 0.017453292D;
        entity.motionX += (look.x * swimmingSpeed) + (strafe * Math.cos(yaw) * swimmingSpeed);
        entity.motionY += verticalMotion;
        entity.motionZ += (look.z * swimmingSpeed) + (strafe * Math.sin(yaw) * swimmingSpeed);
        entity.velocityChanged = true;
    }

    /** Applies Skilled Swimmer controls using the same input snapshot on both logical sides. */
    public static void applyDirectional(EntityLivingBase entity, EntityProperties properties) {
        final KeybindHandler keybindHandler = properties.getKeybindHandler();
        final boolean inputForward = keybindHandler.isMovementInputDown(KeybindHandler.keyEnum.FORWARD);
        final boolean inputBack = keybindHandler.isMovementInputDown(KeybindHandler.keyEnum.BACK);
        final boolean inputRight = keybindHandler.isMovementInputDown(KeybindHandler.keyEnum.RIGHT);
        final boolean inputLeft = keybindHandler.isMovementInputDown(KeybindHandler.keyEnum.LEFT);
        final boolean inputUp = keybindHandler.isMovementInputDown(KeybindHandler.keyEnum.JUMP);
        final boolean inputDown = keybindHandler.isMovementInputDown(KeybindHandler.keyEnum.SNEAK);
        float pitch = entity.rotationPitch;
        final float yaw = entity.rotationYaw;
        double slow = getSwimmingSlow(entity, properties);
        final double speed = getSwimmingSpeed(entity);
        final double strafe = (inputLeft ? 1D : 0D) - (inputRight ? 1D : 0D);
        final double forward = (inputForward ? 1D : 0D) - (inputBack ? 1D : 0D);
        double up = (inputUp ? 1D : 0D) - (inputDown ? 1D : 0D);
        if (inputDown) {
            slow *= 0.3D;
        }
        final IAbilityInterface skilledSwimmer = properties.getAbilityHandler()
                .getAbility(TrinketsRegistryNames.ModAbilities.SKILLED_SWIMMER);
        // Ordinary swimmers leave a little liquid gravity uncompensated; Skilled Swimmer floats.
        entity.motionY += skilledSwimmer != null && skilledSwimmer.isAbilityEnabled() ? BUOYANCY : NORMAL_BUOYANCY;
        if (inputForward != inputBack || inputRight != inputLeft) {
            move2D(entity, strafe, forward, -slow, yaw);
        }
        if (inputForward != inputBack || inputRight != inputLeft || inputUp != inputDown) {
            if (inputForward && !inputBack) {
                if (inputUp && !inputDown) {
                    pitch = (pitch - 90F) / 2F;
                    up = 0D;
                } else if (inputDown && !inputUp) {
                    pitch = (pitch + 90F) / 2F;
                    up = 0D;
                }
            } else if (inputBack && !inputForward) {
                if (inputUp && !inputDown) {
                    pitch = (pitch + 90F) / 2F;
                    up = 0D;
                } else if (inputDown && !inputUp) {
                    pitch = (pitch - 90F) / 2F;
                    up = 0D;
                }
            }
            move3D(entity, strafe, up, forward, speed, yaw, pitch);
            final int depthStrider = EnchantmentHelper.getEnchantmentLevel(Enchantments.DEPTH_STRIDER, entity.getItemStackFromSlot(EntityEquipmentSlot.FEET));
            if (inputUp) {
                entity.motionY *= depthStrider == 0 ? 0.6D : 0.772D;
            }
            if (inputDown && depthStrider > 0) {
                entity.motionY *= 0.936D;
            }
        }
    }

    public static double getSwimmingSlow(EntityLivingBase entity, EntityProperties properties) {
        final IAttributeInstance movement = entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        final IAttributeInstance swimMovement = entity.getEntityAttribute(EntityLivingBase.SWIM_SPEED);
        final double swimMultiplier = swimMovement == null ? 1D : swimMovement.getAttributeValue();
        final double movementSpeed = movement == null ? 0.1D : movement.getBaseValue();
        final double swimSpeedBase = movementSpeed * Math.max(swimMultiplier, 0D);
        double slow = swimSpeedBase * 0.2D;
        double depthStrider = EnchantmentHelper.getEnchantmentLevel(Enchantments.DEPTH_STRIDER, entity.getItemStackFromSlot(EntityEquipmentSlot.FEET));
        if (depthStrider > 0D) {
            depthStrider = Math.min(depthStrider, 3D);
            if (!properties.isGrounded()) {
                depthStrider *= 0.5D;
            } else if (entity.isActiveItemStackBlocking()) {
                depthStrider *= 0.02D;
            }
            slow += ((swimSpeedBase - slow) * depthStrider) / 3D;
        }
        return slow;
    }

    public static void move2D(EntityLivingBase entity, double strafe, double forward, double speed, double yaw) {
        double length = strafe * strafe + forward * forward;
        if (length >= 1.0E-4D) {
            final double scale = speed / Math.max(Math.sqrt(length), 1D);
            strafe *= scale;
            forward *= scale;
            final double sinYaw = Math.sin(yaw * 0.017453292D);
            final double cosYaw = Math.cos(yaw * 0.017453292D);
            entity.motionX += strafe * cosYaw - forward * sinYaw;
            entity.motionZ += forward * cosYaw + strafe * sinYaw;
        }
    }

    public static void move3D(EntityLivingBase entity, double strafe, double up, double forward, double speed, double yaw, double pitch) {
        double length = strafe * strafe + up * up + forward * forward;
        if (length >= 1.0E-4D) {
            final double scale = speed / Math.max(Math.sqrt(length), 1D);
            strafe *= scale;
            up *= scale;
            forward *= scale;
            final double sinYaw = Math.sin(yaw * 0.017453292D);
            final double cosYaw = Math.cos(yaw * 0.017453292D);
            final double sinPitch = Math.sin(pitch * 0.017453292D);
            final double cosPitch = Math.cos(pitch * 0.017453292D);
            entity.motionX += strafe * cosYaw - forward * sinYaw * cosPitch;
            entity.motionY += up - forward * sinPitch;
            entity.motionZ += forward * cosYaw * cosPitch + strafe * sinYaw;
        }
    }

    public static double getSwimmingSpeed(EntityLivingBase entity) {
        final IAttributeInstance movement = entity.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        final IAttributeInstance swimMovement = entity.getEntityAttribute(EntityLivingBase.SWIM_SPEED);
        final double swimMultiplier = swimMovement == null ? 1D : swimMovement.getAttributeValue() * 0.2D;
        final double movementSpeed = movement == null ? 0.1D : movement.getBaseValue();
        final double swimSpeedBase = movementSpeed * Math.max(swimMultiplier, 0D);
        double swimmingSpeed = MathHelper.clamp(swimSpeedBase, swimSpeedBase * 0.01D, swimSpeedBase);
        final ItemStack feet = entity.getItemStackFromSlot(EntityEquipmentSlot.FEET);
        final int depthStrider = EnchantmentHelper.getEnchantmentLevel(Enchantments.DEPTH_STRIDER, feet);
        if (depthStrider > 0) {
            swimmingSpeed += (swimSpeedBase * 0.667D) * depthStrider;
        }
        return swimmingSpeed;
    }
}
