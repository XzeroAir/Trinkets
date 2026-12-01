package xzeroair.trinkets.races.goblin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.capabilities.race.RaceCache;
import xzeroair.trinkets.client.races.IRenderRaceHandler;
import xzeroair.trinkets.client.races.goblin.RaceGoblinRenderer;
import xzeroair.trinkets.entity.EntityAlphaWolf;
import xzeroair.trinkets.init.Elements;
import xzeroair.trinkets.init.EntityRaces;
import xzeroair.trinkets.races.EntityRacePropertiesHandler;
import xzeroair.trinkets.races.goblin.config.GoblinConfig;
import xzeroair.trinkets.traits.abilities.AbilityClimbing;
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
import xzeroair.trinkets.traits.abilities.other.AbilityWolfMount;
import xzeroair.trinkets.traits.elements.Element;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.config.compat.ConfigDDD;
import xzeroair.trinkets.util.config.race.ConfigRaceEquipmentWeight;
import xzeroair.trinkets.util.damage.DamageTypeConfigParser;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.helpers.PotionHelper;

import javax.annotation.Nonnull;

public class RaceGoblin extends EntityRacePropertiesHandler {

    private final GoblinConfig CONFIG = TrinketsConfig.SERVER.RACES.GOBLIN;

    public RaceGoblin(@Nonnull EntityLivingBase e, @Nonnull EntityProperties properties) {
        super(e, properties, new RaceCache(EntityRaces.goblin));
    }

    public RaceGoblin(@Nonnull EntityLivingBase e, @Nonnull EntityProperties properties, @Nonnull RaceCache raceCache) {
        super(e, properties, raceCache);
    }

    @Override
    public void registerRaceAbilities() {
        this.addAbility(new AbilityClimbing(this.CONFIG.ABILITIES.CLIMBING));
        this.addAbility(new AbilityWolfMount(this.CONFIG.ABILITIES.WOLF_RIDER));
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
    public void targetedByEnemy(EntityLivingBase enemy) {
        if (this.CONFIG.FRIENDLY_CREEPERS) {
            if (enemy instanceof EntityCreeper) {
                ((EntityCreeper) enemy).setAttackTarget(null);
            }
        }
    }

    @Override
    public float isHurt(DamageSource source, float dmg) {
        float amount = dmg * DamageTypeConfigParser.parseDamageTypeConfig(1, source, dmg,
                this.raceCache.getPrimaryElement(), this.getElementDamageTypesToIgnore()).getSecond();
        return this.applyHurtRules(source, amount);
    }

    @Override
    public float applyHurtRules(DamageSource source, float damage) {
        if (this.CONFIG.NATURAL_RESISTANCE_TO_EXPLOSIVES) {
            if (source.isExplosion()) {
                final float maxHP = this.getEntity().getHealth();
                final float modifier = ((maxHP * 100) / 20F) * 0.01F;
                final float clampModifier = MathHelper.clamp(modifier, 0.01F, 1F);
                return damage * clampModifier;
            }
            if (source.isFireDamage()) {
                float modifier = 0.8F;
                if (source.getDamageType().equals(DamageSource.LAVA.getDamageType())) {
                    modifier = 0.5f;
                }
                return damage * modifier;
            }
        }
        return damage;
    }

    @Override
    public boolean attackedEntity(EntityLivingBase target, DamageSource source, float dmg) {
        boolean attack = super.attackedEntity(target, source, dmg);
        if (this.CONFIG.CREEPERS_EXPLODE_ON_CONTACT) {
            if (attack) {
                if (target instanceof EntityCreeper) {
                    if (!((EntityCreeper) target).hasIgnited()) {
                        ((EntityCreeper) target).ignite();
                    }
                    if (((EntityCreeper) target).getCreeperState() == -1) {
                        ((EntityCreeper) target).setCreeperState(1);
                    }
                }
            }
        }
        return attack;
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
    public boolean isAttacked(DamageSource source, float dmg) {
        if (EntityHelper.isServerWorld(this.getEntity())) {
            boolean result = DamageTypeConfigParser.parseDamageTypeConfig(0, source, dmg, this.raceCache.getPrimaryElement(), this.getElementDamageTypesToIgnore())
                    .getFirst();
            return !result;
        }
        return true;
    }

    @Override
    public float isDamaged(DamageSource source, float dmg) {
        return dmg * DamageTypeConfigParser.parseDamageTypeConfig(2, source, dmg, this.raceCache.getPrimaryElement(), this.getElementDamageTypesToIgnore())
                .getSecond();
    }

    @Override
    public void endTransformation() {
        PotionHelper.removeAllPotionEffectsFromConfig(this.getEntity(), this.getElementEffectsToAdd());
    }


    @Override
    public void onLogout() {
        if (this.getProperties().getCurrentRaceCache().compareRace(EntityRaces.goblin)
                && this.getEntity().getRidingEntity() instanceof EntityAlphaWolf) {
            this.getEntity().dismountRidingEntity();
        }
    }

    @Override
    public boolean mountEntity(Entity mount) {
        return this.isMountAllowed(mount, this.CONFIG.CAN_MOUNT, this.CONFIG.CAN_CONTROL_BOATS, this.CONFIG.MOUNT_WHITELIST, this.CONFIG.MOUNT_BLACKLIST);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IRenderRaceHandler getRaceRenderer() {
        if (this.RendererRace == null) {
            this.RendererRace = new RaceGoblinRenderer(this.getEntity(), this);
        }
        return this.RendererRace;
    }

}
