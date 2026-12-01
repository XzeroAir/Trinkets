package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.shared.TransformationRingConfig;

@Config(modid = Reference.MODID, name = "trinkets/items/transformation/faelis_ring")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_FAELIS)
public class FaelisRingConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_FAELIS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_FAELIS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_FAELIS)
    public static TransformationRingConfig FAELIS_RING = new TransformationRingConfig();
}
