package xzeroair.trinkets.races;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.*;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceResult.Type;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.capabilities.race.RaceCache;
import xzeroair.trinkets.client.races.IRenderRaceHandler;
import xzeroair.trinkets.client.races.RaceEmptyRenderer;
import xzeroair.trinkets.entity.EntityAlphaWolf;
import xzeroair.trinkets.enums.EnumRenderLocation;
import xzeroair.trinkets.init.Elements;
import xzeroair.trinkets.init.EntityRaces;
import xzeroair.trinkets.init.TrinketsDamageSource;
import xzeroair.trinkets.network.IncreasedReachPacket;
import xzeroair.trinkets.network.NetworkHandler;
import xzeroair.trinkets.traits.abilities.AbilityClimbing;
import xzeroair.trinkets.traits.abilities.AbilityElytraFlight;
import xzeroair.trinkets.traits.abilities.compat.survival.AbilityColdImmunity;
import xzeroair.trinkets.traits.abilities.compat.survival.AbilityHeatImmunity;
import xzeroair.trinkets.traits.abilities.compat.survival.AbilityParasitesImmunity;
import xzeroair.trinkets.traits.abilities.compat.survival.AbilityThirstImmunity;
import xzeroair.trinkets.traits.abilities.interfaces.IAbilityInterface;
import xzeroair.trinkets.traits.elements.Element;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.TrinketsRegistryNames;
import xzeroair.trinkets.util.compat.SurvivalCompat;
import xzeroair.trinkets.util.compat.SwimmingSizeCompat;
import xzeroair.trinkets.util.compat.aquaacrobatics.AquaAcrobaticsCompat;
import xzeroair.trinkets.util.compat.artemislib.SizeAttribute;
import xzeroair.trinkets.util.compat.ddd.DDDConfigHelper;
import xzeroair.trinkets.util.compat.lycanitesmobs.LycanitesCompat;
import xzeroair.trinkets.util.config.ConfigDefaultReusedConstants;
import xzeroair.trinkets.util.config.ConfigHelper;
import xzeroair.trinkets.util.config.compat.ConfigDDD;
import xzeroair.trinkets.util.config.compat.ConfigSurvivalCompat;
import xzeroair.trinkets.util.config.race.ConfigRaceEquipmentWeight;
import xzeroair.trinkets.util.config.race.RaceSizeConfig;
import xzeroair.trinkets.util.damage.DamageTypeConfigParser;
import xzeroair.trinkets.util.helpers.*;
import xzeroair.trinkets.util.interfaces.IDescriptionInterface;
import xzeroair.trinkets.util.rules.RaceAttributeRules;
import xzeroair.trinkets.util.rules.RuleEffects;
import xzeroair.trinkets.util.rules.RuleEntity;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;

public abstract class EntityRacePropertiesHandler implements IRaceHandler, IDescriptionInterface {

    protected static final float MIN_WIDTH = 0.252F;
    protected static final float MIN_HEIGHT = 0.45F;
    protected static final float MAX_SIZE = 5.4F;
    protected static final float SIZE_PRECISION = 1000.0F;
    protected static final float SERVER_EYE_HEIGHT_STEP = 0.25F;
    protected static final float CLIENT_EYE_HEIGHT_STEP = 0.05F;
    protected static double ALPHA_WOLF_CAMERA_SCALE = 1.25D;
    protected static int CRUSHING_INTERVAL = 20;
    protected static float CRUSHING_DAMAGE = 4F;
    protected static float CRUSHING_LEEWAY = 0.1F;
    protected static float LYCANITES_MOUNT_EYE_CLEARANCE = 0.1F;

    protected boolean firstUpdate;
    protected boolean firstTransformUpdate;
    protected RuleEffects.Active potionEffects = new RuleEffects.Active();
    protected boolean adjustCamera;
    protected boolean swimming;
    protected int crushingTicks;
    protected float sizeShortfall;
    private float previousClientCameraEyeHeight;
    private float clientCameraEyeHeight;
    private boolean hasClientCameraEyeHeight;

    private final EntityProperties properties;
    private final EntityLivingBase entity;

    protected int targetWidth = 100;
    protected int targetHeight = 100;

    protected RaceCache raceCache;
    protected int gender;

    protected boolean showTraits;
    protected boolean showPrimaryTraits;
    protected boolean showSecondaryTraits;
    protected int colorOption;
    protected int traitPrimaryColor;
    protected int traitSecondaryColor;
    protected int traitAuxColor;
    protected int traitVariant;
    protected int traitAuxVariant;

    protected float healthBeforeTransformation;
    protected float maxHealthBeforeTransformation;
    protected double transformationProgress;
    protected float swimmingSizeProgress;
    protected float previousSwimmingSizeProgress;

    @SideOnly(Side.CLIENT)
    protected IRenderRaceHandler RendererRace;

    protected Map<Integer, IAbilityInterface> raceAbilities;
    private int index = 0;
    protected Map<String, IAbilityInterface> activeAbilities;

    private final Map<String, List<ConfigHelper.ConfigEquipmentObject>> equipmentWeightEntries = new LinkedHashMap<>();
    private String[] equipmentWeightConfig;

    private int cachedConfigVersion = 1;
    private int cachedAttributeGender = -1;

    public EntityRacePropertiesHandler(@Nonnull EntityLivingBase e, EntityProperties parentProperties, @Nonnull RaceCache cache) {
        this.entity = e;
        this.properties = parentProperties;
        this.firstUpdate = true;
        this.firstTransformUpdate = true;
        this.raceCache = cache;
        this.transformationProgress = 0D;
        this.setGender(0);
        this.setColorOption(0);
        this.setPrimaryTraitColor(cache.getPrimaryColor());
        this.setSecondaryTraitColor(cache.getSecondaryColor());
        this.setTraitAuxColor(cache.getRace().getRaceInformation().getOptionalColor());
        this.setTargetHeight(cache.getRace().getRaceHeight());
        this.setTargetWidth(cache.getRace().getRaceWidth());
        this.setShowTraits(true);
        this.setTraitVariant(0);
        this.adjustCamera = TrinketsConfig.CLIENT.CAMERA_HEIGHT;
        this.raceAbilities = new TreeMap<>();
        this.activeAbilities = new TreeMap<>();
    }

    public EntityProperties getProperties() {
        return this.properties;
    }

    public String[] getAttributes() {
        return this.getElementAttributes();
    }

    public List<ConfigHelper.AttributeEntry> getResolvedAttributes() {
        return RaceAttributeRules.resolve(this.getAttributes(), this.getGender(), new RuleEntity(this.getEntity()) {
            @Override
            public Boolean test(String input, String name) {
                // Selection previews have their own handler, not the entity's active capability.
                if (input.equals("gender")) {
                    int gender = EntityRacePropertiesHandler.this.getGender();
                    return gender < 0 || gender > 2 ? null : name.equals(gender == 0 ? "Normal" : gender == 1 ? "Male" : "Female");
                }
                return super.test(input, name);
            }
        });
    }

    protected String[] getElementAttributes() {
        return this.getRace().getRaceInformation().getAttributes();
    }

    protected void rebuildAttributeCache() {
        final String[] definitions = this.getAttributes();
        this.getProperties().getRaceAttributeController().setTarget("race", definitions, this.gender, false);
        this.getProperties().getRaceAttributeController().setTarget("gender", definitions, this.gender, true);
        this.cachedConfigVersion = TrinketsConfig.getConfigVersion();
        this.cachedAttributeGender = this.gender;
        DebugHelper.info(() -> "[Race/AttributeTarget] side=" + (EntityHelper.isClientWorld(this.getEntity()) ? "client" : EntityHelper.isServerWorld(this.getEntity()) ? "server" : "missing")
                + " entity=" + this.getEntity().getEntityId() + " dimension=" + this.getEntity().dimension
                + " race=" + this.getRace()
                .getRegistryName() + " gender=" + this.gender + " configVersion=" + this.cachedConfigVersion);
    }

    protected void addAttributes(double progress) {
        if (this.cachedConfigVersion != TrinketsConfig.getConfigVersion() || this.cachedAttributeGender != this.gender) {
            this.rebuildAttributeCache();
        }
        this.getProperties().getRaceAttributeController().apply(progress);
    }

    protected void addNewAttributes() {
        double d = Math.round(this.TransformationProgress() * 1000D) / 1000D;
        this.addAttributes(d);
    }

    public EntityRace getRace() {
        return this.getRaceCache().getRace();
    }

    public RaceCache getRaceCache() {
        return this.raceCache;
    }

    /** Return null to keep the block's normal footstep sound. */
    @Nullable
    public SoundEvent getStepSound() {
        return null;
    }

    public void addAbility(@Nonnull IAbilityInterface ability) {
        if (ability.getRequiredElement() != null) {
            if (!this.getRaceCache().comparePrimaryElement(ability.getRequiredElement())) {
                return;
            }
        }
        String key = ability.getRegistryName().toString();
        if (!this.getActiveAbilities().containsKey(key)) {
            final int i = this.index;
            if (!this.getRaceAbilities().containsKey(i)) {
                this.activeAbilities.put(key, ability);
                this.raceAbilities.put(i, ability);
                this.index++;
            }
        }
    }

    @Nullable
    public IAbilityInterface getAbility(String ability) {
        return this.getProperties().getAbilityHandler().getAbility(ability);
    }

    public void removeAbility(String ability) {
        this.getProperties().getAbilityHandler().removeAbility(ability);
    }

    protected void addSurvivalAbilities(ConfigSurvivalCompat config) {
        this.addSurvivalAbilities(config, Elements.NEUTRAL);
    }

    protected void addSurvivalAbilities(ConfigSurvivalCompat config, Element element) {
        if (SurvivalCompat.isSurvivalModsActive()) {
            if (config.immuneToHeat) {
                this.addAbility((new AbilityHeatImmunity(config.immuneToHeat).setRequiredElement(element)));
            }
            if (config.immuneToCold) {
                this.addAbility((new AbilityColdImmunity(config.immuneToCold).setRequiredElement(element)));
            }
            if (config.immuneToThirst) {
                this.addAbility((new AbilityThirstImmunity(config.immuneToThirst).setRequiredElement(element)));
            }
            if (config.immuneToParasites) {
                this.addAbility((new AbilityParasitesImmunity(config.immuneToParasites).setRequiredElement(element)));
            }
        }
    }

    protected void addElementAbilities() {
        Element element = this.getRaceCache().getPrimaryElement();
        if (element == Elements.AIR) {
            this.addAirAbilities(element);
        } else if (element == Elements.DARK) {
            this.addDarkAbilities(element);
        } else if (element == Elements.EARTH) {
            this.addEarthAbilities(element);
        } else if (element == Elements.FIRE) {
            this.addFireAbilities(element);
        } else if (element == Elements.ICE) {
            this.addIceAbilities(element);
        } else if (element == Elements.LIGHT) {
            this.addLightAbilities(element);
        } else if (element == Elements.LIGHTNING) {
            this.addLightningAbilities(element);
        } else if (element == Elements.POISON) {
            this.addPoisonAbilities(element);
        } else if (element == Elements.VOID) {
            this.addVoidAbilities(element);
        } else if (element == Elements.WOOD) {
            this.addWoodAbilities(element);
        } else if (element == Elements.WATER) {
            this.addWaterAbilities(element);
        } else {
            this.addNeutralAbilities();
        }
    }

    protected void addAirAbilities(Element element) {
    }

    protected void addDarkAbilities(Element element) {
    }

    protected void addEarthAbilities(Element element) {
    }

    protected void addFireAbilities(Element element) {
    }

    protected void addIceAbilities(Element element) {
    }

    protected void addLightAbilities(Element element) {
    }

    protected void addLightningAbilities(Element element) {
    }

    protected void addPoisonAbilities(Element element) {
    }

    protected void addVoidAbilities(Element element) {
    }

    protected void addWoodAbilities(Element element) {
    }

    protected void addWaterAbilities(Element element) {
    }

    protected void addNeutralAbilities() {
    }

    protected String[] getElementEffectsToAdd() {
        return ConfigDefaultReusedConstants.EMPTY_STRING_ARRAY;
    }

    protected String[] getElementEffectsToRemove() {
        return ConfigDefaultReusedConstants.EMPTY_STRING_ARRAY;
    }

    protected String[] getElementDamageTypesToIgnore() {
        return ConfigDefaultReusedConstants.EMPTY_STRING_ARRAY;
    }

    public String[] getActiveEffectsToAdd() {
        return this.getElementEffectsToAdd();
    }

    public String[] getActiveEffectsToRemove() {
        return this.getElementEffectsToRemove();
    }

    @Override
    public boolean potionBeingApplied(PotionEffect effect) {
        return PotionHelper.isPotionEffect(this.getEntity(), effect, this.getActiveEffectsToRemove());
    }

    public String[] getActiveDamageTypesToIgnore() {
        return this.getElementDamageTypesToIgnore();
    }

    public boolean hasMatchingDamageRule(int stage, DamageSource source, float damage) {
        return DamageTypeConfigParser.parseDamageTypeConfig(stage, source, damage, this.getRaceCache()
                        .getPrimaryElement(), this.getActiveDamageTypesToIgnore())
                .getFirst() || (stage == 0 && DamageTypeConfigParser.hasNumericAttackRule(source, damage, this.getRaceCache()
                .getPrimaryElement(), this.getActiveDamageTypesToIgnore()));
    }

    /** Race-specific behavior after shared config rules; do not parse those configs again here. */
    public float applyHurtRules(DamageSource source, float damage) {
        return damage;
    }

    protected boolean isMountAllowed(Entity mount, boolean canMount, boolean canControlBoats, boolean mountWhitelist, String[] mountList) {
        if (EntityHelper.isCreative(this.getEntity())) {
            return true;
        }
        if (!canMount) {
            return false;
        }
        if (mountList.length > 0) {
            try {
                final ResourceLocation registryName = EntityRegistry.getEntry(mount.getClass()).getRegistryName();
                final List<String> configuredMounts = Arrays.asList(mountList);
                final boolean listed = configuredMounts.contains(registryName.getNamespace() + ":*") || configuredMounts.contains(registryName.toString());
                if (listed) {
                    return this.canControlBoat(mount, canControlBoats) && mountWhitelist;
                }
                if (!this.canControlBoat(mount, canControlBoats)) {
                    return false;
                }
            } catch (final Exception e) {
                e.printStackTrace();
            }
            return !mountWhitelist;
        }
        return this.canControlBoat(mount, canControlBoats);
    }

    private boolean canControlBoat(Entity mount, boolean canControlBoats) {
        if (canControlBoats || !(mount instanceof EntityBoat)) {
            return true;
        }
        final Entity controller = ((EntityBoat) mount).getControllingPassenger();
        return controller != null && controller != this.getEntity();
    }

    protected void checkMount() {
        if (EntityHelper.isServerWorld(this.getEntity()) && this.getEntity().isRiding()) {
            final Entity mount = this.getEntity().getRidingEntity();
            if (mount != null && !this.mountEntity(mount)) {
                this.getEntity().dismountRidingEntity();
            }
        }
    }

    public void setFirstUpdate() {
        this.setFirstUpdate(true);
    }

    public void setFirstUpdate(boolean firstUpdate) {
        this.firstUpdate = firstUpdate;
    }

    public Map<Integer, IAbilityInterface> getRaceAbilities() {
        if (this.raceAbilities == null) {
            this.raceAbilities = new TreeMap<>();
        }
        return this.raceAbilities;
    }

    protected Map<String, IAbilityInterface> getActiveAbilities() {
        if (this.activeAbilities == null) {
            this.activeAbilities = new TreeMap<>();
        }
        return this.activeAbilities;
    }

    private void registerActiveRaceAbilities() {
        if (!this.getActiveAbilities().isEmpty()) {
            for (IAbilityInterface ability : this.activeAbilities.values()) {
                this.getProperties()
                        .getAbilityHandler()
                        .registerRaceAbility(this.getEntity(), this.getRace().getRegistryName().toString(), ability);
            }
        }
    }

    /**
     * Initializes the internal race state after race data has loaded or a transformation has started.
     */
    public void initializeState() {
        this.firstTransformUpdate = true;
        this.healthBeforeTransformation = this.getEntity().getHealth();
        this.maxHealthBeforeTransformation = this.getEntity().getMaxHealth();
        this.index = 0;
        if (!this.getRaceAbilities().isEmpty()) {
            this.raceAbilities.clear();
        }
        if (!this.getActiveAbilities().isEmpty()) {
            this.activeAbilities.clear();
        }
        this.rebuildAttributeCache();
        this.registerRaceAbilities();
        this.registerActiveRaceAbilities();
        DebugHelper.info(() -> "[Race/Initialize] side=" + (EntityHelper.isClientWorld(this.getEntity()) ? "client" : EntityHelper.isServerWorld(this.getEntity()) ? "server" : "missing")
                + " entity=" + this.getEntity().getEntityId() + " dimension=" + this.getEntity().dimension
                + " race=" + this.getRace().getRegistryName() + " element=" + this.getRaceCache()
                .getPrimaryElement()
                .getName()
                + " abilities=" + this.getActiveAbilities().keySet());
    }

    public void onTransform() {
        this.startTransformation();
        this.transformationProgress = this.getDimensionTransformationProgress();
        this.initializeState();
    }

    /**
     * Use {@link #endTransformation()} instead
     */
    public void onTransformEnd() {
        this.potionEffects.remove(this.getEntity());
        this.endTransformation();
        SizeAttribute artemis = this.getArtemisAttributeSize();
        if (artemis != null) {
            artemis.removeModifiers();
        }
        if (EntityHelper.isServerWorld(this.getEntity())) {
            this.savedNBTData(this.getProperties().getTag());
        }
        if (!this.getActiveAbilities().isEmpty()) {
            this.activeAbilities.clear();
        }
        if (!this.getRaceAbilities().isEmpty()) {
            this.raceAbilities.clear();
        }
    }

    /** Releases the old race's mount after its effects are removed and the new race cache is selected. */
    public void dismountForRaceChange() {
        if (this.getEntity().getRidingEntity() instanceof EntityAlphaWolf) {
            this.getEntity().dismountRidingEntity();
        }
    }

    public void onLogout() {
    }

    public void onTick() {
        if (this.isTransforming()) {
            this.addNewAttributes();
            this.whileTransforming();
        } else if (this.isTransformed()) {
            this.addAttributes(1);
            if (this.firstTransformUpdate) {
                DebugHelper.info(() -> "[Race/Transformed] side=" + (EntityHelper.isClientWorld(this.getEntity()) ? "client" : EntityHelper.isServerWorld(this.getEntity()) ? "server" : "missing")
                        + " entity=" + this.getEntity().getEntityId() + " dimension=" + this.getEntity().dimension
                        + " tick=" + this.getEntity().ticksExisted + " race=" + this.getRace().getRegistryName()
                        + " element=" + this.getRaceCache().getPrimaryElement().getName()
                        + " width=" + this.getEntity().width + " height=" + this.getEntity().height);
                if (EntityHelper.isServerWorld(this.getEntity())) {
                    float newMaxHealth = this.getEntity().getMaxHealth();
                    float difference = this.healthBeforeTransformation - this.maxHealthBeforeTransformation;
                    float healAmount = (this.maxHealthBeforeTransformation - newMaxHealth) + difference;
                    if (healAmount > 0) {
                        this.getEntity().heal(healAmount);
                    }
                }
            }
            SizeAttribute artemis = this.getArtemisAttributeSize();
            if (artemis != null) {
                artemis.addModifiers();
            }
            this.whileTransformed();
            this.firstTransformUpdate = false;
        }
        if (this.cooldown > 0) {
            this.cooldown--;
        } else {
            this.cooldown = 0;
        }
    }

    @Override
    public void whileTransforming() {
        try {
            if (EntityHelper.isClientWorld(this.getEntity())) {
                this.getRaceRenderer().whileTransforming(this.getEntity());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void whileTransformed() {
        String[] effects = this.getActiveEffectsToAdd();
        this.potionEffects.select(this.getEntity(), effects);
        PotionHelper.removeAllPotionEffectsFromConfig(this.getEntity(), this.getActiveEffectsToRemove());
        PotionHelper.addAllPotionEffectsFromConfig(this.getEntity(), effects);
        try {
            if (EntityHelper.isClientWorld(this.getEntity())) {
                this.getRaceRenderer().whileTransformed(this.getEntity());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public double getEquipmentWeight() {
        return 0D;
    }

    @Nullable
    public ConfigRaceEquipmentWeight getEquipmentWeightConfig() {
        return null;
    }

    /** Calculates the configured equipment weight for this stack and slot without equipping it. */
    @Nullable
    public ConfigHelper.ConfigEquipmentObject getEquipmentWeightEntry(ItemStack stack, EntityEquipmentSlot slot) {
        final ConfigRaceEquipmentWeight config = this.getEquipmentWeightConfig();
        if (config == null || !config.ENABLED || stack.isEmpty()) {
            return null;
        }
        return this.getEquipmentWeightEntry(this.getEquipmentWeightEntries(config.EQUIPMENT), stack, slot);
    }

    public boolean isEquipmentWeightExempt() {
        return false;
    }

    protected double getEquipmentWeight(boolean enabled, String[] equipment) {
        if (!enabled) {
            return 0D;
        }
        final Map<String, List<ConfigHelper.ConfigEquipmentObject>> entries = this.getEquipmentWeightEntries(equipment);
        double amount = 0D;
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            ItemStack stack = this.getEntity().getItemStackFromSlot(slot);
            if (!stack.isEmpty()) {
                final ConfigHelper.ConfigEquipmentObject entry = this.getEquipmentWeightEntry(entries, stack, slot);
                if (entry != null) {
                    amount += entry.getEquipmentWeight();
                }
            }
        }
        return amount;
    }

    private Map<String, List<ConfigHelper.ConfigEquipmentObject>> getEquipmentWeightEntries(String[] equipment) {
        if (this.equipmentWeightConfig == equipment) {
            return this.equipmentWeightEntries;
        }
        this.equipmentWeightConfig = equipment;
        if (!this.equipmentWeightEntries.isEmpty()) {
            this.equipmentWeightEntries.clear();
        }
        for (final String value : equipment) {
            final ConfigHelper.ConfigEquipmentObject entry = new ConfigHelper.ConfigEquipmentObject(value);
            if (!entry.isEmpty()) {
                final String slot = entry.getEquipmentSlot();
                final String type = entry.getEquipmentType();
                String key = entry.getObjectRegistryName() + (slot.isEmpty() ? "" : ":" + slot) + (type.isEmpty() ? "" : ":" + type);
                this.equipmentWeightEntries.computeIfAbsent(key, name -> new ArrayList<>()).add(entry);
            }
        }
        return this.equipmentWeightEntries;
    }

    @Nullable
    private ConfigHelper.ConfigEquipmentObject getEquipmentWeightEntry(Map<String, List<ConfigHelper.ConfigEquipmentObject>> entries, ItemStack stack, EntityEquipmentSlot slot) {
        if (stack.isEmpty() || slot == null) {
            return null;
        }
        String registryName = stack.getItem().getRegistryName().toString();
        String itemType = ConfigHelper.ConfigEquipmentObject.getItemType(stack);
        String equipmentSlot = slot.getName();
        String slotGroup = slot.getSlotType() == EntityEquipmentSlot.Type.HAND ? "hand" : "armor";
        ConfigHelper.ConfigEquipmentObject entry = this.getEquipmentWeightEntry(entries, stack, registryName, equipmentSlot, slotGroup, itemType);
        if (entry != null) {
            return entry;
        }
        String material = ConfigHelper.ConfigEquipmentObject.getItemMaterial(stack).toLowerCase(Locale.ROOT);
        return this.getEquipmentWeightEntry(entries, stack, "ObjectMaterial:" + material, equipmentSlot, slotGroup, itemType);
    }

    @Nullable
    private ConfigHelper.ConfigEquipmentObject getEquipmentWeightEntry(Map<String, List<ConfigHelper.ConfigEquipmentObject>> entries, ItemStack stack, String registryName, String slot, String slotGroup, String itemType) {
        String[] matches = new String[]{
                registryName + ":" + slot + ":" + itemType,
                registryName + ":" + slot + ":tool",
                registryName + ":" + slotGroup + ":" + itemType,
                registryName + ":" + slotGroup + ":tool",
                registryName + ":" + itemType,
                registryName + ":tool",
                registryName + ":" + slot,
                registryName + ":" + slotGroup,
                registryName
        };
        for (String key : matches) {
            List<ConfigHelper.ConfigEquipmentObject> candidates = entries.get(key);
            if (candidates != null) {
                // Keep last-entry precedence without discarding other metadata variants.
                for (int i = candidates.size() - 1; i >= 0; i--) {
                    ConfigHelper.ConfigEquipmentObject entry = candidates.get(i);
                    String entrySlot = entry.getEquipmentSlot();
                    if ((entrySlot.isEmpty() || entrySlot.equals(slot) || entrySlot.equals(slotGroup)) && entry.doesItemMatchEntry(stack)) {
                        return entry;
                    }
                }
            }
        }
        return null;
    }

    protected float cooldown = 0;

    @Override
    public void interact(PlayerInteractEvent event) {
        final boolean attack = event instanceof PlayerInteractEvent.LeftClickEmpty || event instanceof PlayerInteractEvent.LeftClickBlock;
        final boolean interact = event instanceof PlayerInteractEvent.RightClickEmpty || event instanceof PlayerInteractEvent.RightClickItem
                || event instanceof PlayerInteractEvent.RightClickBlock;
        // Entity interaction hooks belong to the dispatched action, not another input.
        if ((!attack && !interact) || event.isCanceled()) {
            return;
        }
        final EntityPlayer player = event.getEntityPlayer();
        final World world = EntityHelper.getWorld(player);
        if (EntityHelper.isClientWorld(world)) {
            final RayTraceResult selected = Minecraft.getMinecraft().objectMouseOver;
            if (selected != null && selected.typeOfHit == Type.ENTITY) {
                return;
            }
        }
        final RayTraceResult hit = ReachHelper.getReachTarget(player);
        if (hit == null) {
            return;
        }
        // Forge can still send the ordinary block/item packet after client cancellation.
        // Cancel its server event too; ReachHelper permits our own item fallback through.
        if (event.isCancelable()) {
            event.setCanceled(true);
            if (interact) {
                event.setCancellationResult(EnumActionResult.SUCCESS);
            }
        }
        if (!EntityHelper.isClientWorld(world) || (interact && event.getHand() != EnumHand.MAIN_HAND)) {
            return;
        }
        if (attack && this.cooldown != 0) {
            return;
        }
        NetworkHandler.sendToServer(new IncreasedReachPacket(player, attack, hit.entityHit, hit.hitVec));
        if (attack) {
            this.cooldown = player.getCooldownPeriod();
            Trinkets.proxy.renderEffect(Reference.EFFECT_SWEEP_ATTACK, world, hit.hitVec.x,
                    hit.hitVec.y + (hit.entityHit.height * 0.5F), hit.hitVec.z, 0, 0, 0, 0, 1, 1);
        }
    }

    public boolean isTransforming() {
        return (this.getProperties().getHeightValue() != this.getTargetHeight()) || (this.getProperties()
                .getWidthValue() != this.getTargetWidth());
    }

    public boolean isTransformed() {
        return (this.getProperties().getHeightValue() == this.getTargetHeight()) && (this.getProperties()
                .getWidthValue() == this.getTargetWidth());
    }

    public double TransformationProgress() {
        return this.isTransformed() ? 1.0D : this.transformationProgress;
    }

    public double getThirdPersonCameraScale() {
        // Follow current dimensions even when only gender size changes after race completion.
        final double scale = this.getProperties().getHeightValue() * 0.01D;
        final Entity mount = this.entity.getRidingEntity();
        if (mount instanceof AbstractHorse || LycanitesCompat.isMount(mount)) {
            // Keep the mount in view without lifting a small rider's eyes above their body.
            return Math.max(scale, Math.max(mount.width, mount.height) / this.getProperties().getDefaultHeight());
        }
        return mount instanceof EntityAlphaWolf ? scale * ALPHA_WOLF_CAMERA_SCALE : scale;
    }

    public double getMountedRenderOffset() {
        if (!this.entity.isRiding() || (this.entity instanceof EntityPlayer && this.entity.getRidingEntity() instanceof EntityAlphaWolf) || this.getProperties()
                .isNormalSize() || !(this.isTransforming() || this.isTransformed())) {
            return 0D;
        }
        // The existing mounted model pivot, reduced to its net translation before scaling.
        final double scale = this.getProperties().getHeightValue() * 0.01D;
        return ((-2D * this.entity.getYOffset()) - 0.1D) * (1D - scale);
    }

    /** Advance configured size percentages once at tick START, independently of physical clearance. */
    public void updateSize() {
        final int targetHeight = this.getTargetHeight();
        final int targetWidth = this.getTargetWidth();
        final int height = this.getProperties().getHeightValue();
        final int width = this.getProperties().getWidthValue();

        if ((height != targetHeight) || (width != targetWidth)) {
            final int h = stepTowards(height, targetHeight);
            final int w = stepTowards(width, targetWidth);

            this.getProperties().setHeightValue(h);
            this.getProperties().setWidthValue(w);

            final double finalValue = this.getDimensionTransformationProgress();

            // A completed race stays complete during later gender/config/health-driven resizing.
            if (this.transformationProgress < 1D && this.transformationProgress != finalValue) {
                this.transformationProgress = finalValue;
            }
        }
    }

    private static int stepTowards(int current, int target) {
        if (current < target) {
            return current + 1;
        } else if (current > target) {
            return current - 1;
        }
        return current;
    }

    private static float stepTowards(float current, float target, float step) {
        if (Math.abs(target - current) <= step) {
            return target;
        }
        return current + Math.copySign(step, target - current);
    }

    protected double getDimensionTransformationProgress() {
        if (!this.isTransforming()) {
            return 1D;
        }
        final EntityRace previous = this.getProperties().getPreviousRaceCache().getRace();
        final int previousOffset = this.getPreviousGenderSizeOffset();
        final double height = this.transformProgress(RaceSizeConfig.adjustSize(previous.getRaceHeight(), previousOffset), this.getTargetHeight(), this.getProperties()
                .getHeightValue());
        final double width = this.transformProgress(RaceSizeConfig.adjustSize(previous.getRaceWidth(), previousOffset), this.getTargetWidth(), this.getProperties()
                .getWidthValue());
        return MathHelper.clamp((height + width) / 2D, 0D, 1D);
    }

    private int getPreviousGenderSizeOffset() {
        final EntityRace previous = this.getProperties().getPreviousRaceCache().getRace();
        final EntityRace profileRace = previous.isNone() ? EntityRaces.human : previous;
        final String key = profileRace.getRegistryName().toString();
        final NBTTagCompound root = this.getProperties().getTag();
        if (!NBTHelper.hasTagCompound(root, key)) {
            return previous.getRaceInformation().getGenderSizeOffset(0);
        }
        final NBTTagCompound profile = root.getCompoundTag(key);
        final int gender = NBTHelper.getInteger(profile, "Gender", 0);
        return previous.getRaceInformation().getGenderSizeOffset(gender);
    }

    protected double transformProgress(int previousTarget, int currentTarget, int currentValue) {
        if (previousTarget == currentTarget) {
            return currentValue == currentTarget ? 1D : 0D;
        }
        double rtn = MathHelper.pct(currentValue + 0.0D, previousTarget + 0.0D, currentTarget + 0.0D);
        if (rtn < 0.01D) {
            return 0D;
        }
        return Math.min(rtn, 1D);
    }

    public boolean isSwimming() {
        return this.swimming;
    }

    public float getSwimmingProgress(float partialTicks) {
        return this.isSwimmingEnabled() ? this.previousSwimmingSizeProgress + ((this.swimmingSizeProgress - this.previousSwimmingSizeProgress) * partialTicks) : 0F;
    }

    public void updateSwimming() {
        this.previousSwimmingSizeProgress = this.swimmingSizeProgress;
        final boolean canSwim = this.canSwim();
        final boolean continueSwimming = this.swimming && this.getEntity().isSneaking();
        final boolean activeSwimMotion = this.getEntity().isSprinting() || continueSwimming;
        if (canSwim && activeSwimMotion) {
            this.swimming = true;
            if (this.getEntity().isSprinting()) {
                this.swimmingSizeProgress = Math.min(this.swimmingSizeProgress + 0.05F, 1.0F);
            }
        } else {
            this.swimmingSizeProgress = Math.max(this.swimmingSizeProgress - 0.05F, 0.0F);
            this.swimming = canSwim && this.swimmingSizeProgress > 0F;
        }
    }

    /** Apply after vanilla movement, so Jump damping includes Forge's liquid impulse. */
    public void applySwimmingMotion() {
        if (this.canSwim()) {
            SwimmingMotionHelper.applyDirectional(this.getEntity(), this.getProperties());
        }
    }

    private boolean canSwim() {
        final EntityLivingBase entity = this.getEntity();
        if (!this.isSwimmingEnabled() || entity.isRiding()) {
            return false;
        }
        if (entity instanceof EntityPlayer) {
            final EntityPlayer player = (EntityPlayer) entity;
            if (player.isSpectator() || player.capabilities.isFlying) {
                return false;
            }
        }
        return (entity.isInWater() || entity.isInLava()) && entity.world.getBlockState(entity.getPosition())
                .getBlock() != Blocks.AIR;
    }

    protected boolean isSwimmingEnabled() {
        return !SwimmingSizeCompat.hasExternalSwimmingMod() && (EntityHelper.isClientWorld(this.getEntity()) ? TrinketsConfig.getClientStore().SWIMMING : EntityHelper.isServerWorld(this.getEntity()) && TrinketsConfig.SERVER.MISC.SWIMMING);
    }

    public void updateEyeHeight() {
        final World world = this.getEntity().getEntityWorld();
        if (world == null) {
            return;
        }
        if (!(this.getEntity() instanceof EntityPlayer)) {
            return;
        }
        final EntityPlayer player = (EntityPlayer) this.getEntity();
        if (AquaAcrobaticsCompat.ownsSize(player)) {
            // AA owns both the physical posture eye and its visual interpolation.
            AquaAcrobaticsCompat.updateSize(player);
            this.hasClientCameraEyeHeight = false;
            return;
        }
        if (!this.adjustCamera) {
            if (EntityHelper.isClientWorld(world)) {
                this.hasClientCameraEyeHeight = false;
            }
            return;
        }
        if (!TrinketsConfig.CLIENT.CAMERA_HEIGHT) {
            this.resetEyeHeight(player);
            this.adjustCamera = false;
            if (EntityHelper.isClientWorld(world)) {
                this.hasClientCameraEyeHeight = false;
            }
            return;
        }
        final float targetEyeHeight = this.getTargetEyeHeight(player);
        if (EntityHelper.isClientWorld(world)) {
            player.eyeHeight = targetEyeHeight;
            // Seed the camera from restored physical height, not the new player's default.
            // Vanilla adjusts the effective eye height again for sneaking and short poses.
            if (!this.hasClientCameraEyeHeight) {
                this.clientCameraEyeHeight = player.getEyeHeight();
                this.previousClientCameraEyeHeight = this.clientCameraEyeHeight;
            } else {
                this.previousClientCameraEyeHeight = this.clientCameraEyeHeight;
                this.clientCameraEyeHeight = stepTowards(this.clientCameraEyeHeight, player.getEyeHeight(), CLIENT_EYE_HEIGHT_STEP);
            }
            this.hasClientCameraEyeHeight = true;
        } else if (EntityHelper.isServerWorld(world)) {
            player.eyeHeight = targetEyeHeight < player.eyeHeight ? targetEyeHeight : stepTowards(player.eyeHeight, targetEyeHeight, SERVER_EYE_HEIGHT_STEP);
        }
    }

    public float getClientEyeHeightOffset(float partialTicks) {
        if (!EntityHelper.isClientWorld(this.getEntity()) || !this.hasClientCameraEyeHeight || !(this.getEntity() instanceof EntityPlayer)) {
            return 0F;
        }
        final EntityPlayer player = (EntityPlayer) this.getEntity();
        final float interpolatedEyeHeight = this.previousClientCameraEyeHeight + ((this.clientCameraEyeHeight - this.previousClientCameraEyeHeight) * partialTicks);
        return player.getEyeHeight() - interpolatedEyeHeight;
    }

    public float getTargetEyeHeight(@Nonnull EntityPlayer player) {
        final boolean adjustedSize = ((this.isTransforming() || this.isTransformed()) && this.getProperties()
                .getHeightValue() != 100) || (this.swimmingSizeProgress > 0F && !SwimmingSizeCompat.isSwimming(this.getEntity())) || this.isElytraFlying() || this.isGliding();
        if (!adjustedSize && this.getEntity().height >= this.getHeight()) {
            return player.getDefaultEyeHeight();
        }
        final Entity mount = player.getRidingEntity();
        final boolean adjustedMount = mount instanceof EntityMinecart || mount instanceof EntityBoat || mount instanceof AbstractHorse || mount instanceof EntityAlphaWolf || LycanitesCompat.isMount(mount);
        float eyeHeight = player.getDefaultEyeHeight() * (Math.min(this.getHeight(), this.getEntity().height) / this.getProperties()
                .getDefaultHeight());
        if (adjustedMount) {
            // Follow the model's proportions, not the minimum collision height of tiny riders.
            eyeHeight = this.getHeight(player.getDefaultEyeHeight());
        }
        eyeHeight = Math.round(eyeHeight * 1000F) / 1000F;
        if (player.isPlayerSleeping()) {
            eyeHeight = 0.2F;
        } else if (player.isSneaking()) {
            eyeHeight -= eyeHeight / 20F;
        }
        if (adjustedMount) {
            // Match the visible seated body instead of sharing a mount-height floor.
            eyeHeight += this.getMountedRenderOffset();
        } else if (mount != null) {
            // Custom mounts keep their existing behavior until their camera ownership is tested.
            eyeHeight = MathHelper.clamp(eyeHeight, mount.height, eyeHeight);
        }
        // Apply clearance to the effective eye; Forge subtracts this again in getEyeHeight().
        final float sneakOffset = !player.isPlayerSleeping() && (player.isSneaking() || player.height == 1.65F) ? 0.08F : 0F;
        if (mount == null && !player.isPlayerSleeping()) {
            // Vanilla's third-person probes extend 0.1 above the eye; suffocation samples extend 0.05.
            // Keep both below the physical top, with one size-rounding step of clearance.
            eyeHeight = Math.min(eyeHeight, this.getEntity().height - 0.1F - (1F / SIZE_PRECISION) + sneakOffset);
        }
        return Math.max(this.getMountedEyeHeight(eyeHeight - sneakOffset) + sneakOffset, 0.2F);
    }

    public float getMountedEyeHeight(float eyeHeight) {
        final float scale = this.getProperties().getHeightValue() * 0.01F;
        final Entity mount = this.getEntity().getRidingEntity();
        if (scale >= 1F || !(this.isTransforming() || this.isTransformed()) || !LycanitesCompat.isMount(mount)) {
            return eyeHeight;
        }
        // Lycanites moves its passenger separately. Use the seat, not the rider's previous position.
        final double top = mount.getEntityBoundingBox().maxY - mount.posY;
        final double seat = mount.getMountedYOffset() + this.getEntity().getYOffset();
        return (float) Math.max(eyeHeight, top - seat + LYCANITES_MOUNT_EYE_CLEARANCE * (1F - scale));
    }

    private void resetEyeHeight(@Nonnull EntityPlayer player) {
        if (player.eyeHeight != player.getDefaultEyeHeight()) {
            player.eyeHeight = player.getDefaultEyeHeight();
        }
    }

    public int getTargetHeight() {
        return RaceSizeConfig.adjustSize(this.targetHeight, this.getRace()
                .getRaceInformation()
                .getGenderSizeOffset(this.gender));
    }

    public void setTargetHeight(int targetHeight) {
        this.targetHeight = targetHeight;
    }

    public int getTargetWidth() {
        return RaceSizeConfig.adjustSize(this.targetWidth, this.getRace()
                .getRaceInformation()
                .getGenderSizeOffset(this.gender));
    }

    public void setTargetWidth(int targetWidth) {
        this.targetWidth = targetWidth;
    }

    /** Current requested native height, including posture; entity.height holds the resolved height. */
    public float getHeight() {
        if (this.getEntity().isPlayerSleeping()) {
            return this.clampHeight(0.2F);
        }
        final float height = (float) (this.getProperties().getDefaultHeight() * (this.getProperties()
                .getHeightValue() * 0.01));
        if (this.swimmingSizeProgress > 0F && !SwimmingSizeCompat.isSwimming(this.getEntity())) {
            return this.clampHeight(height - ((height * 0.8F) * this.swimmingSizeProgress));
        }
        if (this.getEntity().isSneaking()) {
            final boolean flying = (this.getEntity() instanceof EntityPlayer) && ((EntityPlayer) this.getEntity()).capabilities.isFlying;
            return this.clampHeight(!flying ? height * 0.92F : height);
        }
        if (this.isElytraFlying() || this.isGliding()) {
            return this.clampHeight(height * 0.2F);
        }
        return this.clampHeight(height);
    }

    /** Scale a pose or model baseline without imposing the native collision limits. */
    public float getHeight(float height) {
        return (float) (height * (this.getProperties().getHeightValue() * 0.01));
    }

    /** Current requested native width; entity.width holds the collision-resolved width. */
    public float getWidth() {
        if (this.getEntity().isPlayerSleeping()) {
            return this.clampWidth(0.2F);
        }
        final float width = (float) (this.getProperties().getDefaultWidth() * (this.getProperties()
                .getWidthValue() * 0.01));
        return this.clampWidth(width);
    }

    /** Resolve an external pose's base width independently from its height. */
    public float getWidth(float width) {
        final float scaledWidth = (float) (width * (this.getProperties().getWidthValue() * 0.01));
        if ((this.isTransforming() || this.isTransformed()) && this.getProperties().getWidthValue() < 100) {
            return Math.max(scaledWidth, MIN_WIDTH);
        }
        return scaledWidth;
    }

    public boolean isElytraFlying() {
        return this.getEntity().isElytraFlying();
    }

    public boolean isClimbing() {
        IAbilityInterface ability = this.getProperties().getAbilityHandler()
                .getAbility(TrinketsRegistryNames.MODID + ":" + TrinketsRegistryNames.ModAbilities.CLIMBING);
        return ability instanceof AbilityClimbing && ((AbilityClimbing) ability).isClimbing(this.getEntity());
    }

    public boolean isGliding() {
        if (this.isElytraFlying()) {
            return false;
        }
        final IAbilityInterface ability = this.getProperties()
                .getAbilityHandler()
                .getAbility(TrinketsRegistryNames.MODID + ":" + TrinketsRegistryNames.ModAbilities.ELYTRA_FLIGHT);
        return ability instanceof AbilityElytraFlight && ((AbilityElytraFlight) ability).isGliding();
    }

    /** Requested bounds, not the entity's collision-resolved box. */
    public AxisAlignedBB getBoundingBox() {
        final float width = this.getWidth();
        final float height = this.getHeight();
        final double halfWidth = width / 2.0D;
        return new AxisAlignedBB(this.getEntity().posX - halfWidth, this.getEntity().posY, this.getEntity().posZ - halfWidth, this.getEntity().posX + halfWidth, this.getEntity().posY + height, this.getEntity().posZ + halfWidth);
    }

    public boolean canApplySize() {
        return (this.isTransforming() || this.isTransformed() || this.sizeShortfall > 0.0001F) && !this.getEntity()
                .isChild()
                && !(Trinkets.MOD_COMPAT.ArtemisLib && TrinketsConfig.compat.ARTEMIS_LIB)
                && !AquaAcrobaticsCompat.ownsSize(this.getEntity()) && !SwimmingSizeCompat.isSwimming(this.getEntity());
    }

    /** Apply the current requested dimensions; this does not advance progression or update eyes. */
    public void applySize() {
        if (this.canApplySize()) {
            this.sizeShortfall = SizeCollisionHelper.apply(this.getEntity(), this.getWidth(), this.getHeight());
        } else {
            this.sizeShortfall = 0F;
        }
    }

    /** Called once at END after size resolution, never from a render or Mixin callback. */
    public void updateCrushing() {
        if (!EntityHelper.isServerWorld(this.getEntity()) || !this.canApplySize() || this.getEntity().noClip || !this.getEntity()
                .isEntityAlive()) {
            this.crushingTicks = 0;
            return;
        }
        // Swimming can remain low under a ceiling, but still needs enough room across.
        final float shortfall = this.isSwimming() ? Math.min(this.sizeShortfall, Math.max(0F, 1F - (this.getEntity().width / this.getWidth()))) : this.sizeShortfall;
        // Small posture differences are harmless; retain the resolver's rounding tolerance.
        if (shortfall <= CRUSHING_LEEWAY + 0.0001F) {
            this.crushingTicks = 0;
            return;
        }
        if (++this.crushingTicks >= CRUSHING_INTERVAL) {
            this.crushingTicks = 0;
            this.getEntity().attackEntityFrom(TrinketsDamageSource.crushing, shortfall * CRUSHING_DAMAGE);
        }
    }

    protected float clampWidth(float width) {
        return MathHelper.clamp(roundSize(width), MIN_WIDTH, MAX_SIZE);
    }

    protected float clampHeight(float height) {
        return MathHelper.clamp(roundSize(height), MIN_HEIGHT, MAX_SIZE);
    }

    protected static float roundSize(float value) {
        return Math.round(value * SIZE_PRECISION) / SIZE_PRECISION;
    }

    @Nullable
    private SizeAttribute getArtemisAttributeSize() {
        if (Trinkets.MOD_COMPAT.ArtemisLib && TrinketsConfig.compat.ARTEMIS_LIB) {
            final double h = (this.getTargetHeight() - 100) * 0.01D;
            final double w = (this.getTargetWidth() - 100) * 0.01D;
            return new SizeAttribute(this.getEntity(), h, w, 0);
        }
        return null;
    }

    public void copyFrom(@Nonnull EntityRacePropertiesHandler source, boolean wasDeath, boolean keepInv) {
        if (this.getRaceCache().compare(source.getRaceCache())) {
            this.transformationProgress = source.transformationProgress;
            this.healthBeforeTransformation = source.healthBeforeTransformation;
            this.maxHealthBeforeTransformation = source.maxHealthBeforeTransformation;
            this.firstTransformUpdate = source.firstTransformUpdate;
            if (this.getRaceCache().compareRace(source.getRaceCache())) {
                this.showTraits = source.showTraits;
                this.traitPrimaryColor = source.traitPrimaryColor;
                this.traitSecondaryColor = source.traitSecondaryColor;
                this.traitVariant = source.traitVariant;
                this.traitAuxColor = source.traitAuxColor;
                this.traitAuxVariant = source.traitAuxVariant;
                this.targetHeight = source.targetHeight;
                this.targetWidth = source.targetWidth;
                this.setGender(source.gender);
            }
        }
    }

    public boolean canFly() {
        return this.getRace().canFly();
    }

    /*------------------------------------------Race Handlers--------------------------------------------*/

    @Override
    public NBTTagCompound savedNBTData(@Nonnull NBTTagCompound compound) {
        final String key = this.getRace().isNone() ? EntityRaces.human.getRegistryName().toString() : this.getRace()
                .getRegistryName()
                .toString();
        final NBTTagCompound tag = this.saveProfileData(new NBTTagCompound());
        tag.setDouble("TransformationProgress", this.transformationProgress);
        compound.setTag(key, tag);
        return compound;
    }

    @Override
    public void loadNBTData(@Nonnull NBTTagCompound compound) {
        final String key = this.getRace().isNone() ? EntityRaces.human.getRegistryName().toString() : this.getRace()
                .getRegistryName()
                .toString();
        if (NBTHelper.hasTagCompound(compound, key)) {
            final NBTTagCompound tag = compound.getCompoundTag(key);
            this.loadProfileData(tag);
            NBTHelper.hasDouble(tag, "TransformationProgress", (progress) -> this.transformationProgress = progress);
        }
    }

    public NBTTagCompound saveProfileData(@Nonnull NBTTagCompound tag) {
        tag.setBoolean("ShowTrait", this.showTraits);
        tag.setInteger("ColorOption", this.colorOption);
        tag.setInteger("ColorPrimary", this.traitPrimaryColor);
        tag.setInteger("ColorSecondary", this.traitSecondaryColor);
        tag.setInteger("AuxColor", this.traitAuxColor);
        tag.setInteger("TraitVariant", this.traitVariant);
        tag.setInteger("TraitAuxVariant", this.traitAuxVariant);
        tag.setInteger("Gender", this.gender);
        return tag;
    }

    public boolean loadProfileData(@Nonnull NBTTagCompound tag) {
        final int primaryVariants = this.getRace().getRaceInformation().getPrimaryTraitMaxVariants();
        final int auxiliaryVariants = this.getRace().getRaceInformation().getSecondaryTraitMaxVariants();
        final int colorOption = NBTHelper.getInteger(tag, "ColorOption", this.colorOption);
        final int primaryVariant = NBTHelper.getInteger(tag, "TraitVariant", this.traitVariant);
        final int auxiliaryVariant = NBTHelper.getInteger(tag, "TraitAuxVariant", this.traitAuxVariant);
        final int gender = NBTHelper.getInteger(tag, "Gender", this.gender);
        if ((colorOption < 0) || (colorOption > 2) || !this.isValidVariant(primaryVariant, primaryVariants) || !this.isValidVariant(auxiliaryVariant, auxiliaryVariants) || !this.isValidGender(gender)) {
            DebugHelper.warn(() -> "[Race/ProfileRejected] side=" + (EntityHelper.isClientWorld(this.getEntity()) ? "client" : EntityHelper.isServerWorld(this.getEntity()) ? "server" : "missing")
                    + " entity=" + this.getEntity().getEntityId() + " dimension=" + this.getEntity().dimension
                    + " race=" + this.getRace().getRegistryName() + " gender=" + gender + " colorOption=" + colorOption
                    + " primaryVariant=" + primaryVariant + " primaryLimit=" + primaryVariants
                    + " auxiliaryVariant=" + auxiliaryVariant + " auxiliaryLimit=" + auxiliaryVariants);
            return false;
        }
        NBTHelper.hasBoolean(tag, "ShowTrait", value -> this.showTraits = value);
        NBTHelper.hasInteger(tag, "ColorOption", value -> this.colorOption = value);
        NBTHelper.hasInteger(tag, "ColorPrimary", value -> this.traitPrimaryColor = value);
        NBTHelper.hasInteger(tag, "ColorSecondary", value -> this.traitSecondaryColor = value);
        NBTHelper.hasInteger(tag, "AuxColor", value -> this.traitAuxColor = value);
        NBTHelper.hasInteger(tag, "TraitVariant", value -> this.traitVariant = value);
        NBTHelper.hasInteger(tag, "TraitAuxVariant", value -> this.traitAuxVariant = value);
        NBTHelper.hasInteger(tag, "Gender", this::setGender);
        DebugHelper.info(() -> "[Race/ProfileApplied] side=" + (EntityHelper.isClientWorld(this.getEntity()) ? "client" : EntityHelper.isServerWorld(this.getEntity()) ? "server" : "missing")
                + " entity=" + this.getEntity().getEntityId() + " dimension=" + this.getEntity().dimension
                + " race=" + this.getRace()
                .getRegistryName() + " gender=" + this.gender + " colorOption=" + this.colorOption
                + " primaryVariant=" + this.traitVariant + " auxiliaryVariant=" + this.traitAuxVariant);
        return true;
    }

    protected boolean isValidVariant(int variant, int variants) {
        return (variant >= 0) && ((variants > 0) ? (variant < variants) : (variant == 0));
    }

    protected boolean isValidGender(int gender) {
        return (gender >= 0) && (gender <= 2);
    }

    public boolean showTraits() {
        return this.showTraits;
    }

    public void setShowTraits(boolean showTraits) {
        this.showTraits = showTraits;
    }

    public int getPrimaryTraitColor() {
        return this.traitPrimaryColor;
    }

    public void setPrimaryTraitColor(int color) {
        this.traitPrimaryColor = color;
    }

    public int getSecondaryTraitColor() {
        return this.traitSecondaryColor;
    }

    public void setSecondaryTraitColor(int color) {
        this.traitSecondaryColor = color;
    }

    public int getTraitAuxColor() {
        return this.traitAuxColor;
    }

    public void setTraitAuxColor(int traitAuxColor) {
        this.traitAuxColor = traitAuxColor;
    }

    public int getTraitVariant() {
        return this.traitVariant;
    }

    public int getColorOption() {
        return this.colorOption;
    }

    public void setColorOption(int option) {
        this.colorOption = option;
    }

    public int getTraitAuxVariant() {
        return this.traitAuxVariant;
    }

    public void setTraitAuxVariant(int traitAuxVariant) {
        this.traitAuxVariant = traitAuxVariant;
    }

    public void setTraitVariant(int variant) {
        this.traitVariant = variant;
    }

    public int getGender() {
        return this.gender;
    }

    public void setGender(int gender) {
        this.gender = gender;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getDescription(List<String> tooltips, int rendMod, int rendID) {
        String translationKey = this.raceCache.getRace().getTranslationKey();
        final TranslationHelper helper = TranslationHelper.INSTANCE;
        for (int i = 1; i <= 10; i++) {
            final String string = helper.getLangTranslation(translationKey + ".tooltip" + i, (lang) -> {
                final TranslationHelper.KeyEntry key1 = new TranslationHelper.OptionEntry("element", true, this.raceCache.getPrimaryElement()
                        .getDisplayName());
                return helper.formatAddVariable(lang, EnumRenderLocation.GUI.getId(), key1);
            });
            if (!helper.isStringEmpty(string)) {
                tooltips.add(string);
            }
        }
    }

    public EntityLivingBase getEntity() {
        return this.entity;
    }

    /** Select the active owner/element settings; null leaves DDD unchanged. */
    public ConfigDDD getDDDConfig() {
        return null;
    }

    /** DDD damage amounts keyed by registered type ID. baseDamage is the original hit total. */
    public void onDDDAttack(EntityLivingBase target, DamageSource source, float baseDamage, Map<String, Float> damage) {
        ConfigDDD config = this.getDDDConfig();
        if (DDDConfigHelper.isAttackEligible(config, this.getEntity(), source)) {
            DDDConfigHelper.applyAttack(config, baseDamage, damage);
        }
    }

    /** Adds signed DDD resistances and immunities to the defenses already collected for this hit. */
    public void onDDDDefense(DamageSource source, Map<String, Float> resistances, Set<String> immunities) {
        DDDConfigHelper.applyDefense(this.getDDDConfig(), resistances, immunities);
    }

    @Override
    public String getDisplayName() {
        return this.raceCache.getRace().getDisplayName();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IRenderRaceHandler getRaceRenderer() {
        if (this.RendererRace == null) {
            this.RendererRace = new RaceEmptyRenderer(this.getEntity(), new EmptyHandler(this.getEntity(), this.getProperties()));
        }
        return this.RendererRace;
    }

}
