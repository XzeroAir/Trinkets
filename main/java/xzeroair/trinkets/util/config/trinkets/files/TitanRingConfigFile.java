package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.shared.TransformationRingConfig;

@Config(modid = Reference.MODID, name = "trinkets/items/transformation/titan_ring")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_TITAN)
public class TitanRingConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_TITAN_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_TITAN_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_TITAN)
    public static TransformationRingConfig TITAN_RING = new TransformationRingConfig();
}
