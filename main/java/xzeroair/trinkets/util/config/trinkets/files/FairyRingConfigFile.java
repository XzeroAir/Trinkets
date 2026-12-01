package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.shared.TransformationRingConfig;

@Config(modid = Reference.MODID, name = "trinkets/items/transformation/fairy_ring")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_FAIRY)
public class FairyRingConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_FAIRY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_FAIRY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_FAIRY)
    public static TransformationRingConfig FAIRY_RING = new TransformationRingConfig();
}
