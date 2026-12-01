package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.shared.TransformationRingConfig;

@Config(modid = Reference.MODID, name = "trinkets/items/transformation/dragon_ring")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_DRAGON)
public class DragonRingConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_DRAGON_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_DRAGON_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_DRAGON)
    public static TransformationRingConfig DRAGON_RING = new TransformationRingConfig();
}
