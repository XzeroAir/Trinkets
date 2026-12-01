package xzeroair.trinkets.util.config.abilities;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.enums.BowScalingMode;
import xzeroair.trinkets.util.ConstantsConfigLang;

public class ConfigAbilitySkilledArcher {

    public ConfigAbilitySkilledArcher() {
        this(20F);
    }

    public ConfigAbilitySkilledArcher(float cost) {
        this.CHARGE_SHOT_COST = cost;
    }

    @Config.RequiresWorldRestart
    @Config.Name("00. " + ConstantsConfigLang.REGISTRY_ENABLED_NAME)
    @Config.Comment(ConstantsConfigLang.REGISTRY_ENABLED_COMMENT)
    @Config.LangKey(ConstantsConfigLang.REGISTRY_ENABLED)
    public boolean ENABLED = true;

    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_COST_COMMENT)
    @Config.Name("01. " + ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_COST_NAME)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_COST)
    public float CHARGE_SHOT_COST;

    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_EXPLODES_COMMENT)
    @Config.Name("02. " + ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_EXPLODES_NAME)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_EXPLODES)
    public boolean CHARGE_SHOT_EXPLODES = true;

    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_SCALING_MODE_COMMENT)
    @Config.Name("03. " + ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_SCALING_MODE_NAME)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_SCALING_MODE)
    public BowScalingMode SCALING_MODE = BowScalingMode.KINETIC;

    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_DRAW_TIME_COMMENT)
    @Config.Name("04. " + ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_DRAW_TIME_NAME)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_DRAW_TIME)
    @Config.RangeInt(min = 12, max = 72000)
    public int CHARGE_SHOT_TIME = 60;

    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_DAMAGE_MULTIPLIER_COMMENT)
    @Config.Name("05. " + ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_DAMAGE_MULTIPLIER_NAME)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_DAMAGE_MULTIPLIER)
    public float CHARGE_SHOT_DAMAGE_MULTI = 1.5F;

    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_MINIMUM_DAMAGE_MULTIPLIER_COMMENT)
    @Config.Name("06. " + ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_MINIMUM_DAMAGE_MULTIPLIER_NAME)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_MINIMUM_DAMAGE_MULTIPLIER)

    public float CHARGE_SHOT_MIN_DAMAGE_MULTI = 1F;

    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_MANA_DAMAGE_MULTIPLIER_COMMENT)
    @Config.Name("07. " + ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_MANA_DAMAGE_MULTIPLIER_NAME)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_MANA_DAMAGE_MULTIPLIER)
    public float CHARGE_SHOT_MANA_DAMAGE_MULTI = 1F;

    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_DEFAULT_WEIGHT_COMMENT)
    @Config.Name("08. " + ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_DEFAULT_WEIGHT_NAME)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_DEFAULT_WEIGHT)
    public float DEFAULT_WEIGHT = 60f;

    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_BOW_BLACKLIST_COMMENT)
    @Config.Name("09. " + ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_BOW_BLACKLIST_NAME)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_BOW_BLACKLIST)
    public String[] BOW_BLACKLIST = {
            "{\"item\":\"*:*crossbow*\"}"
    };

    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_BOW_WEIGHTS_COMMENT)
    @Config.Name("10. " + ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_BOW_WEIGHTS_NAME)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SKILLED_ARCHER_BOW_WEIGHTS)
    public String[] BOWS = {
            "{\"item\":\"minecraft:bow\",\"weight\":40.0}",
            "{\"item\":\"spartanweaponry:longbow_wood\",\"weight\":70.0}"
    };

    @Config.Name("11. " + ConstantsConfigLang.CONFIG_MAGIC_COST_AFFINITY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_COST_AFFINITY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_COST_AFFINITY)
    public boolean USE_AFFINITY = true;
}
