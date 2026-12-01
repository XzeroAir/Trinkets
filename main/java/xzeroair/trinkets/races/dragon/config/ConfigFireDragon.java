package xzeroair.trinkets.races.dragon.config;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityBreath;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityImmunityFire;
import xzeroair.trinkets.util.config.compat.ConfigDDD;
import xzeroair.trinkets.util.config.compat.ConfigSurvivalCompat;

public class ConfigFireDragon {


    public ConfigFireDragon() {
    }

    /// Fire Abilities
    @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES)
    public ConfigFireDragonAbilities ABILITIES = new ConfigFireDragonAbilities();

    public class ConfigFireDragonAbilities {

        public ConfigFireDragonAbilities() {
            this.FIRE_BREATH.SOUND_VOLUME = 0.4F;
        }

        @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_IMMUNITY_FIRE_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_IMMUNITY_FIRE_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_IMMUNITY_FIRE)
        public ConfigAbilityImmunityFire FIRE_IMMUNITY = new ConfigAbilityImmunityFire();

        @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_BREATH_FIRE_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_BREATH_FIRE_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_BREATH_FIRE)
        public ConfigAbilityBreath FIRE_BREATH = new ConfigAbilityBreath();

    }

    @Config.Name("01. " + ConstantsConfigLang.CONFIG_EFFECTS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EFFECTS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EFFECTS)
    public String[] EFFECTS_TO_ADD = {};

    @Config.Name("02. " + ConstantsConfigLang.CONFIG_RESISTANCES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RESISTANCES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RESISTANCES)
    public String[] EFFECTS_TO_REMOVE = {"{\"potion\":{\"id\":\"lycanitesmobs:smouldering\"}}"};

    @Config.Name("03. " + ConstantsConfigLang.CONFIG_DAMAGE_TYPES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_TYPES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_TYPES)
    public String[] DAMAGE_TYPES_TO_IGNORE = {
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Fire\"]}},\"effect\":{\"type\":\"resist\",\"percent\":100.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Ice\"]}},\"effect\":{\"type\":\"weak\",\"percent\":50.0}"
    };
    /// Fire Dragon fire resistance

    @Config.Name("90. " + ConstantsConfigLang.CONFIG_ATTRIBUTES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ATTRIBUTES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ATTRIBUTES)
    public String[] ATTRIBUTES = {
            "{\"attribute\":\"xat.entityMagic.affinity\",\"amount\":1.0,\"operation\":0}",
            "{\"attribute\":\"xat.entityMagic.maxMana\",\"amount\":100,\"operation\":0}",
            "{\"attribute\":\"generic.maxHealth\",\"amount\":0.25,\"operation\":1,\"saved\":true}",
            "{\"attribute\":\"generic.attackDamage\",\"amount\":0.5,\"operation\":1}",
            "{\"attribute\":\"generic.armorToughness\",\"amount\":0.5,\"operation\":1}",
            "{\"attribute\":\"xat.flyspeed\",\"amount\":-0.6,\"operation\":2}",
            "{\"attribute\":\"generic.attackDamage\",\"amount\":0.05,\"operation\":2,\"conditions\":{\"entity\":{\"all\":[{\"label\":\"gender\",\"equals\":\"Male\"}]}}}",
            "{\"attribute\":\"generic.movementSpeed\",\"amount\":-0.05,\"operation\":2,\"conditions\":{\"entity\":{\"all\":[{\"label\":\"gender\",\"equals\":\"Male\"}]}}}",
            "{\"attribute\":\"generic.attackDamage\",\"amount\":-0.05,\"operation\":2,\"conditions\":{\"entity\":{\"all\":[{\"label\":\"gender\",\"equals\":\"Female\"}]}}}",
            "{\"attribute\":\"generic.movementSpeed\",\"amount\":0.05,\"operation\":2,\"conditions\":{\"entity\":{\"all\":[{\"label\":\"gender\",\"equals\":\"Female\"}]}}}"
    };

    @Config.Name(ConstantsConfigLang.CONFIG_COMPAT_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_COMPAT_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_COMPAT)
    public CompatFire COMPAT = new CompatFire();

    public class CompatFire {

        @Config.Name(ConstantsConfigLang.CONFIG_SURVIVAL_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_SURVIVAL_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_SURVIVAL)
        public ConfigSurvivalCompat SURVIVAL = new ConfigSurvivalCompat().setImmuneToHeat();
        /// Set Fire Dragon immune to heat

        @Config.Name(ConstantsConfigLang.CONFIG_DDD_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_DDD_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_DDD)
        public ConfigDDD DDD = new ConfigDDD(ConfigDDD.AttackMode.REPLACE, true, new String[]{}, new String[]{
                "ddd_fire=100%",
                "ddd_cold=-50%"
        }, new String[]{});

    }
}
