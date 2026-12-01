package xzeroair.trinkets.events;

import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.event.entity.living.PotionEvent.PotionApplicableEvent;
import net.minecraftforge.fml.common.eventhandler.Event.Result;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.api.TrinketHelper;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.traits.AbilityHandler.AbilityHolder;
import xzeroair.trinkets.traits.abilities.interfaces.IAbilityInterface;
import xzeroair.trinkets.traits.abilities.interfaces.IPotionAbility;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.rules.RuleEffects;

import java.util.Map;
import java.util.Map.Entry;

public class PotionHandler extends EventBaseHandler {

    public static final PotionHandler instance = new PotionHandler();

    @SubscribeEvent
    public void onPotionApplicable(PotionApplicableEvent event) {
        this.applyPotionRules(event);
        final EntityLivingBase entity = event.getEntityLiving();
        // DENY is a result, not cancellation: accessories still receive the event.
        TrinketHelper.forEachAccessory(entity, (stack, item) -> item.eventPotionApplicable(stack, entity, event));
    }

    protected void applyPotionRules(PotionApplicableEvent event) {
        if (RuleEffects.blocks(event.getEntityLiving(), event.getPotionEffect())) {
            event.setResult(Result.DENY);
            return;
        }
        final EntityLivingBase entity = event.getEntityLiving();
        if (!entity.isEntityAlive() || (EntityHelper.getWorld(entity) == null)) {
            return;
        }
        Capabilities.getEntityProperties(entity, prop -> {
            boolean cancel = false;
            Map<String, AbilityHolder> abilities = prop.getAbilityHandler().getActiveAbilities();
            if (prop.getRaceHandler().potionBeingApplied(event.getPotionEffect())) {
                cancel = true;
            }
            if (!cancel) {
                for (Entry<String, AbilityHolder> entry : abilities.entrySet()) {
                    final String key = entry.getKey();
                    final AbilityHolder holder = entry.getValue();
                    try {
                        final IAbilityInterface handler = holder.getAbility();
                        if (handler instanceof IPotionAbility) {
                            cancel = ((IPotionAbility) handler).potionApplied(entity, event.getPotionEffect(), cancel);
                        }
                    } catch (final Exception e) {
                        Trinkets.LOGGER.error("Trinkets had an Error with Potion Ability:{}", key);
                        e.printStackTrace();
                    }
                }
            }
            if (cancel) {
                event.setResult(Result.DENY);
            }
        });
    }
}
