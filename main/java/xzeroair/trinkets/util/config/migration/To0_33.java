package xzeroair.trinkets.util.config.migration;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import static xzeroair.trinkets.util.config.migration.TrinketsConfigMigration.getBoolean;
import static xzeroair.trinkets.util.config.migration.TrinketsConfigMigration.move;
import static xzeroair.trinkets.util.config.migration.TrinketsConfigMigration.moveIfChanged;
import static xzeroair.trinkets.util.config.migration.TrinketsConfigMigration.moveUnlessDisabled;
import static xzeroair.trinkets.util.config.migration.TrinketsConfigMigration.set;

/**
 * 0.33 renamed and regrouped nearly everything. Settings that are still at their 0.32 default and whose default
 * changed in 0.33 are not moved, so they get the new default.
 */
final class To0_33 {

    private static final String CLIENT = "general.client settings";
    private static final String SERVER = "general.server settings";

    private static final String OLD_COMPAT = "general.compatability settings";
    private static final String NEW_COMPAT = "general.compatibility settings";

    private static final String OLD_CLIENT_ITEMS = CLIENT + ".item settings";
    private static final String CLIENT_ITEMS = CLIENT + ".items";
    private static final String OLD_ITEMS = SERVER + ".item settings";
    private static final String ITEMS = SERVER + ".items";
    private static final String OLD_RACES = SERVER + ".race settings";
    private static final String RACES = SERVER + ".race configuration";
    private static final String OLD_MAGIC = SERVER + ".magic settings";
    private static final String MAGIC = SERVER + ".magic";

    private static final String[] OLD_CATEGORIES = {
            CLIENT + ".debug settings",
            CLIENT + ".trinkets container settings",
            CLIENT + ".mana bar settings",
            CLIENT + ".race properties gui",
            OLD_CLIENT_ITEMS,
            SERVER + ".trinket container settings",
            SERVER + ".magical foods settings",
            SERVER + ".potion settings",
            OLD_ITEMS,
            OLD_MAGIC,
            OLD_RACES,
            OLD_COMPAT
    };

    private static final String[][] TEXTURE_NAMES = {
            {"Button Height", "Height"},
            {"Button Width", "Width"},
            {"Texture Color", "Decimal Color"},
            {"Texture Height", "Texture Height"},
            {"Texture Size Height", "Atlas Height"},
            {"Texture Size Width", "Atlas Width"},
            {"Texture Width", "Texture Width"},
            {"Texture X", "Location X"},
            {"Texture Y", "Location Y"}
    };

    private static final String[][] TRINKETS = {
            {"dragon's eye settings", "dragons eye"},
            {"ender queen's crown settings", "ender queens crown"},
            {"damage shield settings", "shield of honor"},
            {"ring of enchanted eyes settings", "ring of enchanted eyes"},
            {"poison stone settings", "poison stone"},
            {"wither ring settings", "wither ring"},
            {"polarized stone settings", "polarized stone"},
            {"stone of the sea settings", "stone of the sea"},
            {"stone of inertia null settings", "stone of inertia null"},
            {"stone of greater inertia settings", "stone of greater inertia"},
            {"weightless stone settings", "stone of weightlessness"},
            {"arcing orb settings", "arcing orb"},
            {"teddy bear settings", "teddy bear"},
            {"faelis claw settings", "faelis claws"}
    };

    private static final String[][] RACE_NAMES = {
            {"fairy settings", "fairy"},
            {"dwarf settings", "dwarf"},
            {"titan settings", "titan"},
            {"goblin settings", "goblin"},
            {"elf settings", "elf"},
            {"faelis config", "faelis"},
            {"dragon config", "dragon"}
    };

    /**
     * 0.32 default attributes, without the entries that have no effect
     */
    private static final Map<String, String[]> ITEM_ATTRIBUTES = new HashMap<>();
    private static final Map<String, String[]> RACE_ATTRIBUTES = new HashMap<>();

    static {
        ITEM_ATTRIBUTES.put("stone of the sea settings", new String[]{
                "Name:forge.swimSpeed, Amount:4, Operation:2"
        });
        ITEM_ATTRIBUTES.put("stone of inertia null settings", new String[]{
                "Name:generic.knockbackResistance; Amount:1; Operation:0"
        });
        ITEM_ATTRIBUTES.put("stone of greater inertia settings", new String[]{
                "Name:generic.knockbackResistance; Amount:0.4; Operation:0",
                "Name:generic.movementSpeed, Amount:1.0, Operation:2",
                "Name:xat.jump, Amount:1, Operation:1",
                "Name:xat.stepheight, Amount:0.6, Operation:0"
        });
        ITEM_ATTRIBUTES.put("arcing orb settings", new String[]{
                "Name:generic.movementSpeed, Amount:0.25, Operation:1"
        });
        ITEM_ATTRIBUTES.put("faelis claw settings", new String[]{
                "Name:generic.attackDamage, Amount:0.25, Operation:1"
        });
        RACE_ATTRIBUTES.put("fairy settings", new String[]{
                "Name:generic.maxHealth, Amount:-0.6, Operation:2",
                "Name:generic.movementSpeed, Amount:-0.25, Operation:2",
                "Name:generic.attackDamage, Amount:-0.75, Operation:2",
                "Name:generic.armor, Amount:-0.5, Operation:2",
                "Name:generic.armorToughness, Amount:-0.25, Operation:2",
                "Name:generic.reachDistance, Amount:-0.35, Operation:2",
                "Name:forge.swimSpeed, Amount:-0.25, Operation:2",
                "Name:xat.jump, Amount:-0.25, Operation:2",
                "Name:xat.stepheight, Amount:-0.35, Operation:0"
        });
        RACE_ATTRIBUTES.put("dwarf settings", new String[]{
                "Name:generic.maxHealth, Amount:-0.3, Operation:1",
                "Name:generic.knockbackResistance; Amount:0.2; Operation:1",
                "Name:generic.movementSpeed, Amount:-0.25, Operation:1",
                "Name:generic.attackDamage, Amount:0.25, Operation:1",
                "Name:generic.attackSpeed, Amount:-0.25, Operation:2",
                "Name:generic.armorToughness, Amount:0.25, Operation:2"
        });
        RACE_ATTRIBUTES.put("titan settings", new String[]{
                "Name:generic.maxHealth, Amount:1, Operation:1",
                "Name:generic.knockbackResistance; Amount:1; Operation:0",
                "Name:generic.attackDamage, Amount:0.5, Operation:2",
                "Name:generic.attackSpeed, Amount:-0.5, Operation:2",
                "Name:generic.reachDistance, Amount:1, Operation:1",
                "Name:xat.jump, Amount:0.75, Operation:1",
                "Name:xat.stepheight, Amount:1.4, Operation:0"
        });
        RACE_ATTRIBUTES.put("goblin settings", new String[]{
                "Name:generic.maxHealth, Amount:-0.4, Operation:2",
                "Name:generic.movementSpeed, Amount:0.2, Operation:1",
                "Name:generic.attackDamage, Amount:0.5, Operation:1",
                "Name:generic.luck, Amount:1, Operation:0",
                "Name:forge.swimSpeed, Amount:0.1, Operation:1"
        });
        RACE_ATTRIBUTES.put("elf settings", new String[]{
                "Name:generic.movementSpeed, Amount:0.1, Operation:1",
                "Name:generic.attackSpeed, Amount:0.3, Operation:1"
        });
        RACE_ATTRIBUTES.put("faelis config", new String[]{
                "Name:generic.maxHealth, Amount:-0.25, Operation:1",
                "Name:generic.movementSpeed, Amount:0.15, Operation:1",
                "Name:generic.attackDamage, Amount:-0.25, Operation:1",
                "Name:generic.attackSpeed, Amount:0.15, Operation:2",
                "Name:generic.armorToughness, Amount:-0.15, Operation:2",
                "Name:generic.luck, Amount:1, Operation:0",
                "Name:generic.reachDistance, Amount:-0.1, Operation:1",
                "Name:forge.swimSpeed, Amount:0.3, Operation:1",
                "Name:xat.jump, Amount:0.6, Operation:1",
                "Name:xat.stepheight, Amount:0.6, Operation:0"
        });
        RACE_ATTRIBUTES.put("dragon config", new String[]{
                "Name:generic.maxHealth, Amount:0.25, Operation:1",
                "Name:generic.attackDamage, Amount:0.5, Operation:1",
                "Name:generic.armorToughness, Amount:0.5, Operation:1"
        });
    }

    private static final Pattern ATTRIBUTE = Pattern.compile("Name:\\s*([^,;]+)[,;]\\s*Amount:\\s*([^,;]+)[,;]\\s*Operation:\\s*(\\S+)");

    static void migrate(Configuration config) {
        if (!config.hasCategory(OLD_COMPAT)) {
            return;
        }
        // A file that 0.33 already loaded still contains the unused 0.32 settings, those are only removed
        if (!config.hasCategory(NEW_COMPAT)) {
            migrateClient(config);
            migrateServer(config);
            migrateItems(config);
            migrateMagic(config);
            migrateRaces(config);
            migrateCompat(config);
        }
        for (String category : OLD_CATEGORIES) {
            ConfigMigrator.removeCategory(config, category);
        }
        ConfigMigrator.removeProperty(config, CLIENT, "POV Adjustments");
        ConfigMigrator.removeProperty(config, CLIENT, "Render Trinkets");
    }

    private static void migrateClient(Configuration config) {
        move(config, CLIENT, "POV Adjustments", CLIENT, "Camera POV Adjustments");
        move(config, CLIENT, "Render Trinkets", CLIENT, "Rendering Main");
        ConfigMigrator.moveProperties(config, CLIENT + ".debug settings", CLIENT + ".debug",
                "Show Armor Materials", "Show Item Slot IDs", "Show Movement Speed", "Show OreDict Entries");

        final String oldContainer = CLIENT + ".trinkets container settings";
        final String container = CLIENT + ".trinkets container";
        move(config, oldContainer, "02. Gui Size", container, "Atlas Size");
        move(config, oldContainer, "03. Gui Location X", container, "Location X");
        move(config, oldContainer, "04. Gui Location Y", container, "Location Y");
        move(config, oldContainer, "05. Potion Icons", container, "Show Potion Icons");
        move(config, oldContainer, "06. Gui Z Level", container, "Location Z");
        final String oldButton = oldContainer + ".gui button";
        final String button = container + ".button";
        move(config, oldButton, "01. Button ID", button, "Button ID");
        move(config, oldButton, "02. Button Location X", button, "Location X");
        move(config, oldButton, "03. Button Location Y", button, "Location Y");
        move(config, oldButton, "04. X Offset", button, "Offset X");
        move(config, oldButton, "05. Y Offset", button, "Offset Y");
        move(config, oldButton, "06. Button Height", button, "Height");
        move(config, oldButton, "07. Button Width", button, "Width");
        moveTexture(config, oldButton + ".open", button + ".open");
        moveTexture(config, oldButton + ".close", button + ".close");

        final String oldMana = CLIENT + ".mana bar settings";
        final String mana = CLIENT + ".mana hud";
        move(config, oldMana, "01. Show Mana", mana, "Show Mana Bar");
        move(config, oldMana, "02. Show when Full", mana, "Show Always");
        move(config, oldMana, "03. Mana Bar Horizontal", mana, "Horizontal");
        if (config.hasKey(oldMana, "04. Hide Text")) {
            set(config, mana, "Show Values", Property.Type.BOOLEAN, String.valueOf(!getBoolean(config, oldMana, "04. Hide Text", false)));
        }
        moveIfChanged(config, oldMana, "05. Location X", mana, "Location X", "0.0");
        moveIfChanged(config, oldMana, "06. Location Y", mana, "Location Y", "0.0");
        move(config, oldMana, "09. Width", mana, "Texture Width");
        move(config, oldMana, "10. Height", mana, "Texture Height");

        final String oldRaceGui = CLIENT + ".race properties gui";
        final String raceGui = CLIENT + ".race informational gui";
        move(config, oldRaceGui, "01. Race Properties Button", raceGui, "Race Informational GUI");
        move(config, oldRaceGui + ".gui button", "Button Height", raceGui + ".button", "Height");
        move(config, oldRaceGui + ".gui button", "Button ID", raceGui + ".button", "Button ID");
        move(config, oldRaceGui + ".gui button", "Button Location X", raceGui + ".button", "Location X");
        move(config, oldRaceGui + ".gui button", "Button Location Y", raceGui + ".button", "Location Y");
        move(config, oldRaceGui + ".gui button", "Button Width", raceGui + ".button", "Width");
        moveTexture(config, oldRaceGui + ".gui button.texture", raceGui + ".button.texture");

        final String oldEye = OLD_CLIENT_ITEMS + ".dragon's eye settings";
        final String greedyEyes = ITEMS + ".dragons eye.abilities.greedy eyes";
        if (config.hasCategory(oldEye)) {
            final String trigger = ConfigMigrator.getValue(config, oldEye, "Growl Trigger", "SNEAK");
            final String growl = !getBoolean(config, oldEye, "Dragon's Growl", true) ? "NEVER" : "BOTH".equalsIgnoreCase(trigger) ? "ALWAYS" : trigger;
            set(config, greedyEyes + ".client configuration", "01. Dragon's Growl", Property.Type.STRING, growl);
        }
        move(config, oldEye, "Growl Volume", greedyEyes + ".client configuration", "02. Volume");
        move(config, oldEye, "Max Particles", greedyEyes + ".client configuration", "00. Particle Count");
        move(config, oldEye, "Refresh Rate", greedyEyes, "03. Frequency");
        move(config, OLD_CLIENT_ITEMS + ".shield of honor settings", "Block Damage Volume", ITEMS + ".shield of honor.abilities.safe guard.client configuration", "Volume");
        move(config, OLD_CLIENT_ITEMS + ".shield of honor settings", "Render Trinket", CLIENT_ITEMS + ".shield of honor", "Rendering");
        move(config, OLD_CLIENT_ITEMS + ".ender queen's crown settings", "Render Trinket", CLIENT_ITEMS + ".ender queens crown", "Rendering");
        move(config, OLD_CLIENT_ITEMS + ".ender queen's crown settings", "Render helmet slot", CLIENT_ITEMS + ".ender queens crown", "Render Helmet");
        move(config, OLD_CLIENT_ITEMS + ".stone of the sea settings", "Render Trinket", CLIENT_ITEMS + ".stone of the sea", "Rendering");
        move(config, OLD_CLIENT_ITEMS + ".faelis claw settings", "Render Trinket", CLIENT_ITEMS + ".faelis claws", "Rendering");
    }

    private static void moveTexture(Configuration config, String oldCategory, String category) {
        for (String[] names : TEXTURE_NAMES) {
            move(config, oldCategory, names[0], category, names[1]);
        }
    }

    private static void migrateServer(Configuration config) {
        final String oldContainer = SERVER + ".trinket container settings";
        final String container = SERVER + ".trinkets container";
        move(config, oldContainer, "01. Container Enabled", container, "Enable T&B Container");
        move(config, oldContainer, "02. Container Slots", container, "T&B Container Slots");
        move(config, OLD_COMPAT, "Accessories Use T&B Container Only", container, "Accessories Use T&B Container Only");

        final String oldFoods = SERVER + ".magical foods settings";
        final String foods = SERVER + ".magical foods";
        move(config, oldFoods, "01. Foods Enabled", foods, "Enable Magical Foods");
        move(config, oldFoods, "02. Foods Effects", foods, "Food Transformations");
        move(config, oldFoods, "03. Keep Effects", foods, "Keep Transformations");

        final String oldPotions = SERVER + ".potion settings";
        final String potions = SERVER + ".potion configuration";
        move(config, oldPotions, "00. Potions Enabled", potions, "Potions Registry");
        move(config, oldPotions, "01. Potion Give Water", potions, "Potions give water");
        final String[][] potionNames = {
                {"normie", "normie"}, {"dwarf", "dwarves"}, {"elf", "elves"}, {"fairy", "fairies"},
                {"goblin", "goblins"}, {"titan", "titans"}, {"faelis", "faelis"}, {"dragon", "dragons"}
        };
        for (String[] names : potionNames) {
            final String oldPotion = oldPotions + "." + names[0] + " potion";
            final String potion = potions + ".potion of " + names[1];
            move(config, oldPotion, "Potion Catalyst", potion, "Catalyst");
            move(config, oldPotion, "Potion Effect Duration", potion, "Duration");
        }
    }

    private static void migrateItems(Configuration config) {
        for (String race : new String[]{"dwarf", "elf", "fairy", "goblin", "titan", "faelis", "dragon"}) {
            final String oldRing = OLD_ITEMS + ".transformation items." + race + " ring settings";
            final String ring = ITEMS + ".transformation items." + race + " ring";
            move(config, oldRing, "98. Item Enabled", ring, "00. Enabled");
            moveBaubles(config, oldRing, ring);
        }
        for (String[] names : TRINKETS) {
            final String oldItem = OLD_ITEMS + "." + names[0];
            final String item = ITEMS + "." + names[1];
            move(config, oldItem, "98. Item Enabled", item, "00. Enabled");
            moveAttributes(config, oldItem, item, ITEM_ATTRIBUTES.getOrDefault(names[0], new String[0]));
            moveBaubles(config, oldItem, item);
        }

        final String oldEye = OLD_ITEMS + ".dragon's eye settings";
        final String eye = ITEMS + ".dragons eye";
        final String greedyEyes = eye + ".abilities.greedy eyes";
        move(config, oldEye, "01. Dragon's Eye Ore Detection", greedyEyes, "00. Enabled");
        move(config, oldEye + ".block settings", "Find Closest", greedyEyes, "02. Find Closest");
        move(config, oldEye + ".block settings", "Ore Blocks The Dragon's Eye can See", greedyEyes, "04. Treasure");
        ConfigMigrator.moveProperties(config, oldEye + ".block settings.detection range", greedyEyes + ".range", "Horizontal Distance", "Vertical Distance");
        final String oldEyeTan = oldEye + ".compatability settings.tough as nails compatability";
        move(config, oldEyeTan, "00. Immune to Heat", eye + ".elements.fire.compatibility.survival mods", "00. Heat");
        move(config, oldEyeTan, "01. Immune to Cold", eye + ".elements.ice.compatibility.survival mods", "01. Cold");
        move(config, oldEye + ".compatability settings.ice and fire compatability", "03. Frost Walker", eye + ".elements.ice.abilities.frost walker", "00. Enabled");
        move(config, oldEye + ".compatability settings.fire resistance tiers", "amplifier", eye + ".elements.fire.abilities.fire immunity.compatibility.fire resistance tiers", "Amplifier");

        final String oldCrown = OLD_ITEMS + ".ender queen's crown settings";
        final String enderQueen = ITEMS + ".ender queens crown.abilities.ender queen";
        move(config, oldCrown, "01. Water Hurts", enderQueen, "02. Water Hurts");
        final Property chance = ConfigMigrator.getProperty(config, oldCrown, "04. Chance");
        final String changedChance = chance == null || "50".equals(chance.getString()) ? null : chance.getString();
        if (!getBoolean(config, oldCrown, "02. Chance to Ignore Damage", true)) {
            set(config, enderQueen, "03. Ignore Damage", Property.Type.INTEGER, "0");
        } else if (changedChance != null) {
            set(config, enderQueen, "03. Ignore Damage", Property.Type.INTEGER, changedChance);
        }
        if (!getBoolean(config, oldCrown, "03. Chance for Enderman", true)) {
            set(config, enderQueen, "04. Spawn Enderman", Property.Type.INTEGER, "0");
        } else if (changedChance != null) {
            set(config, enderQueen, "04. Spawn Enderman", Property.Type.INTEGER, changedChance);
        }
        moveUnlessDisabled(config, oldCrown, "10. teleport on hurt", true, "11. Teleport Chance", enderQueen, "05. Teleport on Hurt", Property.Type.INTEGER, "0");
        move(config, oldCrown, "05. Endermen Follow", enderQueen, "06. Follower Enderman");
        move(config, oldCrown, "06. Enderman Retaliate", enderQueen, "07. Enderman Retaliate");
        move(config, oldCrown, "07. Enderman drop exp", enderQueen, "08. Block Exp Drops");
        move(config, oldCrown, "08. Enderman drop Items", enderQueen, "09. Block Item Drops");
        move(config, oldCrown, "09. teleport", enderQueen, "10. Block Enderman Teleportation");
        move(config, oldCrown + ".compatability settings.tough as nails compatability", "00. Immune to Cold", ITEMS + ".ender queens crown.compatibility.survival mods", "01. Cold");

        final String oldShield = OLD_ITEMS + ".damage shield settings";
        final String safeGuard = ITEMS + ".shield of honor.abilities.safe guard";
        move(config, oldShield, "01. ignore damage System", safeGuard, "00. Enabled");
        move(config, oldShield, "02. Requred Hits", safeGuard, "01. Required Hits");
        moveUnlessDisabled(config, oldShield, "03. Explosion Resistance", true, "04. Explosion Reistance Amount", safeGuard, "04. Explosion Resistance", Property.Type.DOUBLE, "1.0");
        move(config, oldShield, "05. Resistance Level", safeGuard, "06. Default Amplifier");
        move(config, oldShield, "06. Resistance stacks", safeGuard, "07. Effect Stacks");
        move(config, oldShield, "07. Max Stackable", safeGuard, "08. Max Stacks");
        move(config, oldShield, "08. Resistance potion", safeGuard, "05. Resistance");
        final String oldFirstAid = oldShield + ".compatability settings.first aid compatability";
        final String hardHead = ITEMS + ".shield of honor.abilities.external.hard head";
        move(config, oldFirstAid, "01. Chance to Ignore Headshots", hardHead, "00. Enabled");
        move(config, oldFirstAid, "02. Headshots Ignore Chance", hardHead, "01. Headshots Ignore Chance");

        final String oldPoison = OLD_ITEMS + ".poison stone settings";
        final String poisonAffinity = ITEMS + ".poison stone.abilities.poison affinity";
        moveUnlessDisabled(config, oldPoison, "01. Bonus Damage", true, "02. Bonus Damage amount", poisonAffinity, "01. Poison Damage Multiplier", Property.Type.DOUBLE, "1.0");
        moveUnlessDisabled(config, oldPoison, "03. Can Poison", true, "04. Poison Chance", poisonAffinity, "02. Poison Chance", Property.Type.INTEGER, "0");
        move(config, oldPoison, "05. Poison Duration", poisonAffinity, "03. Duration");
        move(config, oldPoison, "81. Immunities", ITEMS + ".poison stone", "02. Potion Resistances");

        final String oldWither = OLD_ITEMS + ".wither ring settings";
        final String darkAffinity = ITEMS + ".wither ring.abilities.dark affinity";
        moveUnlessDisabled(config, oldWither, "01. Health Leech", true, "02. Health Leech amount", darkAffinity, "Leech amount", Property.Type.DOUBLE, "0.0");
        moveUnlessDisabled(config, oldWither, "03. Can Wither", true, "04. Wither Chance", darkAffinity, "Wither Chance", Property.Type.INTEGER, "0");
        move(config, oldWither, "05. Wither Duration", darkAffinity, "Wither Duration");
        moveIfChanged(config, oldWither, "81. Immunities", ITEMS + ".wither ring", "02. Potion Resistances", "minecraft:wither", "minecraft:nausea");

        final String oldPolarized = OLD_ITEMS + ".polarized stone settings";
        final String magnetic = ITEMS + ".polarized stone.abilities.magnetic";
        final String repel = ITEMS + ".polarized stone.abilities.repel";
        move(config, oldPolarized, "01. Instant Pickup", magnetic, "01. Instant Pickup");
        move(config, oldPolarized, "11. Instant XP Pickup", magnetic, "02. Instant XP");
        move(config, oldPolarized, "02. Collect nearby exp", magnetic, "03. Collect Exp");
        ConfigMigrator.moveProperties(config, oldPolarized + ".pickup range", magnetic + ".range", "Horizontal Distance", "Vertical Distance");
        move(config, oldPolarized, "03. Repel Projectiles", repel, "00. Enabled");
        moveUnlessDisabled(config, oldPolarized, "04. Repel costs Mana", true, "05. Mana Cost", repel, "01. Mana Cost", Property.Type.DOUBLE, "0.0");
        move(config, oldPolarized, "06. Mana Cost Rate", repel, "02. Frequency");
        move(config, oldPolarized, "07. Polarized Stone Push and Pull Speed", repel, "03. Force");
        move(config, oldPolarized, "09. Repelled Entities", repel, "05. Whitelist");

        final String oldSea = OLD_ITEMS + ".stone of the sea settings";
        final String sea = ITEMS + ".stone of the sea";
        move(config, oldSea, "01. Sea Stone's Swimming Tweaks", sea + ".abilities.skilled swimmer", "00. Enabled");
        move(config, oldSea, "04. Sea Stone's Swimming Tweaks", sea + ".abilities.skilled swimmer", "01. Use old Tweaks");
        if (!getBoolean(config, oldSea, "02. Infinite Water Breathing", true)) {
            set(config, sea + ".abilities.water affinity", "01. Bubbles", Property.Type.INTEGER, "0");
        }
        move(config, oldSea + ".compatability settings.tough as nails compatability", "00. Prevent TAN Thirst Poisoning", sea + ".compatibility.survival mods", "02. Thirst");

        moveUnlessDisabled(config, OLD_ITEMS + ".stone of inertia null settings", "01. Fall Damage", false, "02. Fall Damage Amount",
                ITEMS + ".stone of inertia null.abilities.null kinetic energy", "01. Multiplier", Property.Type.DOUBLE, "0.0");
        moveUnlessDisabled(config, OLD_ITEMS + ".stone of greater inertia settings", "Modified Fall Damage", true, "Modified Fall Damage Amount",
                ITEMS + ".stone of greater inertia.abilities.reduce kinetic energy", "01. Multiplier", Property.Type.DOUBLE, "0.0");

        final String oldOrb = OLD_ITEMS + ".arcing orb settings";
        final String bolt = ITEMS + ".arcing orb.abilities.lightning bolt";
        final String dodging = ITEMS + ".arcing orb.abilities.dodging";
        move(config, oldOrb, "Bolt Attack", bolt, "00. Enabled");
        move(config, oldOrb, "Bolt Attack Damage", bolt, "01. Damage Dealt Max");
        move(config, oldOrb, "Bolt Attack Cost", bolt, "02. Mana Cost Max");
        move(config, oldOrb, "Dodge", dodging, "00. Enabled");
        move(config, oldOrb, "Dodge Cost", dodging, "01. Mana Cost");
        move(config, oldOrb, "Dodge Stuns", dodging, "02. Dodge Stuns");
        move(config, oldOrb, "Stun Radius", dodging, "03. Stun Radius");

        final String oldTeddy = OLD_ITEMS + ".teddy bear settings";
        final String wellRested = ITEMS + ".teddy bear.abilities.well rested";
        move(config, oldTeddy, "01. Sleep Bonus", wellRested, "00. Enabled");
        move(config, oldTeddy, "02. Buffs", wellRested, "01. Sleep Effects");
        move(config, oldTeddy, "03. Random Buffs", wellRested, "02. Random Effects");
        move(config, oldTeddy, "10. Immunities", ITEMS + ".teddy bear", "02. Potion Resistances");

        final String oldClaws = OLD_ITEMS + ".faelis claw settings";
        final String viciousStrike = ITEMS + ".faelis claws.abilities.vicious strike";
        move(config, oldClaws, "01. Bleeding", viciousStrike, "00. Enabled");
        move(config, oldClaws, "03. Bleed chance", viciousStrike, "01. Bleed Chance");
        move(config, oldClaws, "02. Bleed Duration", viciousStrike, "02. Duration");
        move(config, oldClaws + ".compatability settings.defiledlands", "useDefiledLandsBleed", viciousStrike + ".compatibility.defiled lands", "Defiled Lands");
    }

    private static void moveBaubles(Configuration config, String oldItem, String item) {
        ConfigMigrator.moveProperties(config, oldItem + ".compatability settings.baubles compatability", item + ".compatibility.baubles", "Bauble Type", "Equip Multiple");
    }

    private static void migrateMagic(Configuration config) {
        move(config, OLD_MAGIC, "01. Mana Enabled", MAGIC, "Magic System Enabled");
        move(config, OLD_MAGIC, "02. Mana Regen Rate", MAGIC, "Default Regeneration Frequency");
        move(config, OLD_MAGIC, "03. Mana Regen Timeout", MAGIC, "Default Regeneration Timeout");
        move(config, OLD_MAGIC, "06. Moon Rose Essence", SERVER + ".blocks.moon rose", "Magic Essence");
        move(config, OLD_MAGIC, "07. Moon Rose Essence Cooldown", SERVER + ".blocks.moon rose", "Absorption Cooldown");
        move(config, OLD_MAGIC, "09. Mana Crystals Explode", MAGIC + ".magic items.mana crystal", "Explosive Crystals");
        move(config, OLD_MAGIC, "10. Mana Reagent Harmful", MAGIC + ".magic items.mana reagent", "Harmful consumption");
        move(config, OLD_MAGIC, "12. Bonus Mana", MAGIC, "Default Bonus");
        moveIfChanged(config, OLD_MAGIC, "97. MP Recovery Items", MAGIC, "Recovery Items",
                "xat:dwarf_stout;0;100%",
                "xat:elf_sap;0;100%",
                "xat:faelis_food;0;100%",
                "xat:fairy_dew;0;100%",
                "xat:goblin_soup;0;100%",
                "xat:titan_spirit;0;100%",
                "xat:dragon_gem;0;100%",
                "xat:mana_crystal;0;100%",
                "xat:mana_reagent;0;100%",
                "xat:mana_candy;0;50",
                "minecraft:golden_apple;0;20",
                "minecraft:golden_apple;1;50",
                "simpledifficulty:juice;0;10%",
                "simpledifficulty:juice;5;50%",
                "botania:manacookie;0;10%");
    }

    private static void migrateRaces(Configuration config) {
        move(config, OLD_RACES, "Selection Menu", RACES, "00. Race Selection Menu");
        moveIfChanged(config, OLD_RACES, "Selection Menu Blacklist", RACES, "01. Blacklisted Races", "Dragon");
        for (String[] names : RACE_NAMES) {
            final String oldRace = OLD_RACES + "." + names[0];
            final String race = RACES + "." + names[1];
            moveAttributes(config, oldRace, race, RACE_ATTRIBUTES.get(names[0]));
            move(config, oldRace + ".size", "Height", race + ".size", "00. Height");
            move(config, oldRace + ".size", "Width", race + ".size", "01. Width");
        }

        final String oldFairy = OLD_RACES + ".fairy settings";
        final String fairy = RACES + ".fairy";
        move(config, oldFairy, "01. Creative Flight", fairy + ".abilities.creative flight", "00. Enabled");
        move(config, oldFairy, "12. Flight Cost", fairy + ".abilities.creative flight", "01. Mana Cost");
        move(config, oldFairy, "05. Climbing", fairy + ".abilities.climbing", "00. Enabled");
        move(config, oldFairy, "07. Climbing Whitelist", fairy + ".abilities.climbing", "01. Whitelist");
        move(config, oldFairy, "06. Climable Blocks", fairy + ".abilities.climbing", "02. Climbable Blocks");
        move(config, oldFairy, "08. Able to Mount Entities", fairy, "01. Mount Entities");
        move(config, oldFairy, "09. Can Control Boats", fairy, "02. Control Boats");
        move(config, oldFairy, "10. Toggle Whitelist", fairy, "03. Invert Blacklist");
        move(config, oldFairy, "11. Mount Blacklist", fairy, "04. Mount Blacklist");

        final String oldDwarf = OLD_RACES + ".dwarf settings";
        final String skilledMiner = RACES + ".dwarf.abilities.skilled miner";
        move(config, oldDwarf, "01. Fortune Effect", skilledMiner, "01. Natural Fortune");
        move(config, oldDwarf, "02. Fortune Stacking", skilledMiner, "02. Fortune Stacks");
        move(config, oldDwarf, "03. Skilled Mining Ability", skilledMiner, "03. Reduced Requirement");
        move(config, oldDwarf, "04. Static Mining", skilledMiner, "04. Static Speed");
        final String oldBlocks = oldDwarf + ".block settings";
        final String blocks = skilledMiner + ".blocks";
        move(config, oldBlocks, "01. Ore Blocks that Fortune Effect works on", blocks, "00. Fortune Whitelist");
        move(config, oldBlocks, "02. Bonus XP", blocks, "01. Mining XP");
        move(config, oldBlocks, "03. Bonus XP Max", blocks, "02. Max Bonus");
        move(config, oldBlocks, "04. Bonus XP Min", blocks, "03. Min Bonus");
        move(config, oldBlocks, "05. Blocks that give Bonus XP", blocks, "04. Mining XP Whitelist");
        move(config, oldBlocks, "06. Minimum XP Blocks", blocks, "05. Minimal XP Gain");
        move(config, oldBlocks, "07. Blocks that give a Minimum XP", blocks, "06. Minimal XP Gain Whitelist");

        final String oldTitan = OLD_RACES + ".titan settings";
        final String titan = RACES + ".titan";
        move(config, oldTitan, "02. Heavy Player", titan + ".abilities.heavy", "00. Enabled");
        move(config, oldTitan, "03. Trample Farmland", titan + ".abilities.heavy", "01. Trample Farmland");
        if (config.hasCategory(oldTitan)) {
            final String aoeMining = !getBoolean(config, oldTitan, "04. AoE Mining", true) ? "NEVER"
                    : getBoolean(config, oldTitan, "05. Invert AoE Mining", false) ? "SNEAK" : "STAND";
            set(config, titan + ".abilities.large hards", "01. AoE Mining", Property.Type.STRING, aoeMining);
        }
        move(config, oldTitan, "06. AoE Mining Blacklist", titan + ".abilities.large hards", "02. AoE Mining Blacklist");
        move(config, oldTitan, "07. Able to Mount Entities", titan, "01. Mount Entities");
        move(config, oldTitan, "08. Toggle Whitelist", titan, "03. Invert Blacklist");
        move(config, oldTitan, "09. Mount Blacklist", titan, "04. Mount Blacklist");

        final String oldGoblin = OLD_RACES + ".goblin settings";
        final String goblin = RACES + ".goblin";
        move(config, oldGoblin, "01. Resistances", goblin, "01. Natural Resistance");
        move(config, oldGoblin, "03. Friendly Creepers", goblin, "02. Friendly Creepers");
        move(config, oldGoblin, "03. Creepers Explode", goblin, "03. Creepers Instantly Explode");
        move(config, oldGoblin, "02. Goblin Rider", goblin + ".abilities.wolf rider", "00. Enabled");

        final String oldElf = OLD_RACES + ".elf settings";
        final String skilledArcher = RACES + ".elf.abilities.skilled archer";
        move(config, oldElf, "01. Charge Shot", skilledArcher, "00. Enabled");
        move(config, oldElf, "02. Charge Shot Cost", skilledArcher, "01. Charge Shot Cost");
        move(config, oldElf, "03. Full Charge Explodes", skilledArcher, "02. Full Charge Explodes");
        move(config, oldElf, "7. Bow Blacklist", skilledArcher, "09. Bow Blacklist");

        final String oldFaelis = OLD_RACES + ".faelis config";
        final String faelis = RACES + ".faelis";
        move(config, oldFaelis, "01. Claw Bonus", faelis, "01. Bare Handed Combat");
        move(config, oldFaelis, "02. Bonus amount", faelis, "02. Bare Handed Bonus");
        move(config, oldFaelis, "05. Milk Buff", faelis, "04. Milk Bonus");
        move(config, oldFaelis, "06. Buff Duration", faelis, "05. Milk Bonus Duration");
        move(config, oldFaelis, "08. Milk", faelis, "06. Milk");
        move(config, oldFaelis, "10. Milk Buffs", faelis, "07. Milk Effects");
        move(config, oldFaelis, "03. Armor Penalties", faelis, "08. Heavy");
        move(config, oldFaelis, "07. Buff Immunity", faelis, "09. Milk removes Heavy Penalty");
        move(config, oldFaelis, "09. Heavy Armor", faelis, "10. Heavy Equipment");

        final String oldDragon = OLD_RACES + ".dragon config";
        final String dragon = RACES + ".dragon";
        move(config, oldDragon, "00. Creative Flight", dragon + ".abilities.creative flight", "00. Enabled");
        move(config, oldDragon, "05. Flight Cost", dragon + ".abilities.creative flight", "01. Mana Cost");
        move(config, oldDragon, "01. Dragon Breath Damage", dragon + ".abilities.dragon breath", "02. Damage");
        move(config, oldDragon, "02. Dragon Breath Cost", dragon + ".abilities.dragon breath", "03. Mana Cost");
        final String oldDragonTan = oldDragon + ".compatability settings.tough as nails compatability";
        move(config, oldDragonTan, "00. Immune to Heat", dragon + ".elements.fire.compatibility.survival mods", "00. Heat");
        move(config, oldDragonTan, "01. Immune to Cold", dragon + ".elements.ice.compatibility.survival mods", "01. Cold");
        move(config, oldDragon + ".compatability settings.fire resistance tiers", "amplifier",
                dragon + ".elements.fire.abilities.fire immunity.compatibility.fire resistance tiers", "Amplifier");
    }

    private static void migrateCompat(Configuration config) {
        move(config, OLD_COMPAT, "ArtemisLib", NEW_COMPAT, "Artemis Lib");
        moveIfChanged(config, OLD_COMPAT, "Better Diving", NEW_COMPAT, "Better Diving", "true");
        moveIfChanged(config, OLD_COMPAT, "Defiled Lands", NEW_COMPAT, "Defiled Lands", "true");
        moveIfChanged(config, OLD_COMPAT, "ElenaiDodge", NEW_COMPAT, "Elenai Dodge", "true");
        moveIfChanged(config, OLD_COMPAT, "Enhanced Visuals", NEW_COMPAT, "Enhanced Visuals", "true");
        moveIfChanged(config, OLD_COMPAT, "Lycanites Mobs", NEW_COMPAT, "Lycanites Mobs", "true");
        moveIfChanged(config, OLD_COMPAT, "Simple Difficulty", NEW_COMPAT, "Simple Difficulty", "true");
        moveIfChanged(config, OLD_COMPAT, "Tough as Nails", NEW_COMPAT, "Tough as Nails", "true");
    }

    /**
     * 0.32 listed every attribute, most of them without effect. Only the ones with effect are moved, and only if
     * they differ from the 0.32 default
     */
    private static void moveAttributes(Configuration config, String oldCategory, String category, String[] oldDefault) {
        final Property property = ConfigMigrator.getProperty(config, oldCategory, "Attributes");
        if (property == null) {
            return;
        }
        ConfigMigrator.removeProperty(config, oldCategory, "Attributes");
        final String[] attributes = Arrays.stream(property.getStringList()).filter(entry -> !isZeroAttribute(entry)).toArray(String[]::new);
        if (!normalizedAttributes(attributes).equals(normalizedAttributes(oldDefault))) {
            set(config, category, "90. Attributes", attributes);
        }
    }

    private static boolean isZeroAttribute(String entry) {
        final Matcher matcher = ATTRIBUTE.matcher(entry);
        try {
            return matcher.find() && Double.parseDouble(matcher.group(2).trim()) == 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static Set<String> normalizedAttributes(String[] entries) {
        final Set<String> normalized = new HashSet<>();
        for (String entry : entries) {
            final Matcher matcher = ATTRIBUTE.matcher(entry);
            String key = entry.trim();
            if (matcher.find()) {
                try {
                    key = matcher.group(1).trim() + ";" + Double.parseDouble(matcher.group(2).trim()) + ";" + matcher.group(3).trim();
                } catch (NumberFormatException ignored) {
                }
            }
            normalized.add(key);
        }
        return normalized;
    }
}
