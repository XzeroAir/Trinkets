package xzeroair.trinkets.attributes;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.SPacketEntityProperties;
import net.minecraft.network.play.server.SPacketUpdateHealth;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.compat.firstaid.FirstAidCompat;
import xzeroair.trinkets.util.config.ConfigHelper.AttributeEntry;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.helpers.HealthDebug;
import xzeroair.trinkets.util.rules.RuleEntity;
import xzeroair.trinkets.util.rules.RuleJson;

import java.util.Collections;
import java.util.UUID;

public class UpdatingAttribute {

    public String modifierName;
    public String attribute;
    public UUID uuid;
    public double amount;
    public double scale = 1D;
    public int operation;
    public boolean isSavedInNBT;
    protected AttributeEntry rule;
    protected RuleJson.EntityConditions conditions;
    protected boolean ruleAmount;

    public UpdatingAttribute(UUID uuid, IAttribute attribute) {
        this(Reference.MODID + "." + attribute.getName() + ".modifier", uuid, attribute.getName());
    }

    public UpdatingAttribute(String name, UUID uuid, IAttribute attribute) {
        this(name, uuid, attribute.getName());
    }

    public UpdatingAttribute(String name, UUID uuid, String attributeName) {
        this.modifierName = name;
        this.uuid = uuid;
        this.attribute = attributeName;
        this.isSavedInNBT = true;
        this.amount = 0;
        this.operation = 0;
    }

    public UpdatingAttribute setSavedInNBT(boolean isSavedInNBT) {
        this.isSavedInNBT = isSavedInNBT;
        return this;
    }

    public UpdatingAttribute setAmount(double amount) {
        this.amount = amount;
        this.ruleAmount = false;
        return this;
    }

    /** Keeps the rule conditions when the modifier amount is changed later. */
    public UpdatingAttribute setRule(AttributeEntry rule) {
        if (!this.attribute.equals(rule.getAttribute())) {
            throw new IllegalArgumentException("Attribute rule does not belong to " + this.attribute);
        }
        this.rule = rule;
        this.amount = rule.getAmount();
        this.operation = rule.getOperation();
        this.isSavedInNBT = rule.isSaved();
        this.ruleAmount = true;
        return this;
    }

    public UpdatingAttribute setConditions(RuleJson.EntityConditions conditions) {
        if (conditions != null) {
            conditions.validateAttribute(this.attribute);
        }
        this.conditions = conditions;
        return this;
    }

    public boolean isConditional() {
        return this.conditions != null && !this.conditions.isEmpty() || this.rule != null && this.rule.isConditional();
    }

    public double getAmount(RuleJson.EntityInput input) {
        if (this.conditions != null && !this.conditions.matches(input)) {
            return Double.NaN;
        }
        if (this.ruleAmount) {
            return this.rule.getAmount(input);
        }
        return this.rule == null || this.rule.matches(input) ? this.amount : Double.NaN;
    }

    public UpdatingAttribute setOperation(int operation) {
        this.operation = operation;
        return this;
    }

    private AttributeModifier createModifier(double amount, int operation) {
        if (!this.isSavedInNBT) {
            return new AttributeModifier(this.uuid, this.modifierName, amount, operation).setSaved(false);
        }
        return new AttributeModifier(this.uuid, this.modifierName, amount, operation);
    }

    public boolean isValidAttribute(EntityLivingBase entity) {
        if (entity != null) {
            final IAttributeInstance AttributeInstance = entity.getAttributeMap()
                    .getAttributeInstanceByName(this.attribute);
            return AttributeInstance != null;
        }
        return false;
    }

    public void addModifier(EntityLivingBase entity) {
        this.addModifier(entity, this.isConditional() ? new RuleEntity(entity) : null, this.scale, true);
    }

    /** Applies the caller's blend to this rule, and adds or removes the modifier as needed. */
    public void addModifier(EntityLivingBase entity, RuleJson.EntityInput input, double scale, boolean syncHealth) {
        double amount = this.getAmount(input) * scale;
        this.applyModifier(entity, Double.isFinite(amount) ? amount : 0D, this.operation, syncHealth);
    }

    public void addModifier(EntityLivingBase entity, double amount, int operation) {
        this.addModifier(entity, amount, operation, true);
    }

    /** Allows the caller to sync health after updating all modifiers. */
    public void addModifier(EntityLivingBase entity, double amount, int operation, boolean syncHealth) {
        RuleJson.EntityInput input = this.isConditional() ? new RuleEntity(entity) : null;
        boolean matches = (this.conditions == null || this.conditions.matches(input)) && (this.rule == null || this.rule.matches(input));
        this.applyModifier(entity, matches && Double.isFinite(amount) ? amount : 0D, operation, syncHealth);
    }

    protected void applyModifier(EntityLivingBase entity, double amount, int operation, boolean syncHealth) {
        if (entity == null) {
            return;
        }
        final IAttributeInstance AttributeInstance = entity.getAttributeMap()
                .getAttributeInstanceByName(this.attribute);
        if ((AttributeInstance == null) || (this.uuid.compareTo(UUID.fromString("00000000-0000-0000-0000-000000000000")) == 0)) {
            return;
        }
        AttributeModifier existingModifier = AttributeInstance.getModifier(this.uuid);
        if (existingModifier != null) {
            existingModifier.setSaved(this.isSavedInNBT);
            if (amount == 0 || existingModifier.getAmount() != amount || existingModifier.getOperation() != operation) {
                this.removeModifier(entity, syncHealth);
                existingModifier = null;
            }
        }
        if (amount != 0 && existingModifier == null) {
            if (AttributeInstance.getAttribute() == SharedMonsterAttributes.MAX_HEALTH) {
                final World world = EntityHelper.getWorld(entity);
                if (!EntityHelper.isServerWorld(world)) {
                    HealthDebug.log(entity, world, "apply-skipped-not-server", this.uuid, "requestedAmount=" + amount + " operation=" + operation + " saved=" + this.isSavedInNBT + " sync=" + syncHealth);
                    return;
                }
                HealthDebug.log(entity, world, "apply-before", this.uuid, "requestedAmount=" + amount + " operation=" + operation + " saved=" + this.isSavedInNBT + " sync=" + syncHealth);
                final AttributeModifier modifier = this.createModifier(amount, operation);
                AttributeInstance.applyModifier(modifier);
                HealthDebug.log(entity, world, "apply-after", this.uuid, "requestedAmount=" + amount + " operation=" + operation + " saved=" + this.isSavedInNBT + " sync=" + syncHealth);
                if (syncHealth) {
                    syncMaxHealthState(entity, AttributeInstance, world);
                }
            } else {
                AttributeInstance.applyModifier(this.createModifier(amount, operation));
            }
        }
    }

    public void removeModifier(EntityLivingBase entity) {
        this.removeModifier(entity, true);
    }

    public void removeModifier(EntityLivingBase entity, boolean syncHealth) {
        if (entity == null) {
            return;
        }
        final IAttributeInstance AttributeInstance = entity.getAttributeMap()
                .getAttributeInstanceByName(this.attribute);
        if ((AttributeInstance == null) || (AttributeInstance.getModifier(this.uuid) == null)) {
            return;
        }
        if (AttributeInstance.getAttribute() == JumpAttribute.stepHeight) {
            if (entity.stepHeight != AttributeInstance.getBaseValue()) {
                entity.stepHeight = (float) AttributeInstance.getBaseValue();
            }
        }
        if (AttributeInstance.getAttribute() == SharedMonsterAttributes.MAX_HEALTH) {
            final World world = EntityHelper.getWorld(entity);
            // Client cleanup must not discard health restored by the server on login.
            if (!EntityHelper.isServerWorld(world)) {
                HealthDebug.log(entity, world, "remove-skipped-not-server", this.uuid, "sync=" + syncHealth);
                return;
            }
            HealthDebug.log(entity, world, "remove-before", this.uuid, "sync=" + syncHealth);
            AttributeInstance.removeModifier(this.uuid);
            HealthDebug.log(entity, world, "remove-after", this.uuid, "sync=" + syncHealth);
            if (syncHealth) {
                syncMaxHealthState(entity, AttributeInstance, world);
            }
            return;
        }
        AttributeInstance.removeModifier(this.uuid);
    }

    public static void removeModifier(EntityLivingBase entity, IAttributeInstance attributeInstance, UUID uuid) {
        if ((entity == null) || (attributeInstance == null) || (attributeInstance.getModifier(uuid) == null)) {
            return;
        }
        if (attributeInstance.getAttribute() == SharedMonsterAttributes.MAX_HEALTH) {
            final World world = EntityHelper.getWorld(entity);
            if (!EntityHelper.isServerWorld(world)) {
                HealthDebug.log(entity, world, "remove-static-skipped-not-server", uuid, "sync=true");
                return;
            }
            HealthDebug.log(entity, world, "remove-static-before", uuid, "sync=true");
            attributeInstance.removeModifier(uuid);
            HealthDebug.log(entity, world, "remove-static-after", uuid, "sync=true");
            syncMaxHealthState(entity, attributeInstance, world);
            return;
        }
        attributeInstance.removeModifier(uuid);
    }

    public static void syncMaxHealthState(EntityLivingBase entity, IAttributeInstance attributeInstance) {
        syncMaxHealthState(entity, attributeInstance, EntityHelper.getWorld(entity));
    }

    /** The caller supplies its resolved world; this overload performs no lookup. */
    public static void syncMaxHealthState(EntityLivingBase entity, IAttributeInstance attributeInstance, World world) {
        if ((entity == null) || !EntityHelper.isServerWorld(world) || (attributeInstance == null)) {
            HealthDebug.log(entity, world, "sync-skipped-context", null, "attributeMissing=" + (attributeInstance == null));
            return;
        }
        // Login/clone can restore attributes before a player has a play connection.
        // The existing join/update health sync handles that player once connected.
        if (entity instanceof EntityPlayerMP && ((EntityPlayerMP) entity).connection == null) {
            HealthDebug.log(entity, world, "sync-skipped-connection", null, "");
            return;
        }
        HealthDebug.log(entity, world, "sync-before-rescale", null, "");
        FirstAidCompat.rescale(entity);
        HealthDebug.log(entity, world, "sync-after-rescale", null, "");
        if (world instanceof WorldServer) {
            final SPacketEntityProperties packet = new SPacketEntityProperties(entity.getEntityId(), Collections.singleton(attributeInstance));
            ((WorldServer) world).getEntityTracker().sendToTrackingAndSelf(entity, packet);
        }
        if (entity instanceof EntityPlayerMP) {
            final EntityPlayerMP player = (EntityPlayerMP) entity;
            player.connection.sendPacket(new SPacketUpdateHealth(player.getHealth(), player.getFoodStats()
                    .getFoodLevel(), player.getFoodStats().getSaturationLevel()));
        }
        HealthDebug.log(entity, world, "sync-enqueued", null, "attributePacket=" + (world instanceof WorldServer) + " healthPacket=" + (entity instanceof EntityPlayerMP));
    }
}
