package xzeroair.trinkets.races.slime;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.capabilities.race.RaceCache;
import xzeroair.trinkets.client.races.IRenderRaceHandler;
import xzeroair.trinkets.client.races.slime.RaceSlimeRenderer;
import xzeroair.trinkets.init.Elements;
import xzeroair.trinkets.init.EntityRaces;
import xzeroair.trinkets.races.EntityRacePropertiesHandler;
import xzeroair.trinkets.races.slime.config.SlimeConfig;
import xzeroair.trinkets.traits.abilities.AbilityBouncy;
import xzeroair.trinkets.traits.abilities.AbilitySummonSlime;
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
import xzeroair.trinkets.util.config.compat.ConfigDDD;
import xzeroair.trinkets.util.config.race.ConfigRaceEquipmentWeight;
import xzeroair.trinkets.util.damage.DamageTypeConfigParser;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.helpers.PotionHelper;

import javax.annotation.Nonnull;

public class RaceSlime extends EntityRacePropertiesHandler {

    private final SlimeConfig CONFIG = TrinketsConfig.SERVER.RACES.SLIME;

    public RaceSlime(@Nonnull EntityLivingBase entity, @Nonnull EntityProperties properties) {
        super(entity, properties, new RaceCache(EntityRaces.slime));
    }

    public RaceSlime(@Nonnull EntityLivingBase entity, @Nonnull EntityProperties properties, @Nonnull RaceCache raceCache) {
        super(entity, properties, raceCache);
    }

    @Override
    public SoundEvent getStepSound() {
        return SoundEvents.BLOCK_SLIME_STEP;
    }

    @Override
    public int getTargetHeight() {
        return this.getHealthScaledSize(super.getTargetHeight());
    }

    @Override
    public int getTargetWidth() {
        return this.getHealthScaledSize(super.getTargetWidth());
    }

    private int getHealthScaledSize(int configuredSize) {
        if (!this.CONFIG.SCALE_SIZE_WITH_HEALTH) {
            return configuredSize;
        }
        if (EntityHelper.isCreative(this.getEntity()) || EntityHelper.isSpectator(this.getEntity())) {
            return configuredSize;
        }
        final float maxHealth = this.getEntity().getMaxHealth();
        if (maxHealth <= 0F) {
            return configuredSize;
        }
        final float health = MathHelper.clamp(this.getEntity().getHealth() / maxHealth, 0.1F, 1F);
        return Math.round(configuredSize * (0.25F + (((health - 0.1F) / 0.9F) * 0.75F)));
    }

    @Override
    public void registerRaceAbilities() {
        this.addAbility(new AbilityBouncy(this.CONFIG.ABILITIES.BOUNCY));
        this.addAbility(new AbilitySummonSlime(this.CONFIG.ABILITIES.SUMMON_SLIME));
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
    public boolean isAttacked(DamageSource source, float damage) {
        if (EntityHelper.isServerWorld(this.getEntity())) {
            return !DamageTypeConfigParser.parseDamageTypeConfig(0, source, damage, this.getRaceCache()
                    .getPrimaryElement(), this.getElementDamageTypesToIgnore()).getFirst();
        }
        return true;
    }

    @Override
    public float isHurt(DamageSource source, float damage) {
        return damage * DamageTypeConfigParser.parseDamageTypeConfig(1, source, damage, this.getRaceCache()
                .getPrimaryElement(), this.getElementDamageTypesToIgnore()).getSecond();
    }

    @Override
    public float isDamaged(DamageSource source, float damage) {
        return damage * DamageTypeConfigParser.parseDamageTypeConfig(2, source, damage, this.getRaceCache()
                .getPrimaryElement(), this.getElementDamageTypesToIgnore()).getSecond();
    }

    @Override
    public void endTransformation() {
        PotionHelper.removeAllPotionEffectsFromConfig(this.getEntity(), this.getElementEffectsToAdd());
    }


    @Override
    public boolean mountEntity(Entity mount) {
        return this.isMountAllowed(mount, this.CONFIG.CAN_MOUNT, this.CONFIG.CAN_CONTROL_BOATS, this.CONFIG.MOUNT_WHITELIST, this.CONFIG.MOUNT_BLACKLIST);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IRenderRaceHandler getRaceRenderer() {
        if (this.RendererRace == null) {
            this.RendererRace = new RaceSlimeRenderer(this.getEntity(), this);
        }
        return this.RendererRace;
    }
}
