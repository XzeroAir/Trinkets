package xzeroair.trinkets.util.config.potions;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;

public class PotionRecoveryConfig {

    public PotionRecoveryConfig(float health, float mana) {
        healthRecovery = health;
        manaRecovery = mana;
    }

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_HEALTH_RECOVERY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_HEALTH_RECOVERY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_HEALTH_RECOVERY)
    @Config.RangeDouble(min = 0, max = 100)
    public float healthRecovery;

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_MANA_RECOVERY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_MANA_RECOVERY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_MANA_RECOVERY)
    @Config.RangeDouble(min = 0, max = 100)
    public float manaRecovery;

}
