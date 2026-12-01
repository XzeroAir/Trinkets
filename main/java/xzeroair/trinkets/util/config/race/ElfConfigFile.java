package xzeroair.trinkets.util.config.race;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.races.elf.config.ElfConfig;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;

@Config(modid = Reference.MODID, name = "trinkets/races/elf")
@Config.LangKey(ConstantsConfigLang.CONFIG_RACES_ELF)
public class ElfConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_ELF_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_ELF_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_ELF)
    public static ElfConfig ELF = new ElfConfig();
}
