package xzeroair.trinkets.traits.abilities.elements.water;

import xzeroair.trinkets.traits.abilities.elements.AbilityElementalImmunity;
import xzeroair.trinkets.traits.abilities.interfaces.IElementalImmunityAbility;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.TrinketsRegistryNames;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityImmunityWater;

public class AbilityWaterImmunity extends AbilityElementalImmunity implements IElementalImmunityAbility {

    protected final ConfigAbilityImmunityWater CONFIG;

    public AbilityWaterImmunity() {
        this(TrinketsConfig.SERVER.ABILITIES.WATER_IMMUNITY);
    }

    public AbilityWaterImmunity(ConfigAbilityImmunityWater config) {
        super(TrinketsRegistryNames.ModAbilities.IMMUNITY_WATER, "isWater", config.ENABLED, config.PROTECTION);
        this.CONFIG = config;
        this.setAbilityEnabled(config.ENABLED);
    }

}