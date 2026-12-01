package xzeroair.trinkets.util.config.abilities;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;

public class ConfigAbilityWellRested {

    private final String LANG_PREFIX = ConstantsConfigLang.CONFIG_ABILITIES_WELL_RESTED;

    public ConfigAbilityWellRested() {

    }

    @Config.RequiresWorldRestart
    @Config.Name("00. " + ConstantsConfigLang.REGISTRY_ENABLED_NAME)
    @Config.Comment(ConstantsConfigLang.REGISTRY_ENABLED_COMMENT)
    @Config.LangKey(ConstantsConfigLang.REGISTRY_ENABLED)
    public boolean ENABLED = true;

    @Config.Name("01. " + ConstantsConfigLang.CONFIG_ABILITIES_WELL_RESTED_BUFFS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_WELL_RESTED_BUFFS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_WELL_RESTED_BUFFS)
    public String[] SLEEP_BONUSES = new String[]{
            "{\"id\":\"minecraft:regeneration\",\"duration\":300,\"amplifier\":0}",
            "{\"id\":\"minecraft:luck\",\"duration\":600,\"amplifier\":0}",
            "{\"id\":\"minecraft:health_boost\",\"duration\":3600,\"amplifier\":1}"
    };

    @Config.Name("02. " + ConstantsConfigLang.CONFIG_ABILITIES_WELL_RESTED_BUFFS_RANDOM_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_WELL_RESTED_BUFFS_RANDOM_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_WELL_RESTED_BUFFS_RANDOM)
    public int SLEEP_BONUSES_RANDOM = 0;
}
