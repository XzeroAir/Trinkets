package xzeroair.trinkets.util.config.abilities;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.damage.DamageRulePool.HealingBasis;
import xzeroair.trinkets.util.damage.DamageRulePool.ProtectionMode;

/** Gives each ability owner its own configurable elemental protections. */
public class ConfigElementalProtection {

    @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_PROTECTION_MODE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_PROTECTION_MODE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_PROTECTION_MODE)
    @Config.RequiresWorldRestart
    public ProtectionMode MODE = ProtectionMode.RESISTANCE;

    @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_PROTECTION_AMOUNT_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_PROTECTION_AMOUNT_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_PROTECTION_AMOUNT)
    @Config.RangeDouble(min = 0D)
    @Config.RequiresWorldRestart
    public double AMOUNT = 100D;

    @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_PROTECTION_CALCULATION_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_PROTECTION_CALCULATION_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_PROTECTION_CALCULATION)
    @Config.RequiresWorldRestart
    public HealingBasis OVERHEAL_CALCULATION = HealingBasis.ARMOR;

    public ConfigElementalProtection() {
    }

    public ConfigElementalProtection(ProtectionMode mode, double amount) {
        this.MODE = mode;
        this.AMOUNT = amount;
    }
}
