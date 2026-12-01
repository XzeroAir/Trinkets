package xzeroair.trinkets.races.faelis;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.capabilities.race.RaceCache;
import xzeroair.trinkets.client.races.IRenderRaceHandler;
import xzeroair.trinkets.client.races.faelis.RaceFaelisRenderer;
import xzeroair.trinkets.init.Elements;
import xzeroair.trinkets.init.EntityRaces;
import xzeroair.trinkets.init.ModPotionTypes;
import xzeroair.trinkets.races.EntityRacePropertiesHandler;
import xzeroair.trinkets.races.faelis.config.FaelisConfig;
import xzeroair.trinkets.traits.abilities.AbilityClimbing;
import xzeroair.trinkets.traits.abilities.AbilityNightVision;
import xzeroair.trinkets.traits.abilities.elements.air.AbilityAirImmunity;
import xzeroair.trinkets.traits.abilities.elements.dark.AbilityDarkImmunity;
import xzeroair.trinkets.traits.abilities.elements.earth.AbilityEarthImmunity;
import xzeroair.trinkets.traits.abilities.elements.fire.AbilityFireImmunity;
import xzeroair.trinkets.traits.abilities.elements.ice.AbilityIceImmunity;
import xzeroair.trinkets.traits.abilities.elements.light.AbilityLightImmunity;
import xzeroair.trinkets.traits.abilities.elements.lightning.AbilityLightningImmunity;
import xzeroair.trinkets.traits.abilities.elements.poison.AbilityPoisonImmunity;
import xzeroair.trinkets.traits.abilities.elements.voids.AbilityVoidImmunity;
import xzeroair.trinkets.traits.abilities.elements.water.AbilityWaterImmunity;
import xzeroair.trinkets.traits.elements.Element;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.config.ConfigHelper;
import xzeroair.trinkets.util.config.ConfigHelper.ConfigEquipmentObject;
import xzeroair.trinkets.util.config.ConfigHelper.MilkEntry;
import xzeroair.trinkets.util.config.compat.ConfigDDD;
import xzeroair.trinkets.util.config.race.ConfigRaceEquipmentWeight;
import xzeroair.trinkets.util.helpers.AttributeHelper;
import xzeroair.trinkets.util.damage.DamageTypeConfigParser;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.helpers.PotionHelper;
import xzeroair.trinkets.util.helpers.PotionHelper.PotionHolder;

import javax.annotation.Nonnull;
import java.util.UUID;

public class RaceFaelis extends EntityRacePropertiesHandler {

    private final FaelisConfig CONFIG = TrinketsConfig.SERVER.RACES.FAELIS;

    public RaceFaelis(@Nonnull EntityLivingBase e, @Nonnull EntityProperties properties) {
        super(e, properties, new RaceCache(EntityRaces.faelis));
    }

    public RaceFaelis(@Nonnull EntityLivingBase e, @Nonnull EntityProperties properties, @Nonnull RaceCache raceCache) {
        super(e, properties, raceCache);
    }

    @Override
    public void registerRaceAbilities() {
        this.addAbility(new AbilityNightVision(this.CONFIG.ABILITIES.NIGHT_VISION));
        this.addAbility(new AbilityClimbing(this.CONFIG.ABILITIES.CLIMBING));
        this.addElementAbilities();
    }

    @Override
    protected void addAirAbilities(Element element) {
        this.addAbility(new AbilityAirImmunity(this.CONFIG.ELEMENTS.AIR.ABILITIES.AIR_IMMUNITY).setRequiredElement(element));
        this.addSurvivalAbilities(this.CONFIG.ELEMENTS.AIR.COMPAT.SURVIVAL, element);
    }

    @Override
    protected void addDarkAbilities(Element element) {
        this.addAbility(new AbilityDarkImmunity(this.CONFIG.ELEMENTS.DARK.ABILITIES.DARK_IMMUNITY).setRequiredElement(element));
        this.addSurvivalAbilities(this.CONFIG.ELEMENTS.DARK.COMPAT.SURVIVAL, element);
    }

    @Override
    protected void addEarthAbilities(Element element) {
        this.addAbility(new AbilityEarthImmunity(this.CONFIG.ELEMENTS.EARTH.ABILITIES.EARTH_IMMUNITY).setRequiredElement(element));
        this.addSurvivalAbilities(this.CONFIG.ELEMENTS.EARTH.COMPAT.SURVIVAL, element);
    }

    @Override
    protected void addFireAbilities(Element element) {
        this.addAbility(new AbilityFireImmunity(this.CONFIG.ELEMENTS.FIRE.ABILITIES.FIRE_IMMUNITY).setRequiredElement(element));
        this.addSurvivalAbilities(this.CONFIG.ELEMENTS.FIRE.COMPAT.SURVIVAL, element);
    }

    @Override
    protected void addIceAbilities(Element element) {
        this.addAbility(new AbilityIceImmunity(this.CONFIG.ELEMENTS.ICE.ABILITIES.ICE_IMMUNITY).setRequiredElement(element));
        this.addSurvivalAbilities(this.CONFIG.ELEMENTS.ICE.COMPAT.SURVIVAL, element);
    }

    @Override
    protected void addLightAbilities(Element element) {
        this.addAbility(new AbilityLightImmunity(this.CONFIG.ELEMENTS.LIGHT.ABILITIES.LIGHT_IMMUNITY).setRequiredElement(element));
        this.addSurvivalAbilities(this.CONFIG.ELEMENTS.LIGHT.COMPAT.SURVIVAL, element);
    }

    @Override
    protected void addLightningAbilities(Element element) {
        this.addAbility(new AbilityLightningImmunity(this.CONFIG.ELEMENTS.LIGHTNING.ABILITIES.LIGHTNING_IMMUNITY).setRequiredElement(element));
        this.addSurvivalAbilities(this.CONFIG.ELEMENTS.LIGHTNING.COMPAT.SURVIVAL, element);
    }

    @Override
    protected void addPoisonAbilities(Element element) {
        this.addAbility(new AbilityPoisonImmunity(this.CONFIG.ELEMENTS.POISON.ABILITIES.POISON_IMMUNITY).setRequiredElement(element));
        this.addSurvivalAbilities(this.CONFIG.ELEMENTS.POISON.COMPAT.SURVIVAL, element);
    }

    @Override
    protected void addVoidAbilities(Element element) {
        this.addAbility(new AbilityVoidImmunity(this.CONFIG.ELEMENTS.VOID.ABILITIES.VOID_IMMUNITY).setRequiredElement(element));
        this.addSurvivalAbilities(this.CONFIG.ELEMENTS.VOID.COMPAT.SURVIVAL, element);
    }

    @Override
    protected void addWaterAbilities(Element element) {
        this.addAbility(new AbilityWaterImmunity(this.CONFIG.ELEMENTS.WATER.ABILITIES.WATER_IMMUNITY).setRequiredElement(element));
        this.addSurvivalAbilities(this.CONFIG.ELEMENTS.WATER.COMPAT.SURVIVAL, element);
    }

    @Override
    protected void addWoodAbilities(Element element) {
        this.addSurvivalAbilities(this.CONFIG.ELEMENTS.WOOD.COMPAT.SURVIVAL, element);
    }

    @Override
    protected void addNeutralAbilities() {
        this.addSurvivalAbilities(this.CONFIG.COMPAT.SURVIVAL);
    }

    @Override
    public double getEquipmentWeight() {
        return this.getEquipmentWeight(this.CONFIG.EQUIPMENT_WEIGHT.ENABLED, this.CONFIG.EQUIPMENT_WEIGHT.EQUIPMENT);
    }

    @Override
    public ConfigRaceEquipmentWeight getEquipmentWeightConfig() {
        return this.CONFIG.EQUIPMENT_WEIGHT;
    }

    @Override
    public boolean isEquipmentWeightExempt() {
        Potion potion = ModPotionTypes.TrinketPotions.get(ModPotionTypes.invigorated);
        return this.CONFIG.MILK_INVIGORATED && potion != null && this.getEntity().isPotionActive(potion);
    }

    @Override
    protected String[] getElementAttributes() {
        Element element = this.getRaceCache().getPrimaryElement();
        if (element == Elements.AIR) {
            return this.CONFIG.ELEMENTS.AIR.ATTRIBUTES;
        } else if (element == Elements.DARK) {
            return this.CONFIG.ELEMENTS.DARK.ATTRIBUTES;
        } else if (element == Elements.EARTH) {
            return this.CONFIG.ELEMENTS.EARTH.ATTRIBUTES;
        } else if (element == Elements.FIRE) {
            return this.CONFIG.ELEMENTS.FIRE.ATTRIBUTES;
        } else if (element == Elements.ICE) {
            return this.CONFIG.ELEMENTS.ICE.ATTRIBUTES;
        } else if (element == Elements.LIGHT) {
            return this.CONFIG.ELEMENTS.LIGHT.ATTRIBUTES;
        } else if (element == Elements.LIGHTNING) {
            return this.CONFIG.ELEMENTS.LIGHTNING.ATTRIBUTES;
        } else if (element == Elements.POISON) {
            return this.CONFIG.ELEMENTS.POISON.ATTRIBUTES;
        } else if (element == Elements.VOID) {
            return this.CONFIG.ELEMENTS.VOID.ATTRIBUTES;
        } else if (element == Elements.WOOD) {
            return this.CONFIG.ELEMENTS.WOOD.ATTRIBUTES;
        } else if (element == Elements.WATER) {
            return this.CONFIG.ELEMENTS.WATER.ATTRIBUTES;
        }
        return this.CONFIG.ATTRIBUTES;
    }

    @Override
    protected String[] getElementEffectsToAdd() {
        Element element = this.getRaceCache().getPrimaryElement();
        if (element == Elements.AIR) {
            return this.CONFIG.ELEMENTS.AIR.EFFECTS_TO_ADD;
        } else if (element == Elements.DARK) {
            return this.CONFIG.ELEMENTS.DARK.EFFECTS_TO_ADD;
        } else if (element == Elements.EARTH) {
            return this.CONFIG.ELEMENTS.EARTH.EFFECTS_TO_ADD;
        } else if (element == Elements.FIRE) {
            return this.CONFIG.ELEMENTS.FIRE.EFFECTS_TO_ADD;
        } else if (element == Elements.ICE) {
            return this.CONFIG.ELEMENTS.ICE.EFFECTS_TO_ADD;
        } else if (element == Elements.LIGHT) {
            return this.CONFIG.ELEMENTS.LIGHT.EFFECTS_TO_ADD;
        } else if (element == Elements.LIGHTNING) {
            return this.CONFIG.ELEMENTS.LIGHTNING.EFFECTS_TO_ADD;
        } else if (element == Elements.POISON) {
            return this.CONFIG.ELEMENTS.POISON.EFFECTS_TO_ADD;
        } else if (element == Elements.VOID) {
            return this.CONFIG.ELEMENTS.VOID.EFFECTS_TO_ADD;
        } else if (element == Elements.WOOD) {
            return this.CONFIG.ELEMENTS.WOOD.EFFECTS_TO_ADD;
        } else if (element == Elements.WATER) {
            return this.CONFIG.ELEMENTS.WATER.EFFECTS_TO_ADD;
        }
        return this.CONFIG.EFFECTS_TO_ADD;
    }

    @Override
    protected String[] getElementEffectsToRemove() {
        Element element = this.getRaceCache().getPrimaryElement();
        if (element == Elements.AIR) {
            return this.CONFIG.ELEMENTS.AIR.EFFECTS_TO_REMOVE;
        } else if (element == Elements.DARK) {
            return this.CONFIG.ELEMENTS.DARK.EFFECTS_TO_REMOVE;
        } else if (element == Elements.EARTH) {
            return this.CONFIG.ELEMENTS.EARTH.EFFECTS_TO_REMOVE;
        } else if (element == Elements.FIRE) {
            return this.CONFIG.ELEMENTS.FIRE.EFFECTS_TO_REMOVE;
        } else if (element == Elements.ICE) {
            return this.CONFIG.ELEMENTS.ICE.EFFECTS_TO_REMOVE;
        } else if (element == Elements.LIGHT) {
            return this.CONFIG.ELEMENTS.LIGHT.EFFECTS_TO_REMOVE;
        } else if (element == Elements.LIGHTNING) {
            return this.CONFIG.ELEMENTS.LIGHTNING.EFFECTS_TO_REMOVE;
        } else if (element == Elements.POISON) {
            return this.CONFIG.ELEMENTS.POISON.EFFECTS_TO_REMOVE;
        } else if (element == Elements.VOID) {
            return this.CONFIG.ELEMENTS.VOID.EFFECTS_TO_REMOVE;
        } else if (element == Elements.WOOD) {
            return this.CONFIG.ELEMENTS.WOOD.EFFECTS_TO_REMOVE;
        } else if (element == Elements.WATER) {
            return this.CONFIG.ELEMENTS.WATER.EFFECTS_TO_REMOVE;
        }
        return this.CONFIG.EFFECTS_TO_REMOVE;
    }

    @Override
    public ConfigDDD getDDDConfig() {
        Element element = this.getRaceCache().getPrimaryElement();
        if (element == Elements.AIR) {
            return this.CONFIG.ELEMENTS.AIR.COMPAT.DDD;
        } else if (element == Elements.DARK) {
            return this.CONFIG.ELEMENTS.DARK.COMPAT.DDD;
        } else if (element == Elements.EARTH) {
            return this.CONFIG.ELEMENTS.EARTH.COMPAT.DDD;
        } else if (element == Elements.FIRE) {
            return this.CONFIG.ELEMENTS.FIRE.COMPAT.DDD;
        } else if (element == Elements.ICE) {
            return this.CONFIG.ELEMENTS.ICE.COMPAT.DDD;
        } else if (element == Elements.LIGHT) {
            return this.CONFIG.ELEMENTS.LIGHT.COMPAT.DDD;
        } else if (element == Elements.LIGHTNING) {
            return this.CONFIG.ELEMENTS.LIGHTNING.COMPAT.DDD;
        } else if (element == Elements.POISON) {
            return this.CONFIG.ELEMENTS.POISON.COMPAT.DDD;
        } else if (element == Elements.VOID) {
            return this.CONFIG.ELEMENTS.VOID.COMPAT.DDD;
        } else if (element == Elements.WOOD) {
            return this.CONFIG.ELEMENTS.WOOD.COMPAT.DDD;
        } else if (element == Elements.WATER) {
            return this.CONFIG.ELEMENTS.WATER.COMPAT.DDD;
        }
        return this.CONFIG.COMPAT.DDD;
    }

    @Override
    protected String[] getElementDamageTypesToIgnore() {
        Element element = this.getRaceCache().getPrimaryElement();
        if (element == Elements.AIR) {
            return this.CONFIG.ELEMENTS.AIR.DAMAGE_TYPES_TO_IGNORE;
        } else if (element == Elements.DARK) {
            return this.CONFIG.ELEMENTS.DARK.DAMAGE_TYPES_TO_IGNORE;
        } else if (element == Elements.EARTH) {
            return this.CONFIG.ELEMENTS.EARTH.DAMAGE_TYPES_TO_IGNORE;
        } else if (element == Elements.FIRE) {
            return this.CONFIG.ELEMENTS.FIRE.DAMAGE_TYPES_TO_IGNORE;
        } else if (element == Elements.ICE) {
            return this.CONFIG.ELEMENTS.ICE.DAMAGE_TYPES_TO_IGNORE;
        } else if (element == Elements.LIGHT) {
            return this.CONFIG.ELEMENTS.LIGHT.DAMAGE_TYPES_TO_IGNORE;
        } else if (element == Elements.LIGHTNING) {
            return this.CONFIG.ELEMENTS.LIGHTNING.DAMAGE_TYPES_TO_IGNORE;
        } else if (element == Elements.POISON) {
            return this.CONFIG.ELEMENTS.POISON.DAMAGE_TYPES_TO_IGNORE;
        } else if (element == Elements.VOID) {
            return this.CONFIG.ELEMENTS.VOID.DAMAGE_TYPES_TO_IGNORE;
        } else if (element == Elements.WOOD) {
            return this.CONFIG.ELEMENTS.WOOD.DAMAGE_TYPES_TO_IGNORE;
        } else if (element == Elements.WATER) {
            return this.CONFIG.ELEMENTS.WATER.DAMAGE_TYPES_TO_IGNORE;
        }
        return this.CONFIG.DAMAGE_TYPES_TO_IGNORE;
    }

    @Override
    public void whileTransformed() {
        super.whileTransformed();
        this.checkMount();
    }

    @Override
    public boolean isAttacked(DamageSource source, float dmg) {
        if (EntityHelper.isServerWorld(this.getEntity())) {
            boolean result = DamageTypeConfigParser.parseDamageTypeConfig(0, source, dmg, this.raceCache.getPrimaryElement(), this.getElementDamageTypesToIgnore())
                    .getFirst();
            return !result;
        }
        return true;
    }

    @Override
    public float isHurt(DamageSource source, float dmg) {
        return dmg * DamageTypeConfigParser.parseDamageTypeConfig(1, source, dmg, this.raceCache.getPrimaryElement(), this.getElementDamageTypesToIgnore())
                .getSecond();
    }

    @Override
    public float isDamaged(DamageSource source, float dmg) {
        return dmg * DamageTypeConfigParser.parseDamageTypeConfig(2, source, dmg, this.raceCache.getPrimaryElement(), this.getElementDamageTypesToIgnore())
                .getSecond();
    }

    @Override
    public void endTransformation() {
        AttributeHelper.removeAttributes(this.getEntity(), UUID.fromString("1c9ba72a-a558-4ccc-a997-777bf3a9859a"));
        PotionHelper.removeAllPotionEffectsFromConfig(this.getEntity(), this.getElementEffectsToAdd());
    }

    @Override
    public float hurtEntity(EntityLivingBase target, DamageSource source, float dmg) {
        if (!this.CONFIG.BAREHAND_COMBAT) {
            return dmg;
        }
        if (!((source instanceof EntityDamageSourceIndirect) || source.isExplosion() || source.isMagicDamage() || source.isProjectile())) {
            if ((dmg > 0)) {
                final ItemStack stack1 = this.getEntity().getHeldItemMainhand();
                final ItemStack stack2 = this.getEntity().getHeldItemOffhand();
                boolean mainhandCountsAsBare = stack1.isEmpty();
                boolean offhandCountsAsBare = stack2.isEmpty();
                if (!mainhandCountsAsBare) {
                    Item item = stack1.getItem();
                    String regName = item.getRegistryName().toString();
                    String itemType = item instanceof ItemBlock ? "block" : ConfigEquipmentObject.getItemType(stack1);
                    if (itemType.isEmpty()) {
                        itemType = "item";
                    }
                    if (!itemType.isEmpty()) {
                        final String ItemMaterial = ConfigEquipmentObject.getItemMaterial(stack1).toLowerCase();
                        if (!(item instanceof ItemArmor)) {
                            final String hand = "mainhand";
                            String[] mS = new String[]{
                                    regName + ":" + hand,
                                    regName,
                                    "ObjectMaterial:" + ItemMaterial + ":" + hand + ":" + itemType,
                                    "ObjectMaterial:" + ItemMaterial + ":" + hand + ":" + "tool",
                                    "ObjectMaterial:" + ItemMaterial + ":" + "hand" + ":" + itemType,
                                    "ObjectMaterial:" + ItemMaterial + ":" + "hand" + ":" + "tool",
                                    "ObjectMaterial:" + ItemMaterial + ":" + itemType,
                                    "ObjectMaterial:" + ItemMaterial + ":" + "tool",
                                    "ObjectMaterial:" + ItemMaterial + ":" + hand,
                                    "ObjectMaterial:" + ItemMaterial + ":" + "hand",
                                    "ObjectMaterial:" + ItemMaterial,
                                    };
                            final ConfigEquipmentObject main = ConfigHelper.TrinketConfigStorage.getListEntry(ConfigHelper.TrinketConfigStorage.BareHandedItems, (k, v) -> v.doesItemMatchEntry(stack1), mS);
                            if (main != null) {
                                mainhandCountsAsBare = true;
                                dmg += main.getEquipmentWeight();
                            }
                        }
                    }
                }
                if (!offhandCountsAsBare) {
                    Item item = stack2.getItem();
                    String regName = item.getRegistryName().toString();
                    String itemType = item instanceof ItemBlock ? "block" : ConfigEquipmentObject.getItemType(stack2);
                    if (itemType.isEmpty()) {
                        itemType = "item";
                    }
                    if (!itemType.isEmpty()) {
                        final String ItemMaterial = ConfigEquipmentObject.getItemMaterial(stack2).toLowerCase();
                        if (!(item instanceof ItemArmor)) {
                            final String hand = "offhand";
                            String[] mS = new String[]{
                                    regName + ":" + hand,
                                    regName,
                                    "ObjectMaterial:" + ItemMaterial + ":" + hand + ":" + itemType,
                                    "ObjectMaterial:" + ItemMaterial + ":" + hand + ":" + "tool",
                                    "ObjectMaterial:" + ItemMaterial + ":" + "hand" + ":" + itemType,
                                    "ObjectMaterial:" + ItemMaterial + ":" + "hand" + ":" + "tool",
                                    "ObjectMaterial:" + ItemMaterial + ":" + itemType,
                                    "ObjectMaterial:" + ItemMaterial + ":" + "tool",
                                    "ObjectMaterial:" + ItemMaterial + ":" + hand,
                                    "ObjectMaterial:" + ItemMaterial + ":" + "hand",
                                    "ObjectMaterial:" + ItemMaterial,
                                    };
                            final ConfigEquipmentObject main = ConfigHelper.TrinketConfigStorage.getListEntry(ConfigHelper.TrinketConfigStorage.BareHandedItems, (k, v) -> v.doesItemMatchEntry(stack2), mS);
                            if (main != null) {
                                offhandCountsAsBare = true;
                                dmg += (float) main.getEquipmentWeight();
                            }
                        }
                    }
                }
                if (mainhandCountsAsBare && offhandCountsAsBare) {
                    dmg += (float) this.CONFIG.BAREHAND_COMBAT_BONUS;
                }
            }
        }
        return dmg;
    }

    @Override
    public boolean mountEntity(Entity mount) {
        return this.isMountAllowed(mount, this.CONFIG.CAN_MOUNT, this.CONFIG.CAN_CONTROL_BOATS, this.CONFIG.MOUNT_WHITELIST, this.CONFIG.MOUNT_BLACKLIST);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IRenderRaceHandler getRaceRenderer() {
        if (this.RendererRace == null) {
            this.RendererRace = new RaceFaelisRenderer(this.getEntity(), this);
        }
        return this.RendererRace;
    }

    public static void applyMilkBonus(EntityLivingBase entity, EntityProperties prop, ItemStack stack) {
        try {
            final FaelisConfig faelisConfig = TrinketsConfig.SERVER.RACES.FAELIS;
            if (prop.getCurrentRaceCache().compareRace(EntityRaces.faelis) && faelisConfig.MILK_BONUS) {
                final String[] milkList = faelisConfig.MILK;
                for (final String milk : milkList) {
                    final MilkEntry entry = new MilkEntry(milk);
                    if (!entry.doesItemMatchEntry(stack)) {
                        continue;
                    }
                    if (EntityHelper.isServerWorld(entity)) {
                        final Potion invigorated = ModPotionTypes.TrinketPotions.get(ModPotionTypes.invigorated);
                        if (invigorated != null) {
                            entity.addPotionEffect(new PotionEffect(invigorated, entry.getDuration(faelisConfig.MILK_BONUS_DURATION), entry.getAmplifier(), false, false));
                        }
                        for (final String potID : faelisConfig.MILK_BUFFS) {
                            final PotionHolder potion = PotionHelper.getPotionHolder(potID);
                            if (potion.getPotion() != null) {
                                entity.addPotionEffect(potion.getPotionEffect());
                            }
                        }
                    }
                    break;
                }
            }
        } catch (final Exception e) {
            e.printStackTrace();
        }
    }
}
