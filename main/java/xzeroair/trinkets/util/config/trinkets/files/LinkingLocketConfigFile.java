package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.ClientConfig.ClientConfigItems.ClientConfigLinkingLocket;
import xzeroair.trinkets.util.config.trinkets.ConfigLinkingLocket;

@Config(modid = Reference.MODID, name = "trinkets/items/linking_locket")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_LINKING_LOCKET)
public class LinkingLocketConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_LINKING_LOCKET_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_LINKING_LOCKET_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_LINKING_LOCKET)
    public static ConfigLinkingLocket LINKING_LOCKET = new ConfigLinkingLocket();

    @Config.Name(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS)
    public static ClientConfigLinkingLocket CLIENT = new ClientConfigLinkingLocket();
}
