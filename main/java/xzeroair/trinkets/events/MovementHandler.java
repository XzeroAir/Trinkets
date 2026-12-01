package xzeroair.trinkets.events;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.PlaySoundAtEntityEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.api.TrinketHelper;
import xzeroair.trinkets.attributes.JumpAttribute;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.races.EntityRacePropertiesHandler;
import xzeroair.trinkets.races.IRaceSizedPlayer;
import xzeroair.trinkets.traits.AbilityHandler.AbilityHolder;
import xzeroair.trinkets.traits.abilities.interfaces.IAbilityInterface;
import xzeroair.trinkets.traits.abilities.interfaces.IJumpAbility;
import xzeroair.trinkets.util.helpers.DebugHelper;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.helpers.StringUtils;

import javax.annotation.Nonnull;
import java.util.Map;
import java.util.Map.Entry;

public class MovementHandler extends EventBaseHandler {

    public static final MovementHandler instance = new MovementHandler();

    @SubscribeEvent
    public void onLivingJump(@Nonnull LivingJumpEvent event) {
        final EntityLivingBase entity = event.getEntityLiving();
        final IAttributeInstance jump = entity.getAttributeMap().getAttributeInstance(JumpAttribute.Jump);
        if ((jump != null) && !jump.getModifiers().isEmpty()) {
            if (jump.getBaseValue() != 1.0D) {
                jump.setBaseValue(1.0D);
            }
            double jumpHeight = jump.getAttributeValue();

            double jumpVelocity = 0.42D * jumpHeight;
            entity.motionY += (jumpVelocity - 0.42D);

            double horizontalScale = 1.0D + (jumpHeight - 1.0D) * 0.1D;
            horizontalScale = MathHelper.clamp(horizontalScale, 0.9D, 1.1D);

            if (entity.isSprinting()) {
                float yaw = entity.rotationYaw * 0.017453292F;
                double boostAdjustment = 0.2D * (horizontalScale - 1.0D);
                entity.motionX -= MathHelper.sin(yaw) * boostAdjustment;
                entity.motionZ += MathHelper.cos(yaw) * boostAdjustment;
            }
        }

        Capabilities.getEntityProperties(entity, prop -> {
            prop.getRaceHandler().jump();
            Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
            for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                String key = entry.getKey();
                AbilityHolder value = entry.getValue();
                try {
                    IAbilityInterface ability = value.getAbility();
                    if ((ability instanceof IJumpAbility)) {
                        ((IJumpAbility) ability).jump(entity);
                    }
                } catch (Exception e) {
                    Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                    e.printStackTrace();
                }
            }
        });
        TrinketHelper.forEachAccessory(entity, (stack, item) -> item.eventLivingJump(stack, entity));
    }

    @SubscribeEvent
    public void onLivingFall(@Nonnull LivingFallEvent event) {
        final EntityLivingBase entity = event.getEntityLiving();
        final float distanceFallen = event.getDistance();
        final float fallDamageMultiplier = event.getDamageMultiplier();

        final IAttributeInstance jump = entity.getAttributeMap().getAttributeInstance(JumpAttribute.Jump);
        if ((jump != null) && !jump.getModifiers().isEmpty()) {
            double jumpHeight = jump.getAttributeValue();
            jumpHeight = StringUtils.getAccurateDouble(jumpHeight);

            if (jumpHeight > 0.0D) {
                float newDistance = (float) (distanceFallen - jumpHeight);
                if (newDistance < 0.0F) {
                    newDistance = 0.0F;
                }
                event.setDistance(newDistance);
                entity.fallDistance = Math.max(newDistance, 0.0F);
            }
        }

        boolean cancel = Capabilities.getEntityProperties(entity, false, (prop, bool) -> {
            float fallDistance = event.getDistance();
            float damageMultiplier = event.getDamageMultiplier();

            Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
            for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                String key = entry.getKey();
                AbilityHolder value = entry.getValue();
                try {
                    IAbilityInterface ability = value.getAbility();
                    if ((ability instanceof IJumpAbility)) {
                        final IJumpAbility fall = (IJumpAbility) ability;
                        final float abilityDistance = fall.fallDistance(entity, fallDistance);
                        if (fallDistance != abilityDistance) {
                            fallDistance = abilityDistance;
                        }
                        final float abilityModifier = fall.fallDamageMultiplier(entity, damageMultiplier);
                        if (damageMultiplier != abilityModifier) {
                            damageMultiplier = abilityModifier;
                        }
                        final boolean abilityCancel = fall.fall(entity, fallDistance, damageMultiplier, bool);
                        if (bool != abilityCancel) {
                            bool = abilityCancel;
                        }
                    }
                } catch (Exception e) {
                    Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                    e.printStackTrace();
                }
            }
            if (fallDistance != distanceFallen) {
                event.setDistance(MathHelper.clamp(fallDistance, 0, fallDistance));
            }
            if (damageMultiplier != fallDamageMultiplier) {
                event.setDamageMultiplier(MathHelper.clamp(damageMultiplier, 0, damageMultiplier));
            }

            prop.getRaceHandler().fall(event);

            return this.isEventCanceled(event) || (event.getDistance() <= 0) || (event.getDamageMultiplier() <= 0) || bool;
        });
        if ((event.getDistance() <= 0) || (event.getDamageMultiplier() <= 0) || cancel) {
            this.cancelEvent(event);
        }
        if (!this.isEventCanceled(event)) {
            TrinketHelper.forEachAccessory(entity, (stack, item) -> item.eventLivingFall(stack, entity, event));
        }
    }

    @SubscribeEvent
    public void onMount(EntityMountEvent event) {
        if (event.getEntityMounting() instanceof EntityLivingBase) {
            final EntityLivingBase entity = (EntityLivingBase) event.getEntityMounting();
            Capabilities.getEntityProperties(entity, prop -> {
                final EntityRacePropertiesHandler handler = prop.getRaceHandler();
                try {
                    final boolean bool = event.isMounting() ? !handler.mountEntity(event.getEntityBeingMounted()) : !handler.dismountedEntity(event.getEntityBeingMounted());
                    if (bool) {
                        this.cancelEvent(event);
                    }
                } catch (final Exception e) {
                    e.printStackTrace();
                }
            });
        }
    }

    @SubscribeEvent
    public void onEntitySound(PlaySoundAtEntityEvent event) {
        final Entity entity = event.getEntity();
        if ((event.getSound() != null) && (entity instanceof EntityPlayer)) {
            final EntityPlayer player = (EntityPlayer) entity;
            final boolean stepSound = (event.getSound() == SoundEvents.BLOCK_STONE_STEP) || (event.getSound() == SoundEvents.BLOCK_GRASS_STEP) || (event.getSound() == SoundEvents.BLOCK_CLOTH_STEP) || (event.getSound() == SoundEvents.BLOCK_WOOD_STEP) || (event.getSound() == SoundEvents.BLOCK_GRAVEL_STEP) || (event.getSound() == SoundEvents.BLOCK_SAND_STEP) || (event.getSound() == SoundEvents.BLOCK_SNOW_STEP) || (event.getSound() == SoundEvents.BLOCK_GLASS_STEP) || (event.getSound() == SoundEvents.BLOCK_METAL_STEP) || (event.getSound() == SoundEvents.BLOCK_ANVIL_STEP) || (event.getSound() == SoundEvents.BLOCK_LADDER_STEP) || (event.getSound() == SoundEvents.BLOCK_SLIME_STEP);
            if (!stepSound) {
                return;
            }
            Capabilities.getEntityProperties(player, prop -> {
                // Race footstep replacement is disabled pending a separate sound-design pass.
                // final SoundEvent raceSound = prop.getRaceHandler().getStepSound();
                // if (raceSound != null) {
                //     event.setSound(raceSound);
                // }
                final boolean sizeMixin = player instanceof IRaceSizedPlayer;
                if (sizeMixin) {
                    return;
                }
                final boolean server = EntityHelper.isServerWorld(player);
                final boolean grounded = prop.isGrounded();
                final double horizontalSpeed = prop.getMovementHandler().getHorizontalSpeed();
                final boolean mute = server && !prop.isNormalSize() && grounded && horizontalSpeed <= 1.0E-5D;
                // Without the size Mixin, vanilla's size reset can produce stationary footsteps.
                if (mute) {
                    event.setVolume(0.0F);
                }
                DebugHelper.info(() -> "[Movement/StepSound] side=" + (server ? "server" : "client")
                        + " player=" + player.getName() + " id=" + player.getEntityId() + " tick=" + player.ticksExisted
                        + " dimension=" + player.dimension + " sound=" + event.getSound().getRegistryName()
                        + " wouldMute=" + mute + " normalSize=" + prop.isNormalSize()
                        + " sizeMixin=" + sizeMixin + " muted=" + mute
                        + " onGround=" + player.onGround + " grounded=" + grounded
                        + " horizontalSpeed=" + horizontalSpeed
                        + " pos=" + player.posX + "," + player.posY + "," + player.posZ
                        + " prevPos=" + player.prevPosX + "," + player.prevPosY + "," + player.prevPosZ
                        + " motion=" + player.motionX + "," + player.motionY + "," + player.motionZ
                        + " size=" + player.width + "x" + player.height + " box=" + player.getEntityBoundingBox());
            });
        }
    }
}
