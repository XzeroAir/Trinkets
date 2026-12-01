package xzeroair.trinkets.races.slime.config;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.races.slime.config.elements.*;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityBouncy;
import xzeroair.trinkets.util.config.abilities.ConfigAbilitySummonSlime;
import xzeroair.trinkets.util.config.compat.ConfigDDD;
import xzeroair.trinkets.util.config.compat.ConfigSurvivalCompat;
import xzeroair.trinkets.util.config.race.ConfigRaceEquipmentWeight;
import xzeroair.trinkets.util.config.race.RaceSizeConfig;

public class SlimeConfig {

    @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES)
    public ConfigAbilities ABILITIES = new ConfigAbilities();

    public class ConfigAbilities {

        @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_BOUNCY)
        public ConfigAbilityBouncy BOUNCY = new ConfigAbilityBouncy();

        @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_SUMMON_SLIME)
        public ConfigAbilitySummonSlime SUMMON_SLIME = new ConfigAbilitySummonSlime();
    }

    @Config.Name("00. " + ConstantsConfigLang.CONFIG_RACES_SLIME_HEALTH_SIZE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_SLIME_HEALTH_SIZE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_SLIME_HEALTH_SIZE)
    public boolean SCALE_SIZE_WITH_HEALTH = true;

    @Config.Name("01. " + ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL)
    public boolean CAN_MOUNT = true;

    @Config.Name("02. " + ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BOAT_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BOAT_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BOAT)
    public boolean CAN_CONTROL_BOATS = true;

    @Config.Name("03. " + ConstantsConfigLang.CONFIG_BLACKLIST_INVERTED_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_BLACKLIST_INVERTED_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_BLACKLIST_INVERTED)
    public boolean MOUNT_WHITELIST = false;

    @Config.Name("04. " + ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BLACKLIST_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BLACKLIST_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BLACKLIST)
    public String[] MOUNT_BLACKLIST = {};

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
    public String[] DAMAGE_TYPES_TO_IGNORE = {
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Magic\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Fire\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Ice\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Lightning\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Light\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Dark\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Water\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Earth\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Air\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Poison\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Void\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Neutral\"]}},\"effect\":{\"type\":\"resist\",\"percent\":20.0}"
    };

    @Config.Name("90. " + ConstantsConfigLang.CONFIG_ATTRIBUTES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ATTRIBUTES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ATTRIBUTES)
    public String[] ATTRIBUTES = {
            "{\"attribute\":\"xat.entityMagic.affinity\",\"amount\":1.0,\"operation\":0}",
            "{\"attribute\":\"xat.entityMagic.maxMana\",\"amount\":0,\"operation\":0}",
            "{\"attribute\":\"generic.knockbackResistance\",\"amount\":0.2,\"operation\":1}"
    };


    @Config.Name(ConstantsConfigLang.CONFIG_RACES_SIZE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_SIZE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_SIZE)
    public RaceSizeConfig SIZE = new RaceSizeConfig(100, 100, 0, 0);

    @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS)
    public ElementsConfig ELEMENTS = new ElementsConfig();

    public class ElementsConfig {

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_AIR_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_AIR_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_AIR)
        public ConfigAirSlime AIR = new ConfigAirSlime();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_DARK_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_DARK_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_DARK)
        public ConfigDarkSlime DARK = new ConfigDarkSlime();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_EARTH_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_EARTH_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_EARTH)
        public ConfigEarthSlime EARTH = new ConfigEarthSlime();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_FIRE_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_FIRE_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_FIRE)
        public ConfigFireSlime FIRE = new ConfigFireSlime();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_ICE_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_ICE_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_ICE)
        public ConfigIceSlime ICE = new ConfigIceSlime();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHT_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHT_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHT)
        public ConfigLightSlime LIGHT = new ConfigLightSlime();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHTNING_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHTNING_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHTNING)
        public ConfigLightningSlime LIGHTNING = new ConfigLightningSlime();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_POISON_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_POISON_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_POISON)
        public ConfigPoisonSlime POISON = new ConfigPoisonSlime();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_VOID_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_VOID_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_VOID)
        public ConfigVoidSlime VOID = new ConfigVoidSlime();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_WATER_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_WATER_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_WATER)
        public ConfigWaterSlime WATER = new ConfigWaterSlime();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_WOOD_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_WOOD_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_WOOD)
        public ConfigWoodSlime WOOD = new ConfigWoodSlime();
    }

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
        public ConfigDDD DDD = new ConfigDDD(ConfigDDD.AttackMode.REPLACE, true, new String[]{}, new String[]{
                "ddd_acid=15%",
                "ddd_cold=30%",
                "ddd_fire=30%",
                "ddd_force=15%",
                "ddd_lightning=30%",
                "ddd_necrotic=30%",
                "ddd_poison=30%",
                "ddd_psychic=15%",
                "ddd_radiant=30%",
                "ddd_thunder=15%",
                "ddd_bludgeoning=20%",
                "ddd_piercing=20%",
                "ddd_slashing=20%",
                "ddd_normal=20%"
        }, new String[]{});

    }

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_EQUIPMENT_WEIGHT_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_EQUIPMENT_WEIGHT_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_EQUIPMENT_WEIGHT)
    public ConfigRaceEquipmentWeight EQUIPMENT_WEIGHT = new ConfigRaceEquipmentWeight();

}
