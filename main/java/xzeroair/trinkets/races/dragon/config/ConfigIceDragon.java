package xzeroair.trinkets.races.dragon.config;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityBreath;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityFrostWalker;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityImmunityIce;
import xzeroair.trinkets.util.config.compat.ConfigDDD;
import xzeroair.trinkets.util.config.compat.ConfigSurvivalCompat;

public class ConfigIceDragon {


    public ConfigIceDragon() {
    }

    /// Ice Abilities
    @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES)
    public ConfigIceDragonAbilities ABILITIES = new ConfigIceDragonAbilities();

    public class ConfigIceDragonAbilities {

        public ConfigIceDragonAbilities() {
            this.ICE_BREATH.SOUND_VOLUME = 0.55F;
            this.ICE_BREATH.SOUND_PITCH = 1.0F;
        }

        @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_IMMUNITY_ICE_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_IMMUNITY_ICE_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_IMMUNITY_ICE)
        public ConfigAbilityImmunityIce ICE_IMMUNITY = new ConfigAbilityImmunityIce();

        @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_BREATH_ICE_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_BREATH_ICE_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_BREATH_ICE)
        public ConfigAbilityBreath ICE_BREATH = new ConfigAbilityBreath("minecraft:slowness:100:2");

        @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_FROST_WALKER_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_FROST_WALKER_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_FROST_WALKER)
        public ConfigAbilityFrostWalker FROST_WALKER = new ConfigAbilityFrostWalker();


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
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Ice\"]}},\"effect\":{\"type\":\"resist\",\"percent\":100.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Fire\"]}},\"effect\":{\"type\":\"weak\",\"percent\":50.0}"
    };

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
    public CompatIce COMPAT = new CompatIce();

    public class CompatIce {

        @Config.Name(ConstantsConfigLang.CONFIG_SURVIVAL_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_SURVIVAL_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_SURVIVAL)
        public ConfigSurvivalCompat SURVIVAL = new ConfigSurvivalCompat().setImmuneToCold();
        /// Set Ice Dragon immune to cold

        @Config.Name(ConstantsConfigLang.CONFIG_DDD_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_DDD_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_DDD)
        public ConfigDDD DDD = new ConfigDDD(ConfigDDD.AttackMode.REPLACE, true, new String[]{}, new String[]{
                "ddd_cold=100%",
                "ddd_fire=-50%"
        }, new String[]{});

    }

}
