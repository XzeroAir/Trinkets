package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.ClientConfig.ClientConfigItems.ClientConfigEnderCrown;
import xzeroair.trinkets.util.config.trinkets.ConfigEnderCrown;

@Config(modid = Reference.MODID, name = "trinkets/items/ender_crown")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_ENDER_CROWN)
public class EnderCrownConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_ENDER_CROWN_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_ENDER_CROWN_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_ENDER_CROWN)
    public static ConfigEnderCrown ENDER_CROWN = new ConfigEnderCrown();

    @Config.Name(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS)
    public static ClientConfigEnderCrown CLIENT = new ClientConfigEnderCrown();
}
