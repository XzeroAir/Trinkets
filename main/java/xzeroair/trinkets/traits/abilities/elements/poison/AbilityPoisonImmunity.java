package xzeroair.trinkets.traits.abilities.elements.poison;

import xzeroair.trinkets.traits.abilities.elements.AbilityElementalImmunity;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.TrinketsRegistryNames;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityImmunityPoison;

public class AbilityPoisonImmunity extends AbilityElementalImmunity {

    protected final ConfigAbilityImmunityPoison CONFIG;

    public AbilityPoisonImmunity() {
        this(TrinketsConfig.SERVER.ABILITIES.POISON_IMMUNITY);
    }

    public AbilityPoisonImmunity(ConfigAbilityImmunityPoison config) {
        super(TrinketsRegistryNames.ModAbilities.IMMUNITY_POISON, "isPoison", config.ENABLED, config.PROTECTION);
        this.CONFIG = config;
        this.setAbilityEnabled(config.ENABLED);
    }

}