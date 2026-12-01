package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.shared.TransformationRingConfig;

@Config(modid = Reference.MODID, name = "trinkets/items/transformation/goblin_ring")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_GOBLIN)
public class GoblinRingConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_GOBLIN_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_GOBLIN_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_GOBLIN)
    public static TransformationRingConfig GOBLIN_RING = new TransformationRingConfig();
}
