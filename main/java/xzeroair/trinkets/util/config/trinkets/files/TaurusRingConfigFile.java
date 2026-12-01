package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.shared.TransformationRingConfig;

@Config(modid = Reference.MODID, name = "trinkets/items/transformation/taurus_ring")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_TAURUS)
public class TaurusRingConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_TAURUS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_TAURUS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_TAURUS)
    public static TransformationRingConfig TAURUS_RING = new TransformationRingConfig();
}
