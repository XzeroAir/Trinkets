package xzeroair.trinkets.util.config;

import com.google.gson.JsonObject;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityList;
import net.minecraft.item.*;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.races.EntityRace;
import xzeroair.trinkets.traits.elements.Element;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.compat.OreDictionaryCompat;
import xzeroair.trinkets.util.damage.DamageEquipment;
import xzeroair.trinkets.util.damage.DamageModifierPool;
import xzeroair.trinkets.util.damage.DamageTypeConfigParser;
import xzeroair.trinkets.util.helpers.*;
import xzeroair.trinkets.util.rules.AttributeRule;
import xzeroair.trinkets.util.rules.RaceAttributeRules;
import xzeroair.trinkets.util.rules.RuleEffects;
import xzeroair.trinkets.util.rules.RuleJson;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public class ConfigHelper {

    /** Resolve an exact MP amount or a percentage of maximum MP; invalid costs remain unusable. */
    public static float resolveManaCost(String value, float maximum) {
        if (value == null || !Float.isFinite(maximum) || maximum < 0F) {
            return Float.NaN;
        }
        String text = value.trim();
        boolean percent = text.endsWith("%");
        if (percent) {
            text = text.substring(0, text.length() - 1).trim();
        }
        try {
            double amount = Double.parseDouble(text);
            double cost = percent ? amount / 100D * maximum : amount;
            return Double.isFinite(amount) && amount >= 0D && Double.isFinite(cost) && cost <= Float.MAX_VALUE ? (float) cost : Float.NaN;
        } catch (NumberFormatException e) {
            return Float.NaN;
        }
    }

    public static boolean isElementSelectable(EntityRace race, Element element, String[] blacklist) {
        if (race == null || element == null || blacklist == null) {
            return false;
        }
        for (String entry : blacklist) {
            if (entry == null) {
                continue;
            }
            String[] parts = entry.trim().split(";", -1);
            if (parts.length != 2 || !parts[0].trim().regionMatches(true, 0, "Race=", 0, 5) || !parts[1].trim()
                    .regionMatches(true, 0, "Ele=", 0, 4)) {
                continue;
            }
            String raceName = parts[0].trim().substring(5).trim();
            String elementName = parts[1].trim().substring(4).trim();
            boolean matchesRace = raceName.equals("*") || raceName.equalsIgnoreCase(race.getName()) || raceName.equalsIgnoreCase(race.getRegistryName()
                    .toString());
            boolean matchesElement = elementName.equals("*") || elementName.equalsIgnoreCase(element.getName()) || elementName.equalsIgnoreCase(element.getRegistryName()
                    .toString());
            if (matchesRace && matchesElement) {
                return false;
            }
        }
        return true;
    }

    private static final String nameRegex = "([a-zA-Z0-9_*]{1,})";
    private static final String itemIDRegex = "(" + nameRegex + ":" + nameRegex + ")";

    // Patterns hold the fixed rules; each call creates its own matcher for the input.
    private static final Pattern itemIDPattern = Pattern.compile(itemIDRegex);

    private static final HashMap<String, ConfigHelper.AttributeEntry> attributeCacheMap = new HashMap<>();
    private static final AttributeEntry NULL_ENTRY = new AttributeEntry("null", 0, 0, false);

    public static HashMap<String, ConfigHelper.AttributeEntry> getAttributeCacheMap() {
        return attributeCacheMap;
    }

    public static void refreshAttributeCacheMap() {
        if (!attributeCacheMap.isEmpty()) {
            attributeCacheMap.clear();
        }
        AttributeRule.clearCache();
        RaceAttributeRules.clearCache();
        DamageModifierPool.revision++;
    }

    @Nullable
    public static ConfigHelper.AttributeEntry getAttributeEntry(String string) {
        if (string == null || string.trim().isEmpty()) {
            return null;
        }
        ConfigHelper.AttributeEntry temp = ConfigHelper.getAttributeCacheMap()
                .computeIfAbsent(string, text -> {
                    try {
                        return new AttributeRule(RuleJson.read(text));
                    } catch (IllegalArgumentException exception) {
                        Trinkets.LOGGER.warn("Invalid JSON attribute: {}", exception.getMessage());
                        return NULL_ENTRY;
                    }
                });
        return temp == NULL_ENTRY ? null : temp;
    }

    private static <T> T continueCommand(String string, Function<String, T> func) {
        return func.apply(string);
    }

    private static <T> T continueCommand(String arg1, String arg2, BiFunction<String, String, T> func) {
        return func.apply(arg1, arg2);
    }

    public static class TrinketConfigStorage {

        public static TreeMap<String, MPRecoveryItem> MagicRecoveryItems = new TreeMap<>();
        public static TreeMap<String, MPRecoveryItem> WildcardMagicRecoveryItems = new TreeMap<>();
        public static LinkedHashMap<String, ConfigEquipmentObject> ArmorWeightValues = new LinkedHashMap<>();
        public static LinkedHashMap<String, ConfigEquipmentObject> BareHandedItems = new LinkedHashMap<>();
        public static LinkedHashMap<String, ConfigEquipmentObject> BowWeights = new LinkedHashMap<>();

        private static final Map<String[], Set<String>> repelWhitelist = new IdentityHashMap<>();

        public static synchronized Set<String> getRepelWhitelist(String[] whitelist) {
            Set<String> entries = repelWhitelist.get(whitelist);
            if (entries == null) {
                entries = new HashSet<>();
                for (String value : whitelist) {
                    ConfigObject entry = new ConfigObject(value);
                    if (entry.getObjectType() == EntryType.ENTITY) {
                        entries.add(entry.getObjectRegistryName());
                    }
                }
                entries = Collections.unmodifiableSet(entries);
                repelWhitelist.put(whitelist, entries);
            }
            return entries;
        }

        public static synchronized void init() {
            // Forge may replace the list or update its contents during config sync.
            if (!repelWhitelist.isEmpty()) {
                repelWhitelist.clear();
            }
            DamageEquipment.init();
            DamageTypeConfigParser.refreshClassification();
            RuleEffects.refresh();
            initRecoveryItems();
            initBareHandedEquipment();
            initEquipmentWeight();
            initBowWeights();
        }

        @Nullable
        public static ConfigEquipmentObject getEquipmentEntry(String... strings) {
            return getEquipmentEntry((Predicate<ConfigEquipmentObject>) null, strings);
        }

        @Nullable
        public static ConfigEquipmentObject getEquipmentEntry(@Nullable Predicate<ConfigEquipmentObject> predicate, String... strings) {
            return getListEntry(ArmorWeightValues, predicate, strings);
        }

        @Nullable
        public static ConfigEquipmentObject getEquipmentEntry(BiPredicate<String, ConfigEquipmentObject> predicate, String... strings) {
            return getListEntry(ArmorWeightValues, predicate, strings);
        }

        @Nullable
        public static <v, s> v getListEntry(Map<s, v> map, BiPredicate<s, v> predicate, s... keys) {
            for (s s : keys) {
                v e = map.get(s);
                if (e != null) {
                    if ((predicate != null)) {
                        if (predicate.test(s, e)) {
                            return e;
                        }
                    } else {
                        return e;
                    }
                }
            }
            if ((predicate != null) && (keys.length <= 0)) {
                for (Entry<s, v> e : map.entrySet()) {
                    if (predicate.test(e.getKey(), e.getValue())) {
                        return e.getValue();
                    }
                }
            }
            return null;
        }

        @Nullable
        public static <v, s> v getListEntry(Map<s, v> map, @Nullable Predicate<v> predicate, s... keys) {
            for (s s : keys) {
                v e = map.get(s);
                if (e != null) {
                    if ((predicate != null)) {
                        if (predicate.test(e)) {
                            return e;
                        }
                    } else {
                        return e;
                    }
                }
            }
            if ((predicate != null) && (keys.length <= 0)) {
                for (Entry<s, v> e : map.entrySet()) {
                    if (predicate.test(e.getValue())) {
                        return e.getValue();
                    }
                }
            }
            return null;
        }

        public static void initBareHandedEquipment() {
            if (!BareHandedItems.isEmpty()) {
                BareHandedItems.clear();
            }
            final String[] list = TrinketsConfig.SERVER.RACES.FAELIS.BARE_HANDS;
            for (String entry : list) {
                ConfigEquipmentObject config = new ConfigEquipmentObject(entry);
                if (!config.isEmpty()) {
                    String equipSlot = config.getEquipmentSlot();
                    String toolType = config.getEquipmentType();
                    BareHandedItems.put(config.getObjectRegistryName() + (equipSlot.isEmpty() ? "" : ":" + equipSlot) + (toolType.isEmpty() ? "" : ":" + toolType), config);
                }
            }
        }

        public static void initEquipmentWeight() {
            if (!ArmorWeightValues.isEmpty()) {
                ArmorWeightValues.clear();
            }
            final String[] list = TrinketsConfig.SERVER.RACES.FAELIS.EQUIPMENT_WEIGHT.EQUIPMENT;
            for (String entry : list) {
                ConfigEquipmentObject config = new ConfigEquipmentObject(entry);
                if (!config.isEmpty()) {
                    String equipSlot = config.getEquipmentSlot();
                    String toolType = config.getEquipmentType();
                    ArmorWeightValues.put(config.getObjectRegistryName() + (equipSlot.isEmpty() ? "" : ":" + equipSlot) + (toolType.isEmpty() ? "" : ":" + toolType), config);
                }
            }
        }

        public static void initBowWeights() {
            if (!BowWeights.isEmpty()) {
                BowWeights.clear();
            }
            final String[] weightValues = TrinketsConfig.SERVER.RACES.ELF.ABILITIES.SKILLED_ARCHER.BOWS;
            for (String entry : weightValues) {
                ConfigEquipmentObject bowWeightObject = new ConfigEquipmentObject(entry);
                if (!bowWeightObject.isEmpty()) {
                    String equipSlot = bowWeightObject.getEquipmentSlot();
                    String toolType = bowWeightObject.getEquipmentType();
                    BowWeights.put(bowWeightObject.getObjectRegistryName() + (equipSlot.isEmpty() ? "" : ":" + equipSlot) + (toolType.isEmpty() ? "" : ":" + toolType), bowWeightObject);
                }
            }
        }

        public static void initRecoveryItems() {
            if (!MagicRecoveryItems.isEmpty()) {
                MagicRecoveryItems.clear();
            }
            if (!WildcardMagicRecoveryItems.isEmpty()) {
                WildcardMagicRecoveryItems.clear();
            }
            final String[] recovery = TrinketsConfig.SERVER.MAGIC.recovery;
            for (String entry : recovery) {
                final MPRecoveryItem recoveryItem = new MPRecoveryItem(entry);
                if (recoveryItem.isEmpty()) {
                    continue;
                }
                final TreeMap<String, MPRecoveryItem> recoveryItems;
                if (recoveryItem.hasWildcardIdentifier()) {
                    if (recoveryItem.isGlobalWildcardIdentifier() || (recoveryItem.getMeta() != OreDictionaryCompat.wildcard)) {
                        Trinkets.LOGGER.error("Invalid Mana recovery wildcard entry: " + recoveryItem.getOriginalEntry());
                        continue;
                    }
                    recoveryItems = WildcardMagicRecoveryItems;
                } else {
                    recoveryItems = MagicRecoveryItems;
                }
                final String key = recoveryItem.getObjectRegistryName() + ";" + recoveryItem.getMeta();
                final MPRecoveryItem replacedItem = recoveryItems.put(key, recoveryItem);
                if (replacedItem != null) {
                    Trinkets.LOGGER.warn("Duplicate Mana recovery rule for {}. Replacing {} with {}.", key, replacedItem.getOriginalEntry(), recoveryItem.getOriginalEntry());
                }
            }
        }

        @Nullable
        public static MPRecoveryItem getRecoveryItem(ItemStack stack) {
            if ((stack == null) || stack.isEmpty()) {
                return null;
            }
            final String itemID = stack.getItem().getRegistryName().toString();
            MPRecoveryItem recoveryItem = MagicRecoveryItems.get(itemID + ";" + stack.getMetadata());
            if (recoveryItem == null) {
                recoveryItem = MagicRecoveryItems.get(itemID + ";" + OreDictionaryCompat.wildcard);
            }
            if (recoveryItem != null) {
                return recoveryItem;
            }
            for (MPRecoveryItem wildcardItem : WildcardMagicRecoveryItems.values()) {
                if (wildcardItem.doesItemMatchEntry(stack)) {
                    return wildcardItem;
                }
            }
            return null;
        }

    }

    // Config entry parsing

    public static class ConfigTreasureObject extends ConfigObject {

        protected int color;
        public static ConfigTreasureObject EMPTY = new ConfigTreasureObject("");

        public ConfigTreasureObject(String configEntry) {
            super(configEntry);
            this.color = 16766720;
            this.initValues(this.getObjectArgs());
        }

        @Override
        protected void generateConfigObject(String entry) {
            if (entry == null || entry.trim().isEmpty()) {
                return;
            }
            try {
                JsonObject root = RuleJson.read(entry);
                RuleJson.fields(root, "block", "entity", "ore", "material", "metadata", "color");
                int selectors = 0;
                for (String key : new String[]{
                        "block",
                        "entity",
                        "ore",
                        "material"
                })
                    if (root.has(key)) {
                        selectors++;
                    }
                if (selectors != 1) {
                    throw new IllegalArgumentException("Treasure requires exactly one of block, entity, ore or material");
                }
                String color = root.has("color") ? root.get("color").isJsonPrimitive() && root.get("color")
                        .getAsJsonPrimitive()
                        .isNumber()
                                                   ? Integer.toString(RuleJson.integer(root.get("color"), "color", 0)) : RuleJson.string(root.get("color"), "color") : "16766720";
                ColorHelper.getColorFromString(color);
                if (root.has("block")) {
                    this.configureJsonItem(root, "block");
                } else {
                    if (root.has("metadata")) {
                        throw new IllegalArgumentException("metadata requires block");
                    }
                    if (root.has("entity")) {
                        this.configureEntityEntry(RuleJson.registry(root.get("entity"), "entity"));
                    } else if (root.has("ore")) {
                        this.configureOreDictEntry(RuleJson.string(root.get("ore"), "ore"));
                    } else {
                        this.configureMaterialEntry(RuleJson.string(root.get("material"), "material")
                                .toLowerCase(Locale.ROOT));
                    }
                }
                this.objectArgs = new String[]{color};
            } catch (IllegalArgumentException e) {
                this.modID = "minecraft";
                this.objectID = "air";
                Trinkets.LOGGER.error("Invalid treasure entry {}: {}", entry, e.getMessage());
            }
        }

        private void initValues(String[] args) {
            String Color = StringUtils.getStringFromArray(args, 0);
            if (!Color.isEmpty()) {
                try {
                    this.color = ColorHelper.getColorFromString(Color.replace("*", OreDictionaryCompat.wildcard + ""));
                } catch (Exception e) {
                    Trinkets.LOGGER.error("Invalid format for entry: " + this.getOriginalEntry());
                    e.printStackTrace();
                    this.color = 16766720;
                }
            }
        }

        public final int getColor() {
            return this.color;
        }

        public String parseTargetName() {
            return this.parseTargetName(this).trim();
        }

        public String parseTargetName(final ConfigTreasureObject treasure) {
            if (treasure == null || treasure.isEmpty()) {
                return "";
            }
            try {
                String target = treasure.getObjectRegistryName();
                if (treasure.getObjectType() == EntryType.OREDICTIONARY) {
                    return target.replaceFirst("oreDict:", "")
                            .replaceAll("(([ ]?[oO][rR][eE])|([\\[\\]])|([tT][iI][lL][eE][\\.]))", "");
                } else if (treasure.getObjectType() == EntryType.ENTITY) {
                    try {
                        ResourceLocation t = new ResourceLocation(target);
                        if (EntityList.isRegistered(t)) {
                            return new TextComponentTranslation("entity." + EntityList.getTranslationName(t) + ".name").getFormattedText();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else if (treasure.getObjectType() == EntryType.MATERIAL) {
                    return "";
                } else {
                    final String namespace = treasure.getModID();
                    final String pathID = treasure.getObjectID();
                    final boolean isWildSpace = namespace.contentEquals("*");
                    final boolean isWildPath = pathID.contentEquals("*");
                    final int meta = treasure.getMeta();
                    if (isWildSpace) {
                        if (isWildPath) {
                            return "";
                        } else {
                            return pathID;
                        }
                    } else {
                        if (isWildPath) {
                            return namespace + " " + new TextComponentTranslation("stat.blocksButton").getFormattedText();
                        } else {
                            final Item itemTarget = Item.getByNameOrId(target);
                            ItemStack parseName = new ItemStack(itemTarget, 1);
                            if (itemTarget == null) {
                                if (Block.getBlockFromName(target) != null) {
                                    target = Block.getBlockFromName(target).getRegistryName().toString();
                                }
                            }
                            target = parseName.getTextComponent().getUnformattedText();
                            if ((itemTarget != null) && itemTarget.getHasSubtypes() && (meta != OreDictionaryCompat.wildcard)) {
                                final NonNullList<ItemStack> parseMeta = NonNullList.create();
                                itemTarget.getSubItems(CreativeTabs.SEARCH, parseMeta);
                                for (final ItemStack t : parseMeta) {
                                    if (t.getMetadata() == meta) {
                                        parseName = new ItemStack(itemTarget, 1, meta);
                                        target = parseName.getTextComponent().getUnformattedText();
                                        break;
                                    }
                                }
                            }
                        }
                    }
                    if (target.equalsIgnoreCase("[air]")) {
                        return "";
                    }
                    return target.replaceAll("(" + "([ ]?[oO][rR][eE])" + "|" + "([\\[\\]])" + "|" + "([tT][iI][lL][eE][\\.])" + ")", "");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return "";
        }

    }

    public static class MPRecoveryItem extends ConfigObject {

        private static final float MANA_AMOUNT_STEP = 0.05F;

        protected float amount;
        protected boolean multiplied;

        public MPRecoveryItem(String configEntry) {
            super(configEntry);
            this.initValues(this.getObjectArgs());
        }

        @Override
        protected void generateConfigObject(String entry) {
            if (entry == null || entry.trim().isEmpty()) {
                return;
            }
            try {
                JsonObject root = RuleJson.read(entry);
                RuleJson.fields(root, "item", "metadata", "amount", "percent");
                double amount = RuleJson.signed(root.get("amount"), "amount");
                if (Math.abs(amount) > Float.MAX_VALUE) {
                    throw new IllegalArgumentException("amount exceeds finite mana range");
                }
                boolean percent = root.has("percent") && RuleJson.bool(root.get("percent"), "percent");
                this.configureJsonItem(root, "item");
                this.objectArgs = new String[]{Double.toString(amount) + (percent ? "%" : "")};
            } catch (IllegalArgumentException e) {
                this.modID = "minecraft";
                this.objectID = "air";
                Trinkets.LOGGER.error("Invalid mana recovery entry {}: {}", entry, e.getMessage());
            }
        }

        private void initValues(String[] args) {
            String Amount = StringUtils.getStringFromArray(args, 0);
            if (!Amount.isEmpty()) {
                if (Amount.endsWith("%")) {
                    this.multiplied = true;
                }
                Amount = Amount.replace("%", "");
                try {
                    final float configuredAmount = Float.parseFloat(Amount);
                    if (Float.isFinite(configuredAmount)) {
                        final float normalizedMagnitude = Math.round(Math.abs(configuredAmount) / MANA_AMOUNT_STEP) * MANA_AMOUNT_STEP;
                        this.amount = configuredAmount < 0F ? -normalizedMagnitude : normalizedMagnitude;
                    } else {
                        Trinkets.LOGGER.error("Invalid format for entry: " + this.getOriginalEntry());
                        this.amount = 0;
                    }
                } catch (Exception e) {
                    Trinkets.LOGGER.error("Invalid format for entry: " + this.getOriginalEntry());
                    e.printStackTrace();
                    this.amount = 0;
                }
            }
        }

        public final float getAmount() {
            return this.amount;
        }

        public final boolean isMultiplied() {
            return this.multiplied;
        }

    }

    public static class ConfigEquipmentObject extends ConfigObject {

        public static final Set<String> validHandTypes = new HashSet<>(Arrays.asList("mainhand", "offhand"));
        public static final Set<String> validArmorTypes = new HashSet<>(Arrays.asList("feet", "legs", "chest", "head"));
        public static final Set<String> validEquipmentTypes = new HashSet<>(Arrays.asList("feet", "legs", "chest", "head", "mainhand", "offhand"));
        public static final Set<String> validArmsTypes = new HashSet<>(Arrays.asList("sword", "shield", "axe", "pickaxe", "shovel", "hoe"));
        public static final Set<String> validToolTypes = new HashSet<>(Arrays.asList("axe", "pickaxe", "shovel", "hoe", "shears"));

        protected double equipmentWeight;
        protected String slotType;
        protected String equipmentType;

        public ConfigEquipmentObject(String configEntry) {
            super(configEntry);
        }

        @Override
        protected void generateConfigObject(String configEntry) {
            this.slotType = "";
            this.equipmentType = "";
            if (configEntry == null || configEntry.trim().isEmpty()) {
                return;
            }
            try {
                JsonObject root = RuleJson.read(configEntry);
                RuleJson.fields(root, "item", "material", "metadata", "slot", "equipmentType", "weight");
                if (root.has("item") == root.has("material")) {
                    throw new IllegalArgumentException("Equipment weight requires item or material");
                }
                double weight = RuleJson.signed(root.get("weight"), "weight");
                if (root.has("item")) {
                    this.configureJsonItem(root, "item");
                } else {
                    if (root.has("metadata")) {
                        throw new IllegalArgumentException("metadata requires item");
                    }
                    super.configureMaterialEntry(RuleJson.string(root.get("material"), "material")
                            .toLowerCase(Locale.ROOT));
                }
                if (root.has("slot") && !this.addEquipmentSlot(RuleJson.string(root.get("slot"), "slot"))) {
                    throw new IllegalArgumentException("Invalid equipment slot");
                }
                if (root.has("equipmentType") && !this.addArmType(RuleJson.string(root.get("equipmentType"), "equipmentType"))) {
                    throw new IllegalArgumentException("Invalid equipment type");
                }
                this.equipmentWeight = weight;
            } catch (IllegalArgumentException e) {
                this.modID = "minecraft";
                this.objectID = "air";
                Trinkets.LOGGER.error("Invalid equipment weight entry {}: {}", configEntry, e.getMessage());
            }
        }

        @Override
        public boolean doesItemMatchEntry(@Nonnull ItemStack stack) {
            if (!super.doesItemMatchEntry(stack)) {
                return false;
            }
            String equipmentType = this.getEquipmentType();
            String itemType = getItemType(stack).toLowerCase(Locale.ROOT);
            // The race handler matches the actual slot; the stack alone has no equipped slot.
            return equipmentType.isEmpty() || (equipmentType.equals("tool")
                                               ? stack.getItem() instanceof ItemTool || !isValidTools(itemType).isEmpty()
                                               : equipmentType.equals(itemType));
        }

        @Override
        protected boolean doesMaterialMatch(@Nonnull ItemStack stack) {
            return super.doesMaterialMatch(stack);
        }

        private boolean addArmType(String entry) {
            String toolType = isValidArms(entry);
            if (!toolType.isEmpty() || entry.equals("tool")) {
                this.equipmentType = entry;
                return true;
            } else {
                this.equipmentType = "";
                return false;
            }
        }

        private boolean addEquipmentSlot(String entry) {
            String slotType = isValidEquipmentSlot(this.fixArmorType(entry));
            if (!slotType.isEmpty() || entry.equals("armor") || entry.equals("hand")) {
                this.slotType = slotType.isEmpty() ? entry : slotType;
                return true;
            } else {
                this.slotType = "";
                return false;
            }
        }

        protected String fixArmorType(String string) {
            return string.replace("boot", "feet")
                    .replace("boots", "feet")
                    .replace("feets", "feet")
                    .replace("leggings", "legs")
                    .replace("pants", "legs")
                    .replace("chestplate", "chest")
                    .replace("shirt", "chest")
                    .replace("helm", "head")
                    .replace("hat", "head");
        }

        public static String getItemMaterial(@Nonnull ItemStack stack) {
            if (stack.isEmpty()) {
                return "";
            }
            Item item = stack.getItem();
            if (item instanceof ItemArmor) {
                final ItemArmor armor = ((ItemArmor) item);
                return armor.getArmorMaterial().toString();
            } else if (item instanceof ItemSword) {
                ItemSword sword = (ItemSword) item;
                return sword.getToolMaterialName();
            } else if (item instanceof ItemTool) {
                ItemTool tool = (ItemTool) item;
                return tool.getToolMaterialName();
            } else if (item instanceof ItemHoe) {
                ItemHoe hoe = (ItemHoe) item;
                return hoe.getMaterialName();
            }
            return "";
        }

        public static String getItemType(@Nonnull ItemStack stack) {
            if (stack.isEmpty()) {
                return "";
            }
            Item item = stack.getItem();
            if (item instanceof ItemArmor) {
                return ((ItemArmor) item).armorType.getName();
            }
            if (item instanceof ItemSword) {
                return "sword";
            }
            if (item instanceof ItemBow) {
                return "bow";
            }
            if (item instanceof ItemShield) {
                return "shield";
            }
            if (item instanceof ItemAxe) {
                return "axe";
            }
            if (item instanceof ItemPickaxe) {
                return "pickaxe";
            }
            if (item instanceof ItemSpade) {
                return "shovel";
            }
            if (item instanceof ItemHoe) {
                return "hoe";
            }
            if (item instanceof ItemShears) {
                return "shears";
            }
            if (item instanceof ItemTool) {
                return "tool";
            }
            return "";
        }

        public static String isValidEquipmentSlot(String input) {
            if (!input.isEmpty() && validEquipmentTypes.contains(input)) {
                return input;
            }
            return "";
        }

        public static String isValidArms(String input) {
            if (!input.isEmpty() && validArmsTypes.contains(input)) {
                return input;
            }
            return "";
        }

        public static String isValidTools(String input) {
            if (!input.isEmpty() && validToolTypes.contains(input)) {
                return input;
            }
            return "";
        }

        public static String isValidArmor(String input) {
            if (!input.isEmpty() && validArmorTypes.contains(input)) {
                return input;
            }
            return "";
        }

        public static String isValidHand(String input) {
            if (!input.isEmpty() && validHandTypes.contains(input)) {
                return input;
            }
            return "";
        }

        public String getEquipmentSlot() {
            return this.slotType;
        }

        public String getEquipmentType() {
            return this.equipmentType;
        }

        public double getEquipmentWeight() {
            return this.equipmentWeight;
        }
    }

    public static class MilkEntry extends ConfigObject {

        protected int amplifier;
        protected Integer duration;

        public MilkEntry(String entry) {
            super(entry);
        }

        @Override
        protected void generateConfigObject(String entry) {
            if (entry == null || entry.trim().isEmpty()) {
                return;
            }
            try {
                JsonObject root = RuleJson.read(entry);
                RuleJson.fields(root, "item", "metadata", "amplifier", "duration");
                this.configureJsonItem(root, "item");
                this.amplifier = root.has("amplifier") ? RuleJson.integer(root.get("amplifier"), "amplifier", 0) : 0;
                this.duration = root.has("duration") ? RuleJson.integer(root.get("duration"), "duration", 0) : null;
            } catch (IllegalArgumentException e) {
                this.modID = "minecraft";
                this.objectID = "air";
                Trinkets.LOGGER.warn("Invalid milk entry: {}", e.getMessage());
            }
        }

        public int getAmplifier() {
            return this.amplifier;
        }

        public int getDuration(int fallback) {
            return this.duration == null ? fallback : this.duration;
        }
    }

    public static class PotionEntry extends ConfigObject {

        protected Potion potion;
        protected PotionEffect effect;
        protected int duration;
        protected int amplifier;

        public PotionEntry(String ConfigEntry) {
            super(ConfigEntry);
        }

        @Override
        public boolean doesItemMatchEntry(@Nonnull ItemStack stack) {
            if ((stack == null) || stack.isEmpty() || this.isEmpty()) {
                return false;
            }
            return super.doesItemMatchEntry(stack);
        }
    }

    public static class AttributeEntry {

        private final String attribute;
        private final double amount;
        private final int operation;
        private final boolean isSaved;

        public AttributeEntry(String attribute, double amount, int operation, boolean isSaved) {
            this.attribute = attribute;
            this.amount = amount;
            this.operation = operation;
            this.isSaved = isSaved;
        }

        public String getAttribute() {
            return this.attribute;
        }

        public double getAmount() {
            return this.amount;
        }

        public double getAmount(RuleJson.EntityInput entity) {
            return this.getAmount();
        }

        public boolean isConditional() {
            return false;
        }

        public boolean matches(RuleJson.EntityInput entity) {
            return true;
        }

        public int getOperation() {
            return this.operation;
        }

        public boolean isSaved() {
            return this.isSaved;
        }

        @Override
        public String toString() {
            return "AttributeEntry [attribute=" + this.attribute + ", amount=" + this.amount + ", operation=" + this.operation + ", isSaved=" + this.isSaved + "]";
        }

    }

    public static class ConfigObject {

        protected String originalEntry;
        protected String modID;
        protected String objectID;
        protected int meta;
        protected String[] objectArgs;
        protected EntryType objectType;
        public static ConfigObject EMPTY_CONFIG = new ConfigObject("");

        public ConfigObject(String modID, String objectID, int meta) {
            this(modID, objectID, meta, new String[0]);
        }

        public ConfigObject(String config) {
            this("minecraft", "air", OreDictionaryCompat.wildcard);
            this.originalEntry = config;
            this.generateConfigObject(config);
        }

        public ConfigObject(String modID, String objectID, int meta, String[] args) {
            this.originalEntry = modID + ":" + objectID + ";" + meta;
            this.modID = modID;
            this.objectID = objectID;
            this.meta = meta;
            this.objectType = EntryType.UNKNOWN;
            this.objectArgs = args;
        }

        public final String getModID() {
            return this.modID;
        }

        public final String getObjectID() {
            return this.objectID;
        }

        public final String getObjectRegistryName() {
            return this.getModID() + ":" + this.getObjectID();
        }

        public final int getMeta() {
            return this.meta;
        }

        public final boolean hasWildcardIdentifier() {
            return this.getModID().contains("*") || this.getObjectID().contains("*");
        }

        public final boolean isGlobalWildcardIdentifier() {
            return this.getModID().equals("*") && this.getObjectID().equals("*");
        }

        public final EntryType getObjectType() {
            return this.objectType;
        }

        public final String[] getObjectArgs() {
            return this.objectArgs;
        }

        public final String getOriginalEntry() {
            return this.originalEntry;
        }

        public final boolean isEmpty() {
            String reg = this.getObjectRegistryName();
            boolean flag1 = reg.contentEquals("minecraft:air");
            boolean flag2 = reg.contentEquals("*:air");
            return flag1 || flag2;
        }

        protected void generateConfigObject(String configEntry) {
            if (configEntry == null || configEntry.trim().isEmpty()) {
                return;
            }
            try {
                JsonObject root = RuleJson.read(configEntry);
                RuleJson.fields(root, "item", "block", "entity", "ore", "material", "metadata");
                int selectors = 0;
                for (String key : new String[]{
                        "item",
                        "block",
                        "entity",
                        "ore",
                        "material"
                }) {
                    if (root.has(key)) {
                        selectors++;
                    }
                }
                if (selectors != 1) {
                    throw new IllegalArgumentException("Select exactly one item, block, entity, ore or material");
                }
                if (root.has("item") || root.has("block")) {
                    this.configureJsonItem(root, root.has("item") ? "item" : "block");
                } else {
                    if (root.has("metadata")) {
                        throw new IllegalArgumentException("metadata requires item or block");
                    }
                    if (root.has("entity")) {
                        this.configureEntityEntry(RuleJson.registry(root.get("entity"), "entity"));
                    } else if (root.has("ore")) {
                        this.configureOreDictEntry(RuleJson.string(root.get("ore"), "ore"));
                    } else {
                        this.configureMaterialEntry(RuleJson.string(root.get("material"), "material")
                                .toLowerCase(Locale.ROOT));
                    }
                }
            } catch (IllegalArgumentException e) {
                this.modID = "minecraft";
                this.objectID = "air";
                this.objectType = EntryType.UNKNOWN;
                Trinkets.LOGGER.warn("Invalid config selector: {}", e.getMessage());
            }
        }

        /** Named item/block selectors retain the released wildcard matching and metadata range. */
        protected void configureJsonItem(JsonObject root, String key) {
            String id = RuleJson.string(root.get(key), key);
            if (!itemIDPattern.matcher(id).matches()) {
                throw new IllegalArgumentException("Invalid " + key + " registry selector");
            }
            int metadata = OreDictionaryCompat.wildcard;
            if (root.has("metadata") && !(root.get("metadata").isJsonPrimitive() && root.get("metadata")
                    .getAsJsonPrimitive()
                    .isString()
                    && root.get("metadata").getAsString().equals("*"))) {
                metadata = RuleJson.integer(root.get("metadata"), "metadata", 0);
                if (metadata > OreDictionaryCompat.wildcard) {
                    throw new IllegalArgumentException("metadata exceeds wildcard value");
                }
            }
            String[] parts = id.split(":", 2);
            this.modID = parts[0];
            this.objectID = parts[1];
            this.meta = metadata;
            this.objectType = EntryType.NORMAL;
        }

        protected void configureOreDictEntry(String entry) {
            this.objectType = EntryType.OREDICTIONARY;
            this.modID = "oreDict";
            this.objectID = entry;
        }

        protected void configureEntityEntry(String entry) {
            this.objectType = EntryType.ENTITY;
            if (entry.contains(":")) {
                final String[] entryArgs = entry.split(":");
                final String mod = StringUtils.getStringFromArray(entryArgs, 0);
                final String entity = StringUtils.getStringFromArray(entryArgs, 1);
                if (!mod.isEmpty()) {
                    this.modID = mod;
                }
                if (!entity.isEmpty()) {
                    this.objectID = entity;
                }
            } else {
                this.objectID = entry;
            }
        }

        protected void configureMaterialEntry(String entry) {
            this.objectType = EntryType.MATERIAL;
            this.modID = "ObjectMaterial";
            this.objectID = entry;
        }

        public boolean doesItemMatchEntry(@Nonnull ItemStack stack) {
            if ((stack == null) || stack.isEmpty() || this.isEmpty()) {
                return false;
            }
            final EntryType type = this.getObjectType();
            switch (type) {
                case OREDICTIONARY:
                    return this.doesOreDictMatch(stack);
                case MATERIAL:
                    return this.doesMaterialMatch(stack);
                case POTION:
                    return this.doesPotionMatch(stack);
                default:
                    return this.doesItemMatch(stack);
            }
        }

        protected boolean doesPotionMatch(@Nonnull ItemStack stack) {
            return this.doesItemMatch(stack);
        }

        protected boolean doesItemMatch(@Nonnull ItemStack stack) {
            String mod = stack.getItem().getRegistryName().getNamespace();
            String item = stack.getItem().getRegistryName().getPath();
            if (this.modID.contentEquals("*") || this.modID.contentEquals(mod)) {
                boolean metaMatches = (this.meta == OreDictionaryCompat.wildcard) || (stack.getMetadata() == this.meta);
                if (this.objectID.contentEquals(item) && metaMatches) {
                    return true;
                }
                String objectEntry = this.objectID.replace("*", "");
                final boolean startWildcard = this.objectID.startsWith("*");
                final boolean endWildcard = this.objectID.endsWith("*");
                if (startWildcard && endWildcard) {
                    return item.contains(objectEntry) && metaMatches;
                } else if (endWildcard) {
                    return item.startsWith(objectEntry) && metaMatches;
                } else if (startWildcard) {
                    return item.endsWith(objectEntry) && metaMatches;
                }
            }
            return false;
        }

        protected boolean doesConfigObjectMatch(@Nonnull ConfigObject object) {
            String mod = object.getModID();
            String item = object.getObjectID();
            if (this.modID.contentEquals("*") || this.modID.contentEquals(mod)) {
                boolean metaMatches = (this.meta == OreDictionaryCompat.wildcard) || (object.getMeta() == this.meta);
                if (this.objectID.contentEquals(item) && metaMatches) {
                    return true;
                }
                String objectEntry = this.objectID.replace("*", "");
                final boolean startWildcard = this.objectID.startsWith("*");
                final boolean endWildcard = this.objectID.endsWith("*");
                if (startWildcard && endWildcard) {
                    return item.contains(objectEntry) && metaMatches;
                } else if (endWildcard) {
                    return item.startsWith(objectEntry) && metaMatches;
                } else if (startWildcard) {
                    return item.endsWith(objectEntry) && metaMatches;
                }
            }
            return false;
        }

        protected boolean doesOreDictMatch(@Nonnull ItemStack stack) {
            for (final String oreDictionary : OreDictionaryCompat.getOreNames(stack)) {
                if (oreDictionary.equalsIgnoreCase(this.objectID)) {
                    return true;
                }
            }
            return false;
        }

        protected boolean doesMaterialMatch(@Nonnull ItemStack stack) {
            String[] checkForType = this.objectID.split(":");
            String mat = StringUtils.getStringFromArray(checkForType, 0);
            String ItemMaterial = ConfigEquipmentObject.getItemMaterial(stack).toLowerCase();
            return !ItemMaterial.isEmpty() && mat.equalsIgnoreCase(ItemMaterial);
        }

        public boolean doesBlockMatchEntry(@Nonnull IBlockState state) {
            if (this.isEmpty()) {
                return false;
            }
            final ItemStack blockStack = new ItemStack(state.getBlock(), 1, state.getBlock().getMetaFromState(state));
            return this.doesItemMatchEntry(blockStack);
        }
    }

    public enum EntryType {
        UNKNOWN,
        NORMAL,
        ITEM,
        BLOCK,
        ENTITY,
        MATERIAL,
        POTION,
        OREDICTIONARY
    }

}
