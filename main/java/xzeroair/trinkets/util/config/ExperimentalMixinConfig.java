package xzeroair.trinkets.util.config;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;

public class ExperimentalMixinConfig {

    @Config.Name(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_ARROW_ITEM_ACCESS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_ARROW_ITEM_ACCESS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_ARROW_ITEM_ACCESS)
    @Config.RequiresMcRestart
    public boolean ARROW_ITEM_ACCESS = true;

    @Config.Name(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_RACE_SCALED_PLAYER_DIMENSIONS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_RACE_SCALED_PLAYER_DIMENSIONS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_RACE_SCALED_PLAYER_DIMENSIONS)
    @Config.RequiresMcRestart
    public boolean RACE_SCALED_PLAYER_DIMENSIONS = true;

    @Config.Name(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_RACE_SCALED_PLAYER_SHADOWS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_RACE_SCALED_PLAYER_SHADOWS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_RACE_SCALED_PLAYER_SHADOWS)
    @Config.RequiresMcRestart
    public boolean RACE_SCALED_PLAYER_SHADOWS = true;

    @Config.Name(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_AQUA_ACROBATICS_PLAYER_SIZE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_AQUA_ACROBATICS_PLAYER_SIZE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_AQUA_ACROBATICS_PLAYER_SIZE)
    @Config.RequiresMcRestart
    public boolean AQUA_ACROBATICS_PLAYER_SIZE = true;

    @Config.Name(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_FIRE_RESISTANCE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_FIRE_RESISTANCE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_FIRE_RESISTANCE)
    @Config.RequiresMcRestart
    public boolean FIRE_RESISTANCE = true;

    @Config.Name(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_LYCANITES_SPLIT_ATTACKS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_LYCANITES_SPLIT_ATTACKS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_LYCANITES_SPLIT_ATTACKS)
    @Config.RequiresMcRestart
    public boolean LYCANITES_SPLIT_ATTACKS = true;

    @Config.Name(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_WOLF_ARMOR_HOOKS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_WOLF_ARMOR_HOOKS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_WOLF_ARMOR_HOOKS)
    @Config.RequiresMcRestart
    public boolean WOLF_ARMOR_HOOKS = true;

    @Config.Name(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_ALPHA_WOLF_ARMOR_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_ALPHA_WOLF_ARMOR_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_ALPHA_WOLF_ARMOR)
    @Config.RequiresMcRestart
    public boolean ALPHA_WOLF_ARMOR = true;

    @Config.Name(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_CAMERA_DISTANCE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_CAMERA_DISTANCE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_CAMERA_DISTANCE)
    @Config.RequiresMcRestart
    public boolean RACE_SCALED_CAMERA_DISTANCE = true;

    @Config.Name(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_CAMERA_BOBBING_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_CAMERA_BOBBING_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_CAMERA_BOBBING)
    @Config.RequiresMcRestart
    public boolean RACE_SCALED_CAMERA_BOBBING = true;

    @Config.Name(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_FIRST_PERSON_CAMERA_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_FIRST_PERSON_CAMERA_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_FIRST_PERSON_CAMERA)
    @Config.RequiresMcRestart
    public boolean RACE_SCALED_FIRST_PERSON_CAMERA = true;

    @Config.Name(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_WIZARDRY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_WIZARDRY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_WIZARDRY)
    @Config.RequiresMcRestart
    public boolean WIZARDRY = true;

}
