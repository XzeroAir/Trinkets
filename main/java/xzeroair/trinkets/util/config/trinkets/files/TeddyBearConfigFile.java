package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.ConfigTeddyBear;

@Config(modid = Reference.MODID, name = "trinkets/items/teddy_bear")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_TEDDY_BEAR)
public class TeddyBearConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_TEDDY_BEAR_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_TEDDY_BEAR_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_TEDDY_BEAR)
    public static ConfigTeddyBear TEDDY_BEAR = new ConfigTeddyBear();
}
