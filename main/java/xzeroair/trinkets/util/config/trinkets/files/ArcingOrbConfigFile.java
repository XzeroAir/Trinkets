package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.ConfigArcingOrb;

@Config(modid = Reference.MODID, name = "trinkets/items/arcing_orb")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_ARCING_ORB)
public class ArcingOrbConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_ARCING_ORB_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_ARCING_ORB_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_ARCING_ORB)
    public static ConfigArcingOrb ARCING_ORB = new ConfigArcingOrb();
}
