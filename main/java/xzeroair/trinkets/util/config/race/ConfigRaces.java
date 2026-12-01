package xzeroair.trinkets.util.config.race;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.races.dragon.config.DragonConfig;
import xzeroair.trinkets.races.dwarf.config.DwarfConfig;
import xzeroair.trinkets.races.elf.config.ElfConfig;
import xzeroair.trinkets.races.faelis.config.FaelisConfig;
import xzeroair.trinkets.races.fairy.config.FairyConfig;
import xzeroair.trinkets.races.goblin.config.GoblinConfig;
import xzeroair.trinkets.races.human.config.HumanConfig;
import xzeroair.trinkets.races.slime.config.SlimeConfig;
import xzeroair.trinkets.races.taurus.config.TaurusConfig;
import xzeroair.trinkets.races.titan.config.TitanConfig;
import xzeroair.trinkets.util.ConstantsConfigLang;

public class ConfigRaces {

    public ConfigRaces() {
    }

    @Config.RequiresWorldRestart
    @Config.Name("00. " + ConstantsConfigLang.CONFIG_RACES_MENU_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_MENU_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_MENU)
    public boolean SELECTION_MENU = false;

    @Config.RequiresWorldRestart
    @Config.Name("01. " + ConstantsConfigLang.CONFIG_RACES_MENU_BLACKLIST_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_MENU_BLACKLIST_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_MENU_BLACKLIST)
    public String[] BLACKLIST = {
            "Dragon",
            "Taurus"
    };

    @Config.RequiresWorldRestart
    @Config.Name("02. " + ConstantsConfigLang.CONFIG_RACES_DEFAULT_HUMAN_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_DEFAULT_HUMAN_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_DEFAULT_HUMAN)
    public boolean DEFAULT_HUMAN = true;

    @Config.RequiresWorldRestart
    @Config.Name("03. " + ConstantsConfigLang.CONFIG_RACES_MENU_ELEMENT_BLACKLIST_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_MENU_ELEMENT_BLACKLIST_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_MENU_ELEMENT_BLACKLIST)
    public String[] ELEMENT_BLACKLIST = {};

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_HUMAN_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_HUMAN_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_HUMAN)
    @Config.Ignore
    public HumanConfig HUMAN = HumanConfigFile.HUMAN;

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_ELF_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_ELF_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_ELF)
    @Config.Ignore
    public ElfConfig ELF = ElfConfigFile.ELF;

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_DWARF_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_DWARF_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_DWARF)
    @Config.Ignore
    public DwarfConfig DWARF = DwarfConfigFile.DWARF;

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_FAIRY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_FAIRY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_FAIRY)
    @Config.Ignore
    public FairyConfig FAIRY = FairyConfigFile.FAIRY;

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_FAELIS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_FAELIS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_FAELIS)
    @Config.Ignore
    public FaelisConfig FAELIS = FaelisConfigFile.FAELIS;

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_GOBLIN_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_GOBLIN_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_GOBLIN)
    @Config.Ignore
    public GoblinConfig GOBLIN = GoblinConfigFile.GOBLIN;

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_SLIME_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_SLIME_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_SLIME)
    @Config.Ignore
    public SlimeConfig SLIME = SlimeConfigFile.SLIME;

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_TITAN_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_TITAN_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_TITAN)
    @Config.Ignore
    public TitanConfig TITAN = TitanConfigFile.TITAN;

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_TAURUS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_TAURUS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_TAURUS)
    @Config.Ignore
    public TaurusConfig TAURUS = TaurusConfigFile.TAURUS;

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_DRAGON_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_DRAGON_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_DRAGON)
    @Config.Ignore
    public DragonConfig DRAGON = DragonConfigFile.DRAGON;


}
