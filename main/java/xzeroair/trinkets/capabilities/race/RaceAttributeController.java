package xzeroair.trinkets.capabilities.race;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;
import xzeroair.trinkets.attributes.UpdatingAttribute;
import xzeroair.trinkets.races.EntityRace;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.ConfigHelper.AttributeEntry;
import xzeroair.trinkets.util.helpers.AttributeHelper;
import xzeroair.trinkets.util.rules.AttributeRule;
import xzeroair.trinkets.util.rules.RaceAttributeRules;
import xzeroair.trinkets.util.helpers.NBTHelper;
import xzeroair.trinkets.util.rules.RuleEntity;
import xzeroair.trinkets.util.rules.RuleJson;

import java.nio.charset.StandardCharsets;
import java.util.*;

/** Keeps race attribute modifiers across race-handler changes. */
public class RaceAttributeController {

    protected static final String MODIFIER_PREFIX = Reference.MODID + ".raceAttributes.";
    protected final EntityLivingBase entity;
    protected final List<ModifierEntry> outgoing = new ArrayList<>();
    protected final Map<String, ModifierEntry> incoming = new LinkedHashMap<>();
    protected final Map<UUID, UpdatingAttribute> trackedModifiers = new LinkedHashMap<>();
    protected final Map<UUID, UpdatingAttribute> targetModifiers = new LinkedHashMap<>();
    protected double startProgress;
    protected double lastProgress = -1D;
    protected boolean targetChanged = true;
    protected boolean dynamicTargets;
    protected NBTTagCompound sourceConditions = new NBTTagCompound();
    protected boolean restorePending;
    protected boolean cleanedLegacyRaceAttributes;

    public RaceAttributeController(EntityLivingBase entity) {
        this.entity = entity;
    }

    public void cleanLegacyAttributes() {
        if (!this.cleanedLegacyRaceAttributes) {
            // Remove old saved race modifiers once, without reading old config definitions.
            // AttributeHelper leaves the transformation-potion race marker alone.
            for (EntityRace race : EntityRace.Registry.getValuesCollection()) {
                AttributeHelper.removeAttributesByUUID(this.entity, race.getUUID());
            }
            this.cleanedLegacyRaceAttributes = true;
        }
    }

    /** Starts from the current modifiers, including an unfinished transformation. */
    public void beginTransition() {
        if (!this.outgoing.isEmpty()) {
            this.outgoing.clear();
        }
        for (UpdatingAttribute owned : this.trackedModifiers.values()) {
            IAttributeInstance attribute = this.entity.getAttributeMap().getAttributeInstanceByName(owned.attribute);
            AttributeModifier modifier = attribute == null ? null : attribute.getModifier(owned.uuid);
            if (modifier != null && modifier.getAmount() != 0D) {
                this.outgoing.add(new ModifierEntry(owned.attribute, modifier.getAmount(), modifier.getOperation(), owned.isSavedInNBT));
            }
        }
        if (!this.incoming.isEmpty()) {
            this.incoming.clear();
        }
        this.startProgress = 0D;
        this.sourceConditions = new NBTTagCompound();
        this.dynamicTargets = false;
        this.targetChanged = true;
    }

    public void setTransitionStart(double progress) {
        this.startProgress = clampProgress(progress);
        this.targetChanged = true;
    }

    /** Replace one contribution source without changing the other sources. */
    public void setTarget(String source, String[] definitions) {
        this.setTarget(source, definitions, 0, false);
    }

    public void setTarget(String source, String[] definitions, int gender, boolean genderSpecific) {
        this.targetChanged = true;
        String prefix = source + ":";
        this.incoming.keySet().removeIf(key -> key.startsWith(prefix));
        for (String definition : definitions == null ? new String[0] : definitions) {
            if (definition == null) {
                continue;
            }
            RaceAttributeRules.Definition rule = RaceAttributeRules.parse(definition);
            boolean isGenderSpecific = rule.gender != -1;
            if (!rule.matches(gender) || isGenderSpecific != genderSpecific) {
                continue;
            }
            AttributeEntry parsed = rule.entry;
            if (parsed == null || !parsed.isConditional() && !Double.isFinite(parsed.getAmount())) {
                continue;
            }
            String baseKey = prefix + parsed.getAttribute() + ":" + parsed.getOperation();
            String key = baseKey;
            int occurrence = 1;
            // Keep repeated operation-2 entries separate: Forge multiplies their factors.
            while (this.incoming.containsKey(key)) {
                key = baseKey + ":" + occurrence++;
            }
            ModifierEntry entry = new ModifierEntry(parsed.getAttribute(), parsed.getAmount(), parsed.getOperation(), parsed.isSaved());
            entry.conditions = parsed instanceof AttributeRule ? ((AttributeRule) parsed).getConditionDefinition() : "";
            entry.name = MODIFIER_PREFIX + "incoming." + key;
            entry.uuid = modifierId(entry.name);
            entry.modifier = new UpdatingAttribute(entry.name, entry.uuid, entry.attribute).setRule(parsed);
            this.incoming.put(key, entry);
        }
        this.dynamicTargets = false;
        this.sourceConditions = new NBTTagCompound();
        for (ModifierEntry entry : this.incoming.values()) {
            this.dynamicTargets |= entry.modifier.isConditional();
            if (!entry.conditions.isEmpty()) {
                this.sourceConditions.setString(entry.uuid.toString(), entry.conditions);
            }
        }
    }

    /** Returns a copy of the conditions sent to the Stats display, rebuilt when the definitions change. */
    public NBTTagCompound getSourceConditions() {
        return this.sourceConditions.copy();
    }

    /** Scales modifier amounts during transformation without changing their Forge operations. */
    public void apply(double progress) {
        RuleJson.EntityInput input = this.dynamicTargets ? new RuleEntity(this.entity) : null;
        IAttributeInstance maxHealth = this.entity.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH);
        double previousMaxHealth = maxHealth == null ? 0D : maxHealth.getAttributeValue();
        double current = clampProgress(progress);
        double blend;
        if (current >= 1D) {
            blend = 1D;
        } else if (this.startProgress >= 1D) {
            blend = 0D;
        } else {
            blend = clampProgress((current - this.startProgress) / (1D - this.startProgress));
        }
        if (this.targetChanged || current != this.lastProgress || this.dynamicTargets) {
            if (!this.targetModifiers.isEmpty()) {
                this.targetModifiers.clear();
            }
            for (int index = 0; index < this.outgoing.size(); index++) {
                this.addTargetModifier(this.targetModifiers, "outgoing." + index, this.outgoing.get(index), 1D - blend);
            }
            for (Map.Entry<String, ModifierEntry> entry : this.incoming.entrySet()) {
                this.addTargetModifier(this.targetModifiers, "incoming." + entry.getKey(), entry.getValue(), blend);
            }
            this.lastProgress = current;
            this.targetChanged = false;
        }
        if (this.restorePending) {
            this.restoreModifiers();
            this.restorePending = false;
        }
        Iterator<Map.Entry<UUID, UpdatingAttribute>> iterator = this.trackedModifiers.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, UpdatingAttribute> entry = iterator.next();
            UpdatingAttribute next = this.targetModifiers.get(entry.getKey());
            if (next == null || !next.attribute.equals(entry.getValue().attribute)) {
                entry.getValue().removeModifier(this.entity, false);
                iterator.remove();
            }
        }
        for (UpdatingAttribute modifier : this.targetModifiers.values()) {
            modifier.addModifier(this.entity, input, modifier.scale, false);
            IAttributeInstance attribute = this.entity.getAttributeMap().getAttributeInstanceByName(modifier.attribute);
            if (attribute != null && attribute.getModifier(modifier.uuid) != null) {
                this.trackedModifiers.put(modifier.uuid, modifier);
            }
        }
        if (blend == 1D) {
            if (!this.outgoing.isEmpty()) {
                this.outgoing.clear();
            }
            this.startProgress = 0D;
        }
        // Sync health once, after all outgoing and incoming modifiers have been updated.
        if (maxHealth != null && maxHealth.getAttributeValue() != previousMaxHealth) {
            UpdatingAttribute.syncMaxHealthState(this.entity, maxHealth);
        }
    }

    protected void addTargetModifier(Map<UUID, UpdatingAttribute> targetModifiers, String key, ModifierEntry entry, double scale) {
        if (scale == 0D || entry.modifier == null && (entry.amount == 0D || !Double.isFinite(entry.amount))) {
            return;
        }
        if (entry.uuid == null) {
            entry.name = MODIFIER_PREFIX + key;
            entry.uuid = modifierId(entry.name);
        }
        if (entry.modifier == null) {
            entry.modifier = new UpdatingAttribute(entry.name, entry.uuid, entry.attribute).setAmount(entry.amount)
                    .setOperation(entry.operation)
                    .setSavedInNBT(entry.saved);
        }
        entry.modifier.scale = scale;
        targetModifiers.put(entry.uuid, entry.modifier);
    }

    /** Reuses restored race modifiers instead of removing and re-adding them. */
    protected void restoreModifiers() {
        for (IAttributeInstance attribute : this.entity.getAttributeMap().getAllAttributes()) {
            for (AttributeModifier modifier : new ArrayList<>(attribute.getModifiers())) {
                String name = modifier.getName();
                if (name.startsWith(MODIFIER_PREFIX) && modifier.getID().equals(modifierId(name))) {
                    UpdatingAttribute owned = new UpdatingAttribute(name, modifier.getID(), attribute.getAttribute());
                    UpdatingAttribute next = this.targetModifiers.get(modifier.getID());
                    if (next != null && next.attribute.equals(owned.attribute)) {
                        this.trackedModifiers.put(modifier.getID(), next);
                    } else {
                        owned.removeModifier(this.entity, false);
                    }
                }
            }
        }
    }

    /** Clears the cached values; live modifiers are updated when the world is ready. */
    public void clear() {
        this.restorePending = true;
        if (!this.trackedModifiers.isEmpty()) {
            this.trackedModifiers.clear();
        }
        if (!this.targetModifiers.isEmpty()) {
            this.targetModifiers.clear();
        }
        if (!this.outgoing.isEmpty()) {
            this.outgoing.clear();
        }
        if (!this.incoming.isEmpty()) {
            this.incoming.clear();
        }
        this.startProgress = 0D;
        this.lastProgress = -1D;
        this.sourceConditions = new NBTTagCompound();
        this.dynamicTargets = false;
        this.targetChanged = true;
    }

    /** Copies transition values without retaining the previous entity or its attributes. */
    public void copyFrom(RaceAttributeController source) {
        this.clear();
        for (ModifierEntry entry : source.outgoing) {
            this.outgoing.add(new ModifierEntry(entry.attribute, entry.amount, entry.operation, entry.saved));
        }
        this.startProgress = source.startProgress;
    }

    public NBTTagCompound saveToNBT(NBTTagCompound tag) {
        tag.setDouble("StartProgress", this.startProgress);
        NBTTagList entries = new NBTTagList();
        for (ModifierEntry entry : this.outgoing) {
            NBTTagCompound value = new NBTTagCompound();
            value.setString("Attribute", entry.attribute);
            value.setDouble("Amount", entry.amount);
            value.setInteger("Operation", entry.operation);
            if (entry.saved) {
                value.setBoolean("Saved", true);
            }
            entries.appendTag(value);
        }
        tag.setTag("Outgoing", entries);
        return tag;
    }

    public void loadFromNBT(NBTTagCompound tag) {
        this.clear();
        this.startProgress = clampProgress(NBTHelper.getDouble(tag, "StartProgress", 0D));
        NBTHelper.hasTagList(tag, "Outgoing", entries -> {
            if (entries.tagCount() != 0 && entries.getTagType() != Constants.NBT.TAG_COMPOUND) {
                return;
            }
            for (int index = 0; index < entries.tagCount(); index++) {
                NBTTagCompound value = entries.getCompoundTagAt(index);
                String attribute = NBTHelper.getString(value, "Attribute", "");
                double amount = NBTHelper.getDouble(value, "Amount", 0D);
                int operation = NBTHelper.getInteger(value, "Operation", -1);
                if (!attribute.isEmpty() && Double.isFinite(amount) && amount != 0D && operation >= 0 && operation <= 2) {
                    this.outgoing.add(new ModifierEntry(attribute, amount, operation, NBTHelper.getBoolean(value, "Saved", false)));
                }
            }
        });
    }

    protected static UUID modifierId(String name) {
        return UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8));
    }

    protected static double clampProgress(double progress) {
        return Double.isFinite(progress) ? Math.max(0D, Math.min(1D, progress)) : 0D;
    }

    protected static class ModifierEntry {

        protected final String attribute;
        protected double amount;
        protected UpdatingAttribute modifier;
        protected String name;
        protected String conditions = "";
        protected UUID uuid;
        protected final int operation;
        protected final boolean saved;

        protected ModifierEntry(String attribute, double amount, int operation, boolean saved) {
            this.attribute = attribute;
            this.amount = amount;
            this.operation = operation;
            this.saved = saved;
        }
    }
}
