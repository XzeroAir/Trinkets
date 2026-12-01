package xzeroair.trinkets.util.rules;

import com.google.gson.JsonPrimitive;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.magic.MagicStats;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.races.EntityRace;
import xzeroair.trinkets.util.compat.SeasonCompat;
import xzeroair.trinkets.util.compat.SurvivalCompat;
import xzeroair.trinkets.util.compat.SwimmingSizeCompat;

import java.util.List;
import java.util.Set;

/** Reads live entity values for rule conditions, caching biome lookups for that evaluation. */
public class RuleEntity implements RuleJson.EntityInput {

    protected EntityLivingBase entity;
    protected DamageSource source;
    protected boolean biomeRead;
    protected Biome biome;
    protected Set<BiomeDictionary.Type> types;

    public RuleEntity(EntityLivingBase entity) {
        this(entity, null);
    }

    public RuleEntity(EntityLivingBase entity, DamageSource source) {
        this.entity = entity;
        this.source = source;
    }

    @Override
    public RuleJson.EntityInput subject(String subject) {
        if (subject.equals(RuleJson.RECEIVER)) {
            return this.entity == null ? null : this;
        }
        return RuleSubject.resolve(this.entity, this.source, subject);
    }

    @Override
    public Boolean nbt(List<Object> path, boolean exists, JsonPrimitive value) {
        return this.entity == null ? null : new RuleSubject(this.entity, "entity", null).nbt(path, exists, value);
    }

    @Override
    public RuleJson.EntityInput role(String role) {
        if (role.equals("receiver")) {
            return this.entity == null ? null : this;
        }
        if (this.source == null) {
            return null;
        }
        Entity selected = role.equals("attacker") ? this.source.getTrueSource() : role.equals("immediate") ? this.source.getImmediateSource() : null;
        return selected instanceof EntityLivingBase ? new RuleEntity((EntityLivingBase) selected) : null;
    }

    public double number(String input, String name, boolean percent) {
        if (this.entity == null) {
            return Double.NaN;
        }
        double value, maximum;
        switch (input) {
            case "temperature":
                return SurvivalCompat.getTemperature(this.entity);
            case "oxygen":
                return this.entity.getAir();
            case "level":
                return this.entity instanceof EntityPlayer ? ((EntityPlayer) this.entity).experienceLevel : Double.NaN;
            case "dimension":
                return this.entity.dimension;
            case "y":
                return this.entity.posY;
            case "fallDistance":
                return this.entity.fallDistance;
            case "light":
                return this.entity.world == null ? Double.NaN : this.entity.world.getLightFromNeighbors(this.entity.getPosition());
            case "timeOfDay":
                return this.entity.world == null ? Double.NaN : Math.floorMod(this.entity.world.getWorldTime(), 24000L);
            case "equipmentWeight":
                EntityProperties properties = Capabilities.getEntityProperties(this.entity);
                return properties == null ? Double.NaN : properties.getRaceHandler().getEquipmentWeight();
            case "attribute":
                IAttributeInstance attribute = this.entity.getAttributeMap().getAttributeInstanceByName(name);
                return attribute == null ? Double.NaN : attribute.getAttributeValue();
            case "health":
                value = this.entity.getHealth();
                maximum = this.entity.getMaxHealth();
                break;
            case "food":
                if (!(this.entity instanceof EntityPlayer)) {
                    return Double.NaN;
                }
                value = ((EntityPlayer) this.entity).getFoodStats().getFoodLevel();
                maximum = 20D;
                break;
            case "water":
                value = SurvivalCompat.getWater(this.entity);
                maximum = 20D;
                break;
            case "mana":
                MagicStats magic = Capabilities.getMagicStats(this.entity);
                if (magic == null) {
                    return Double.NaN;
                }
                value = magic.getMana();
                maximum = magic.getMaxMana();
                break;
            default:
                return Double.NaN;
        }
        return percent ? maximum > 0D && Double.isFinite(maximum) ? value / maximum * 100D : Double.NaN : value;
    }

    public Boolean test(String input, String name) {
        if (this.entity == null) {
            return null;
        }
        if (input.equals("id")) {
            return new RuleSubject(this.entity, "entity", null).test(input, name);
        }
        if (input.equals("race")) {
            EntityProperties properties = Capabilities.getEntityProperties(this.entity);
            if (properties == null || properties.getCurrentRace() == null || properties.getCurrentRace()
                    .getRegistryName() == null || !EntityRace.Registry.containsKey(new ResourceLocation(name))) {
                return null;
            }
            return name.equals(properties.getCurrentRace().getRegistryName().toString());
        }
        if (input.equals("element")) {
            String element;
            if (this.entity instanceof EntityPlayer) {
                EntityProperties properties = Capabilities.getEntityProperties(this.entity);
                if (properties == null || properties.getCurrentRaceCache() == null || properties.getCurrentRaceCache()
                        .getPrimaryElement() == null) {
                    return null;
                }
                element = properties.getCurrentRaceCache().getPrimaryElement().getName();
            } else {
                ResourceLocation id = EntityList.getKey(this.entity);
                element = id == null ? null : RuleElements.current.get(id.toString());
            }
            return element == null || !RuleJson.ELEMENTS.contains(element) ? null : name.equals(element);
        }
        if (input.equals("equipment")) {
            return this.test(input, name, null);
        }
        if (input.equals("state")) {
            EntityProperties properties;
            switch (name) {
                case "inWater":
                    return this.entity.isInWater();
                case "inLava":
                    return this.entity.isInLava();
                case "inFluid":
                    return this.entity.world == null ? null : this.entity.world.containsAnyLiquid(this.entity.getEntityBoundingBox());
                case "onGround":
                    return this.entity.onGround;
                case "sprinting":
                    return this.entity.isSprinting();
                case "sneaking":
                    return this.entity.isSneaking();
                case "riding":
                    return this.entity.isRiding();
                case "beingRidden":
                    return this.entity.isBeingRidden();
                case "onLadder":
                    return this.entity.isOnLadder();
                case "climbing":
                    if (this.entity.isOnLadder()) {
                        return true;
                    }
                    properties = Capabilities.getEntityProperties(this.entity);
                    return properties == null ? null : properties.getRaceHandler().isClimbing();
                case "burning":
                    return this.entity.isBurning();
                case "wet":
                    return this.entity.isWet();
                case "usingItem":
                    return this.entity.isHandActive();
                case "blocking":
                    return this.entity.isActiveItemStackBlocking();
                case "drawingBow":
                    return this.entity.isHandActive() && !this.entity.getActiveItemStack()
                            .isEmpty() && this.entity.getActiveItemStack().getItemUseAction() == EnumAction.BOW;
                case "sleeping":
                    return this.entity.isPlayerSleeping();
                case "underOpenSky":
                    return this.entity.world == null ? null : this.entity.world.canSeeSky(this.entity.getPosition());
                case "rainingAtEntity":
                    return this.entity.world == null ? null : this.entity.world.isRainingAt(this.entity.getPosition());
                case "mainhandEmpty":
                    return this.entity.getHeldItemMainhand().isEmpty();
                case "offhandEmpty":
                    return this.entity.getHeldItemOffhand().isEmpty();
                case "emptyHands":
                    return this.entity.getHeldItemMainhand().isEmpty() && this.entity.getHeldItemOffhand().isEmpty();
                case "equipmentWeightExempt":
                    properties = Capabilities.getEntityProperties(this.entity);
                    return properties == null ? null : properties.getRaceHandler().isEquipmentWeightExempt();
                case "flying":
                    return this.entity instanceof EntityPlayer ? ((EntityPlayer) this.entity).capabilities.isFlying : null;
                case "gliding":
                    if (this.entity.isElytraFlying()) {
                        return true;
                    }
                    properties = Capabilities.getEntityProperties(this.entity);
                    return properties == null ? null : properties.getRaceHandler().isGliding();
                case "swimming":
                    if (SwimmingSizeCompat.hasExternalSwimmingMod()) {
                        return SwimmingSizeCompat.isSwimming(this.entity);
                    }
                    properties = Capabilities.getEntityProperties(this.entity);
                    return properties == null ? null : properties.getRaceHandler().isSwimming();
                default:
                    return null;
            }
        }
        if (input.equals("season")) {
            String season = SeasonCompat.getSeason(this.entity.world);
            return season == null ? null : name.equals(season);
        }
        if (input.equals("weather")) {
            if (this.entity.world == null) {
                return null;
            }
            if (name.equals("raining")) {
                return this.entity.world.isRaining();
            }
            if (name.equals("thundering")) {
                return this.entity.world.isThundering();
            }
            return null;
        }
        if (input.equals("gender")) {
            EntityProperties properties = Capabilities.getEntityProperties(this.entity);
            if (properties == null) {
                return null;
            }
            int gender = properties.getRaceHandler().getGender();
            if (gender < 0 || gender > 2) {
                return null;
            }
            return name.equals(gender == 0 ? "Normal" : gender == 1 ? "Male" : "Female");
        }
        if (input.equals("potion")) {
            Potion potion = Potion.getPotionFromResourceLocation(name);
            return potion == null ? null : this.entity.isPotionActive(potion);
        }
        if (!this.biomeRead) {
            this.biomeRead = true;
            if (this.entity.world != null) {
                this.biome = this.entity.world.getBiome(this.entity.getPosition());
            }
        }
        if (this.biome == null) {
            return null;
        }
        if (input.equals("biome")) {
            return this.biome.getRegistryName() == null ? null : name.equals(this.biome.getRegistryName().toString());
        }
        if (input.equals("biomeType")) {
            if (this.types == null) {
                this.types = BiomeDictionary.getTypes(this.biome);
            }
            for (BiomeDictionary.Type type : this.types)
                if (name.equals(type.toString())) {
                    return true;
                }
            return false;
        }
        return null;
    }

    @Override
    public Boolean test(String input, String name, String slot) {
        if (!input.equals("equipment")) {
            return slot == null ? this.test(input, name) : null;
        }
        if (this.entity == null) {
            return null;
        }
        Item item = Item.getByNameOrId(name);
        if (item == null) {
            return null;
        }
        for (EntityEquipmentSlot equipmentSlot : EntityEquipmentSlot.values()) {
            if (slot != null && !equipmentSlot.getName().equals(slot)) {
                continue;
            }
            ItemStack stack = this.entity.getItemStackFromSlot(equipmentSlot);
            if (!stack.isEmpty() && stack.getItem() == item) {
                return true;
            }
        }
        return false;
    }
}
