package xzeroair.trinkets.util.config.race;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.races.goblin.config.GoblinConfig;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;

@Config(modid = Reference.MODID, name = "trinkets/races/goblin")
@Config.LangKey(ConstantsConfigLang.CONFIG_RACES_GOBLIN)
public class GoblinConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_GOBLIN_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_GOBLIN_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_GOBLIN)
    public static GoblinConfig GOBLIN = new GoblinConfig();
}
