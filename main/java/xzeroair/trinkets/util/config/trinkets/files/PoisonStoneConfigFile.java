package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.ConfigPoisonStone;

@Config(modid = Reference.MODID, name = "trinkets/items/poison_stone")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_POISON_STONE)
public class PoisonStoneConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_POISON_STONE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_POISON_STONE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_POISON_STONE)
    public static ConfigPoisonStone POISON_STONE = new ConfigPoisonStone();
}
