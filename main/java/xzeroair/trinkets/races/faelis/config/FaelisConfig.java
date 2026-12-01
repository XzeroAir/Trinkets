package xzeroair.trinkets.races.faelis.config;

import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.Config.Name;
import xzeroair.trinkets.races.faelis.config.elements.*;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityClimbing;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityNightVision;
import xzeroair.trinkets.util.config.compat.ConfigDDD;
import xzeroair.trinkets.util.config.compat.ConfigSurvivalCompat;
import xzeroair.trinkets.util.config.race.ConfigRaceEquipmentWeight;
import xzeroair.trinkets.util.config.race.RaceSizeConfig;

public class FaelisConfig {

    private final String LANG_PREFIX = ConstantsConfigLang.CONFIG_RACES_FAELIS;

    public FaelisConfig() {
    }

    // Default abilities
    @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES)
    public ConfigAbilities ABILITIES = new ConfigAbilities();

    public class ConfigAbilities {

        @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_CLIMBING_COMMENT)
        @Name(ConstantsConfigLang.CONFIG_ABILITIES_CLIMBING_NAME)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_CLIMBING)
        public ConfigAbilityClimbing CLIMBING = new ConfigAbilityClimbing();

        @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_NIGHT_VISION_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_NIGHT_VISION_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_NIGHT_VISION)
        public ConfigAbilityNightVision NIGHT_VISION = new ConfigAbilityNightVision(false);

    }

    @Config.Name("01. " + ConstantsConfigLang.CONFIG_RACES_FAELIS_BARE_HAND_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_FAELIS_BARE_HAND_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_FAELIS_BARE_HAND)
    public boolean BAREHAND_COMBAT = true;

    @Config.Name("02. " + ConstantsConfigLang.CONFIG_RACES_FAELIS_BARE_HAND_BONUS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_FAELIS_BARE_HAND_BONUS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_FAELIS_BARE_HAND_BONUS)
    public double BAREHAND_COMBAT_BONUS = 3.25;

    @Config.Name("03. " + ConstantsConfigLang.CONFIG_RACES_FAELIS_BARE_HAND_LIST_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_FAELIS_BARE_HAND_LIST_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_FAELIS_BARE_HAND_LIST)
    public String[] BARE_HANDS = {"{\"item\":\"minecraft:dummy_item\",\"weight\":0.01}"};

    @Config.Name("04. " + ConstantsConfigLang.CONFIG_RACES_FAELIS_MILK_BUFF_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_FAELIS_MILK_BUFF_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_FAELIS_MILK_BUFF)
    public boolean MILK_BONUS = true;

    @Config.Name("05. " + ConstantsConfigLang.CONFIG_RACES_FAELIS_MILK_DURATION_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_FAELIS_MILK_DURATION_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_FAELIS_MILK_DURATION)
    public int MILK_BONUS_DURATION = 600;

    @Config.Name("06. " + ConstantsConfigLang.CONFIG_RACES_FAELIS_MILK_LIST_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_FAELIS_MILK_LIST_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_FAELIS_MILK_LIST)
    public String[] MILK = {
            "{\"item\":\"minecraft:milk_bucket\"}"
    };

    @Config.Name("07. " + ConstantsConfigLang.CONFIG_RACES_FAELIS_MILK_BUFF_LIST_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_FAELIS_MILK_BUFF_LIST_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_FAELIS_MILK_BUFF_LIST)
    public String[] MILK_BUFFS = {};

    @Config.Name("09. " + ConstantsConfigLang.CONFIG_RACES_FAELIS_HEAVY_INVIGORATED_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_FAELIS_HEAVY_INVIGORATED_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_FAELIS_HEAVY_INVIGORATED)
    public boolean MILK_INVIGORATED = true;

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_EQUIPMENT_WEIGHT_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_EQUIPMENT_WEIGHT_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_EQUIPMENT_WEIGHT)
    public ConfigRaceEquipmentWeight EQUIPMENT_WEIGHT = new ConfigRaceEquipmentWeight(true, new String[]{
            "{\"item\":\"minecraft:chainmail_helmet\",\"weight\":0.01}",
            "{\"item\":\"minecraft:chainmail_chestplate\",\"weight\":0.09}",
            "{\"item\":\"minecraft:chainmail_leggings\",\"weight\":0.075}",
            "{\"item\":\"minecraft:chainmail_boots\",\"weight\":0.025}",
            "{\"material\":\"Iron\",\"slot\":\"head\",\"weight\":0.025}",
            "{\"material\":\"Iron\",\"slot\":\"chest\",\"weight\":0.15}",
            "{\"material\":\"Iron\",\"slot\":\"legs\",\"weight\":0.075}",
            "{\"material\":\"Iron\",\"slot\":\"feet\",\"weight\":0.05}",
            "{\"item\":\"minecraft:golden_helmet\",\"weight\":0.04}",
            "{\"item\":\"minecraft:golden_chestplate\",\"weight\":0.2}",
            "{\"item\":\"minecraft:golden_leggings\",\"weight\":0.1}",
            "{\"item\":\"minecraft:golden_boots\",\"weight\":0.06}",
            "{\"material\":\"Diamond\",\"weight\":0.075}"
    });

    @Config.Name("11. " + ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL)
    public boolean CAN_MOUNT = true;

    @Config.Name("12. " + ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BOAT_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BOAT_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BOAT)
    public boolean CAN_CONTROL_BOATS = true;

    @Config.Name("13. " + ConstantsConfigLang.CONFIG_BLACKLIST_INVERTED_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_BLACKLIST_INVERTED_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_BLACKLIST_INVERTED)
    public boolean MOUNT_WHITELIST = false;

    @Config.Name("14. " + ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BLACKLIST_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BLACKLIST_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_MOUNT_CONTROL_BLACKLIST)
    public String[] MOUNT_BLACKLIST = {};

    @Config.Name("15. " + ConstantsConfigLang.CONFIG_EFFECTS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EFFECTS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EFFECTS)
    public String[] EFFECTS_TO_ADD = {};

    @Config.Name("16. " + ConstantsConfigLang.CONFIG_RESISTANCES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RESISTANCES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RESISTANCES)
    public String[] EFFECTS_TO_REMOVE = {};

    @Config.Name("17. " + ConstantsConfigLang.CONFIG_DAMAGE_TYPES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_TYPES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_TYPES)
    public String[] DAMAGE_TYPES_TO_IGNORE = {};

    @Config.Name("90. " + ConstantsConfigLang.CONFIG_ATTRIBUTES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ATTRIBUTES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ATTRIBUTES)
    public String[] ATTRIBUTES = {
            "{\"attribute\":\"xat.entityMagic.affinity\",\"amount\":0.25,\"operation\":0}",
            "{\"attribute\":\"xat.entityMagic.maxMana\",\"amount\":0,\"operation\":0}",
            "{\"attribute\":\"generic.maxHealth\",\"amount\":-0.25,\"operation\":1,\"saved\":true}",
            "{\"attribute\":\"generic.movementSpeed\",\"amount\":0.15,\"operation\":1}",
            "{\"attribute\":\"generic.attackDamage\",\"amount\":-0.25,\"operation\":1}",
            "{\"attribute\":\"generic.attackSpeed\",\"amount\":0.15,\"operation\":2}",
            "{\"attribute\":\"generic.armorToughness\",\"amount\":-0.15,\"operation\":2}",
            "{\"attribute\":\"generic.luck\",\"amount\":1,\"operation\":0}",
            "{\"attribute\":\"generic.reachDistance\",\"amount\":-0.1,\"operation\":1}",
            "{\"attribute\":\"forge.swimSpeed\",\"amount\":0.3,\"operation\":1}",
            "{\"attribute\":\"xat.jump\",\"amount\":0.6,\"operation\":1}",
            "{\"attribute\":\"xat.stepheight\",\"amount\":0.6,\"operation\":0}",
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


    @Config.Name(ConstantsConfigLang.CONFIG_RACES_SIZE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_SIZE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_SIZE)
    public RaceSizeConfig SIZE = new RaceSizeConfig(85, 85, 0, -4);

    @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS)
    public ElementsConfig ELEMENTS = new ElementsConfig();

    public class ElementsConfig {

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_AIR_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_AIR_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_AIR)
        public ConfigAirFaelis AIR = new ConfigAirFaelis();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_DARK_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_DARK_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_DARK)
        public ConfigDarkFaelis DARK = new ConfigDarkFaelis();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_EARTH_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_EARTH_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_EARTH)
        public ConfigEarthFaelis EARTH = new ConfigEarthFaelis();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_FIRE_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_FIRE_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_FIRE)
        public ConfigFireFaelis FIRE = new ConfigFireFaelis();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_ICE_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_ICE_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_ICE)
        public ConfigIceFaelis ICE = new ConfigIceFaelis();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHT_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHT_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHT)
        public ConfigLightFaelis LIGHT = new ConfigLightFaelis();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHTNING_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHTNING_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_LIGHTNING)
        public ConfigLightningFaelis LIGHTNING = new ConfigLightningFaelis();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_POISON_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_POISON_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_POISON)
        public ConfigPoisonFaelis POISON = new ConfigPoisonFaelis();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_VOID_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_VOID_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_VOID)
        public ConfigVoidFaelis VOID = new ConfigVoidFaelis();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_WATER_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_WATER_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_WATER)
        public ConfigWaterFaelis WATER = new ConfigWaterFaelis();

        @Config.Name(ConstantsConfigLang.CONFIG_ELEMENTS_WOOD_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELEMENTS_WOOD_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELEMENTS_WOOD)
        public ConfigWoodFaelis WOOD = new ConfigWoodFaelis();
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
        public ConfigDDD DDD = new ConfigDDD(ConfigDDD.AttackMode.REPLACE, true, new String[]{"ddd_slashing=100%"}, new String[]{}, new String[]{});

    }

}
