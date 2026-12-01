package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.ConfigGreaterInertia;

@Config(modid = Reference.MODID, name = "trinkets/items/greater_inertia")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_INERTIA_STONE)
public class GreaterInertiaConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_INERTIA_STONE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_INERTIA_STONE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_INERTIA_STONE)
    public static ConfigGreaterInertia GREATER_INERTIA = new ConfigGreaterInertia();
}
