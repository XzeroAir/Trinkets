package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.ConfigPolarizedStone;

@Config(modid = Reference.MODID, name = "trinkets/items/polarized_stone")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_POLARIZED_STONE)
public class PolarizedStoneConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_POLARIZED_STONE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_POLARIZED_STONE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_POLARIZED_STONE)
    public static ConfigPolarizedStone POLARIZED_STONE = new ConfigPolarizedStone();
}
