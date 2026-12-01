package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.ClientConfig.ClientConfigItems.ClientConfigFaelisClaw;
import xzeroair.trinkets.util.config.trinkets.ConfigFaelisClaw;

@Config(modid = Reference.MODID, name = "trinkets/items/faelis_claw")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_FAELIS_CLAWS)
public class FaelisClawConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_FAELIS_CLAWS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_FAELIS_CLAWS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_FAELIS_CLAWS)
    public static ConfigFaelisClaw FAELIS_CLAW = new ConfigFaelisClaw();

    @Config.Name(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS)
    public static ClientConfigFaelisClaw CLIENT = new ClientConfigFaelisClaw();
}
