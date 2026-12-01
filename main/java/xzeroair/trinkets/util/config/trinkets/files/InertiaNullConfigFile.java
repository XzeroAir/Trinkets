package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.ConfigInertiaNull;

@Config(modid = Reference.MODID, name = "trinkets/items/inertia_null")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_NULL_STONE)
public class InertiaNullConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_NULL_STONE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_NULL_STONE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_NULL_STONE)
    public static ConfigInertiaNull INERTIA_NULL = new ConfigInertiaNull();
}
