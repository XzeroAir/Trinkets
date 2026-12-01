package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.ConfigGlowRing;

@Config(modid = Reference.MODID, name = "trinkets/items/glow_ring")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_GLOW_RING)
public class GlowRingConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_GLOW_RING_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_GLOW_RING_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_GLOW_RING)
    public static ConfigGlowRing GLOW_RING = new ConfigGlowRing();
}
