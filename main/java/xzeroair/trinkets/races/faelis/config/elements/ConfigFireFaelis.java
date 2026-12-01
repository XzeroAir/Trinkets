package xzeroair.trinkets.races.faelis.config.elements;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityImmunityFire;
import xzeroair.trinkets.util.config.compat.ConfigDDD;
import xzeroair.trinkets.util.config.compat.ConfigSurvivalCompat;

public class ConfigFireFaelis {

    @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES)
    public ConfigAbilities ABILITIES = new ConfigAbilities();

    public class ConfigAbilities {

        @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_IMMUNITY_FIRE_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_IMMUNITY_FIRE_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_IMMUNITY_FIRE)
        public ConfigAbilityImmunityFire FIRE_IMMUNITY = new ConfigAbilityImmunityFire(false);
    }

    @Config.Name("01. " + ConstantsConfigLang.CONFIG_EFFECTS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EFFECTS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EFFECTS)
    public String[] EFFECTS_TO_ADD = {};

    @Config.Name("02. " + ConstantsConfigLang.CONFIG_RESISTANCES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RESISTANCES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RESISTANCES)
    public String[] EFFECTS_TO_REMOVE = {};

    @Config.Name("03. " + ConstantsConfigLang.CONFIG_DAMAGE_TYPES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_TYPES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_TYPES)
    public String[] DAMAGE_TYPES_TO_IGNORE = {
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Fire\"]}},\"effect\":{\"type\":\"resist\",\"percent\":10.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Ice\"]}},\"effect\":{\"type\":\"weak\",\"percent\":10.0}"
    };

    @Config.Name("90. " + ConstantsConfigLang.CONFIG_ATTRIBUTES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ATTRIBUTES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ATTRIBUTES)
    public String[] ATTRIBUTES = {
            "{\"attribute\":\"xat.entityMagic.affinity\",\"amount\":0.25,\"operation\":0}",
            "{\"attribute\":\"xat.entityMagic.maxMana\",\"amount\":0,\"operation\":0}",
            "{\"attribute\":\"generic.attackDamage\",\"amount\":0.05,\"operation\":2,\"conditions\":{\"entity\":{\"all\":[{\"label\":\"gender\",\"equals\":\"Male\"}]}}}",
            "{\"attribute\":\"generic.movementSpeed\",\"amount\":-0.05,\"operation\":2,\"conditions\":{\"entity\":{\"all\":[{\"label\":\"gender\",\"equals\":\"Male\"}]}}}",
            "{\"attribute\":\"generic.attackDamage\",\"amount\":-0.05,\"operation\":2,\"conditions\":{\"entity\":{\"all\":[{\"label\":\"gender\",\"equals\":\"Female\"}]}}}",
            "{\"attribute\":\"generic.movementSpeed\",\"amount\":0.05,\"operation\":2,\"conditions\":{\"entity\":{\"all\":[{\"label\":\"gender\",\"equals\":\"Female\"}]}}}",
            "{\"attribute\":\"generic.movementSpeed\",\"amount\":0.2,\"operation\":2,\"conditions\":{\"entity\":{\"all\":[{\"label\":\"potion\",\"equals\":\"xat:invigorated\"}]}}}",
            "{\"attribute\":\"generic.attackDamage\",\"amount\":3,\"operation\":0,\"conditions\":{\"entity\":{\"all\":[{\"label\":\"potion\",\"equals\":\"xat:invigorated\"}]}}}",
            "{\"attribute\":\"xat.jump\",\"amount\":0.2380952380952381,\"operation\":0,\"conditions\":{\"entity\":{\"all\":[{\"label\":\"potion\",\"equals\":\"xat:invigorated\"}]}}}",
            "{\"attribute\":\"generic.movementSpeed\",\"amount\":{\"label\":\"equipmentWeight\",\"inputRange\":[0,1],\"outputRange\":[0,-1],\"clamp\":false},\"operation\":2,\"conditions\":{\"entity\":{\"all\":[{\"label\":\"state\",\"notEquals\":\"equipmentWeightExempt\"}]}}}",
            "{\"attribute\":\"xat.jump\",\"amount\":{\"label\":\"equipmentWeight\",\"inputRange\":[0,1],\"outputRange\":[0,-1],\"clamp\":false},\"operation\":2,\"conditions\":{\"entity\":{\"all\":[{\"label\":\"state\",\"notEquals\":\"equipmentWeightExempt\"}]}}}"
    };

    @Config.Name(ConstantsConfigLang.CONFIG_COMPAT_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_COMPAT_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_COMPAT)
    public Compatibility COMPAT = new Compatibility();

    public class Compatibility {

        @Config.Name(ConstantsConfigLang.CONFIG_SURVIVAL_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_SURVIVAL_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_SURVIVAL)
        public ConfigSurvivalCompat SURVIVAL = new ConfigSurvivalCompat();
        @Config.Name(ConstantsConfigLang.CONFIG_DDD_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_DDD_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_DDD)
        public ConfigDDD DDD = new ConfigDDD(ConfigDDD.AttackMode.REPLACE, true, new String[]{"ddd_slashing=100%"}, new String[]{
                "ddd_fire=10%",
                "ddd_cold=-10%"
        }, new String[]{});

    }
}
