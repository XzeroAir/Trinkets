package xzeroair.trinkets.traits.abilities;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.ArrowNockEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.magic.MagicStats;
import xzeroair.trinkets.enums.BowScalingMode;
import xzeroair.trinkets.traits.abilities.interfaces.IAttackAbility;
import xzeroair.trinkets.traits.abilities.interfaces.IBowAbility;
import xzeroair.trinkets.traits.abilities.interfaces.ITickableAbility;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.TrinketsRegistryNames;
import xzeroair.trinkets.util.config.ConfigHelper;
import xzeroair.trinkets.util.config.abilities.ConfigAbilitySkilledArcher;
import xzeroair.trinkets.util.helpers.DebugHelper;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.helpers.NBTHelper;
import xzeroair.trinkets.util.helpers.TranslationHelper;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

public class AbilitySkilledArcher extends Ability implements ITickableAbility, IBowAbility, IAttackAbility {

    private static final String BLACKLISTED_BOW = "xatSkilledArcherBlacklisted";

    protected TreeMap<String, ConfigHelper.ConfigEquipmentObject> BowWeights = new TreeMap<>();
    protected String[] bowBlacklist;
    protected String[] blacklistSource;
    protected ConfigHelper.ConfigObject[] blacklistCache;
    protected boolean configCached;
    protected ItemStack releasedBow = ItemStack.EMPTY;
    protected int releasedTick = -1;
    protected boolean bowBlacklisted;

    protected ConfigAbilitySkilledArcher CONFIG;

    private final int MAX_SHOT_WINDOW = 10;
    protected boolean drawnBow = false;
    protected boolean drawingBow = false;
    protected boolean released = false;
    protected boolean hitPending = false;
    protected boolean crit = false;
    protected boolean usedMana = false;
    protected boolean usedFullCost = false;
    protected boolean isSneaking = false;

    protected int waitTicks, defaultDrawTime;
    protected float drawWeight, defaultDrawWeight, damageMultiplier;

    public AbilitySkilledArcher() {
        this(TrinketsConfig.SERVER.ABILITIES.SKILLED_ARCHER);
    }

    public AbilitySkilledArcher(ConfigAbilitySkilledArcher config) {
        super(TrinketsRegistryNames.ModAbilities.SKILLED_ARCHER);
        this.CONFIG = config;
        this.setAbilityEnabled(config.ENABLED);
        this.defaultDrawWeight = config.DEFAULT_WEIGHT;
        this.defaultDrawTime = config.CHARGE_SHOT_TIME;
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected String addCustomDescriptionTags(TranslationHelper helper, String key, int rendMod, int renderID, int compatID) {
        return super.addCustomDescriptionTags(helper, key, rendMod, renderID, compatID);
    }

    private float getChargeCurve(int ticks) {
        float charge = ticks / (float) this.defaultDrawTime;
        charge = (charge * charge + charge * 2.0F) / 3.0F;
        if (charge > 1F) {
            charge = 1F;
        }
        return charge;
    }

    @Override
    public void tickAbility(EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer)) {
            return;
        }

        if (entity.isSneaking()) {
            if (!this.isSneaking) {
                this.isSneaking = true;
            }
        } else {
            if (this.isSneaking) {
                final MagicStats magic = Capabilities.getMagicStats(entity);
                if (magic != null) {
                    magic.syncManaCostToHud(0);
                }
                this.isSneaking = false;
            }
        }
        if (this.hitPending) {
            this.waitTicks++;
            if (this.waitTicks > this.MAX_SHOT_WINDOW) {
                this.hitPending = false;
                this.reset();
            }
        }
    }

    @Override
    public void knockArrow(ArrowNockEvent event) {
        ItemStack stack = event.getBow();
        this.drawingBow = !this.isBowBlacklisted(stack);
        this.drawnBow = false;
        if (!this.drawingBow) {
            Capabilities.getMagicStats(event.getEntityPlayer(), magic -> magic.syncManaCostToHud(0));
        }
        DebugHelper.info(() -> "[SkilledArcher/Nock] entity=" + event.getEntityPlayer().getName()
                + ", bow=" + stack.getItem().getRegistryName() + ", blacklisted=" + !this.drawingBow);
    }

    @Override
    public int onItemUseTick(EntityLivingBase entity, ItemStack stack, int duration) {
        if (!this.drawingBow) {
            return duration;
        }

        float charge = this.getChargeCurve(72000 - duration);

        if (this.isSneaking) {
            final float ManaCost = this.CONFIG.CHARGE_SHOT_COST;
            final MagicStats magic = Capabilities.getMagicStats(entity);
            if (magic != null) {
                final float Cost = Math.max(ManaCost * (charge * 10), 0);
                DebugHelper.info(() -> "[SkilledArcher/UseTick] entity=" + entity.getName() + ", duration=" + duration
                        + ", ticksUsed=" + (72000 - duration) + ", chargeCurve=" + charge + ", baseCost=" + ManaCost
                        + ", hudCost=" + Cost + ", mana=" + magic.getMana() + ", sneaking=" + this.isSneaking + ", remote=" + EntityHelper.isClientWorld(entity));
                magic.syncManaCostToHud(Cost, charge >= 1F, this.CONFIG.USE_AFFINITY);
            }
        }
        if (charge >= 1F) {
            if (!this.drawnBow) {
                this.drawnBow = true;
                if (entity instanceof EntityPlayer) {
                    EntityHelper.onClientWorld((EntityPlayer) entity, (player, world) -> world.playSound(player, player.getPosition(), SoundEvents.EVOCATION_ILLAGER_CAST_SPELL, SoundCategory.PLAYERS, 0.3F, 0.5F));
                }
            }
        } else {
            if (entity instanceof EntityPlayer) {
                EntityHelper.onClientWorld((EntityPlayer) entity, (player, world) -> world.playSound(player, player.getPosition(), SoundEvents.BLOCK_NOTE_GUITAR, SoundCategory.PLAYERS, 0.1F, charge + 0.5F));
            }
        }
        return duration;

    }

    @Override
    public void onItemUseStop(EntityLivingBase entity, ItemStack stack, int duration) {
        this.drawingBow = false;
        this.drawnBow = false;
        Capabilities.getMagicStats(entity, magic -> magic.syncManaCostToHud(0));
    }

    @Override
    public void looseArrow(@Nonnull ArrowLooseEvent event) {
        EntityPlayer player = event.getEntityPlayer();
        this.releasedBow = event.getBow().copy();
        this.releasedTick = player.ticksExisted;
        this.bowBlacklisted = this.isBowBlacklisted(event.getBow());
        if (this.bowBlacklisted) {
            this.reset();
            DebugHelper.info(() -> "[SkilledArcher/LooseArrow-Skipped] entity=" + player.getName()
                    + ", bow=" + event.getBow().getItem().getRegistryName() + ", blacklisted=true");
            return;
        }
        float pounds = this.getBowWeight(event.getBow());
        if (pounds <= 0) {
            DebugHelper.info(() -> "[SkilledArcher/LooseArrow-Skipped] entity=" + player.getName()
                    + ", bow=" + event.getBow().getItem().getRegistryName()
                    + ", blacklisted=false, bowWeight=" + pounds);
            return;
        }
        int chargeTicks = event.getCharge();
        float charge = this.getChargeCurve(chargeTicks);
        DebugHelper.info(() -> "[SkilledArcher/LooseArrow-Pre] entity=" + player.getName() + ", eventCharge=" + chargeTicks
                + ", releaseChargeCurve=" + charge + ", bowWeight=" + pounds + ", sneaking=" + player.isSneaking() + ", remote=" + EntityHelper.isClientWorld(player));
        this.drawWeight = pounds * charge;
        this.crit = charge >= 1F;

        float scale = this.CONFIG.CHARGE_SHOT_DAMAGE_MULTI;
        if (!this.released) {
            boolean sneaking = player.isSneaking();
            if (sneaking) {
                float manaCost = this.CONFIG.CHARGE_SHOT_COST * charge * 10F;
                if (manaCost > 0F) {
                    MagicStats magic = Capabilities.getMagicStats(player);
                    if (magic != null) {
                        magic.syncManaCostToHud(0);
                        float mana = magic.getMana();
                        float ratio = magic.canSpendMana(manaCost, this.CONFIG.USE_AFFINITY) ? 1F : Math.min(1F, mana / magic.getManaCost(manaCost, this.CONFIG.USE_AFFINITY));
                        float partialCost = manaCost * ratio;
                        // Keep rounding the partial base cost from making it unaffordable.
                        float manaSpent = partialCost > 0F && magic.getManaCost(partialCost, this.CONFIG.USE_AFFINITY) > mana ? Math.nextDown(partialCost) : partialCost;
                        DebugHelper.info(() -> "[SkilledArcher/LooseArrow-Mana] entity=" + player.getName() + ", eventCharge=" + chargeTicks
                                + ", manaCost=" + manaCost + ", manaBefore=" + mana + ", ratio=" + ratio + ", manaSpent=" + manaSpent
                                + ", releaseCharge=" + charge + ", drawWeight=" + this.drawWeight + ", crit=" + this.crit + ", remote=" + EntityHelper.isClientWorld(player));

                        /* Base bonus from mana usage */
                        scale += ratio;

                        boolean spent = magic.spendMana(manaSpent, this.CONFIG.USE_AFFINITY);
                        DebugHelper.info(() -> "[SkilledArcher/LooseArrow-Spend] entity=" + player.getName() + ", spent=" + spent
                                + ", manaAfter=" + magic.getMana() + ", usedFullCost=" + (ratio >= 1F));
                        if (spent) {
                            this.usedMana = true;
                            this.usedFullCost = ratio >= 1F;
                        }

                        /* Extra bonus for full mana charge */
                        if (this.usedFullCost) {
                            scale += this.CONFIG.CHARGE_SHOT_MANA_DAMAGE_MULTI;
                        }
                    }
                }
            }
            if (scale < this.CONFIG.CHARGE_SHOT_MIN_DAMAGE_MULTI) {
                scale = this.CONFIG.CHARGE_SHOT_MIN_DAMAGE_MULTI;
            }
            this.damageMultiplier = scale;
            this.hitPending = true;
            this.waitTicks = 0;
            this.released = true;
        }
    }

    protected boolean isBowBlacklisted(@Nonnull ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        String[] blacklist = this.configCached ? this.bowBlacklist : this.CONFIG.BOW_BLACKLIST;
        if (!Arrays.equals(blacklist, this.blacklistSource)) {
            this.blacklistSource = blacklist.clone();
            this.blacklistCache = new ConfigHelper.ConfigObject[blacklist.length];
            for (int i = 0; i < blacklist.length; i++) {
                this.blacklistCache[i] = new ConfigHelper.ConfigObject(blacklist[i]);
            }
        }
        for (ConfigHelper.ConfigObject entry : this.blacklistCache) {
            if (entry.doesItemMatchEntry(stack)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void arrowSpawned(EntityArrow arrow) {
        if (!(arrow.shootingEntity instanceof EntityLivingBase) || arrow.getEntityData().hasKey(BLACKLISTED_BOW)) {
            return;
        }
        EntityLivingBase shooter = (EntityLivingBase) arrow.shootingEntity;
        // Capture the firing bow, not whatever the shooter holds when this arrow lands.
        ItemStack bow = this.releasedTick == shooter.ticksExisted ? this.releasedBow : shooter.getActiveItemStack();
        boolean blacklisted = this.isBowBlacklisted(bow);
        arrow.getEntityData().setBoolean(BLACKLISTED_BOW, blacklisted);
        DebugHelper.info(() -> "[SkilledArcher/ArrowSpawn] entity=" + shooter.getName()
                + ", arrow=" + arrow.getEntityId() + ", bow=" + (bow.isEmpty() ? "unknown" : bow.getItem()
                .getRegistryName())
                + ", blacklisted=" + blacklisted);
    }

    public float getBowWeight(@Nonnull ItemStack stack) {
        if (this.isBowBlacklisted(stack)) {
            return 0F;
        }
        if (!stack.isEmpty()) {
            Item item = stack.getItem();
            if (!(item instanceof ItemArmor)) {
                String regName = item.getRegistryName().toString();
                String itemType = ConfigHelper.ConfigEquipmentObject.getItemType(stack);
                if (!itemType.isEmpty()) {
                    final String ItemMaterial = ConfigHelper.ConfigEquipmentObject.getItemMaterial(stack).toLowerCase();

                    String[] mS = new String[]{
                            regName,
                            "ObjectMaterial:" + ItemMaterial + ":" + "hand" + ":" + itemType,
                            "ObjectMaterial:" + ItemMaterial + ":" + "hand" + ":" + "tool",
                            "ObjectMaterial:" + ItemMaterial + ":" + itemType,
                            "ObjectMaterial:" + ItemMaterial + ":" + "tool",
                            "ObjectMaterial:" + ItemMaterial + ":" + "hand",
                            "ObjectMaterial:" + ItemMaterial
                    };
                    Map<String, ConfigHelper.ConfigEquipmentObject> weights = this.configCached ? this.BowWeights : ConfigHelper.TrinketConfigStorage.BowWeights;
                    final ConfigHelper.ConfigEquipmentObject main = ConfigHelper.TrinketConfigStorage.getListEntry(weights, (k, v) -> v.doesItemMatchEntry(stack), mS);
                    if (main != null) {
                        float wt = (float) main.getEquipmentWeight();
                        if (wt <= 1F) {
                            return this.defaultDrawWeight;
                        } else {
                            return wt;
                        }
                    } else {
                        return 0F;
                    }
                }
            }
        }
        return this.defaultDrawWeight;
    }

    @Override
    public void arrowImpact(@Nonnull ProjectileImpactEvent.Arrow event) {
        EntityArrow arrow = event.getArrow();
        if (this.bowBlacklisted || arrow.getEntityData().getBoolean(BLACKLISTED_BOW)) {
            DebugHelper.info(() -> "[SkilledArcher/Impact-Skipped] arrow=" + arrow.getEntityId()
                    + ", releaseBlacklisted=" + this.bowBlacklisted
                    + ", projectileBlacklisted=" + arrow.getEntityData().getBoolean(BLACKLISTED_BOW));
            return;
        }
        RayTraceResult result = event.getRayTraceResult();
        if (result != null && result.typeOfHit.equals(RayTraceResult.Type.BLOCK)) {
            if (this.drawWeight > 0 && this.crit && this.usedFullCost && this.CONFIG.CHARGE_SHOT_EXPLODES) {
                float strength = this.getExplosionStrength(this.drawWeight);
                arrow.world.createExplosion(arrow, arrow.posX, arrow.posY, arrow.posZ, strength, false);
            }
            this.reset();
        }
    }

    @Override
    public float hurtEntity(EntityLivingBase target, @Nonnull DamageSource source, float dmg) {
        if (!(source.getImmediateSource() instanceof EntityArrow)) {
            return dmg;
        }
        EntityArrow arrow = (EntityArrow) source.getImmediateSource();
        if (this.bowBlacklisted || arrow.getEntityData().getBoolean(BLACKLISTED_BOW)) {
            DebugHelper.info(() -> "[SkilledArcher/Damage-Skipped] arrow=" + arrow.getEntityId()
                    + ", releaseBlacklisted=" + this.bowBlacklisted
                    + ", projectileBlacklisted=" + arrow.getEntityData()
                    .getBoolean(BLACKLISTED_BOW) + ", damage=" + dmg);
            return dmg;
        }

        float weight = this.drawWeight;
        float drawScale = this.getDamageScale(this.drawWeight);
        float shotMultiplier = Math.max(this.damageMultiplier, this.CONFIG.CHARGE_SHOT_MIN_DAMAGE_MULTI);
        float finalMultiplier = drawScale * shotMultiplier;
        float scaledDamage = dmg * finalMultiplier;
        DebugHelper.info(() -> "[SkilledArcher/Damage] attacker=" + (source.getTrueSource() != null ? source.getTrueSource()
                .getName() : "unknown")
                + ", target=" + target.getName() + ", baseDamage=" + dmg + ", drawWeight=" + this.drawWeight
                + ", drawScale=" + drawScale + ", shotMultiplier=" + shotMultiplier + ", finalMultiplier=" + finalMultiplier
                + ", finalDamage=" + scaledDamage + ", crit=" + this.crit + ", usedMana=" + this.usedMana + ", usedFullCost=" + this.usedFullCost);

        if (scaledDamage > 0 && this.crit && this.usedFullCost && this.CONFIG.CHARGE_SHOT_EXPLODES) {
            float strength = this.getExplosionStrength(weight);
            arrow.world.createExplosion(arrow, arrow.posX, arrow.posY, arrow.posZ, strength, false);
        }
        this.reset();
        return scaledDamage;
    }

    private float getWeightFactor(float drawWeight) {
        if (this.defaultDrawWeight <= 0F) {
            return 0F;
        }
        return drawWeight / this.defaultDrawWeight;
    }

    public int getScaledDrawTime(float drawWeight) {
        float factor = this.getWeightFactor(drawWeight);
        return Math.max(5, (int) (this.defaultDrawTime * factor));
    }

    public float getVelocityScale(float drawWeight) {

        float factor = this.getWeightFactor(drawWeight);

        switch (this.getScalingMode()) {

            case LINEAR:
                return factor;
            case SOFT:
                return (float) Math.pow(factor, 0.75);
            case KINETIC:
            default:
                return (float) Math.sqrt(factor);
        }
    }

    public float getDamageScale(float drawWeight) {
        float factor = this.getWeightFactor(drawWeight);
        float scale;
        switch (this.getScalingMode()) {
            case LINEAR:
                scale = factor;
                break;
            case SOFT:
                scale = (float) Math.pow(factor, 0.75);
                break;
            case KINETIC:
            default:
                /* kinetic energy ~ velocity^2 */
                float velocity = (float) Math.sqrt(factor);
                scale = velocity * velocity;
                break;
        }
        return Math.max(scale, this.CONFIG.CHARGE_SHOT_MIN_DAMAGE_MULTI);
    }

    public float getExplosionStrength(float drawWeight) {
        float factor = this.getWeightFactor(drawWeight);
        float base = 1.5F;
        float maxBonus = 2.0F;
        return base + factor * maxBonus;
    }

    public float applyArrowDamage(float baseDamage, float drawWeight) {
        float damageScale = this.getDamageScale(drawWeight);
        return baseDamage * damageScale;
    }

    public float getFinalDamageMultiplier(float drawWeight, float shotMultiplier) {
        return this.getDamageScale(drawWeight) * Math.max(shotMultiplier, this.CONFIG.CHARGE_SHOT_MIN_DAMAGE_MULTI);
    }

    public BowScalingMode getScalingMode() {
        return this.CONFIG.SCALING_MODE;
    }

    private void reset() {
        // Keep the released bow's blacklist result through hits and timeouts; only a new release replaces it.
        this.waitTicks = 0;
        this.drawWeight = 0F;
        this.damageMultiplier = 0F;
        this.drawnBow = false;
        this.drawingBow = false;
        this.released = false;
        this.hitPending = false;
        this.crit = false;
        this.usedMana = false;
        this.usedFullCost = false;
    }

    @Override
    public void onAbilityRemoved(EntityLivingBase entity) {
        Capabilities.getMagicStats(entity, magic -> magic.syncManaCostToHud(0));
        this.reset();
        this.releasedBow = ItemStack.EMPTY;
        this.releasedTick = -1;
        this.bowBlacklisted = false;
    }


    @Nullable
    @Override
    public NBTTagCompound sendAbilityData() {
        NBTTagCompound tag = this.generateConfigTag(ConfigHelper.TrinketConfigStorage.BowWeights);
        if (tag == null) {
            tag = new NBTTagCompound();
        }
        tag.setFloat("defaultDrawWeight", this.defaultDrawWeight);
        tag.setInteger("defaultDrawTime", this.defaultDrawTime);
        NBTTagList blacklist = new NBTTagList();
        for (String entry : this.CONFIG.BOW_BLACKLIST) {
            blacklist.appendTag(new NBTTagString(entry));
        }
        tag.setTag("BowBlacklist", blacklist);
        return tag;
    }

    protected NBTTagCompound generateConfigTag(LinkedHashMap<String, ConfigHelper.ConfigEquipmentObject> collection) {
        if (collection != null && !collection.isEmpty()) {
            NBTTagCompound tag = new NBTTagCompound();
            int index = 0;
            for (Map.Entry<String, ConfigHelper.ConfigEquipmentObject> e : collection.entrySet()) {
                NBTTagCompound config = new NBTTagCompound();
                config.setString("key", e.getKey());
                config.setString("config", e.getValue().getOriginalEntry());
                tag.setTag(index + "", config);
                index++;
            }
            return tag;
        }
        return null;
    }

    @Override
    public void loadDataCache(NBTTagCompound tag) {
        if (!this.BowWeights.isEmpty()) {
            this.BowWeights.clear();
        }
        NBTHelper.hasFloat(tag, "defaultDrawWeight", (value) -> this.defaultDrawWeight = value);
        NBTHelper.hasInteger(tag, "defaultDrawTime", (value) -> this.defaultDrawTime = value);
        this.configCached = tag != null;
        NBTTagList blacklist = tag == null ? new NBTTagList() : tag.getTagList("BowBlacklist", 8);
        this.bowBlacklist = new String[blacklist.tagCount()];
        for (int i = 0; i < blacklist.tagCount(); i++) {
            this.bowBlacklist[i] = blacklist.getStringTagAt(i);
        }
        int index = 0;
        if (tag != null && !tag.isEmpty()) {
            for (int i = 0; i < tag.getSize(); i++) {
                NBTTagCompound Bows = tag.getCompoundTag(i + "");
                if (!Bows.isEmpty()) {
                    if (Bows.hasKey("config")) {
                        String key = Bows.hasKey("key") ? Bows.getString("key") : "" + index++;
                        this.BowWeights.put(key, new ConfigHelper.ConfigEquipmentObject(Bows.getString("config")));
                    }
                }
            }
        }
    }
}
