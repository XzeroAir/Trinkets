package xzeroair.trinkets.util.damage;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.api.TrinketHelper;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.compat.baubles.BaublesHelper;
import xzeroair.trinkets.util.compat.ddd.DDDCompat;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.interfaces.IProjectileItem;
import xzeroair.trinkets.util.rules.RuleEntity;
import xzeroair.trinkets.util.rules.RuleJson;

import java.util.*;
import java.util.function.BiConsumer;

/** Collects damage labels, bonuses and protection rules from equipped items. */
public class DamageEquipment {

    private static volatile DamageEquipment active = new DamageEquipment(new String[0], new String[0]);
    private static String[] requestedWeapons;
    private static String[] requestedArmor;
    private static String[] requestedAccessoryAttacks;
    private static String[] requestedAccessoryDefenses;
    private static String[] requestedProjectiles;
    private final List<Entry> weapons = new ArrayList<>();
    private final List<Entry> armor = new ArrayList<>();
    private final List<Entry> accessoryAttacks = new ArrayList<>();
    private final List<Entry> accessoryDefenses = new ArrayList<>();
    private final List<Entry> projectiles = new ArrayList<>();

    public DamageEquipment(String[] weapons, String[] armor) {
        this(weapons, armor, new String[0], new String[0]);
    }

    public DamageEquipment(String[] weapons, String[] armor, String[] accessoryAttacks, String[] accessoryDefenses) {
        this(weapons, armor, accessoryAttacks, accessoryDefenses, new String[0]);
    }

    public DamageEquipment(String[] weapons, String[] armor, String[] accessoryAttacks, String[] accessoryDefenses, String[] projectiles) {
        for (String text : weapons) {
            if (RuleJson.isReference(text)) {
                continue;
            }
            this.weapons.add(new Entry(text, false, null));
        }
        for (String text : armor) {
            if (RuleJson.isReference(text)) {
                continue;
            }
            this.armor.add(new Entry(text, true, "armor"));
        }
        for (String text : accessoryAttacks) {
            if (RuleJson.isReference(text)) {
                continue;
            }
            this.accessoryAttacks.add(new Entry(text, false, "accessory"));
        }
        for (String text : accessoryDefenses) {
            if (RuleJson.isReference(text)) {
                continue;
            }
            this.accessoryDefenses.add(new Entry(text, true, "accessory"));
        }
        for (String text : projectiles) {
            if (RuleJson.isReference(text)) {
                continue;
            }
            this.projectiles.add(new Entry(text, false, "projectile"));
        }
    }

    public static void init() {
        try {
            DamageClassification.setCustomLabels(TrinketsConfig.SERVER.DAMAGE.CUSTOM_LABELS);
        } catch (RuntimeException e) {
            Trinkets.LOGGER.warn("Invalid custom damage labels; keeping the last valid labels: {}", e.getMessage());
        }
        refresh();
    }

    public static DamageEquipment get() {
        return active;
    }

    protected static DamageEquipment refresh() {
        RuntimeException failure = null;
        DamageEquipment result;
        synchronized (DamageEquipment.class) {
            String[] weapons = TrinketsConfig.SERVER.DAMAGE.WEAPONS;
            String[] armor = TrinketsConfig.SERVER.DAMAGE.ARMOR;
            String[] attacks = TrinketsConfig.SERVER.DAMAGE.ACCESSORY_ATTACKS;
            String[] defenses = TrinketsConfig.SERVER.DAMAGE.ACCESSORY_DEFENSES;
            String[] projectiles = TrinketsConfig.SERVER.DAMAGE.PROJECTILES;
            if (!Arrays.equals(requestedWeapons, weapons) || !Arrays.equals(requestedArmor, armor) || !Arrays.equals(requestedAccessoryAttacks, attacks) || !Arrays.equals(requestedAccessoryDefenses, defenses) || !Arrays.equals(requestedProjectiles, projectiles)) {
                requestedWeapons = weapons == null ? null : weapons.clone();
                requestedArmor = armor == null ? null : armor.clone();
                requestedAccessoryAttacks = attacks == null ? null : attacks.clone();
                requestedAccessoryDefenses = defenses == null ? null : defenses.clone();
                requestedProjectiles = projectiles == null ? null : projectiles.clone();
                try {
                    active = new DamageEquipment(weapons, armor, attacks, defenses, projectiles);
                } catch (RuntimeException e) {
                    failure = e;
                }
            }
            result = active;
        }
        if (failure != null) {
            Trinkets.LOGGER.warn("Invalid damage equipment rules; keeping the last valid equipment lists: {}", failure.getMessage());
        }
        return result;
    }

    public DamageComposition classify(DamageSource source, DamageComposition original) {
        Entity projectile = source.getImmediateSource();
        ItemStack ammunition = projectile instanceof IProjectileItem ? ((IProjectileItem) projectile).getProjectileItem() : ItemStack.EMPTY;
        String id = EntityHelper.entityId(projectile);
        for (Entry entry : this.projectiles) {
            if (projectile != null && (entry.projectile == null || entry.projectile.equals(id)) && (entry.item == null || entry.matchesItem(ammunition))) {
                return DamageClassification.withEquipment(original, entry.classification);
            }
        }
        if (!(source.getTrueSource() instanceof EntityLivingBase) || source.getImmediateSource() != source.getTrueSource() || source instanceof EntityDamageSourceIndirect || source.isProjectile() || source.isExplosion()) {
            return original;
        }
        if (!original.matchesTag("isMelee")) {
            return original;
        }
        EntityLivingBase attacker = (EntityLivingBase) source.getTrueSource();
        ItemStack stack = attacker.getHeldItemMainhand();
        DamageComposition result = original;
        for (Entry entry : this.weapons) {
            if (entry.matches(stack, null)) {
                result = DamageClassification.withEquipment(result, entry.classification);
                break;
            }
        }
        for (Entry entry : this.accessories(attacker, this.accessoryAttacks)) {
            result = DamageClassification.withEquipment(result, entry.classification);
        }
        return result;
    }

    public DamageRulePool defenses(EntityLivingBase entity, DamageRulePool original) {
        DamageRulePool.Builder builder = null;
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            if (slot.getSlotType() != EntityEquipmentSlot.Type.ARMOR) {
                continue;
            }
            ItemStack stack = entity.getItemStackFromSlot(slot);
            for (Entry entry : this.armor) {
                if (entry.matches(stack, slot.getName())) {
                    // Armor is read per hit, not published into cached race/accessory attributes.
                    if (builder == null) {
                        builder = DamageRulePool.builder().add(original);
                    }
                    builder.add(entry.defense, null, false);
                }
            }
        }
        for (Entry entry : this.accessories(entity, this.accessoryDefenses)) {
            if (builder == null) {
                builder = DamageRulePool.builder().add(original);
            }
            builder.add(entry.defense, null, false);
        }
        return builder == null ? original : builder.build();
    }

    protected List<Entry> accessories(EntityLivingBase entity, List<Entry> entries) {
        if (entries.isEmpty()) {
            return Collections.emptyList();
        }
        List<Entry> result = new ArrayList<>();
        BiConsumer<ItemStack, String> collect = (stack, slot) -> {
            for (Entry entry : entries) {
                if (entry.matches(stack, slot)) {
                    result.add(entry);
                }
            }
        };
        // Use the same accessory slots and ordering as native combat, without linking optional APIs.
        if (Trinkets.MOD_COMPAT.Baubles) {
            BaublesHelper.applyToBaubles(entity, stack -> collect.accept(stack, "baubles"));
        }
        if (!Trinkets.MOD_COMPAT.Baubles || TrinketsConfig.SERVER.GUI.ENABLED) {
            TrinketHelper.applyToTrinkets(entity, stack -> collect.accept(stack, "trinkets"));
        }
        return result;
    }

    /** Returns the item's configured damage rules for tooltips, regardless of who wears it. */
    public List<ItemRule> describe(ItemStack stack) {
        List<ItemRule> result = new ArrayList<>();
        this.describe(stack, this.weapons, "melee", result);
        this.describe(stack, this.projectiles, "projectile", result);
        this.describe(stack, this.armor, "armor", result);
        this.describe(stack, this.accessoryAttacks, "accessory_attack", result);
        this.describe(stack, this.accessoryDefenses, "accessory_defense", result);
        return result;
    }

    protected void describe(ItemStack stack, List<Entry> entries, String kind, List<ItemRule> result) {
        for (Entry entry : entries) {
            if (entry.matchesItem(stack)) {
                result.add(new ItemRule(kind, entry));
                if (kind.equals("melee") || (kind.equals("projectile") && entry.projectile == null)) {
                    break;
                }
            }
        }
    }

    public static class ItemRule {

        public final String kind;
        public final String slot;
        public final String projectile;
        public final DamageComposition classification;
        public final String rule;

        protected ItemRule(String kind, Entry entry) {
            this.kind = kind;
            this.slot = entry.slot;
            this.projectile = entry.projectile;
            this.classification = entry.classification;
            this.rule = entry.rule;
        }
    }

    /** Entities without race properties still use weapon bonuses and their own worn armor. */
    public static DamageRulePool.Result resolve(EntityLivingBase entity, int stage, DamageSource source, float amount) {
        DamageRulePool pool = DamageRulePool.builder().build();
        if (!EntityHelper.isServerWorld(entity) || DDDCompat.isModEnabled(entity)) {
            return pool.resolve(stage, source.getDamageType(), amount, null, null, tag -> false);
        }
        pool = get().defenses(entity, pool);
        DamageComposition composition = DamageTypeConfigParser.composition(source, entity);
        return pool.resolveElemental(stage, source.getDamageType(), amount, EntityHelper.entityId(source.getTrueSource()), EntityHelper.entityId(source.getImmediateSource()), composition::matchesTag, composition, Collections.emptyMap(), new DamageRulePool.Contributions(), false, ElementalDamage.ImmunityPolicy.OFF, stage <= 1, value -> value, new RuleEntity(entity, source), DamageArmor.bypassesProtection(source));
    }

    protected static class EnchantmentRule {

        protected final String id;
        protected final int minimum, maximum;

        protected EnchantmentRule(String id, int minimum, int maximum) {
            this.id = id;
            this.minimum = minimum;
            this.maximum = maximum;
        }

        protected boolean matches(ItemStack stack) {
            Enchantment enchantment = Enchantment.getEnchantmentByLocation(this.id);
            if (enchantment == null) {
                return false;
            }
            int level = EnchantmentHelper.getEnchantmentLevel(enchantment, stack);
            return level >= this.minimum && level <= this.maximum;
        }
    }

    protected static class Entry {

        protected String item;
        protected String projectile;
        protected int metadata = -1;
        protected String slot;
        protected String rule;
        private DamageRule defense;
        protected DamageComposition classification;

        protected List<EnchantmentRule> enchantments = new ArrayList<>();
        protected boolean allEnchantments = true;

        protected Entry(String text, boolean defense, String slot) {
            JsonObject root = RuleJson.read(text);
            RuleJson.fields(root, "equipment", "attack", "conditions", "classification", "effect", "affectBypassingDamage");
            JsonObject equipment = RuleJson.object(root.get("equipment"), "equipment");
            RuleJson.fields(equipment, "item", "projectile", "metadata", "slot", "enchantments");
            this.slot = "projectile".equals(slot) ? null : slot;
            if (equipment.has("item")) {
                this.item = RuleJson.registry(equipment.get("item"), "equipment.item");
            }
            if (equipment.has("projectile")) {
                if (!"projectile".equals(slot)) {
                    throw new IllegalArgumentException("Projectile selector outside Projectiles");
                }
                this.projectile = RuleJson.registry(equipment.get("projectile"), "equipment.projectile");
            }
            if (equipment.has("metadata")) {
                this.metadata = RuleJson.integer(equipment.get("metadata"), "metadata", 0);
            }
            if (equipment.has("slot")) {
                String selected = RuleJson.string(equipment.get("slot"), "slot");
                if (slot == null || slot.equals("projectile") || !(slot.equals("armor") ? Arrays.asList("armor", "head", "chest", "legs", "feet") : Arrays.asList("accessory", "trinkets", "baubles")).contains(selected)) {
                    throw new IllegalArgumentException("Invalid equipment slot: " + selected);
                }
                this.slot = selected;
            }
            if (this.item == null && this.projectile == null || this.item == null && this.metadata >= 0) {
                throw new IllegalArgumentException("Equipment requires an item or projectile; metadata requires item");
            }
            if (equipment.has("enchantments")) {
                if (this.item == null) {
                    throw new IllegalArgumentException("Enchantment conditions require the actual item stack");
                }
                JsonObject group = RuleJson.object(equipment.get("enchantments"), "enchantments");
                RuleJson.fields(group, "mode", "entries");
                String mode = RuleJson.string(group.get("mode"), "enchantments.mode");
                if (!mode.equals("all") && !mode.equals("any")) {
                    throw new IllegalArgumentException("enchantments.mode must be all or any");
                }
                this.allEnchantments = mode.equals("all");
                JsonElement entries = group.get("entries");
                if (entries == null || !entries.isJsonArray() || entries.getAsJsonArray().size() == 0) {
                    throw new IllegalArgumentException("enchantments.entries must be nonempty");
                }
                Set<String> ids = new HashSet<>();
                for (JsonElement entry : entries.getAsJsonArray()) {
                    JsonObject condition = RuleJson.object(entry, "enchantment");
                    RuleJson.fields(condition, "id", "minLevel", "maxLevel");
                    String id = RuleJson.registry(condition.get("id"), "enchantment.id");
                    if (!ids.add(id)) {
                        throw new IllegalArgumentException("Duplicate enchantment: " + id);
                    }
                    int minimum = RuleJson.integer(condition.get("minLevel"), "minLevel", 1);
                    int maximum = condition.has("maxLevel") ? RuleJson.integer(condition.get("maxLevel"), "maxLevel", 1) : Integer.MAX_VALUE;
                    if (maximum < minimum) {
                        throw new IllegalArgumentException("Conflicting enchantment levels");
                    }
                    this.enchantments.add(new EnchantmentRule(id, minimum, maximum));
                }
            }
            this.rule = text;
            if (defense) {
                if (root.has("classification")) {
                    throw new IllegalArgumentException("Defense cannot classify damage");
                }
                JsonObject rule = new JsonObject();
                JsonObject attack = new JsonObject();
                attack.addProperty("damage", "*");
                rule.add("attack", root.has("attack") ? root.get("attack") : attack);
                if (root.has("conditions")) {
                    rule.add("conditions", root.get("conditions"));
                }
                rule.add("effect", root.get("effect"));
                if (root.has("affectBypassingDamage")) {
                    rule.add("affectBypassingDamage", root.get("affectBypassingDamage"));
                }
                this.defense = new DamageRule(rule);
                if (!this.defense.isBaseRule() || this.defense.converts || this.defense.healExcess || this.defense.immune || this.defense.cancel) {
                    throw new IllegalArgumentException("Equipment defenses require base resist/weak");
                }
            } else {
                if (root.has("attack") || root.has("conditions") || root.has("effect")) {
                    throw new IllegalArgumentException("Equipment classifications do not accept hit conditions/effects");
                }
                this.classification = DamageClassification.composition(RuleJson.object(root.get("classification"), "classification"));
            }
        }

        protected boolean matchesEnchantments(ItemStack stack) {
            if (this.enchantments.isEmpty()) {
                return true;
            }
            boolean any = false;
            for (EnchantmentRule rule : this.enchantments) {
                boolean match = rule.matches(stack);
                if (this.allEnchantments && !match) {
                    return false;
                }
                any |= match;
            }
            return this.allEnchantments || any;
        }

        protected boolean matches(ItemStack stack, String slot) {
            return this.matchesItem(stack) && (this.slot == null || this.slot.equals("armor") || this.slot.equals("accessory") || this.slot.equals(slot));
        }

        protected boolean matchesItem(ItemStack stack) {
            return this.item != null && stack != null && !stack.isEmpty() && stack.getItem()
                    .getRegistryName() != null && this.item.equals(stack.getItem()
                    .getRegistryName()
                    .toString()) && (this.metadata < 0 || this.metadata == stack.getMetadata()) && this.matchesEnchantments(stack);
        }
    }
}
