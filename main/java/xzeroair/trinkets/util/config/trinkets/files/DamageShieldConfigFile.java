package xzeroair.trinkets.util.config.trinkets.files;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.ClientConfig.ClientConfigItems.ClientConfigDamageShield;
import xzeroair.trinkets.util.config.trinkets.ConfigDamageShield;

@Config(modid = Reference.MODID, name = "trinkets/items/damage_shield")
@Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_SHIELD_OF_HONOR)
public class DamageShieldConfigFile {

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_SHIELD_OF_HONOR_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_SHIELD_OF_HONOR_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_SHIELD_OF_HONOR)
    public static ConfigDamageShield DAMAGE_SHIELD = new ConfigDamageShield();

    @Config.Name(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS)
    public static ClientConfigDamageShield CLIENT = new ClientConfigDamageShield();
}
