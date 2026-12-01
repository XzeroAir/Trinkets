package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.dragoneye.ConfigDragonsEye;

@Config(modid = Reference.MODID, name = "trinkets/items/dragon_eye")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_DRAGONS_EYE)
public class DragonEyeConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_DRAGONS_EYE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_DRAGONS_EYE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_DRAGONS_EYE)
    public static ConfigDragonsEye DRAGON_EYE = new ConfigDragonsEye();
}
