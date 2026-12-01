package xzeroair.trinkets.util.config.compat;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;

public class ConfigWizardryCompat {

    @Config.Name(ConstantsConfigLang.CONFIG_WIZARDRY_PLAYER_MANA_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_WIZARDRY_PLAYER_MANA_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_WIZARDRY_PLAYER_MANA)
    public boolean PLAYER_MANA = true;

    @Config.Name(ConstantsConfigLang.CONFIG_WIZARDRY_RECHARGE_ENABLED_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_WIZARDRY_RECHARGE_ENABLED_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_WIZARDRY_RECHARGE_ENABLED)
    public boolean recharge_enabled = true;

    @Config.Name(ConstantsConfigLang.CONFIG_WIZARDRY_RECHARGE_AMOUNT_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_WIZARDRY_RECHARGE_AMOUNT_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_WIZARDRY_RECHARGE_AMOUNT)
    @Config.RangeInt(min = 1)
    public int wand_mana_per_pulse = 1;

    @Config.Name(ConstantsConfigLang.CONFIG_WIZARDRY_RECHARGE_TICKS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_WIZARDRY_RECHARGE_TICKS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_WIZARDRY_RECHARGE_TICKS)
    @Config.RangeInt(min = 1)
    public int ticks_per_pulse = 20;

}
