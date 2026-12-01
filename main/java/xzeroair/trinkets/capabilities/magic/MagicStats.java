package xzeroair.trinkets.capabilities.magic;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.WorldServer;
import xzeroair.trinkets.attributes.MagicAttributes;
import xzeroair.trinkets.attributes.UpdatingAttribute;
import xzeroair.trinkets.capabilities.CapabilityEntityBase;
import xzeroair.trinkets.init.ModPotionTypes;
import xzeroair.trinkets.network.NetworkHandler;
import xzeroair.trinkets.network.mana.SyncManaCostToHudPacket;
import xzeroair.trinkets.network.mana.SyncManaStatsPacket;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.config.mana.EntityManaConfig;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.helpers.NBTHelper;
import xzeroair.trinkets.util.helpers.StringUtils;

import javax.annotation.Nonnull;
import java.util.UUID;

public class MagicStats extends CapabilityEntityBase<MagicStats, EntityLivingBase> {

    private final String TAG_KEY = Reference.MODID + ":magic";
    protected final EntityManaConfig manaConfig = TrinketsConfig.SERVER.MAGIC;

    private float mana = 100f;
    private double bonusMana = 0;
    protected boolean sync = false;
    protected boolean refillOnUpdate;

    protected double manaUpdateTickRate = 0;
    protected double manaRegenTimeout = 0;
    protected double manaDrainTickRate = 0;
    private float lastSyncedManaCost = Float.NaN;
    private int lastSyncedManaCostTick;
    private boolean lastSyncedManaCostFlashing;
    private boolean lastSyncedManaCostAffinity = true;

    protected final UpdatingAttribute MANA_BONUS;

    public MagicStats(EntityLivingBase e) {
        super(e);
        this.MANA_BONUS = new UpdatingAttribute("BonusMax", UUID.fromString("a3b8802c-e521-45c0-b126-eb45692f68eb"), MagicAttributes.MAX_MANA).setSavedInNBT(true);
    }

    @Override
    public NBTTagCompound getTag() {
        final NBTTagCompound tag = NBTHelper.getEntityTag(this.getEntity());
        if (tag != null) {
            if (!tag.hasKey(this.TAG_KEY)) {
                tag.setTag(this.TAG_KEY, new NBTTagCompound());
            }
            return tag.getCompoundTag(this.TAG_KEY);
        } else {
            return super.getTag();
        }
    }

    protected boolean onRegenCooldown() {
        boolean manaEnabled = TrinketsConfig.SERVER.MAGIC.mana_enabled;
        if (!manaEnabled || (this.manaRegenTimeout <= 0)) {
            this.manaRegenTimeout = 0;
            return false;
        }
        this.manaRegenTimeout--;
        return true;
    }

    @Override
    public void onUpdate() {
        if (this.MANA_BONUS != null) {
            float bonusPerPoint = TrinketsConfig.SERVER.MAGIC.bonus;
            if (bonusPerPoint > 0) {
                double bonus = this.getBonusMana();
                double amount = bonusPerPoint * bonus;
                this.MANA_BONUS.addModifier(this.getEntity(), amount, 0);
            } else {
                this.MANA_BONUS.removeModifier(this.getEntity());
            }
        }
        if (!EntityHelper.isServerWorld(this.getEntity())) {
            this.sync = false;
            return;
        }
        if (this.refillOnUpdate) {
            // Race attributes are applied before the world-ready mana update, not during Clone.
            this.refillOnUpdate = false;
            this.refillMana();
        }
        if (!TrinketsConfig.SERVER.MAGIC.mana_enabled || this.isCreativePlayer()) {
            this.refillMana();
            return;
        }
        // A lower capacity applies even while regeneration is paused.
        if (this.getMana() > this.getMaxMana()) {
            this.setMana(this.getMaxMana());
        }
        float change = 0F;
        PotionEffect drain = this.getEntity().getActivePotionEffect(ModPotionTypes.TrinketPotions.get(ModPotionTypes.manaDrain));
        if (drain != null) {
            this.manaDrainTickRate++;
            // Exceed baseline regeneration, while allowing regeneration bonuses to counter drain.
            if (this.manaDrainTickRate >= this.manaConfig.mana_update_ticks) {
                change -= (float) (2D * MagicAttributes.regen.getDefaultValue() * (drain.getAmplifier() + 1D));
                this.manaDrainTickRate = 0;
            }
        } else {
            this.manaDrainTickRate = 0;
        }
        boolean onCooldown = this.onRegenCooldown();
        PotionEffect suppression = this.getEntity().getActivePotionEffect(ModPotionTypes.TrinketPotions.get(ModPotionTypes.manaSuppression));
        double recovery = suppression != null ? Math.max(0D, 1D - (0.25D * (suppression.getAmplifier() + 1D))) : 1D;
        if (!onCooldown && (recovery > 0D) && ((this.getMana() < this.getMaxMana()) || (drain != null))) {
            this.manaUpdateTickRate++;
            final IAttributeInstance cooldown = this.getEntity()
                    .getAttributeMap()
                    .getAttributeInstance(MagicAttributes.regenCooldown);
            double cooldownMulti = cooldown != null ? cooldown.getAttributeValue() : 1D;
            if (this.manaUpdateTickRate >= (this.manaConfig.mana_update_ticks * cooldownMulti)) {
                final IAttributeInstance attribute = this.getEntity()
                        .getAttributeMap()
                        .getAttributeInstance(MagicAttributes.regen);
                float amount = attribute != null ? (float) attribute.getAttributeValue() : 1F;
                amount *= recovery;
                change += amount;
                this.manaUpdateTickRate = 0;
            }
        }
        // Settle both pulses together so clamping at zero does not erase counteracting regeneration.
        if (change != 0F) {
            this.addMana(change);
        }
        if (this.sync) {
            this.sync = false;
            this.sendInformationToPlayer(); // Request a sync without changing the copied mana values.
        }
    }

    public void refillMana() {
        if (this.getMana() != this.getMaxMana()) {
            this.setMana(this.getMaxMana());
        }
    }


    public float getMana() {
        return this.mana;
    }

    public void setMana(float mana) {
        if (EntityHelper.isServerWorld(this.getEntity())) {
            float amount = Math.min(Math.max(mana, 0), this.getMaxMana());
            if (this.mana != amount) {
                this.mana = amount;
                this.sendInformationToPlayer();
            }
        }
    }

    public void addMana(float mana) {
        this.setMana(this.mana + mana);
    }


    /** Returns the payable cost, or positive infinity when affinity cannot support casting. */
    public float getManaCost(float cost) {
        return this.getManaCost(cost, true);
    }

    public float getManaCost(float cost, boolean useAffinity) {
        if (!Float.isFinite(cost)) {
            return Float.POSITIVE_INFINITY;
        }
        if (!TrinketsConfig.SERVER.MAGIC.mana_enabled || this.isCreativePlayer()) {
            return 0F;
        }
        if (!useAffinity) {
            return Math.max(cost, 0F);
        }
        IAttributeInstance affinity = this.getEntity().getEntityAttribute(MagicAttributes.affinity);
        double value = affinity != null ? affinity.getAttributeValue() : 0D;
        if (!Double.isFinite(value) || value <= 0D) {
            return Float.POSITIVE_INFINITY;
        }
        return cost <= 0F ? 0F : (float) (cost / value);
    }

    public boolean canSpendMana(float cost) {
        return this.canSpendMana(cost, true);
    }

    /** Fixed MP transfers may bypass affinity without changing Creative or disabled-mana rules. */
    public boolean canSpendMana(float cost, boolean useAffinity) {
        if (!Float.isFinite(cost)) {
            return false;
        }
        if (!TrinketsConfig.SERVER.MAGIC.mana_enabled || this.isCreativePlayer()) {
            return true;
        }
        float manaCost = this.getManaCost(cost, useAffinity);
        return Float.isFinite(manaCost) && manaCost <= this.getMana();
    }

    public boolean spendMana(float cost) {
        return this.spendMana(cost, true);
    }

    public boolean spendMana(float cost, boolean useAffinity) {
        boolean affordable = this.canSpendMana(cost, useAffinity);
        if (!affordable) {
            if (TrinketsConfig.SERVER.MAGIC.mana_enabled && !this.isCreativePlayer() && Float.isFinite(cost) && (cost > 0F)) {
                StringUtils.sendStatusMessageToPlayer(this.getEntity(), "No MP", true);
            }
            return false;
        }
        if (TrinketsConfig.SERVER.MAGIC.mana_enabled && !this.isCreativePlayer() && (cost > 0F)) {
            this.setMana(this.mana - this.getManaCost(cost, useAffinity));
            this.setManaRegenTimeout();
        }
        return true;
    }

    public float getMaxMana() {
        IAttributeInstance maxMana = this.getEntity().getEntityAttribute(MagicAttributes.MAX_MANA);
        if (maxMana != null) {
            return Math.max((float) maxMana.getAttributeValue(), 0);
        } else {
            return this.manaConfig.default_max_mana;
        }
    }

    public double getBonusMana() {
        return this.bonusMana;
    }

    public boolean needMana() {
        return this.getMana() < this.getMaxMana();
    }

    public void setBonusMana(double bonus) {
        if (bonus < 0) {
            this.bonusMana = 0;
        } else {
            this.bonusMana = bonus;
        }
        if (this.bonusMana > this.manaConfig.bonus_max) {
            this.bonusMana = this.manaConfig.bonus_max;
        }
        this.sendInformationToPlayer(this.getEntity());
    }

    public void setManaRegenTimeout() {
        this.setManaRegenTimeout(this.manaConfig.mana_regen_timeout);
    }

    public void setManaRegenTimeout(int timeout) {
        this.manaRegenTimeout = timeout;
    }

    public double getManaRegenTimeout() {
        return this.manaRegenTimeout;
    }

    /** Legacy whole-percentage-point view (100 = normal); the attribute uses 1.0 = normal. */
    public int getMagicAffinity() {
        IAttributeInstance affinity = this.getEntity().getEntityAttribute(MagicAttributes.affinity);
        return affinity == null ? 0 : (int) (affinity.getAttributeValue() * 100D);
    }

    @Override
    public void onJoinWorld() {
        if (EntityHelper.isServerWorld(this.getEntity())) {
            this.sendInformationToPlayer(this.getEntity());
        }
    }

    @Override
    public void onLogin() {
    }

    @Override
    public void onLogoff() {
    }

    @Override
    public void onChangedDimension(int from, int to) {

    }

    public void sendInformationToPlayer() {
        if (EntityHelper.isServerWorld(this.getEntity())) {
            this.sendInformationToPlayer(this.getEntity(), this.saveToNBT(new NBTTagCompound()));
        }
    }

    public void sendInformationToPlayer(EntityLivingBase receiver) {
        if (EntityHelper.isServerWorld(this.getEntity())) {
            this.sendInformationToPlayer(receiver, this.saveToNBT(new NBTTagCompound()));
        }
    }

    public void sendInformationToPlayer(EntityLivingBase receiver, NBTTagCompound tag) {
        if (EntityHelper.isServerWorld(this.getEntity()) && (receiver instanceof EntityPlayerMP)) {
            NetworkHandler.sendTo(new SyncManaStatsPacket(this.getEntity(), tag), (EntityPlayerMP) receiver);
        }
    }

    public void sendInformationToTracking(NBTTagCompound tag) {
        EntityHelper.onServerWorld(this.getEntity(), (entity, world) -> {
            if (world instanceof WorldServer) {
                final WorldServer w = (WorldServer) world;
                NetworkHandler.sendToClients(w, entity
                        .getPosition(), new SyncManaStatsPacket(entity, tag));
            }
        });
    }

    public void syncManaCostToHud(float cost) {
        this.syncManaCostToHud(cost, false);
    }

    public void syncManaCostToHud(float cost, boolean flashing) {
        this.syncManaCostToHud(cost, flashing, true);
    }

    public void syncManaCostToHud(float cost, boolean flashing, boolean useAffinity) {
        if ((this.getEntity() instanceof EntityPlayer) && EntityHelper.isServerWorld(this.getEntity())) {
            final float roundedCost = Math.round(cost * 1000.0F) / 1000.0F;
            flashing = roundedCost > 0F && flashing;
            // Renew active previews before the client's twenty-tick stale timeout.
            if (Float.compare(this.lastSyncedManaCost, roundedCost) != 0
                    || this.lastSyncedManaCostFlashing != flashing
                    || this.lastSyncedManaCostAffinity != useAffinity
                    || (roundedCost > 0F && this.getEntity().ticksExisted - this.lastSyncedManaCostTick >= 10)) {
                this.lastSyncedManaCost = roundedCost;
                this.lastSyncedManaCostTick = this.getEntity().ticksExisted;
                this.lastSyncedManaCostFlashing = flashing;
                this.lastSyncedManaCostAffinity = useAffinity;
                NetworkHandler.sendTo(new SyncManaCostToHudPacket(roundedCost, flashing, useAffinity), (EntityPlayerMP) this.getEntity());
            }
        }
    }

    @Override
    public void copyFrom(@Nonnull MagicStats stats, boolean wasDeath, boolean keepInv) {
        this.bonusMana = stats.bonusMana;
        this.mana = stats.mana;
        this.refillOnUpdate = wasDeath && !keepInv;
        this.sync = true;
    }

    @Override
    public NBTTagCompound saveToNBT(@Nonnull NBTTagCompound tag) {
        tag.setBoolean("refillMana", this.refillOnUpdate);
        tag.setFloat("mana", this.getMana());
        tag.setDouble("bonus_mana", this.getBonusMana());
        return tag;
    }

    @Override
    public void loadFromNBT(@Nonnull NBTTagCompound tag) {
        this.refillOnUpdate = NBTHelper.getBoolean(tag, "refillMana", false);
        if (tag.hasKey("mana")) {
            this.mana = tag.getFloat("mana");
        }
        if (tag.hasKey("bonus_mana")) {
            this.bonusMana = tag.getDouble("bonus_mana");
        }
    }

}
