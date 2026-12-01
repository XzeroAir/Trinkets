package xzeroair.trinkets.util.config.race;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.races.dragon.config.DragonConfig;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;

@Config(modid = Reference.MODID, name = "trinkets/races/dragon")
@Config.LangKey(ConstantsConfigLang.CONFIG_RACES_DRAGON)
public class DragonConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_DRAGON_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_DRAGON_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_DRAGON)
    public static DragonConfig DRAGON = new DragonConfig();
}
