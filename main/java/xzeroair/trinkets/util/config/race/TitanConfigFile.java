package xzeroair.trinkets.util.config.race;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.races.titan.config.TitanConfig;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;

@Config(modid = Reference.MODID, name = "trinkets/races/titan")
@Config.LangKey(ConstantsConfigLang.CONFIG_RACES_TITAN)
public class TitanConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_TITAN_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_TITAN_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_TITAN)
    public static TitanConfig TITAN = new TitanConfig();
}
