package xzeroair.trinkets.util.config.race;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.races.slime.config.SlimeConfig;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;

@Config(modid = Reference.MODID, name = "trinkets/races/slime")
@Config.LangKey(ConstantsConfigLang.CONFIG_RACES_SLIME)
public class SlimeConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_SLIME_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_SLIME_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_SLIME)
    public static SlimeConfig SLIME = new SlimeConfig();
}
