package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.shared.TransformationRingConfig;

@Config(modid = Reference.MODID, name = "trinkets/items/transformation/dwarf_ring")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_DWARF)
public class DwarfRingConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_DWARF_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_DWARF_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_DWARF)
    public static TransformationRingConfig DWARF_RING = new TransformationRingConfig();
}
