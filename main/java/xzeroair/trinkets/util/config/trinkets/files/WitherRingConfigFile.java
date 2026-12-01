package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.ConfigWitherRing;

@Config(modid = Reference.MODID, name = "trinkets/items/wither_ring")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_WITHER_RING)
public class WitherRingConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_WITHER_RING_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_WITHER_RING_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_WITHER_RING)
    public static ConfigWitherRing WITHER_RING = new ConfigWitherRing();
}
