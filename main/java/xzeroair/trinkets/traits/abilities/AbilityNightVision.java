package xzeroair.trinkets.traits.abilities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.api.TrinketHelper;
import xzeroair.trinkets.api.TrinketHelper.SlotInformation;
import xzeroair.trinkets.api.TrinketHelper.SlotInformation.ItemHandlerType;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.magic.MagicStats;
import xzeroair.trinkets.client.keybinds.ModKeyBindings;
import xzeroair.trinkets.init.ModItems;
import xzeroair.trinkets.traits.AbilityHandler.AbilityHolder;
import xzeroair.trinkets.traits.abilities.interfaces.IKeyBindInterface;
import xzeroair.trinkets.traits.abilities.interfaces.ITickableAbility;
import xzeroair.trinkets.traits.abilities.interfaces.IToggleAbility;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.TrinketsRegistryNames;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityNightVision;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.helpers.TranslationHelper;

import javax.annotation.Nonnull;

public class AbilityNightVision extends Ability implements ITickableAbility, IToggleAbility, IKeyBindInterface {

    protected final ConfigAbilityNightVision CONFIG;

    protected boolean toggled;
    protected boolean selfAdded;
    protected int mode;

    public AbilityNightVision() {
        this(TrinketsConfig.SERVER.ABILITIES.NIGHT_VISION);
    }

    public AbilityNightVision(ConfigAbilityNightVision config) {
        super(TrinketsRegistryNames.ModAbilities.NIGHT_VISION);
        this.CONFIG = config;
        this.setAbilityEnabled(config.ENABLED);
        this.toggled = true;
        this.selfAdded = false;
        this.mode = -1;
    }

    @Override
    public boolean shouldReplaceAbility(String source, SlotInformation info, AbilityHolder current) {
        final ItemHandlerType incomingType = info.getHandlerType();
        final ItemHandlerType currentType = current.getInfo().getHandlerType();
        final boolean sameProvider = incomingType == currentType && info.getSlot() == current.getInfo()
                .getSlot() && source.equals(current.getSourceID());
        // Keep race precedence and same-provider variant changes independent of cost.
        if (sameProvider || incomingType == ItemHandlerType.RACE || currentType == ItemHandlerType.RACE) {
            return super.shouldReplaceAbility(source, info, current);
        }
        if (current.getAbility() instanceof AbilityNightVision) {
            final float incomingCost = Math.max(0F, this.CONFIG.COST);
            final float currentCost = Math.max(0F, ((AbilityNightVision) current.getAbility()).CONFIG.COST);
            if (incomingCost != currentCost) {
                return incomingCost < currentCost;
            }
        }
        return super.shouldReplaceAbility(source, info, current);
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected String addCustomDescriptionTags(@Nonnull TranslationHelper helper, String key, int rendMod, int renderID, int compatID) {
        final TranslationHelper.KeyEntry keybind1 = new TranslationHelper.KeyBindEntry("denvkb", ModKeyBindings.DRAGONS_EYE_ABILITY.getDisplayName());
        return helper.formatAddVariables(key, renderID, keybind1);
    }

    @Override
    public void tickAbility(@Nonnull EntityLivingBase entity) {
        final World world = entity.getEntityWorld();
        if (world == null) {
            return;
        }
        final boolean ownedEffect = this.selfAdded;
        boolean potActive = entity.isPotionActive(MobEffects.NIGHT_VISION);
        boolean blindness = entity.isPotionActive(MobEffects.BLINDNESS);
        boolean isClient = EntityHelper.isClientWorld(world);

        if (EntityHelper.isServerWorld(world) && !potActive) {
            this.selfAdded = false;
        }
        if (this.isAbilityToggled() && !blindness) {
            if (EntityHelper.isServerWorld(world)) {
                ConfigAbilityNightVision config = this.CONFIG;
                if ((this.CONFIG != TrinketsConfig.SERVER.ITEMS.GLOW_RING.ABILITIES.NIGHT_VISION) && TrinketHelper.AccessoryCheck(entity, ModItems.trinkets.TrinketGlowRing)) {
                    ConfigAbilityNightVision glow = TrinketsConfig.SERVER.ITEMS.GLOW_RING.ABILITIES.NIGHT_VISION;
                    MagicStats magic = Capabilities.getMagicStats(entity);
                    if (magic != null ? magic.getManaCost(glow.COST, glow.USE_AFFINITY) < magic.getManaCost(config.COST, config.USE_AFFINITY) : glow.COST < config.COST) {
                        config = glow;
                    }
                }
                final ConfigAbilityNightVision active = config;
                final float cost = active.COST;
                if (cost <= 0F) {
                    if (!potActive || (this.selfAdded && (entity.ticksExisted % (20 * 10)) == 0)) {
                        entity.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 800, 0, false, false));
                        this.selfAdded = true;
                    }
                } else if (!potActive) {
                    if (Capabilities.getMagicStats(entity, false, (magic, rtn) -> magic.spendMana(cost, active.USE_AFFINITY))) {
                        entity.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 800, 0, false, false));
                        this.selfAdded = true;
                    } else {
                        this.toggleAbility(false);
                    }
                } else if (this.selfAdded && (entity.ticksExisted % 20) == 0) {
                    if (Capabilities.getMagicStats(entity, false, (magic, rtn) -> magic.spendMana(cost, active.USE_AFFINITY))) {
                        entity.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, 800, 0, false, false));
                    } else {
                        this.toggleAbility(false);
                    }
                }
            }
            if (isClient && entity.isPotionActive(MobEffects.NIGHT_VISION)) {
                entity.getActivePotionEffect(MobEffects.NIGHT_VISION).setPotionDurationMax(true);
            }
        } else if (potActive && this.selfAdded) {
            entity.removePotionEffect(MobEffects.NIGHT_VISION);
            this.selfAdded = false;
        }
        if (EntityHelper.isServerWorld(world) && ownedEffect != this.selfAdded) {
            this.setChanged(true);
        }
    }

    @Override
    public void onAbilityRemoved(@Nonnull EntityLivingBase entity) {
        if (this.selfAdded && entity.isPotionActive(MobEffects.NIGHT_VISION)) {
            entity.removePotionEffect(MobEffects.NIGHT_VISION);
        }
        this.selfAdded = false;
    }

    @Override
    public boolean isAbilityToggled() {
        return this.toggled;
    }

    @Override
    public int getToggleMode() {
        return this.mode;
    }

    @Override
    public IToggleAbility toggleAbility(boolean enabled) {
        if (this.toggled != enabled) {
            this.toggled = enabled;
            this.setChanged(true);
        }
        return this;
    }

    @Override
    public IToggleAbility toggleAbility(int value) {
        if (this.mode != value) {
            this.mode = value;
            this.setChanged(true);
        }
        return this.toggleAbility(value > 0);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getKey() {
        return ModKeyBindings.DRAGONS_EYE_ABILITY.getDisplayName();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getAuxKey() {
        return ModKeyBindings.AUX_KEY.getDisplayName();
    }

    @Override
    public boolean onKeyPress(@Nonnull Entity entity, boolean Aux) {
        if (EntityHelper.isServerWorld(entity)) {
            this.toggleAbility(!this.isAbilityToggled());
        }
        return true;
    }

    @Override
    public NBTTagCompound saveStorage(@Nonnull NBTTagCompound compound) {
        compound.setBoolean("isEnabled", this.isAbilityToggled());
        compound.setBoolean("selfAdded", this.selfAdded);
        return compound;
    }

    @Override
    public void loadStorage(@Nonnull NBTTagCompound compound) {
        if (compound.hasKey("isEnabled")) {
            this.toggled = compound.getBoolean("isEnabled");
        }
        // An unmarked effect may belong to a potion or another mod.
        this.selfAdded = compound.getBoolean("selfAdded");
    }

}
