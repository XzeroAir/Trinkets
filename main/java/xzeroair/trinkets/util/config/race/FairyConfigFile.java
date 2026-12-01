package xzeroair.trinkets.util.config.race;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.races.fairy.config.FairyConfig;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;

@Config(modid = Reference.MODID, name = "trinkets/races/fairy")
@Config.LangKey(ConstantsConfigLang.CONFIG_RACES_FAIRY)
public class FairyConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_FAIRY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_FAIRY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_FAIRY)
    public static FairyConfig FAIRY = new FairyConfig();
}
