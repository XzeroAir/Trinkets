package xzeroair.trinkets.util.config.race;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.races.human.config.HumanConfig;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;

/** Declares the Human config file and shares its settings object with ConfigRaces. */
@Config(modid = Reference.MODID, name = "trinkets/races/human")
@Config.LangKey(ConstantsConfigLang.CONFIG_RACES_HUMAN)
public class HumanConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_HUMAN_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_HUMAN_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_HUMAN)
    public static HumanConfig HUMAN = new HumanConfig();
}
