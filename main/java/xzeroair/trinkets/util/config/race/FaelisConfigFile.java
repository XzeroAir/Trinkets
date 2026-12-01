package xzeroair.trinkets.util.config.race;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.races.faelis.config.FaelisConfig;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;

@Config(modid = Reference.MODID, name = "trinkets/races/faelis")
@Config.LangKey(ConstantsConfigLang.CONFIG_RACES_FAELIS)
public class FaelisConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_FAELIS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_FAELIS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_FAELIS)
    public static FaelisConfig FAELIS = new FaelisConfig();
}
