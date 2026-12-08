package xzeroair.trinkets.util.config.migration;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.common.Loader;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.damage.DamageClassification;

import javax.annotation.Nullable;
import java.io.File;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 0.34 moved the item and race settings out of Trinkets_And_Baubles.cfg into files of their own and switched most list
 * settings to JSON. Values that are still at their 0.33 default and whose default changed in 0.34 get the new
 * default. For lists, entries added to or removed from the 0.33 default are applied to the new default.
 * <p>
 * The new files don't exist yet when the main file gets migrated, so the moved categories are kept until Forge
 * created the new files with their defaults.
 */
final class To0_34 {

    private static final String CLIENT = "general.client settings";
    private static final String SERVER = "general.server settings";
    private static final String ITEMS = SERVER + ".items";
    private static final String RACES = SERVER + ".race configuration";
    private static final String ELEMENTS = SERVER + ".elements";

    private static final String[][] ITEM_FILES = {
            {"dragons eye", "dragon_eye"},
            {"ender queens crown", "ender_crown"},
            {"shield of honor", "damage_shield"},
            {"ring of enchanted eyes", "glow_ring"},
            {"poison stone", "poison_stone"},
            {"wither ring", "wither_ring"},
            {"polarized stone", "polarized_stone"},
            {"stone of the sea", "sea_stone"},
            {"stone of inertia null", "inertia_null"},
            {"stone of greater inertia", "greater_inertia"},
            {"stone of weightlessness", "weightless_stone"},
            {"arcing orb", "arcing_orb"},
            {"teddy bear", "teddy_bear"},
            {"faelis claws", "faelis_claw"}
    };
    private static final String[] RACE_NAMES = {"human", "elf", "dwarf", "fairy", "faelis", "goblin", "titan", "taurus", "dragon"};
    private static final String[] RING_RACES = {"dwarf", "elf", "fairy", "goblin", "titan", "faelis", "dragon", "taurus"};
    private static final String[] CLIENT_ITEMS = {"shield of honor", "ender queens crown", "stone of the sea", "faelis claws"};

    private static final Map<String, Integer> OLD_MAGIC_AFFINITY = new HashMap<>();
    /** 0.33 defaults of the settings whose default changed in 0.34, by category path and name */
    private static final Map<String, String[]> OLD_DEFAULTS = new HashMap<>();
    private static final Map<String, String[]> OLD_ELEMENT_DAMAGE = new LinkedHashMap<>();

    static {
        OLD_MAGIC_AFFINITY.put("human", 100);
        OLD_MAGIC_AFFINITY.put("elf", 200);
        OLD_MAGIC_AFFINITY.put("dwarf", 100);
        OLD_MAGIC_AFFINITY.put("fairy", 500);
        OLD_MAGIC_AFFINITY.put("faelis", 125);
        OLD_MAGIC_AFFINITY.put("goblin", 75);
        OLD_MAGIC_AFFINITY.put("titan", 50);
        OLD_MAGIC_AFFINITY.put("taurus", 100);
        OLD_MAGIC_AFFINITY.put("dragon", 400);

OLD_DEFAULTS.put("general.server settings.items.dragons eye|03. Damage Types", new String[]{"onAttacked:*;isMagic", "onHurt:*;isMagic"});
        OLD_DEFAULTS.put("general.server settings.items.dragons eye.abilities.greedy eyes|04. Treasure", new String[]{"oreCoal;#464646", "oreIron;#FFCC99", "oreGold;#FFD700", "oreLapis;#26619C", "oreRedstone;#B02E26", "oreDiamond;#00E6FF", "oreEmerald;#00FF4D", "oreQuartz;#EBEBEB", "minecraft:chest;*;#FFD700", "minecraft:chest_minecart;#FFD700"});
        OLD_DEFAULTS.put("general.server settings.items.dragons eye.elements.fire|03. Damage Types", new String[]{"*;isFire"});
        OLD_DEFAULTS.put("general.server settings.items.dragons eye.elements.ice|03. Damage Types", new String[]{"*;isIce"});
        OLD_DEFAULTS.put("general.server settings.items.dragons eye.elements.lightning|03. Damage Types", new String[]{"*;isLightning"});
        OLD_DEFAULTS.put("general.server settings.items.ender queens crown|02. Potion Resistances", new String[]{"lyacnitesmobs:instability"});
        OLD_DEFAULTS.put("general.server settings.items.ender queens crown.abilities.ender queen|10. Block Enderman Teleportation", new String[]{"false"});
        OLD_DEFAULTS.put("general.server settings.items.poison stone|03. Damage Types", new String[]{"*;isPoison"});
        OLD_DEFAULTS.put("general.server settings.race configuration.human|90. Attributes", new String[]{});
        OLD_DEFAULTS.put("general.server settings.race configuration.elf|90. Attributes", new String[]{"Name:generic.movementSpeed, Amount:0.1, Operation:1", "Name:generic.attackSpeed, Amount:0.3, Operation:1"});
        OLD_DEFAULTS.put("general.server settings.race configuration.dwarf|90. Attributes", new String[]{"Name:generic.maxHealth, Amount:-0.3, Operation:1", "Name:generic.knockbackResistance; Amount:0.2; Operation:1", "Name:generic.movementSpeed, Amount:-0.25, Operation:1", "Name:generic.attackDamage, Amount:0.25, Operation:1", "Name:generic.attackSpeed, Amount:-0.25, Operation:2", "Name:generic.armorToughness, Amount:0.25, Operation:2"});
        OLD_DEFAULTS.put("general.server settings.race configuration.fairy|90. Attributes", new String[]{"Name:generic.maxHealth, Amount:-0.6, Operation:2", "Name:generic.movementSpeed, Amount:-0.25, Operation:2", "Name:generic.attackDamage, Amount:-0.75, Operation:2", "Name:generic.armor, Amount:-0.5, Operation:2", "Name:generic.armorToughness, Amount:-0.25, Operation:2", "Name:generic.reachDistance, Amount:-0.35, Operation:2", "Name:forge.swimSpeed, Amount:-0.25, Operation:2", "Name:xat.jump, Amount:-0.25, Operation:2", "Name:xat.stepheight, Amount:-0.35, Operation:0", "Name:xat.flyspeed, Amount:-0.4, Operation:2"});
        OLD_DEFAULTS.put("general.server settings.race configuration.faelis|07. Milk Effects", new String[]{"minecraft:speed:3600:0", "minecraft:strength:3600:0", "minecraft:jump_boost:3600:0"});
        OLD_DEFAULTS.put("general.server settings.race configuration.faelis|90. Attributes", new String[]{"Name:generic.maxHealth, Amount:-0.25, Operation:1", "Name:generic.movementSpeed, Amount:0.15, Operation:1", "Name:generic.attackDamage, Amount:-0.25, Operation:1", "Name:generic.attackSpeed, Amount:0.15, Operation:2", "Name:generic.armorToughness, Amount:-0.15, Operation:2", "Name:generic.luck, Amount:1, Operation:0", "Name:generic.reachDistance, Amount:-0.1, Operation:1", "Name:forge.swimSpeed, Amount:0.3, Operation:1", "Name:xat.jump, Amount:0.6, Operation:1", "Name:xat.stepheight, Amount:0.6, Operation:0"});
        OLD_DEFAULTS.put("general.server settings.race configuration.goblin|90. Attributes", new String[]{"Name:generic.maxHealth, Amount:-0.4, Operation:2", "Name:generic.movementSpeed, Amount:0.2, Operation:1", "Name:generic.attackDamage, Amount:0.5, Operation:1", "Name:generic.luck, Amount:1, Operation:0", "Name:forge.swimSpeed, Amount:0.1, Operation:1"});
        OLD_DEFAULTS.put("general.server settings.race configuration.titan|90. Attributes", new String[]{"Name:generic.maxHealth, Amount:2, Operation:1", "Name:generic.knockbackResistance; Amount:1; Operation:0", "Name:generic.attackDamage, Amount:0.5, Operation:2", "Name:generic.attackSpeed, Amount:-0.5, Operation:2", "Name:generic.reachDistance, Amount:1, Operation:1", "Name:xat.jump, Amount:0.75, Operation:1", "Name:xat.stepheight, Amount:1.4, Operation:0"});
        OLD_DEFAULTS.put("general.server settings.race configuration.taurus|90. Attributes", new String[]{"Name:generic.maxHealth, Amount:0.5, Operation:1", "Name:generic.knockbackResistance; Amount:0.5; Operation:0", "Name:generic.armor, Amount:0.2, Operation:1", "Name:generic.armorToughness, Amount:0.3, Operation:1", "Name:generic.attackDamage, Amount:0.2, Operation:1", "Name:generic.movementSpeed, Amount:-0.1, Operation:1", "Name:forge.swimSpeed, Amount:-0.15, Operation:2"});
        OLD_DEFAULTS.put("general.server settings.race configuration.taurus.abilities.stampede|02. Mana Cost Max", new String[]{"20.0"});
        OLD_DEFAULTS.put("general.server settings.race configuration.dragon|90. Attributes", new String[]{"Name:generic.maxHealth, Amount:0.25, Operation:1", "Name:generic.attackDamage, Amount:0.5, Operation:1", "Name:generic.armorToughness, Amount:0.5, Operation:1", "Name:xat.flyspeed, Amount:-0.4, Operation:2"});
        OLD_DEFAULTS.put("general.server settings.race configuration.dragon.abilities.greedy eyes|04. Treasure", new String[]{"oreCoal;#464646", "oreIron;#FFCC99", "oreGold;#FFD700", "oreLapis;#26619C", "oreRedstone;#B02E26", "oreDiamond;#00E6FF", "oreEmerald;#00FF4D", "oreQuartz;#EBEBEB", "minecraft:chest;*;#FFD700", "minecraft:chest_minecart;#FFD700"});
        OLD_DEFAULTS.put("general.server settings.race configuration.dragon.abilities.creative flight|01. Mana Cost", new String[]{"5.0"});
        OLD_DEFAULTS.put("general.server settings.race configuration.dragon.elements.fire|03. Damage Types", new String[]{"*;isFire"});
        OLD_DEFAULTS.put("general.server settings.race configuration.dragon.elements.fire|90. Attributes", new String[]{"Name:generic.maxHealth, Amount:0.25, Operation:1", "Name:generic.attackDamage, Amount:0.5, Operation:1", "Name:generic.armorToughness, Amount:0.5, Operation:1", "Name:xat.flyspeed, Amount:-0.6, Operation:2"});
        OLD_DEFAULTS.put("general.server settings.race configuration.dragon.elements.ice|03. Damage Types", new String[]{"*;isIce"});
        OLD_DEFAULTS.put("general.server settings.race configuration.dragon.elements.ice|90. Attributes", new String[]{"Name:generic.maxHealth, Amount:0.25, Operation:1", "Name:generic.attackDamage, Amount:0.5, Operation:1", "Name:generic.armorToughness, Amount:0.5, Operation:1", "Name:xat.flyspeed, Amount:-0.6, Operation:2"});
        OLD_DEFAULTS.put("general.server settings.race configuration.dragon.elements.lightning|03. Damage Types", new String[]{"*;isLightning"});
        OLD_DEFAULTS.put("general.server settings.race configuration.dragon.elements.lightning|90. Attributes", new String[]{"Name:generic.maxHealth, Amount:0.25, Operation:1", "Name:generic.attackDamage, Amount:0.5, Operation:1", "Name:generic.armorToughness, Amount:0.5, Operation:1", "Name:xat.flyspeed, Amount:-0.6, Operation:2"});

        OLD_ELEMENT_DAMAGE.put("Fire", new String[]{"inFire", "onFire", "lava", "hotFloor", "dragon_fire"});
        OLD_ELEMENT_DAMAGE.put("Ice", new String[]{"dragon_ice", "ooze", "cold_fire"});
        OLD_ELEMENT_DAMAGE.put("Lightning", new String[]{"lightningBolt", "locks.shock", "dragon_lightning"});
        OLD_ELEMENT_DAMAGE.put("Poison", new String[]{"poison", "xat.poison"});
        OLD_ELEMENT_DAMAGE.put("Dark", new String[]{"wither"});
        for (String element : new String[]{"Air", "Earth", "Light", "Void", "Water"}) {
            OLD_ELEMENT_DAMAGE.put(element, new String[0]);
        }
    }

    private static final Pattern ATTRIBUTE = Pattern.compile("^(?:name:)?\\s*([a-zA-Z0-9_.]+)\\s*[,;]\\s*(?:amount:)?\\s*([-+]?[0-9.]+(?:[eE][-+]?[0-9]+)?)\\s*(?:[,;]\\s*(?:operation:)?\\s*([0-2]))?\\s*(?:[,;]\\s*(?:saved:)?\\s*(true|false))?\\s*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern DAMAGE_TYPE = Pattern.compile("^(?:on(?:Attacked|Hurt|Damaged):?)?([^;:]+)(?:;is([A-Za-z]+))?$");
    private static final Pattern NUMBER = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+");
    private static final Pattern META = Pattern.compile("\\*|[0-9]+");
    private static final Set<String> SLOTS = new HashSet<>(Arrays.asList("feet", "legs", "chest", "head", "mainhand", "offhand", "armor", "hand"));
    private static final Set<String> EQUIPMENT_TYPES = new HashSet<>(Arrays.asList("sword", "shield", "axe", "pickaxe", "shovel", "hoe", "tool"));

    private static final List<Move> PENDING = new ArrayList<>();
    @Nullable
    private static Map<String, Property> oldElements;

    private To0_34() {
    }

    /**
     * Migrates the main file and keeps the categories that move to other files
     */
    static void migrate(Configuration config) {
        final String potions = SERVER + ".potion configuration";
        for (String element : new String[]{"fire", "ice", "lightning"}) {
            final String path = potions + ".potion of " + element + " dragons";
            final String newPath = potions + ".potion of dragons.potion of " + element + " dragons";
            if (config.hasCategory(newPath)) {
                ConfigMigrator.removeCategory(config, path);
            } else if (config.hasCategory(path)) {
                ConfigMigrator.moveCategory(config, path, newPath);
            }
        }
        convertCatalysts(ConfigMigrator.getCategory(config, potions));
        final Property recovery = ConfigMigrator.getProperty(config, SERVER + ".magic", "Recovery Items");
        if (recovery != null) {
            recovery.set(convertList(Kind.RECOVERY, recovery.getStringList(), "magic recovery items"));
        }
        ConfigMigrator.removeProperty(config, SERVER + ".misc settings", "Prevent Movement while transforming");
        final String button = CLIENT + ".trinkets container.button";
        for (String name : new String[]{"Location X", "Location Y"}) {
            if ("-24".equals(ConfigMigrator.getValue(config, button, name, null))) {
                ConfigMigrator.removeProperty(config, button, name);
            }
        }

        for (String[] item : ITEM_FILES) {
            take(config, ITEMS + "." + item[0], "trinkets/items/" + item[1], "general." + item[0]);
        }
        for (String race : RING_RACES) {
            take(config, ITEMS + ".transformation items." + race + " ring", "trinkets/items/transformation/" + race + "_ring", "general." + race + " ring");
        }
        for (String race : RACE_NAMES) {
            take(config, RACES + "." + race, "trinkets/races/" + race, "general." + race);
        }
        for (String item : CLIENT_ITEMS) {
            for (String[] file : ITEM_FILES) {
                if (file[0].equals(item)) {
                    take(config, CLIENT + ".items." + item, "trinkets/items/" + file[1], "general.client settings");
                }
            }
        }
        ConfigMigrator.removeCategory(config, ITEMS + ".transformation items");
        removeIfEmpty(config, ITEMS);
        removeIfEmpty(config, CLIENT + ".items");

        final ConfigCategory elements = ConfigMigrator.getCategory(config, ELEMENTS);
        if (elements != null) {
            oldElements = new LinkedHashMap<>(elements.getValues());
            ConfigMigrator.removeCategory(config, ELEMENTS);
        }
    }

    /**
     * Writes the kept categories into the new files, after Forge created them with their defaults. Files that already
     * existed are left alone.
     */
    static void applyPending() {
        if (PENDING.isEmpty() && oldElements == null) {
            return;
        }
        ConfigManager.sync(Reference.MODID, Config.Type.INSTANCE);
        final Map<String, Configuration> configs = getConfigs();
        for (Move move : PENDING) {
            final Configuration target = configs.get(configFile(move.file).getAbsolutePath());
            if (target != null) {
                move.apply(target);
            }
        }
        final Configuration main = configs.get(configFile(Reference.configPath).getAbsolutePath());
        if (oldElements != null && main != null) {
            migrateElements(main, oldElements);
        }
        PENDING.clear();
        oldElements = null;
    }

    private static void take(Configuration config, String path, String file, String newPath) {
        final ConfigCategory category = ConfigMigrator.getCategory(config, path);
        if (category == null) {
            return;
        }
        if (!configFile(file).exists()) {
            final Map<String, Map<String, Property>> properties = new LinkedHashMap<>();
            collect(category, "", properties);
            PENDING.add(new Move(path, properties, file, newPath));
        }
        ConfigMigrator.removeCategory(config, path);
    }

    private static void collect(ConfigCategory category, String path, Map<String, Map<String, Property>> out) {
        out.put(path, new LinkedHashMap<>(category.getValues()));
        for (ConfigCategory child : category.getChildren()) {
            collect(child, path.isEmpty() ? child.getName() : path + "." + child.getName(), out);
        }
    }

    private static void removeIfEmpty(Configuration config, String path) {
        final ConfigCategory category = ConfigMigrator.getCategory(config, path);
        if (category != null && category.isEmpty() && category.getChildren().isEmpty()) {
            ConfigMigrator.removeCategory(config, path);
        }
    }

    private static File configFile(String name) {
        return new File(Loader.instance().getConfigDir(), name + ".cfg");
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Configuration> getConfigs() {
        try {
            final Field field = ConfigManager.class.getDeclaredField("CONFIGS");
            field.setAccessible(true);
            return (Map<String, Configuration>) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to access ConfigManager.CONFIGS", e);
        }
    }

    private static final class Move {

        final String oldPath;
        final Map<String, Map<String, Property>> properties;
        final String file;
        final String path;

        Move(String oldPath, Map<String, Map<String, Property>> properties, String file, String path) {
            this.oldPath = oldPath;
            this.properties = properties;
            this.file = file;
            this.path = path;
        }

        void apply(Configuration target) {
            for (Map.Entry<String, Map<String, Property>> category : this.properties.entrySet()) {
                for (Property property : category.getValue().values()) {
                    this.copy(target, category.getKey(), property);
                }
            }
            if (this.oldPath.startsWith(RACES + ".")) {
                this.migrateRaceAttributes(target);
            } else if (this.oldPath.equals(ITEMS + ".wither ring")) {
                this.migrateDarkHeal(target);
            }
        }

        private void copy(Configuration target, String category, Property property) {
            String name = property.getName();
            String path = category;
            if (this.oldPath.equals(RACES + ".faelis") && category.isEmpty()) {
                if (name.equals("08. Heavy")) {
                    path = "equipment weight";
                    name = "00. Enabled";
                } else if (name.equals("10. Heavy Equipment")) {
                    path = "equipment weight";
                    name = "01. Weighted Equipment";
                }
            }
            final String targetCategory = path.isEmpty() ? this.path : this.path + "." + path;
            final Property targetProperty = target.hasCategory(targetCategory) ? target.getCategory(targetCategory).get(name) : null;
            if (targetProperty == null || this.oldPath.startsWith(RACES + ".") && name.equals("90. Attributes") && (category.isEmpty() || category.startsWith("elements."))) {
                return;
            }
            final String oldKey = (category.isEmpty() ? this.oldPath : this.oldPath + "." + category) + "|" + property.getName();
            final String[] oldDefault = OLD_DEFAULTS.get(oldKey);
            if (targetProperty.isList()) {
                final Kind kind = Kind.of(name, category);
                final String where = this.file + " " + targetCategory + "." + name;
                final List<String> user = Arrays.asList(convertList(kind, property.getStringList(), where));
                final List<String> oldList = oldDefault == null ? null : Arrays.asList(convertList(kind, oldDefault, where));
                targetProperty.set(merge(targetProperty.getDefaults(), oldList, user));
            } else if (oldDefault == null || !property.getString().equals(oldDefault[0])) {
                targetProperty.set(property.getString());
            }
        }

        /**
         * The element attributes of a race replace its attributes, so changes to the old attributes go into both.
         * The old magic affinity became an attribute.
         */
        private void migrateRaceAttributes(Configuration target) {
            final String race = this.oldPath.substring(RACES.length() + 1);
            final Map<String, Property> root = this.properties.get("");
            final Property attributes = root == null ? null : root.get("90. Attributes");
            final String[] oldDefault = OLD_DEFAULTS.get(this.oldPath + "|90. Attributes");
            final String where = this.file + " attributes";
            final List<String> user = attributes == null ? null : Arrays.asList(convertList(Kind.ATTRIBUTES, attributes.getStringList(), where));
            final List<String> oldList = oldDefault == null ? null : Arrays.asList(convertList(Kind.ATTRIBUTES, oldDefault, where));

            final List<Property> targets = new ArrayList<>();
            final Property main = target.getCategory(this.path).get("90. Attributes");
            if (main != null) {
                if (user != null) {
                    main.set(merge(main.getDefaults(), oldList, user));
                }
                targets.add(main);
            }
            final String elements = this.path + ".elements";
            if (target.hasCategory(elements)) {
                for (ConfigCategory element : target.getCategory(elements).getChildren()) {
                    final Property property = element.get("90. Attributes");
                    if (property == null) {
                        continue;
                    }
                    final Map<String, Property> oldElement = this.properties.get("elements." + element.getName());
                    final Property oldAttributes = oldElement == null ? null : oldElement.get("90. Attributes");
                    if (oldAttributes != null) {
                        final String[] oldElementDefault = OLD_DEFAULTS.get(this.oldPath + ".elements." + element.getName() + "|90. Attributes");
                        property.set(merge(property.getDefaults(),
                                oldElementDefault == null ? null : Arrays.asList(convertList(Kind.ATTRIBUTES, oldElementDefault, where)),
                                Arrays.asList(convertList(Kind.ATTRIBUTES, oldAttributes.getStringList(), where))));
                    } else if (user != null) {
                        property.set(merge(property.getDefaults(), oldList, user));
                    }
                    targets.add(property);
                }
            }

            final Map<String, Property> magic = this.properties.get("magic");
            final Property affinity = magic == null ? null : magic.get("Magic Affinity");
            final Integer oldAffinity = OLD_MAGIC_AFFINITY.get(race);
            if (affinity != null && oldAffinity != null && affinity.getInt(oldAffinity) != oldAffinity) {
                final BigDecimal amount = BigDecimal.valueOf(affinity.getInt(oldAffinity) - 100).movePointLeft(2);
                for (Property property : targets) {
                    property.set(withAffinity(property.getStringList(), amount));
                }
            }
        }

        private void migrateDarkHeal(Configuration target) {
            final Map<String, Property> old = this.properties.get("abilities.dark immunity");
            final String protection = this.path + ".abilities.dark immunity.protection";
            if (old == null || !target.hasCategory(protection)) {
                return;
            }
            final ConfigCategory category = target.getCategory(protection);
            final Property heal = old.get("Dark Heal");
            final Property percentage = old.get("Heal percentage");
            final double multiplier = percentage == null ? 1 : percentage.getDouble(1);
            if (heal != null && (!heal.getBoolean(true) || multiplier <= 0)) {
                if (category.containsKey("Protection Mode")) {
                    category.get("Protection Mode").set("IMMUNITY");
                }
            } else if (multiplier != 1 && category.containsKey("Resistance Percentage")) {
                category.get("Resistance Percentage").set(Math.min(multiplier, 1) * 100);
            }
        }
    }

    private static String[] withAffinity(String[] entries, BigDecimal amount) {
        final List<String> result = new ArrayList<>();
        boolean found = false;
        for (String entry : entries) {
            final JsonObject json = parseObject(entry);
            if (json != null && json.has("attribute") && "xat.entityMagic.affinity".equals(json.get("attribute").getAsString()) && !json.has("conditions")) {
                json.add("amount", new JsonPrimitive(amount));
                result.add(json.toString());
                found = true;
            } else {
                result.add(entry);
            }
        }
        if (!found) {
            final JsonObject json = new JsonObject();
            json.addProperty("attribute", "xat.entityMagic.affinity");
            json.add("amount", new JsonPrimitive(amount));
            json.addProperty("operation", 0);
            result.add(0, json.toString());
        }
        return result.toArray(new String[0]);
    }

    /**
     * 0.33 assigned damage types to elements, 0.34 has rules for damage sources that also assign them
     */
    private static void migrateElements(Configuration main, Map<String, Property> elements) {
        final String category = SERVER + ".damage properties";
        if (!main.hasCategory(category) || !main.getCategory(category).containsKey("00. Damage Sources")) {
            return;
        }
        final Property sources = main.getCategory(category).get("00. Damage Sources");
        final List<String> oldDefault = new ArrayList<>();
        final List<String> user = new ArrayList<>();
        for (Map.Entry<String, String[]> element : OLD_ELEMENT_DAMAGE.entrySet()) {
            for (String damage : element.getValue()) {
                oldDefault.add(damageSource(damage, element.getKey()));
            }
            final Property property = elements.get(element.getKey());
            for (String damage : property == null ? element.getValue() : property.getStringList()) {
                if (!damage.trim().isEmpty()) {
                    user.add(damageSource(damage.trim(), element.getKey()));
                }
            }
        }
        sources.set(merge(sources.getDefaults(), oldDefault, user));
    }

    private static String damageSource(String damage, String element) {
        final JsonObject attack = new JsonObject();
        attack.addProperty("damage", damage);
        final JsonArray labels = new JsonArray();
        labels.add(element);
        final JsonObject classification = new JsonObject();
        classification.add("labels", labels);
        final JsonObject rule = new JsonObject();
        rule.add("attack", attack);
        rule.add("classification", classification);
        return rule.toString();
    }

    private static void convertCatalysts(@Nullable ConfigCategory category) {
        if (category == null) {
            return;
        }
        final Property catalyst = category.get("Catalyst");
        if (catalyst != null && !isJson(catalyst.getString())) {
            final String[] converted = convertList(Kind.CATALYST, new String[]{catalyst.getString()}, category.getQualifiedName());
            if (converted.length == 1) {
                catalyst.set(converted[0]);
            }
        }
        for (ConfigCategory child : category.getChildren()) {
            convertCatalysts(child);
        }
    }

    /**
     * Applies the entries added to and removed from the old default to the new default. Without an old default the
     * converted list is used as it is.
     */
    private static String[] merge(String[] newDefault, @Nullable List<String> oldDefault, List<String> user) {
        if (oldDefault == null || user.isEmpty() && !oldDefault.isEmpty()) {
            return user.toArray(new String[0]);
        }
        final List<String> result = new ArrayList<>();
        for (String entry : newDefault) {
            if (contains(user, entry) || !contains(oldDefault, entry)) {
                result.add(entry);
            }
        }
        for (String entry : user) {
            if (!contains(oldDefault, entry) && !contains(result, entry)) {
                result.add(entry);
            }
        }
        return result.toArray(new String[0]);
    }

    private static boolean contains(List<String> entries, String entry) {
        final JsonElement json = parse(entry);
        for (String other : entries) {
            if (json != null ? json.equals(parse(other)) : other.trim().equals(entry.trim())) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    private static JsonElement parse(String entry) {
        String text = entry.trim();
        if (text.startsWith("\"")) {
            text = "{" + text + "}";
        }
        if (!text.startsWith("{")) {
            return null;
        }
        try {
            return new JsonParser().parse(text);
        } catch (JsonParseException e) {
            return null;
        }
    }

    @Nullable
    private static JsonObject parseObject(String entry) {
        final JsonElement json = parse(entry);
        return json != null && json.isJsonObject() ? json.getAsJsonObject() : null;
    }

    private static boolean isJson(String entry) {
        final String text = entry.trim();
        return text.startsWith("{") || text.startsWith("\"");
    }

    private enum Kind {
        ATTRIBUTES, POTION, DAMAGE, EFFECT, ITEM, BLOCK, ENTITY, TREASURE, WEIGHT, RECOVERY, CATALYST, UNSUPPORTED, PLAIN;

        static Kind of(String name, String category) {
            switch (name.replaceFirst("^[0-9]+\\. ", "").toLowerCase(Locale.ROOT)) {
                case "attributes":
                    return ATTRIBUTES;
                case "potion resistances":
                    return POTION;
                case "damage types":
                    return DAMAGE;
                case "sleep effects":
                case "milk effects":
                    return EFFECT;
                case "potion effects":
                    return category.startsWith("abilities") ? EFFECT : UNSUPPORTED;
                case "bow blacklist":
                case "milk":
                    return ITEM;
                case "fortune whitelist":
                case "mining xp whitelist":
                case "minimal xp gain whitelist":
                case "climbable blocks":
                case "aoe mining blacklist":
                    return BLOCK;
                case "whitelist":
                    return ENTITY;
                case "treasure":
                    return TREASURE;
                case "bow weights":
                case "bare handed equipment":
                case "weighted equipment":
                    return WEIGHT;
                default:
                    return PLAIN;
            }
        }
    }

    private static String[] convertList(Kind kind, String[] entries, String where) {
        final List<String> result = new ArrayList<>();
        for (String entry : entries) {
            final String trimmed = entry.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (kind == Kind.PLAIN || isJson(trimmed)) {
                result.add(trimmed);
                continue;
            }
            final JsonObject converted = kind == Kind.UNSUPPORTED ? null : convert(kind, trimmed);
            if (converted == null) {
                Trinkets.LOGGER.warn("Config migration could not convert '{}' in {} to the new format, it has to be added again", trimmed, where);
            } else if (!contains(result, converted.toString())) {
                result.add(converted.toString());
            }
        }
        return result.toArray(new String[0]);
    }

    @Nullable
    private static JsonObject convert(Kind kind, String entry) {
        final JsonObject json = new JsonObject();
        final String[] args = entry.split(";");
        switch (kind) {
            case ATTRIBUTES: {
                final Matcher matcher = ATTRIBUTE.matcher(entry);
                if (!matcher.matches()) {
                    return null;
                }
                final BigDecimal amount = number(matcher.group(2));
                if (amount == null || amount.signum() == 0) {
                    return null;
                }
                String attribute = matcher.group(1);
                if (attribute.startsWith("magic.")) {
                    attribute = "xat.entityMagic." + attribute.substring("magic.".length());
                }
                json.addProperty("attribute", attribute);
                json.add("amount", new JsonPrimitive(amount));
                json.addProperty("operation", matcher.group(3) == null ? 0 : Integer.parseInt(matcher.group(3)));
                if ("true".equalsIgnoreCase(matcher.group(4)) || attribute.equals("generic.maxHealth")) {
                    json.addProperty("saved", true);
                }
                return json;
            }
            case POTION: {
                final JsonObject potion = new JsonObject();
                potion.addProperty("id", args[0].trim());
                json.add("potion", potion);
                return json;
            }
            case DAMAGE: {
                final Matcher matcher = DAMAGE_TYPE.matcher(entry);
                if (!matcher.matches() || matcher.group(2) != null && !DamageClassification.CATEGORIES.contains(matcher.group(2))) {
                    return null;
                }
                final JsonObject attack = new JsonObject();
                attack.addProperty("damage", matcher.group(1).trim());
                if (matcher.group(2) != null) {
                    final JsonArray all = new JsonArray();
                    all.add(matcher.group(2));
                    final JsonObject tags = new JsonObject();
                    tags.add("all", all);
                    attack.add("tags", tags);
                }
                final JsonObject effect = new JsonObject();
                effect.addProperty("type", "immune");
                json.add("attack", attack);
                json.add("effect", effect);
                return json;
            }
            case EFFECT: {
                final String[] parts = entry.split(":");
                int idEnd = parts.length;
                Integer duration = null;
                Integer amplifier = null;
                if (parts.length >= 4) {
                    duration = integer(parts[parts.length - 2]);
                    amplifier = integer(parts[parts.length - 1]);
                    idEnd -= 2;
                } else if (parts.length == 3) {
                    duration = integer(parts[2]);
                    idEnd -= 1;
                }
                json.addProperty("id", String.join(":", Arrays.copyOf(parts, idEnd)).trim());
                if (duration != null) {
                    json.addProperty("duration", duration);
                }
                if (amplifier != null) {
                    json.addProperty("amplifier", amplifier);
                }
                return json;
            }
            case ITEM:
                return selector(json, "item", args);
            case BLOCK:
                return selector(json, "block", args);
            case ENTITY:
                json.addProperty("entity", args[0].trim());
                return json;
            case TREASURE: {
                final String id = args[0].trim();
                int colorIndex = 1;
                if (id.startsWith("!mat:")) {
                    json.addProperty("material", id.substring("!mat:".length()));
                } else if (id.contains(":")) {
                    json.addProperty("block", id);
                    final String meta = args.length > 1 ? args[1].trim() : "";
                    final Integer metadata = integer(meta);
                    if (meta.equals("*") || metadata != null && metadata >= 0 && metadata < 16) {
                        if (metadata != null) {
                            json.addProperty("metadata", metadata);
                        }
                        colorIndex = 2;
                    }
                } else {
                    json.addProperty("ore", id);
                }
                if (args.length > colorIndex) {
                    final String color = args[colorIndex].trim();
                    final Integer decimal = integer(color);
                    if (color.startsWith("#")) {
                        json.addProperty("color", color);
                    } else if (decimal != null) {
                        json.addProperty("color", String.format("#%06X", decimal));
                    }
                }
                return json;
            }
            case WEIGHT: {
                final String id = args[0].trim();
                int index = 1;
                if (id.contains(":")) {
                    json.addProperty("item", id);
                    if (args.length > 1 && META.matcher(args[1].trim()).matches()) {
                        metadata(json, args[1].trim());
                        index = 2;
                    }
                } else {
                    json.addProperty("material", id.replaceFirst("^!mat:", ""));
                }
                BigDecimal weight = null;
                for (; index < args.length; index++) {
                    final String arg = args[index].trim();
                    if (NUMBER.matcher(arg).matches()) {
                        weight = number(arg);
                    } else if (SLOTS.contains(arg.toLowerCase(Locale.ROOT))) {
                        json.addProperty("slot", arg.toLowerCase(Locale.ROOT));
                    } else if (EQUIPMENT_TYPES.contains(arg.toLowerCase(Locale.ROOT))) {
                        json.addProperty("equipmentType", arg.toLowerCase(Locale.ROOT));
                    }
                }
                json.add("weight", new JsonPrimitive(weight == null ? BigDecimal.ZERO : weight));
                return json;
            }
            case RECOVERY: {
                if (args.length < 2 || selector(json, "item", Arrays.copyOf(args, args.length - 1)) == null) {
                    return null;
                }
                final String amount = args[args.length - 1].trim();
                final BigDecimal value = number(amount.replace("%", ""));
                if (value == null) {
                    return null;
                }
                json.add("amount", new JsonPrimitive(value));
                if (amount.endsWith("%")) {
                    json.addProperty("percent", true);
                }
                return json;
            }
            case CATALYST: {
                final String[] parts = entry.split(":");
                if (parts.length < 2) {
                    return null;
                }
                json.addProperty("item", parts[0] + ":" + parts[1]);
                if (parts.length > 2) {
                    metadata(json, parts[2]);
                }
                return json;
            }
            default:
                return null;
        }
    }

    /**
     * An entry with a namespace selects a registry name, one starting with !mat: a material, anything else an ore
     * dictionary name
     */
    @Nullable
    private static JsonObject selector(JsonObject json, String key, String[] args) {
        final String id = args[0].trim();
        if (id.isEmpty()) {
            return null;
        }
        if (id.startsWith("!mat:")) {
            json.addProperty("material", id.substring("!mat:".length()));
        } else if (id.contains(":")) {
            json.addProperty(key, id);
            if (args.length > 1 && META.matcher(args[1].trim()).matches()) {
                metadata(json, args[1].trim());
            }
        } else {
            json.addProperty("ore", id);
        }
        return json;
    }

    private static void metadata(JsonObject json, String metadata) {
        final Integer value = integer(metadata);
        if (value != null) {
            json.addProperty("metadata", value);
        }
    }

    @Nullable
    private static Integer integer(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Nullable
    private static BigDecimal number(String text) {
        try {
            return new BigDecimal(text.trim().replaceFirst("^\\+", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
