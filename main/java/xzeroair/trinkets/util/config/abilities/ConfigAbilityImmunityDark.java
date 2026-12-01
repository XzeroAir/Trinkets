package xzeroair.trinkets.util.config.abilities;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.damage.DamageRulePool.ProtectionMode;

public class ConfigAbilityImmunityDark {

    @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_PROTECTION_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_PROTECTION_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_PROTECTION)
    public ConfigElementalProtection PROTECTION = new ConfigElementalProtection(ProtectionMode.RESISTANCE_WITH_OVERHEAL, 200D);

    public ConfigAbilityImmunityDark() {
        this(3600);
    }

    public ConfigAbilityImmunityDark(int duration) {
        this(duration, true);
    }

    public ConfigAbilityImmunityDark(boolean enabled) {
        this(3600, enabled);
    }

    public ConfigAbilityImmunityDark(int duration, boolean enabled) {
        this.DURATION = duration;
        this.ENABLED = enabled;
    }

    public ConfigAbilityImmunityDark(boolean enabled, ProtectionMode mode, double amount) {
        this(enabled);
        this.PROTECTION.MODE = mode;
        this.PROTECTION.AMOUNT = amount;
    }

    @Config.RequiresWorldRestart
    @Config.Name("00. " + ConstantsConfigLang.REGISTRY_ENABLED_NAME)
    @Config.Comment(ConstantsConfigLang.REGISTRY_ENABLED_COMMENT)
    @Config.LangKey(ConstantsConfigLang.REGISTRY_ENABLED)
    public boolean ENABLED;


    @Config.Ignore
    @Config.RequiresMcRestart
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_DURATION_COMMENT)
    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_DURATION_NAME)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_DURATION)
    public int DURATION;

}
