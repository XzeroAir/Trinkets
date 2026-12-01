package xzeroair.trinkets.races.titan.config;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.races.titan.config.elements.*;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityHeavy;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityLargeHands;
import xzeroair.trinkets.util.config.compat.ConfigDDD;
import xzeroair.trinkets.util.config.compat.ConfigSurvivalCompat;
import xzeroair.trinkets.util.config.race.ConfigRaceEquipmentWeight;
import xzeroair.trinkets.util.config.race.RaceSizeConfig;

public class TitanConfig {

    private final String LANG_PREFIX = ConstantsConfigLang.CONFIG_RACES + ".titan";

    public TitanConfig() {
    }

    // Default abilities
    @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES)
    public ConfigAbilities ABILITIES = new ConfigAbilities();

    public class ConfigAbilities {

        @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_LARGE_HANDS_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_LARGE_HANDS_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_LARGE_HANDS)
        public ConfigAbilityLargeHands LARGE_HANDS = new ConfigAbilityLargeHands();

        @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_HEAVY_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_HEAVY_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_HEAVY)
        public ConfigAbilityHeavy HEAVY = new ConfigAbilityHeavy();


    }

    @Config.Name("01. " + ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL)
    public boolean CAN_MOUNT = true;

    @Config.Name("02. " + ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BOAT_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BOAT_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BOAT)
    public boolean CAN_CONTROL_BOATS = false;

    @Config.Name("03. " + ConstantsConfigLang.CONFIG_BLACKLIST_INVERTED_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_BLACKLIST_INVERTED_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_BLACKLIST_INVERTED)
    public boolean MOUNT_WHITELIST = false;

    @Config.Name("04. " + ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BLACKLIST_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BLACKLIST_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BLACKLIST)
    public String[] MOUNT_BLACKLIST = {
            "quark:seat",
            "sit:entity_sit",
            "minecraft:minecart"
    };

    @Config.Name("05. " + ConstantsConfigLang.CONFIG_EFFECTS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EFFECTS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EFFECTS)
    public String[] EFFECTS_TO_ADD = {};

    @Config.Name("06. " + ConstantsConfigLang.CONFIG_RESISTANCES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RESISTANCES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RESISTANCES)
    public String[] EFFECTS_TO_REMOVE = {};

    @Config.Name("07. " + ConstantsConfigLang.CONFIG_DAMAGE_TYPES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_TYPES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_TYPES)
    public String[] DAMAGE_TYPES_TO_IGNORE = {};


    @Config.Name("90. " + ConstantsConfigLang.CONFIG_ATTRIBUTES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ATTRIBUTES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ATTRIBUTES)
    public String[] ATTRIBUTES = {
            "{\"attribute\":\"xat.entityMagic.affinity\",\"amount\":-0.5,\"operation\":0}",
            "{\"attribute\":\"xat.entityMagic.maxMana\",\"amount\":-25,\"operation\":0}",
            "{\"attribute\":\"generic.maxHealth\",\"amount\":2,\"operation\":1,\"saved\":true}",
            "{\"attribute\":\"generic.knockbackResistance\",\"amount\":1,\"operation\":0}",
            "{\"attribute\":\"generic.attackDamage\",\"amount\":0.5,\"operation\":2}",
            "{\"attribute\":\"generic.attackSpeed\",\"amount\":-0.5,\"operation\":2}",
            "{\"attribute\":\"generic.reachDistance\",\"amount\":1,\"operation\":1}",
            "{\"attribute\":\"xat.jump\",\"amount\":0.75,\"operation\":1}",
            "{\"attribute\":\"xat.stepheight\",\"amount\":1.4,\"operation\":0}",
            "{\"attribute\":\"generic.attackDamage\",\"amount\":0.05,\"operation\":2,\"conditions\":{\"entity\":{\"all\":[{\"label\":\"gender\",\"equals\":\"Male\"}]}}}",
            "{\"attribute\":\"generic.movementSpeed\",\"amount\":-0.05,\"operation\":2,\"conditions\":{\"entity\":{\"all\":[{\"label\":\"gender\",\"equals\":\"Male\"}]}}}",
            "{\"attribute\":\"generic.attackDamage\",\"amount\":-0.05,\"operation\":2,\"conditions\":{\"entity\":{\"all\":[{\"label\":\"gender\",\"equals\":\"Female\"}]}}}",
            "{\"attribute\":\"generic.movementSpeed\",\"amount\":0.05,\"operation\":2,\"conditions\":{\"entity\":{\"all\":[{\"label\":\"gender\",\"equals\":\"Female\"}]}}}"
    };


    @Config.Name(ConstantsConfigLang.CONFIG_RACES_SIZE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_SIZE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_SIZE)
    public RaceSizeConfig SIZE = new RaceSizeConfig(300, 300, 0, 0);

    @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS)
    public ElementsConfig ELEMENTS = new ElementsConfig();

    public class ElementsConfig {

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_AIR_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_AIR_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_AIR)
        public ConfigAirTitan AIR = new ConfigAirTitan();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_DARK_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_DARK_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_DARK)
        public ConfigDarkTitan DARK = new ConfigDarkTitan();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_EARTH_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_EARTH_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_EARTH)
        public ConfigEarthTitan EARTH = new ConfigEarthTitan();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_FIRE_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_FIRE_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_FIRE)
        public ConfigFireTitan FIRE = new ConfigFireTitan();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_ICE_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_ICE_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_ICE)
        public ConfigIceTitan ICE = new ConfigIceTitan();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHT_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHT_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHT)
        public ConfigLightTitan LIGHT = new ConfigLightTitan();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHTNING_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHTNING_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHTNING)
        public ConfigLightningTitan LIGHTNING = new ConfigLightningTitan();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_POISON_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_POISON_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_POISON)
        public ConfigPoisonTitan POISON = new ConfigPoisonTitan();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_VOID_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_VOID_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_VOID)
        public ConfigVoidTitan VOID = new ConfigVoidTitan();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_WATER_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_WATER_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_WATER)
        public ConfigWaterTitan WATER = new ConfigWaterTitan();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_WOOD_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_WOOD_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_WOOD)
        public ConfigWoodTitan WOOD = new ConfigWoodTitan();
    }

    // Default compatibility settings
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
        public ConfigDDD DDD = new ConfigDDD(ConfigDDD.AttackMode.REPLACE, true, new String[]{"ddd_bludgeoning=100%"}, new String[]{}, new String[]{});

    }

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_EQUIPMENT_WEIGHT_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_EQUIPMENT_WEIGHT_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_EQUIPMENT_WEIGHT)
    public ConfigRaceEquipmentWeight EQUIPMENT_WEIGHT = new ConfigRaceEquipmentWeight();

}
