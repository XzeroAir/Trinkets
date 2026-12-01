package xzeroair.trinkets.util.compat.enhancedvisuals;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import xzeroair.trinkets.api.TrinketHelper;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.events.EventBaseHandler;
import xzeroair.trinkets.traits.abilities.interfaces.IAbilityInterface;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.TrinketsRegistryNames;

public class EnhancedVisualsRenderEvent extends EventBaseHandler {

    public static EnhancedVisualsRenderEvent instance = new EnhancedVisualsRenderEvent();

    Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void FireParticlesEvent(team.creative.enhancedvisuals.api.event.FireParticlesEvent event) {
        if (EnhancedVisualsCompat.isModEnabled() && (mc.player != null) && hasEnabledAbility(TrinketsRegistryNames.ModAbilities.ENHANCED_VISUALS_GRITLESS)) {
            event.setFireSplashes(0);
            event.setDuration(0, 0);
        }
    }

    @SubscribeEvent
    public void EndermenEvent(team.creative.enhancedvisuals.api.event.SelectEndermanEvent event) {
        if (EnhancedVisualsCompat.isModEnabled() && (mc.player != null) && !this.isEventCanceled(event)) {
            if (TrinketHelper.entityHasAbility(mc.player, Reference.MODID + ":" + TrinketsRegistryNames.ModAbilities.ENHANCED_VISUALS_STATIC)) {
                this.cancelEvent(event);
            }
        }
    }

    @SubscribeEvent
    public void SplashEvent(team.creative.enhancedvisuals.api.event.SplashEvent event) {
        if (EnhancedVisualsCompat.isModEnabled() && (mc.player != null) && !this.isEventCanceled(event)) {
            if (hasEnabledAbility(TrinketsRegistryNames.ModAbilities.ENHANCED_VISUALS_SPLASH)) {
                this.cancelEvent(event);
            }
        }
    }

    @SubscribeEvent
    public void VisualExplosionEvent(team.creative.enhancedvisuals.api.event.VisualExplosionEvent event) {
        if (EnhancedVisualsCompat.isModEnabled() && (mc.player != null) && !this.isEventCanceled(event)) {
            if (hasEnabledAbility(TrinketsRegistryNames.ModAbilities.ENHANCED_VISUALS_BLUR)) {
                this.cancelEvent(event);
            }
        }
    }

    private boolean hasEnabledAbility(String abilityName) {
        return Capabilities.getEntityProperties(mc.player, false, (prop, rtn) -> {
            IAbilityInterface ability = prop.getAbilityHandler().getAbility(Reference.MODID + ":" + abilityName);
            return ability != null && ability.isAbilityEnabled();
        });
    }
}
