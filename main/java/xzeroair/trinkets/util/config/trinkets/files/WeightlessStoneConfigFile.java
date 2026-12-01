package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.ConfigWeightlessStone;

@Config(modid = Reference.MODID, name = "trinkets/items/weightless_stone")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_WEIGHTLESS_STONE)
public class WeightlessStoneConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_WEIGHTLESS_STONE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_WEIGHTLESS_STONE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_WEIGHTLESS_STONE)
    public static ConfigWeightlessStone WEIGHTLESS_STONE = new ConfigWeightlessStone();
}
