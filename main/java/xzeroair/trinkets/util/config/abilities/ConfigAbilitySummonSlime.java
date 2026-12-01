package xzeroair.trinkets.util.config.abilities;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.entity.wrapper.ShoulderDismountMode;
import xzeroair.trinkets.util.ConstantsConfigLang;

public class ConfigAbilitySummonSlime {

    @Config.RequiresWorldRestart
    @Config.Name("00. " + ConstantsConfigLang.REGISTRY_ENABLED_NAME)
    @Config.Comment(ConstantsConfigLang.REGISTRY_ENABLED_COMMENT)
    @Config.LangKey(ConstantsConfigLang.REGISTRY_ENABLED)
    public boolean ENABLED = true;

    @Config.Name("01. " + ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_HEALTH_COST_PERCENTAGE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_HEALTH_COST_PERCENTAGE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_HEALTH_COST_PERCENTAGE)
    @Config.RangeDouble(min = 0, max = 1)
    public float HEALTH_COST_PERCENTAGE = 0.25F;

    @Config.Name("02. " + ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_SHOULDER_DISMOUNT_MODE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_SHOULDER_DISMOUNT_MODE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_SHOULDER_DISMOUNT_MODE)
    public ShoulderDismountMode SHOULDER_DISMOUNT_MODE = ShoulderDismountMode.SNEAK;

    @Config.Name("03. " + ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_HEALTH_PER_KILL_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_HEALTH_PER_KILL_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_HEALTH_PER_KILL)
    @Config.RangeDouble(min = 0, max = 100)
    public float HEALTH_PER_KILL = 2.0F;

    @Config.Name("04. " + ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_MAXIMUM_SUMMON_HEALTH_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_MAXIMUM_SUMMON_HEALTH_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_MAXIMUM_SUMMON_HEALTH)
    @Config.RangeDouble(min = 1, max = 1000)
    public float MAXIMUM_SUMMON_HEALTH = 40.0F;

    @Config.Name("05. " + ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_FOLLOW_TELEPORT_DISTANCE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_FOLLOW_TELEPORT_DISTANCE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_FOLLOW_TELEPORT_DISTANCE)
    @Config.RangeDouble(min = 8, max = 128)
    public float FOLLOW_TELEPORT_DISTANCE = 24.0F;

    @Config.Name("06. " + ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_KILL_REGENERATION_DURATION_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_KILL_REGENERATION_DURATION_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_KILL_REGENERATION_DURATION)
    @Config.RangeInt(min = 0, max = 1200)
    public int KILL_REGENERATION_DURATION = 100;

    @Config.Name("07. " + ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_SLIMEBALL_HEALING_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_SLIMEBALL_HEALING_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_SLIMEBALL_HEALING)
    @Config.RangeDouble(min = 0, max = 100)
    public float SLIMEBALL_HEALING = 4.0F;

    @Config.Name("09. " + ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_MAXIMUM_ACTIVE_SUMMONS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_MAXIMUM_ACTIVE_SUMMONS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_MAXIMUM_ACTIVE_SUMMONS)
    @Config.RangeInt(min = 1, max = 12)
    public int MAXIMUM_ACTIVE_SUMMONS = 3;

    @Config.Name("10. " + ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_SUMMON_FOOD_ITEM_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_SUMMON_FOOD_ITEM_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_SUMMON_FOOD_ITEM)
    public String SUMMON_FOOD_ITEM = "{\"item\":\"minecraft:slime_ball\"}";
}
