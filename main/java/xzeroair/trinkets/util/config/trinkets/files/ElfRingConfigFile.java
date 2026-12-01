package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.trinkets.shared.TransformationRingConfig;

@Config(modid = Reference.MODID, name = "trinkets/items/transformation/elf_ring")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_ELF)
public class ElfRingConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_ELF_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_ELF_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_ELF)
    public static TransformationRingConfig ELF_RING = new TransformationRingConfig();
}
