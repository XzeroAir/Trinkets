package xzeroair.trinkets.util.config.abilities;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;

public class ConfigAbilityBouncy {

    @Config.RequiresWorldRestart
    @Config.Name("00. " + ConstantsConfigLang.REGISTRY_ENABLED_NAME)
    @Config.Comment(ConstantsConfigLang.REGISTRY_ENABLED_COMMENT)
    @Config.LangKey(ConstantsConfigLang.REGISTRY_ENABLED)
    public boolean ENABLED = true;

    @Config.Name("01. " + ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_BOUNCE_MULTIPLIER_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_BOUNCE_MULTIPLIER_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_BOUNCE_MULTIPLIER)
    @Config.RangeDouble(min = 0, max = 2)
    public float BOUNCE_MULTIPLIER = 0.8F;

    @Config.Name("02. " + ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_FALL_DISTANCE_MULTIPLIER_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_FALL_DISTANCE_MULTIPLIER_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_FALL_DISTANCE_MULTIPLIER)
    @Config.RangeDouble(min = 0, max = 2)
    public float FALL_DISTANCE_MULTIPLIER = 0.1F;

    @Config.Name("03. " + ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_MAX_BOUNCE_VELOCITY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_MAX_BOUNCE_VELOCITY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_MAX_BOUNCE_VELOCITY)
    @Config.RangeDouble(min = 0, max = 10)
    public float MAX_BOUNCE_VELOCITY = 1.5F;

    @Config.Name("04. " + ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_MINIMUM_REPEAT_BOUNCE_VELOCITY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_MINIMUM_REPEAT_BOUNCE_VELOCITY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_MINIMUM_REPEAT_BOUNCE_VELOCITY)
    @Config.RangeDouble(min = 0, max = 10)
    public float MINIMUM_REPEAT_BOUNCE_VELOCITY = 0.4F;

    @Config.Name("05. " + ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_MINIMUM_FALL_DISTANCE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_MINIMUM_FALL_DISTANCE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_MINIMUM_FALL_DISTANCE)
    @Config.RangeDouble(min = 0, max = 100)
    public float MINIMUM_FALL_DISTANCE = 2F;

    @Config.Name("06. " + ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_FALL_DAMAGE_MULTIPLIER_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_FALL_DAMAGE_MULTIPLIER_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_FALL_DAMAGE_MULTIPLIER)
    @Config.RangeDouble(min = 0, max = 1)
    public float FALL_DAMAGE_MULTIPLIER = 0F;
}
