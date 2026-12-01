package xzeroair.trinkets.traits.abilities.elements.dark;

import xzeroair.trinkets.traits.abilities.elements.AbilityElementalImmunity;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.TrinketsRegistryNames;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityImmunityDark;

public class AbilityDarkImmunity extends AbilityElementalImmunity {

    public AbilityDarkImmunity() {
        this(TrinketsConfig.SERVER.ABILITIES.DARK_IMMUNITY);
    }

    public AbilityDarkImmunity(ConfigAbilityImmunityDark config) {
        super(TrinketsRegistryNames.ModAbilities.IMMUNITY_DARK, "isDark", config.ENABLED, config.PROTECTION);
    }
}
