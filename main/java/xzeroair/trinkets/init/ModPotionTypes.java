package xzeroair.trinkets.init;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionType;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.capabilities.race.RaceCache;
import xzeroair.trinkets.items.base.BasePotion;
import xzeroair.trinkets.items.potions.*;
import xzeroair.trinkets.races.EntityRace;
import xzeroair.trinkets.traits.elements.Element;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.TrinketsRegistryNames;
import xzeroair.trinkets.util.config.ConfigHelper;
import xzeroair.trinkets.util.config.ConfigHelper.ConfigObject;
import xzeroair.trinkets.util.helpers.PotionHelper;

import java.util.HashMap;

public class ModPotionTypes {

    public static final String baseSparkling = "sparkling";
    public static final String enhancedGlittering = "glittering";
    public static final String advancedGlowing = "glowing";
    public static final String iceResist = "ice_resistance";
    public static final String lightningResist = "lightning_resistance";
    public static final String bleed = "bleed";
    public static final String paralysis = "paralysis";
    public static final String invigorated = "invigorated";
    public static final String manaSuppression = "mana_suppression";
    public static final String manaDrain = "mana_drain";

    public static final String dragon = TrinketsRegistryNames.ModRaces.DRAGON;
    public static final String dragon_fire = TrinketsRegistryNames.ModRaces.DRAGON + "_" + TrinketsRegistryNames.ModElements.FIRE;
    public static final String dragon_ice = TrinketsRegistryNames.ModRaces.DRAGON + "_" + TrinketsRegistryNames.ModElements.ICE;
    public static final String dragon_lightning = TrinketsRegistryNames.ModRaces.DRAGON + "_" + TrinketsRegistryNames.ModElements.LIGHTNING;

    public static HashMap<String, Potion> TrinketPotions = new HashMap();
    public static HashMap<String, PotionType> TrinketPotionTypes = new HashMap();
    public static HashMap<String, PotionObject> TrinketPotionObjects = new HashMap();
    public static HashMap<String, PotionObject> TrinketRacePotionObjects = new HashMap();

    // Register the effect without bottled potions or brewing recipes.
    public static Potion registerPotionEffect(String potionName, int color, int duration, boolean isBadEffect) {
        return registerPotionEffect(new BasePotion(potionName, color, duration, isBadEffect));
    }

    // Register only the effect for the given namespace.
    public static Potion registerPotionEffect(String modid, String potionName, int color, int duration, boolean isBadEffect) {
        return registerPotionEffect(new BasePotion(modid, potionName, color, duration, isBadEffect));
    }

    // Register only the effect, and track T&B effects for later lookup.
    public static Potion registerPotionEffect(Potion potion) {
        ForgeRegistries.POTIONS.register(potion);
        final boolean isInternal = potion.getRegistryName() != null && potion.getRegistryName()
                .getNamespace()
                .contentEquals(Reference.MODID);
        if (isInternal) {
            TrinketPotions.put(potion.getRegistryName().getPath(), potion);
        }
        return potion;
    }

    // Effects with no bottled potion or brewing recipe.
    public static void registerPotionEffects() {
        registerPotionEffect(new BleedPotion(bleed, 0, 8912896, true));
        registerPotionEffect(new ParalysisPotion(paralysis, 0, 12648447, true));
        registerPotionEffect(new InvigoratedPotion(invigorated, 0, 16309159, false));
        registerPotionEffect(new ManaPotion(manaSuppression, 0, 5259360, true));
        registerPotionEffect(new ManaPotion(manaDrain, 0, 5255296, true));
    }

    // Create a base PotionObject for later effect and bottled potion registration.
    protected static PotionObject createBasePotion(String potionName, int color, int duration, Ingredient craftingIngredient) {
        return createBasePotion(potionName, color, duration, false, craftingIngredient);
    }

    // Create a base PotionObject with explicit bad-effect behavior.
    protected static PotionObject createBasePotion(String potionName, int color, int duration, boolean isBadEffect, Ingredient craftingIngredient) {
        return createBasePotion(potionName, color, duration, duration * 3, isBadEffect, craftingIngredient);
    }

    // Create a base PotionObject with a custom extended duration.
    protected static PotionObject createBasePotion(String potionName, int color, int duration, int extendedDuration, Ingredient craftingIngredient) {
        return createBasePotion(potionName, color, duration, extendedDuration, false, craftingIngredient);
    }

    // Create a base PotionObject in the T&B namespace.
    protected static PotionObject createBasePotion(String potionName, int color, int duration, int extendedDuration, boolean isBadEffect, Ingredient craftingIngredient) {
        return createBasePotion(Reference.MODID, potionName, color, duration, extendedDuration, isBadEffect, craftingIngredient);
    }

    // Wrap a new BasePotion using the default extended duration.
    public static PotionObject createBasePotion(String modid, String potionName, int color, int duration, boolean isBadEffect, Ingredient craftingIngredient) {
        final Potion potion = new BasePotion(potionName, color, duration, isBadEffect);
        return getBasePotionObject(potion, modid, potionName, color, duration, craftingIngredient);
    }

    // Wrap a new BasePotion with an explicit extended duration.
    public static PotionObject createBasePotion(String modid, String potionName, int color, int duration, int extendedDuration, boolean isBadEffect, Ingredient craftingIngredient) {
        final Potion potion = new BasePotion(potionName, color, duration, isBadEffect);
        return getBasePotionObject(potion, modid, potionName, color, duration, extendedDuration, craftingIngredient);
    }

    // Wrap an existing Potion for later bottled potion and recipe registration.
    public static PotionObject getBasePotionObject(Potion potionProduct, String modid, String potionName, int color, int duration, Ingredient craftingIngredient) {
        return getBasePotionObject(potionProduct, modid, potionName, color, duration, duration * 3, craftingIngredient);
    }

    // Create the base PotionObject and track it if it belongs to T&B.
    public static PotionObject getBasePotionObject(Potion potionProduct, String modid, String potionName, int color, int duration, int extendedDuration, Ingredient craftingIngredient) {
        final PotionObject obj = new PotionObject(potionProduct, modid, potionName, color, duration, extendedDuration, craftingIngredient);
        final boolean isInternal = modid.contentEquals(Reference.MODID);
        if (isInternal) {
            TrinketPotionObjects.put(obj.getName(), obj);
        }
        return obj;
    }

    // Create a new BasePotion brewed from another PotionType.
    protected static PotionObject createCompoundPotion(PotionType craftingBase, String potionName, int color, int duration, Ingredient craftingIngredient) {
        final Potion potion = new BasePotion(potionName, color, duration, false);
        return createCompoundPotion(potion, craftingBase, Reference.MODID, potionName, color, duration, duration * 3, craftingIngredient);
    }

    // Create a brewed BasePotion with a custom extended duration.
    protected static PotionObject createCompoundPotion(PotionType craftingBase, String potionName, int color, int duration, int extendedDuration, Ingredient craftingIngredient) {
        final Potion potion = new BasePotion(potionName, color, duration, false);
        return createCompoundPotion(potion, craftingBase, Reference.MODID, potionName, color, duration, extendedDuration, craftingIngredient);
    }

    // Brew an existing Potion using the default extended duration.
    protected static PotionObject createCompoundPotion(Potion potionProduct, PotionType craftingBase, String potionName, int color, int duration, Ingredient craftingIngredient) {
        return createCompoundPotion(potionProduct, craftingBase, Reference.MODID, potionName, color, duration, duration * 3, craftingIngredient);
    }

    // Brew an existing Potion with explicit durations in the T&B namespace.
    protected static PotionObject createCompoundPotion(Potion potionProduct, PotionType craftingBase, String potionName, int color, int duration, int extendedDuration, Ingredient craftingIngredient) {
        return createCompoundPotion(potionProduct, craftingBase, Reference.MODID, potionName, color, duration, extendedDuration, craftingIngredient);
    }

    // Create a brewed PotionObject for the given namespace using the default extended duration.
    public static PotionObject createCompoundPotion(Potion potionProduct, PotionType craftingBase, String modid, String potionName, int color, int duration, Ingredient craftingIngredient) {
        return createCompoundPotion(potionProduct, craftingBase, modid, potionName, color, duration, duration * 3, craftingIngredient);
    }

    // Create the brewed PotionObject and track it if it belongs to T&B.
    public static PotionObject createCompoundPotion(Potion potionProduct, PotionType craftingBase, String modid, String potionName, int color, int duration, int extendedDuration, Ingredient craftingIngredient) {
        final PotionObject obj = new PotionObject(potionProduct, craftingBase, modid, potionName, color, duration, extendedDuration, craftingIngredient);
        final boolean isInternal = modid.contentEquals(Reference.MODID);
        if (isInternal) {
            TrinketPotionObjects.put(obj.getName(), obj);
        }
        return obj;
    }

    // Create a race transformation PotionObject using the default extended duration.
    public static PotionObject createRacePotion(EntityRace race, Element element, PotionType craftingBase, int duration, Ingredient craftingIngredient) {
        return createRacePotion(race, element, craftingBase, duration, duration * 3, craftingIngredient);
    }

    // Create a race transformation PotionObject with an explicit extended duration.
    public static PotionObject createRacePotion(EntityRace race, Element element, PotionType craftingBase, int duration, int extendedDuration, Ingredient craftingIngredient) {
        return createRacePotion(race, element, craftingBase, duration, extendedDuration, false, craftingIngredient);
    }

    // Create the race effect and its bottled potion variants.
    public static PotionObject createRacePotion(EntityRace race, Element element, PotionType craftingBase, int duration, int extendedDuration, boolean isBadEffect, Ingredient craftingIngredient) {
        final String modid = race.getRegistryName().getNamespace().toString();
        final String name = race.getRegistryName()
                .getPath()
                .toString() + (element.equals(Elements.NEUTRAL) ? "" : "_" + element.getName());
        final int color = element.equals(Elements.NEUTRAL) ? race.getPrimaryColor() : element.getPrimaryColor();
        final Potion potion = new TransformationPotion(modid.toLowerCase(), name.toLowerCase(), color, duration, new RaceCache(race, element, element, true, duration, modid + ":" + name), PotionHelper.getPotionIconForRace(race, element));
        final PotionObject obj = createCompoundPotion(potion, craftingBase, modid.toLowerCase(), name.toLowerCase(), color, duration, extendedDuration, craftingIngredient);
        TrinketRacePotionObjects.put(obj.getName(), obj);
        return obj;
    }

    // Generate and register T&B's brewed potion content.
    public static void registerPotionTypes() {

        Trinkets.LOGGER.info("Generating Potions");

        createBasePotion(baseSparkling, 16777160, 0, Ingredient.fromItem(ModItems.crafting.glowing_powder)).registerWithPotion();
        createCompoundPotion(TrinketPotionObjects.get(baseSparkling)
                .getPotionType(), enhancedGlittering, 16777120, 0, Ingredient.fromItem(ModItems.crafting.glowing_ingot)).registerWithPotion();
        createCompoundPotion(TrinketPotionObjects.get(enhancedGlittering)
                .getPotionType(), advancedGlowing, 16777080, 0, Ingredient.fromItem(ModItems.crafting.glowing_gem)).registerWithPotion();
        if (TrinketsConfig.SERVER.POTIONS.ENABLED) {
            createCompoundPotion(new IceResistance(iceResist, TrinketsConfig.SERVER.POTIONS.ICE_RESISTANCE.Duration, 15132390, false), TrinketPotionObjects.get(advancedGlowing)
                    .getPotionType(), iceResist, 15132390, TrinketsConfig.SERVER.POTIONS.ICE_RESISTANCE.Duration, TrinketsConfig.SERVER.POTIONS.ICE_RESISTANCE.Duration * 8 / 3, getCatalyst(TrinketsConfig.SERVER.POTIONS.ICE_RESISTANCE.catalyst)).registerWithPotion();
            createCompoundPotion(new LightningResistance(lightningResist, TrinketsConfig.SERVER.POTIONS.LIGHTNING_RESISTANCE.Duration, 15132390, false), TrinketPotionObjects.get(advancedGlowing)
                    .getPotionType(), lightningResist, 15132390, TrinketsConfig.SERVER.POTIONS.LIGHTNING_RESISTANCE.Duration, TrinketsConfig.SERVER.POTIONS.LIGHTNING_RESISTANCE.Duration * 8 / 3, getCatalyst(TrinketsConfig.SERVER.POTIONS.LIGHTNING_RESISTANCE.catalyst)).registerWithPotion();
        }
        // Race transformation potions
        if (TrinketsConfig.SERVER.POTIONS.ENABLED && TrinketsConfig.SERVER.POTIONS.RACE_POTIONS_ENABLED) {
            createRacePotion(EntityRaces.human, Elements.NEUTRAL, TrinketPotionObjects.get(baseSparkling)
                    .getPotionType(), TrinketsConfig.SERVER.POTIONS.HUMAN.Duration, getCatalyst(TrinketsConfig.SERVER.POTIONS.HUMAN.catalyst)).registerWithPotion();
            createRacePotion(EntityRaces.fairy, Elements.NEUTRAL, TrinketPotionObjects.get(advancedGlowing)
                    .getPotionType(), TrinketsConfig.SERVER.POTIONS.FAIRY.Duration, getCatalyst(TrinketsConfig.SERVER.POTIONS.FAIRY.catalyst)).registerWithPotion();
            createRacePotion(EntityRaces.dwarf, Elements.NEUTRAL, TrinketPotionObjects.get(enhancedGlittering)
                    .getPotionType(), TrinketsConfig.SERVER.POTIONS.DWARF.Duration, getCatalyst(TrinketsConfig.SERVER.POTIONS.DWARF.catalyst)).registerWithPotion();
            createRacePotion(EntityRaces.titan, Elements.NEUTRAL, TrinketPotionObjects.get(advancedGlowing)
                    .getPotionType(), TrinketsConfig.SERVER.POTIONS.TITAN.Duration, getCatalyst(TrinketsConfig.SERVER.POTIONS.TITAN.catalyst)).registerWithPotion();
            createRacePotion(EntityRaces.goblin, Elements.NEUTRAL, TrinketPotionObjects.get(baseSparkling)
                    .getPotionType(), TrinketsConfig.SERVER.POTIONS.GOBLIN.Duration, getCatalyst(TrinketsConfig.SERVER.POTIONS.GOBLIN.catalyst)).registerWithPotion();
            createRacePotion(EntityRaces.elf, Elements.NEUTRAL, TrinketPotionObjects.get(enhancedGlittering)
                    .getPotionType(), TrinketsConfig.SERVER.POTIONS.ELF.Duration, getCatalyst(TrinketsConfig.SERVER.POTIONS.ELF.catalyst)).registerWithPotion();
            createRacePotion(EntityRaces.faelis, Elements.NEUTRAL, TrinketPotionObjects.get(enhancedGlittering)
                    .getPotionType(), TrinketsConfig.SERVER.POTIONS.FAELIS.Duration, getCatalyst(TrinketsConfig.SERVER.POTIONS.FAELIS.catalyst)).registerWithPotion();
            createRacePotion(EntityRaces.dragon, Elements.NEUTRAL, TrinketPotionObjects.get(advancedGlowing)
                    .getPotionType(), TrinketsConfig.SERVER.POTIONS.DRAGON.Duration, getCatalyst(TrinketsConfig.SERVER.POTIONS.DRAGON.catalyst)).registerWithPotion();
            createRacePotion(EntityRaces.dragon, Elements.FIRE, TrinketPotionObjects.get(dragon)
                    .getPotionType(), TrinketsConfig.SERVER.POTIONS.DRAGON.FIRE.Duration, getCatalyst(TrinketsConfig.SERVER.POTIONS.DRAGON.FIRE.catalyst)).registerWithPotion();
            createRacePotion(EntityRaces.dragon, Elements.ICE, TrinketPotionObjects.get(dragon)
                    .getPotionType(), TrinketsConfig.SERVER.POTIONS.DRAGON.ICE.Duration, getCatalyst(TrinketsConfig.SERVER.POTIONS.DRAGON.ICE.catalyst)).registerWithPotion();
            createRacePotion(EntityRaces.dragon, Elements.LIGHTNING, TrinketPotionObjects.get(dragon)
                    .getPotionType(), TrinketsConfig.SERVER.POTIONS.DRAGON.LIGHTNING.Duration, getCatalyst(TrinketsConfig.SERVER.POTIONS.DRAGON.LIGHTNING.catalyst)).registerWithPotion();
            createRacePotion(EntityRaces.taurus, Elements.NEUTRAL, TrinketPotionObjects.get(enhancedGlittering)
                    .getPotionType(), TrinketsConfig.SERVER.POTIONS.TAURUS.Duration, getCatalyst(TrinketsConfig.SERVER.POTIONS.TAURUS.catalyst)).registerWithPotion();
            createRacePotion(EntityRaces.slime, Elements.NEUTRAL, TrinketPotionObjects.get(baseSparkling)
                    .getPotionType(), TrinketsConfig.SERVER.POTIONS.SLIME.Duration, getCatalyst(TrinketsConfig.SERVER.POTIONS.SLIME.catalyst)).registerWithPotion();
        }

        Trinkets.LOGGER.info("Finished Generating Potions");
    }

    // Parse the configured catalyst string into a brewing Ingredient.
    private static Ingredient getCatalyst(String catalyst) {
        ConfigObject entry = new ConfigObject(catalyst);
        if (entry.isEmpty() || entry.getObjectType() != ConfigHelper.EntryType.NORMAL) {
            return Ingredient.EMPTY;
        }
        return Ingredient.fromStacks(new ItemStack(Item.getByNameOrId(entry.getObjectRegistryName()), 1, entry.getMeta()));

    }
}
