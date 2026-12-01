package xzeroair.trinkets;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionType;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.RegistryBuilder;
import xzeroair.trinkets.client.model.DragonWingModel;
import xzeroair.trinkets.client.model.EnderQueenCrownModel;
import xzeroair.trinkets.client.model.FairyWingModel;
import xzeroair.trinkets.client.model.RaceEarModel;
import xzeroair.trinkets.client.races.dwarf.RaceDwarfBeard;
import xzeroair.trinkets.events.EventBaseHandler;
import xzeroair.trinkets.init.ModBlocks;
import xzeroair.trinkets.init.ModItems;
import xzeroair.trinkets.init.ModPotionTypes;
import xzeroair.trinkets.races.EntityRace;
import xzeroair.trinkets.traits.elements.Element;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.interfaces.IAccessoryInterface;
import xzeroair.trinkets.util.interfaces.IsModelLoaded;

import javax.annotation.Nonnull;

@EventBusSubscriber(modid = Reference.MODID)
public class Registries extends EventBaseHandler {

    private static final ResourceLocation ELEMENTS_ID = new ResourceLocation(Reference.MODID, "elements");
    private static final ResourceLocation RACES_ID = new ResourceLocation(Reference.MODID, "races");
    private static ForgeRegistry<Element> elementRegistry;
    private static ForgeRegistry<EntityRace> raceRegistry;

    @SubscribeEvent
    public static void registerNewRegistry(RegistryEvent.NewRegistry event) {
        RegistryBuilder<Element> elementReg = new RegistryBuilder<>();

        ForgeRegistry<Element> elements = (ForgeRegistry<Element>) elementReg.setType(Element.class)
                .allowModification().setName(ELEMENTS_ID).create();
        elementRegistry = elements;
        RegistryBuilder<EntityRace> racesReg = new RegistryBuilder<>();
        ForgeRegistry<EntityRace> races = (ForgeRegistry<EntityRace>) racesReg.setType(EntityRace.class)
                .allowModification()
                .setName(RACES_ID)
                .create();
        raceRegistry = races;
    }

    public static ForgeRegistry<Element> getElementRegistry() {
        return elementRegistry;
    }

    public static ForgeRegistry<EntityRace> getRaceRegistry() {
        return raceRegistry;
    }

    @SubscribeEvent
    public static void registerItem(@Nonnull RegistryEvent.Register<Item> event) {
        Trinkets.LOGGER.info("Registering Crafting");
        event.getRegistry().registerAll(ModItems.crafting.ITEMS.toArray(new Item[0]));

        if (TrinketsConfig.SERVER.FOOD.ENABLED) {
            Trinkets.LOGGER.info("Registering Foods");
            event.getRegistry().registerAll(ModItems.foods.ITEMS.toArray(new Item[0]));
        }

        Trinkets.LOGGER.info("Registering Misc");
        event.getRegistry().registerAll(ModItems.misc.ITEMS.toArray(new Item[0]));

        if (Trinkets.MOD_COMPAT.Baubles && !TrinketsConfig.SERVER.GUI.TRINKETS_CONTAINER_ALLOW_BAUBLES) {
            Trinkets.LOGGER.info("Registering Baubles");
            for (final Item item : ModItems.baubles.ITEMS) {
                if (item instanceof IAccessoryInterface) {
                    if (((IAccessoryInterface) item).ItemEnabled()) {
                        event.getRegistry().register(item);
                    }
                }
            }
        } else {
            Trinkets.LOGGER.info("Registering Trinkets");
            for (final Item item : ModItems.trinkets.ITEMS) {
                if (item instanceof IAccessoryInterface) {
                    if (((IAccessoryInterface) item).ItemEnabled()) {
                        event.getRegistry().register(item);
                    }
                }
            }
            Trinkets.LOGGER.info("Registering Race Trinkets");
            for (final Item item : ModItems.RaceTrinkets.ITEMS) {
                if (item instanceof IAccessoryInterface) {
                    if (((IAccessoryInterface) item).ItemEnabled()) {
                        event.getRegistry().register(item);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void registerBlock(@Nonnull RegistryEvent.Register<Block> event) {
        Trinkets.LOGGER.info("Registering Flower Blocks");
        event.getRegistry().registerAll(ModBlocks.Flowers.BLOCKS.toArray(new Block[0]));
        Trinkets.LOGGER.info("Registering Placeable Blocks");
        event.getRegistry().registerAll(ModBlocks.Placeables.BLOCKS.toArray(new Block[0]));
    }

    @SubscribeEvent
    public static void registerPotionEffects(RegistryEvent.Register<Potion> event) {
        Trinkets.LOGGER.info("Registering Internal Potion Effects");
        ModPotionTypes.registerPotionEffects();
    }

    @SubscribeEvent
    public static void registerPotion(RegistryEvent.Register<PotionType> event) {
        Trinkets.LOGGER.info("Registering Potions");
        ModPotionTypes.registerPotionTypes();
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void bakeModels(ModelBakeEvent event) {
        RaceDwarfBeard.bakeModels(event);
        EnderQueenCrownModel.bakeModels(event);
        RaceEarModel.bakeModels(event);
        DragonWingModel.bakeModels(event);
        FairyWingModel.bakeModels(event);
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void stitchModelTextures(TextureStitchEvent.Pre event) {
        RaceDwarfBeard.stitchTextures(event);
        RaceEarModel.stitchTextures(event);
        DragonWingModel.stitchTextures(event);
        FairyWingModel.stitchTextures(event);
    }

    @SubscribeEvent
    public static void registerModel(ModelRegistryEvent event) {
        for (final Item item : ModItems.misc.ITEMS) {
            if (item instanceof IsModelLoaded) {
                ((IsModelLoaded) item).registerModels();
            }
        }
        for (final Item item : ModItems.crafting.ITEMS) {
            if (item instanceof IsModelLoaded) {
                ((IsModelLoaded) item).registerModels();
            }
        }
        for (final Block block : ModBlocks.Flowers.BLOCKS) {
            if (block instanceof IsModelLoaded) {
                ((IsModelLoaded) block).registerModels();
            }
        }
        for (final Block block : ModBlocks.Placeables.BLOCKS) {
            if (block instanceof IsModelLoaded) {
                ((IsModelLoaded) block).registerModels();
            }
        }
        if (TrinketsConfig.SERVER.FOOD.ENABLED) {
            for (final Item item : ModItems.foods.ITEMS) {
                if (item instanceof IsModelLoaded) {
                    ((IsModelLoaded) item).registerModels();
                }
            }
        }
        if (Trinkets.MOD_COMPAT.Baubles && !TrinketsConfig.SERVER.GUI.TRINKETS_CONTAINER_ALLOW_BAUBLES) {
            for (final Item item : ModItems.baubles.ITEMS) {
                if (item instanceof IsModelLoaded) {
                    ((IsModelLoaded) item).registerModels();
                }
            }
        } else {
            for (final Item item : ModItems.trinkets.ITEMS) {
                if (item instanceof IsModelLoaded) {
                    ((IsModelLoaded) item).registerModels();
                }
            }
            for (final Item item : ModItems.RaceTrinkets.ITEMS) {
                if (item instanceof IsModelLoaded) {
                    ((IsModelLoaded) item).registerModels();
                }
            }
        }
    }

}
