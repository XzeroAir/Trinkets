package xzeroair.trinkets.util.config.race;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.races.dwarf.config.DwarfConfig;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;

@Config(modid = Reference.MODID, name = "trinkets/races/dwarf")
@Config.LangKey(ConstantsConfigLang.CONFIG_RACES_DWARF)
public class DwarfConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_DWARF_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_DWARF_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_DWARF)
    public static DwarfConfig DWARF = new DwarfConfig();
}
