package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.shared.TransformationRingConfig;

@Config(modid = Reference.MODID, name = "trinkets/items/transformation/slime_ring")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_SLIME)
public class SlimeRingConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_SLIME_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_SLIME_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_SLIME)
    public static TransformationRingConfig SLIME_RING = new TransformationRingConfig();
}
