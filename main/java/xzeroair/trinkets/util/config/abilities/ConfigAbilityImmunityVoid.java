package xzeroair.trinkets.util.config.abilities;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;

public class ConfigAbilityImmunityVoid {

    @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_PROTECTION_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_PROTECTION_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_PROTECTION)
    public ConfigElementalProtection PROTECTION = new ConfigElementalProtection();

    public ConfigAbilityImmunityVoid() {
        this(true);
    }

    public ConfigAbilityImmunityVoid(boolean enabled) {
        this.ENABLED = enabled;
    }

    @Config.RequiresWorldRestart
    @Config.Name("00. " + ConstantsConfigLang.REGISTRY_ENABLED_NAME)
    @Config.Comment(ConstantsConfigLang.REGISTRY_ENABLED_COMMENT)
    @Config.LangKey(ConstantsConfigLang.REGISTRY_ENABLED)
    public boolean ENABLED;
}
