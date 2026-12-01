package xzeroair.trinkets.util.config.damage;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.damage.ElementalDamage;

public class DamageTypeConfig {

    @Config.Name(ConstantsConfigLang.CONFIG_DAMAGE_ENTITY_ELEMENTS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_ENTITY_ELEMENTS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_ENTITY_ELEMENTS)
    public String[] ENTITY_ELEMENTS = {
            "# \"entity\":\"minecraft:blaze\",\"element\":\"Fire\""
    };

    @Config.Name(ConstantsConfigLang.CONFIG_DAMAGE_POTION_LABELS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_POTION_LABELS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_POTION_LABELS)
    public String[] POTION_LABELS = {
            "# \"potion\":\"minecraft:poison\",\"labels\":[\"Poison\"]"
    };

    @Config.Name(ConstantsConfigLang.CONFIG_DAMAGE_POTION_PROTECTION_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_POTION_PROTECTION_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_POTION_PROTECTION)
    public String[] POTION_PROTECTION = {
            "# \"potion\":{\"id\":\"minecraft:poison\",\"minAmplifier\":0,\"maxAmplifier\":0}"
    };

    @Config.Name(ConstantsConfigLang.CONFIG_COMPAT_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_COMPAT_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_COMPAT)
    public Compatibility COMPATIBILITY = new Compatibility();

    public static class Compatibility {

        @Config.Name(ConstantsConfigLang.CONFIG_ELECTROBLOBS_WIZARDRY_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELECTROBLOBS_WIZARDRY_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELECTROBLOBS_WIZARDRY)
        public Wizardry WIZARDRY = new Wizardry();

    }

    public static class Wizardry {

        @Config.Name(ConstantsConfigLang.CONFIG_DAMAGE_WIZARDRY_DAMAGE_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_WIZARDRY_DAMAGE_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_WIZARDRY_DAMAGE)
        public boolean WIZARDRY_DAMAGE = true;

        @Config.Name(ConstantsConfigLang.CONFIG_DAMAGE_WIZARDRY_TYPES_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_WIZARDRY_TYPES_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_WIZARDRY_TYPES)
        public String[] WIZARDRY_TYPES = {
                "\"type\":\"MAGIC\",\"classification\":{\"labels\":[\"Magic\"]}",
                "\"type\":\"FIRE\",\"classification\":{\"labels\":[\"Fire\"]}",
                "\"type\":\"FROST\",\"classification\":{\"labels\":[\"Ice\"]}",
                "\"type\":\"SHOCK\",\"classification\":{\"labels\":[\"Lightning\"]}",
                "\"type\":\"WITHER\",\"classification\":{\"labels\":[\"Dark\"]}",
                "\"type\":\"POISON\",\"classification\":{\"labels\":[\"Poison\"]}",
                "\"type\":\"FORCE\",\"classification\":{\"labels\":[\"Magic\"]}",
                "\"type\":\"BLAST\",\"classification\":{\"labels\":[\"Magic\"]}",
                "\"type\":\"RADIANT\",\"classification\":{\"labels\":[\"Light\"]}"
        };
    }

    @Config.Name(ConstantsConfigLang.CONFIG_DAMAGE_SOURCES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_SOURCES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_SOURCES)
    public String[] CLASSIFICATIONS = {
            // Match specific attacks before the generic mob rule; native flags remain additional labels.
            "\"attack\":{\"damage\":\"indirectMagic\",\"attacker\":\"minecraft:evocation_illager\",\"immediate\":\"minecraft:evocation_fangs\"},\"classification\":{\"labels\":[\"Dark\"]}",
            "\"attack\":{\"damage\":\"indirectMagic\",\"attacker\":\"minecraft:guardian\",\"immediate\":\"minecraft:guardian\"},\"classification\":{\"labels\":[\"Light\"]}",
            "\"attack\":{\"damage\":\"mob\",\"attacker\":\"minecraft:guardian\",\"immediate\":\"minecraft:guardian\"},\"classification\":{\"labels\":[\"Melee\",\"Light\"]}",
            "\"attack\":{\"damage\":\"indirectMagic\",\"attacker\":\"minecraft:elder_guardian\",\"immediate\":\"minecraft:elder_guardian\"},\"classification\":{\"labels\":[\"Light\"]}",
            "\"attack\":{\"damage\":\"mob\",\"attacker\":\"minecraft:elder_guardian\",\"immediate\":\"minecraft:elder_guardian\"},\"classification\":{\"labels\":[\"Melee\",\"Light\"]}",
            "\"attack\":{\"damage\":\"indirectMagic\",\"attacker\":\"minecraft:ender_dragon\",\"immediate\":\"minecraft:area_effect_cloud\"},\"classification\":{\"labels\":[\"Dark\",\"Void\"]}",
            "\"attack\":{\"damage\":\"mob\",\"attacker\":\"minecraft:wither\"},\"classification\":{\"labels\":[\"Melee\",\"Dark\"]}",
            "\"attack\":{\"damage\":\"explosion.player\",\"attacker\":\"minecraft:wither\"},\"classification\":{\"labels\":[\"Dark\"]}",
            "\"attack\":{\"damage\":\"mob\",\"attacker\":\"minecraft:spider\"},\"conditions\":{\"entity\":{\"subject\":\"entity:attacker\",\"label\":\"state\",\"equals\":\"mainhandEmpty\"}},\"classification\":{\"labels\":[\"Melee\",\"Piercing\"]}",
            "\"attack\":{\"damage\":\"mob\",\"attacker\":\"minecraft:cave_spider\"},\"conditions\":{\"entity\":{\"subject\":\"entity:attacker\",\"label\":\"state\",\"equals\":\"mainhandEmpty\"}},\"classification\":{\"labels\":[\"Melee\",\"Piercing\"]}",
            "\"attack\":{\"damage\":\"mob\",\"attacker\":\"minecraft:zombie\"},\"conditions\":{\"entity\":{\"subject\":\"entity:attacker\",\"label\":\"state\",\"equals\":\"mainhandEmpty\"}},\"classification\":{\"labels\":[\"Melee\",\"Blunt\"]}",
            "\"attack\":{\"damage\":\"mob\",\"attacker\":\"minecraft:husk\"},\"conditions\":{\"entity\":{\"subject\":\"entity:attacker\",\"label\":\"state\",\"equals\":\"mainhandEmpty\"}},\"classification\":{\"labels\":[\"Melee\",\"Blunt\"]}",
            "\"attack\":{\"damage\":\"mob\",\"attacker\":\"minecraft:zombie_villager\"},\"conditions\":{\"entity\":{\"subject\":\"entity:attacker\",\"label\":\"state\",\"equals\":\"mainhandEmpty\"}},\"classification\":{\"labels\":[\"Melee\",\"Blunt\"]}",
            "\"attack\":{\"damage\":\"mob\",\"attacker\":\"minecraft:zombie_pigman\"},\"conditions\":{\"entity\":{\"subject\":\"entity:attacker\",\"label\":\"state\",\"equals\":\"mainhandEmpty\"}},\"classification\":{\"labels\":[\"Melee\",\"Blunt\"]}",
            "\"attack\":{\"damage\":\"mob\",\"attacker\":\"minecraft:enderman\"},\"conditions\":{\"entity\":{\"subject\":\"entity:attacker\",\"label\":\"state\",\"equals\":\"mainhandEmpty\"}},\"classification\":{\"labels\":[\"Melee\",\"Blunt\"]}",
            "\"attack\":{\"damage\":\"mob\",\"attacker\":\"minecraft:villager_golem\"},\"conditions\":{\"entity\":{\"subject\":\"entity:attacker\",\"label\":\"state\",\"equals\":\"mainhandEmpty\"}},\"classification\":{\"labels\":[\"Melee\",\"Blunt\"]}",
            "\"attack\":{\"damage\":\"mob\",\"attacker\":\"minecraft:slime\"},\"conditions\":{\"entity\":{\"subject\":\"entity:attacker\",\"label\":\"state\",\"equals\":\"mainhandEmpty\"}},\"classification\":{\"labels\":[\"Melee\",\"Blunt\"]}",
            "\"attack\":{\"damage\":\"mob\",\"attacker\":\"minecraft:blaze\"},\"conditions\":{\"entity\":{\"subject\":\"entity:attacker\",\"label\":\"state\",\"equals\":\"mainhandEmpty\"}},\"classification\":{\"labels\":[\"Melee\",\"Blunt\"]}",
            "\"attack\":{\"damage\":\"mob\",\"attacker\":\"minecraft:ender_dragon\"},\"conditions\":{\"entity\":{\"subject\":\"entity:attacker\",\"label\":\"state\",\"equals\":\"mainhandEmpty\"}},\"classification\":{\"labels\":[\"Melee\",\"Blunt\"]}",
            "\"attack\":{\"damage\":\"mob\"},\"classification\":{\"labels\":[\"Melee\"]}",
            "\"attack\":{\"damage\":\"player\"},\"classification\":{\"labels\":[\"Melee\"]}",
            "\"attack\":{\"damage\":\"arrow\"},\"classification\":{\"labels\":[\"Piercing\"]}",
            "\"attack\":{\"damage\":\"wither\"},\"classification\":{\"labels\":[\"Dark\"]}",
            "\"attack\":{\"damage\":\"inFire\"},\"classification\":{\"labels\":[\"Fire\"]}",
            "\"attack\":{\"damage\":\"onFire\"},\"classification\":{\"labels\":[\"Fire\"]}",
            "\"attack\":{\"damage\":\"lava\"},\"classification\":{\"labels\":[\"Fire\"]}",
            "\"attack\":{\"damage\":\"hotFloor\"},\"classification\":{\"labels\":[\"Fire\"]}",
            "\"attack\":{\"damage\":\"dragon_fire\"},\"classification\":{\"labels\":[\"Fire\"]}",
            "\"attack\":{\"damage\":\"dragon_ice\"},\"classification\":{\"labels\":[\"Ice\"]}",
            "\"attack\":{\"damage\":\"ooze\"},\"classification\":{\"labels\":[\"Ice\"]}",
            "\"attack\":{\"damage\":\"cold_fire\"},\"classification\":{\"labels\":[\"Ice\"]}",
            "\"attack\":{\"damage\":\"lightningBolt\"},\"classification\":{\"labels\":[\"Lightning\"]}",
            "\"attack\":{\"damage\":\"locks.shock\"},\"classification\":{\"labels\":[\"Lightning\"]}",
            "\"attack\":{\"damage\":\"dragon_lightning\"},\"classification\":{\"labels\":[\"Lightning\"]}",
            "\"attack\":{\"damage\":\"poison\"},\"classification\":{\"labels\":[\"Poison\"]}",
            "\"attack\":{\"damage\":\"xat.poison\"},\"classification\":{\"labels\":[\"Poison\"]}",
            // Lycanites JSON projectile IDs, not generic damage IDs or creature-wide elements.
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:aquapulse\"},\"classification\":{\"labels\":[\"Water\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:blizzard\"},\"classification\":{\"labels\":[\"Ice\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:boulderblast\"},\"classification\":{\"labels\":[\"Earth\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:crystalshard\"},\"classification\":{\"labels\":[\"Magic\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:demonicblast\"},\"classification\":{\"labels\":[\"Lightning\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:demonicspark\"},\"classification\":{\"labels\":[\"Lightning\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:devilstar\"},\"classification\":{\"labels\":[\"Void\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:doomfireball\"},\"classification\":{\"labels\":[\"Void\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:ember\"},\"classification\":{\"labels\":[\"Fire\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:frostbolt\"},\"classification\":{\"labels\":[\"Ice\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:frostweb\"},\"classification\":{\"labels\":[\"Ice\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:hellfireball\"},\"classification\":{\"labels\":[\"Void\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:icefireball\"},\"classification\":{\"labels\":[\"Water\",\"Ice\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:lifedrain\"},\"classification\":{\"labels\":[\"Wood\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:lightball\"},\"classification\":{\"labels\":[\"Light\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:lobdarklings\"},\"classification\":{\"labels\":[\"Dark\",\"Void\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:magma\"},\"classification\":{\"labels\":[\"Fire\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:mudshot\"},\"classification\":{\"labels\":[\"Water\",\"Earth\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:poisonray\"},\"classification\":{\"labels\":[\"Poison\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:poop\"},\"classification\":{\"labels\":[\"Poison\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:primeember\"},\"classification\":{\"labels\":[\"Fire\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:scorchfireball\"},\"classification\":{\"labels\":[\"Fire\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:spectralbolt\"},\"classification\":{\"labels\":[\"Dark\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:summoningseed\"},\"classification\":{\"labels\":[\"Wood\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:throwingscythe\"},\"classification\":{\"labels\":[\"Earth\",\"Magic\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:tundra\"},\"classification\":{\"labels\":[\"Ice\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:venomshot\"},\"classification\":{\"labels\":[\"Poison\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:waterjet\"},\"classification\":{\"labels\":[\"Water\"]}",
            "\"attack\":{\"damage\":\"thrown\",\"immediate\":\"lycanitesmobs:whirlwind\"},\"classification\":{\"labels\":[\"Air\"]}"
    };

    @Config.Name(ConstantsConfigLang.CONFIG_DAMAGE_IMMUNITY_OVERHEAL_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_IMMUNITY_OVERHEAL_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_IMMUNITY_OVERHEAL)
    public ElementalDamage.ImmunityPolicy IMMUNITY_OVERHEAL = ElementalDamage.ImmunityPolicy.OFF;

    @Config.Name(ConstantsConfigLang.CONFIG_DAMAGE_LABELS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_LABELS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_LABELS)
    @Config.RequiresMcRestart
    public String[] CUSTOM_LABELS = {
            "# Undead"
    };

    @Config.Name(ConstantsConfigLang.CONFIG_DAMAGE_WEAPONS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_WEAPONS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_WEAPONS)
    public String[] WEAPONS = {
            "\"equipment\":{\"item\":\"minecraft:wooden_sword\"},\"classification\":{\"labels\":[\"Blunt\"]}",
            "\"equipment\":{\"item\":\"minecraft:stone_sword\"},\"classification\":{\"labels\":[\"Slashing\"]}",
            "\"equipment\":{\"item\":\"minecraft:iron_sword\"},\"classification\":{\"labels\":[\"Slashing\"]}",
            "\"equipment\":{\"item\":\"minecraft:golden_sword\"},\"classification\":{\"labels\":[\"Slashing\"]}",
            "\"equipment\":{\"item\":\"minecraft:diamond_sword\"},\"classification\":{\"labels\":[\"Slashing\"]}",
            "\"equipment\":{\"item\":\"minecraft:wooden_axe\"},\"classification\":{\"labels\":[\"Blunt\"]}",
            "\"equipment\":{\"item\":\"minecraft:stone_axe\"},\"classification\":{\"labels\":[\"Slashing\"]}",
            "\"equipment\":{\"item\":\"minecraft:iron_axe\"},\"classification\":{\"labels\":[\"Slashing\"]}",
            "\"equipment\":{\"item\":\"minecraft:golden_axe\"},\"classification\":{\"labels\":[\"Slashing\"]}",
            "\"equipment\":{\"item\":\"minecraft:diamond_axe\"},\"classification\":{\"labels\":[\"Slashing\"]}",
            "\"equipment\":{\"item\":\"minecraft:wooden_shovel\"},\"classification\":{\"labels\":[\"Blunt\"]}",
            "\"equipment\":{\"item\":\"minecraft:stone_shovel\"},\"classification\":{\"labels\":[\"Blunt\"]}",
            "\"equipment\":{\"item\":\"minecraft:iron_shovel\"},\"classification\":{\"labels\":[\"Blunt\"]}",
            "\"equipment\":{\"item\":\"minecraft:golden_shovel\"},\"classification\":{\"labels\":[\"Blunt\"]}",
            "\"equipment\":{\"item\":\"minecraft:diamond_shovel\"},\"classification\":{\"labels\":[\"Blunt\"]}",
            "\"equipment\":{\"item\":\"minecraft:wooden_pickaxe\"},\"classification\":{\"labels\":[\"Blunt\"]}",
            "\"equipment\":{\"item\":\"minecraft:stone_pickaxe\"},\"classification\":{\"labels\":[\"Piercing\"]}",
            "\"equipment\":{\"item\":\"minecraft:iron_pickaxe\"},\"classification\":{\"labels\":[\"Piercing\"]}",
            "\"equipment\":{\"item\":\"minecraft:golden_pickaxe\"},\"classification\":{\"labels\":[\"Piercing\"]}",
            "\"equipment\":{\"item\":\"minecraft:diamond_pickaxe\"},\"classification\":{\"labels\":[\"Piercing\"]}",
            "\"equipment\":{\"item\":\"minecraft:wooden_hoe\"},\"classification\":{\"labels\":[\"Blunt\"]}",
            "\"equipment\":{\"item\":\"minecraft:stone_hoe\"},\"classification\":{\"labels\":[\"Slashing\"]}",
            "\"equipment\":{\"item\":\"minecraft:iron_hoe\"},\"classification\":{\"labels\":[\"Slashing\"]}",
            "\"equipment\":{\"item\":\"minecraft:golden_hoe\"},\"classification\":{\"labels\":[\"Slashing\"]}",
            "\"equipment\":{\"item\":\"minecraft:diamond_hoe\"},\"classification\":{\"labels\":[\"Slashing\"]}"
    };

    @Config.Name(ConstantsConfigLang.CONFIG_DAMAGE_ARMOR_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_ARMOR_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_ARMOR)
    public String[] ARMOR = {
            "# \"equipment\":{\"item\":\"minecraft:iron_chestplate\",\"slot\":\"chest\"},\"effect\":{\"type\":\"resist\",\"percent\":25}"
    };

    @Config.Name(ConstantsConfigLang.CONFIG_DAMAGE_ACCESSORY_ATTACKS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_ACCESSORY_ATTACKS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_ACCESSORY_ATTACKS)
    public String[] ACCESSORY_ATTACKS = {
            "# \"equipment\":{\"item\":\"xat:poison_stone\"},\"classification\":{\"labels\":[\"Poison\"]}"
    };

    @Config.Name(ConstantsConfigLang.CONFIG_DAMAGE_ACCESSORY_DEFENSES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_ACCESSORY_DEFENSES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_ACCESSORY_DEFENSES)
    public String[] ACCESSORY_DEFENSES = {
            "# \"equipment\":{\"item\":\"xat:dragons_eye\"},\"effect\":{\"type\":\"resist\",\"percent\":25}"
    };

    @Config.Name(ConstantsConfigLang.CONFIG_DAMAGE_PROJECTILES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_PROJECTILES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_PROJECTILES)
    public String[] PROJECTILES = {
            "\"equipment\":{\"item\":\"minecraft:arrow\"},\"classification\":{\"labels\":[\"Piercing\"]}",
            "\"equipment\":{\"item\":\"minecraft:tipped_arrow\"},\"classification\":{\"labels\":[\"Piercing\"]}",
            "\"equipment\":{\"item\":\"minecraft:spectral_arrow\"},\"classification\":{\"labels\":[\"Piercing\"]}"
    };
}
