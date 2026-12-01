package xzeroair.trinkets.events;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.ArrowNockEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.races.faelis.RaceFaelis;
import xzeroair.trinkets.traits.AbilityHandler.AbilityHolder;
import xzeroair.trinkets.traits.abilities.interfaces.IAbilityInterface;
import xzeroair.trinkets.traits.abilities.interfaces.IBowAbility;
import xzeroair.trinkets.traits.abilities.interfaces.IInteractionAbility;
import xzeroair.trinkets.traits.abilities.interfaces.IItemUseAbility;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.compat.wizardry.WizardryCompatDiagnostics;
import xzeroair.trinkets.util.config.ConfigHelper;
import xzeroair.trinkets.util.config.ConfigHelper.MPRecoveryItem;
import xzeroair.trinkets.util.helpers.EntityHelper;

import java.util.Map;
import java.util.Map.Entry;

public class InteractionHandler extends EventBaseHandler {

    public static final InteractionHandler instance = new InteractionHandler();

    @SubscribeEvent
    public void onPlayerInteract(PlayerInteractEvent event) {
        this.interact(event);
        if (this.isEventCanceled(event)) {
            return;
        }
        if (event instanceof PlayerInteractEvent.EntityInteract) {
            this.interactEntity((PlayerInteractEvent.EntityInteract) event);
        } else if (event instanceof PlayerInteractEvent.RightClickItem) {
            this.rightClickItem((PlayerInteractEvent.RightClickItem) event);
        }
    }

    protected void interact(PlayerInteractEvent event) {
        Capabilities.getEntityProperties(event.getEntityLiving(), prop -> {

            try {
                prop.getRaceHandler().interact(event);
            } catch (final Exception e) {
                e.printStackTrace();
            }
        });
    }

    protected void interactEntity(PlayerInteractEvent.EntityInteract event) {
        Capabilities.getEntityProperties(event.getEntityLiving(), prop -> {

            prop.getRaceHandler().interactWithEntity(event);
        });
    }

    protected void rightClickItem(PlayerInteractEvent.RightClickItem event) {
        final EntityLivingBase entity = event.getEntityLiving();
        WizardryCompatDiagnostics.onWandUse(entity, event.getItemStack(), event.getHand());
        Capabilities.getEntityProperties(entity, prop -> {
            for (Entry<String, AbilityHolder> entry : prop.getAbilityHandler().getActiveAbilities().entrySet()) {
                try {
                    final IAbilityInterface ability = entry.getValue().getAbility();
                    if (ability instanceof IInteractionAbility) {
                        ((IInteractionAbility) ability).rightClickWithItem(entity, event.getWorld(), event.getItemStack(), event.getHand(), event.getFace(), event.getPos());
                    }
                } catch (final Exception e) {
                    Trinkets.LOGGER.error("Trinkets had an Error with Interaction Ability:{}", entry.getKey());
                    e.printStackTrace();
                }
            }
        });
    }

    @SubscribeEvent
    public void onItemUseStart(LivingEntityUseItemEvent.Start event) {
        final EntityLivingBase entity = event.getEntityLiving();
        Capabilities.getEntityProperties(entity, prop -> {
            final ItemStack stack = event.getItem();
            final int duration = event.getDuration();
            int dur = duration;
            Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
            for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                String key = entry.getKey();
                AbilityHolder holder = entry.getValue();
                try {
                    final IAbilityInterface handler = holder.getAbility();
                    if (handler instanceof IItemUseAbility) {
                        if (dur >= 0) {
                            dur = ((IItemUseAbility) handler).onItemStartUse(entity, stack, dur);
                        } else {
                            break;
                        }
                    }
                } catch (final Exception e) {
                    Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                    e.printStackTrace();
                }
            }
            if (duration != dur) {
                event.setDuration(dur);
            }
        });
    }

    @SubscribeEvent
    public void onItemUseTick(LivingEntityUseItemEvent.Tick event) {
        final EntityLivingBase entity = event.getEntityLiving();
        Capabilities.getEntityProperties(entity, prop -> {
            final ItemStack stack = event.getItem();
            final int duration = event.getDuration();
            int dur = duration;
            Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
            for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                String key = entry.getKey();
                AbilityHolder holder = entry.getValue();
                try {
                    final IAbilityInterface handler = holder.getAbility();
                    if (handler instanceof IItemUseAbility) {
                        if (dur >= 0) {
                            dur = ((IItemUseAbility) handler).onItemUseTick(entity, stack, dur);
                        } else {
                            break;
                        }
                    }
                } catch (final Exception e) {
                    Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                    e.printStackTrace();
                }
            }
            prop.getRaceHandler().bowDrawing(stack, dur);
            if (duration != dur) {
                event.setDuration(dur);
            }
        });
    }

    @SubscribeEvent
    public void onItemUseStop(LivingEntityUseItemEvent.Stop event) {
        final EntityLivingBase entity = event.getEntityLiving();
        Capabilities.getEntityProperties(entity, prop -> {
            final ItemStack stack = event.getItem();
            final int duration = event.getDuration();
            Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
            for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                String key = entry.getKey();
                AbilityHolder holder = entry.getValue();
                try {
                    final IAbilityInterface handler = holder.getAbility();
                    if (handler instanceof IItemUseAbility) {
                        ((IItemUseAbility) handler).onItemUseStop(entity, stack, duration);
                    }
                } catch (final Exception e) {
                    Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                    e.printStackTrace();
                }
            }

        });
    }

    @SubscribeEvent
    public void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        final EntityLivingBase entity = event.getEntityLiving();
        final ItemStack stack = event.getItem();

        final int duration = event.getDuration();
        Capabilities.getEntityProperties(entity, prop -> {
            Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
            for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                String key = entry.getKey();
                AbilityHolder holder = entry.getValue();
                try {
                    final IAbilityInterface handler = holder.getAbility();
                    if (handler instanceof IItemUseAbility) {
                        ((IItemUseAbility) handler).onItemUseFinish(entity, stack, duration);
                    }
                } catch (final Exception e) {
                    Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                    e.printStackTrace();
                }
            }
            RaceFaelis.applyMilkBonus(entity, prop, stack);
        });
        this.applyRecoveryItem(entity, stack, duration);
    }

    private void applyRecoveryItem(Entity entity, ItemStack stack, int duration) {
        if (!EntityHelper.isServerWorld(entity) || !TrinketsConfig.SERVER.MAGIC.mana_enabled) {
            return;
        }
        Capabilities.getMagicStats(entity, magic -> {
            final MPRecoveryItem recoveryItem = ConfigHelper.TrinketConfigStorage.getRecoveryItem(stack);
            if ((recoveryItem != null) && (recoveryItem.getAmount() != 0F)) {
                final float manaAdjustment = recoveryItem.isMultiplied() ? magic.getMaxMana() * (recoveryItem.getAmount() * 0.01F) : recoveryItem.getAmount();
                if (manaAdjustment != 0F) {
                    magic.addMana(manaAdjustment);
                }
            }
        });
    }

    @SubscribeEvent
    public void onArrowNock(ArrowNockEvent event) {
        Capabilities.getEntityProperties(event.getEntityLiving(), prop -> {
            try {
                prop.getRaceHandler().bowNocked(event);
            } catch (Exception e) {
                e.printStackTrace();
            }
            Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
            for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                String key = entry.getKey();
                AbilityHolder value = entry.getValue();
                try {
                    IAbilityInterface ability = value.getAbility();
                    if ((ability instanceof IBowAbility)) {
                        ((IBowAbility) ability).knockArrow(event);
                    }
                } catch (Exception e) {
                    Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                    e.printStackTrace();
                }
            }
        });
    }

    @SubscribeEvent
    public void onArrowLoose(ArrowLooseEvent event) {
        Capabilities.getEntityProperties(event.getEntityLiving(), prop -> {

            try {
                prop.getRaceHandler().bowUsed(event);
            } catch (final Exception e) {
                e.printStackTrace();
            }

            if (!this.isEventCanceled(event)) {
                Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
                for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                    String key = entry.getKey();
                    AbilityHolder value = entry.getValue();
                    if (this.isEventCanceled(event)) {
                        break;
                    }
                    try {
                        IAbilityInterface ability = value.getAbility();
                        if ((ability instanceof IBowAbility)) {
                            ((IBowAbility) ability).looseArrow(event);
                        }
                    } catch (Exception e) {
                        Trinkets.LOGGER.error("Trinkets had an Error with Ability:{}", key);
                        e.printStackTrace();
                    }
                }
            }
        });
    }
}
