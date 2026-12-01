package xzeroair.trinkets.util.config.race;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.races.taurus.config.TaurusConfig;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;

@Config(modid = Reference.MODID, name = "trinkets/races/taurus")
@Config.LangKey(ConstantsConfigLang.CONFIG_RACES_TAURUS)
public class TaurusConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_TAURUS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_TAURUS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_TAURUS)
    public static TaurusConfig TAURUS = new TaurusConfig();
}
