package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.ClientConfig.ClientConfigItems.ClientConfigSeaStone;
import xzeroair.trinkets.util.config.trinkets.ConfigSeaStone;

@Config(modid = Reference.MODID, name = "trinkets/items/sea_stone")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_SEA_STONE)
public class SeaStoneConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_SEA_STONE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_SEA_STONE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_SEA_STONE)
    public static ConfigSeaStone SEA_STONE = new ConfigSeaStone();

    @Config.Name(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS)
    public static ClientConfigSeaStone CLIENT = new ClientConfigSeaStone();
}
