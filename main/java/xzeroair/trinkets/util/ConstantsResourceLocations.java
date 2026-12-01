package xzeroair.trinkets.util;

public class ConstantsResourceLocations {


    // Namespace-prefixed texture strings (xat:textures/...).
    public static final String TEXTURES = Reference.RESOURCE_PREFIX + "textures";
    public static final String TEXTURES_GUI = TEXTURES + "/gui";

    public static final String TrinketsGui = TEXTURES_GUI + "/gui_inventory.png";
    public static final String GUI_ENTITY_BUTTON = TEXTURES_GUI + "/mana_button.png";
    // Relative paths for ResourceLocation(namespace, path).
    public static final String TEXTURES_PATH = "textures";

    public static class ModRaces {

        public static final String TEXTURES_RACES = TEXTURES + "/races";
        public static final String TEXTURES_RACES_FAIRY = TEXTURES_RACES + "/" + TrinketsRegistryNames.ModRaces.FAIRY;
        public static final String TEXTURES_RACES_DWARF = TEXTURES_RACES + "/" + TrinketsRegistryNames.ModRaces.DWARF;
        public static final String TEXTURES_RACES_ELF = TEXTURES_RACES + "/" + TrinketsRegistryNames.ModRaces.ELF;
        public static final String TEXTURES_RACES_FAELIS = TEXTURES_RACES + "/" + TrinketsRegistryNames.ModRaces.FAELIS;
        public static final String TEXTURES_RACES_GOBLIN = TEXTURES_RACES + "/" + TrinketsRegistryNames.ModRaces.GOBLIN;
        public static final String TEXTURES_RACES_TITAN = TEXTURES_RACES + "/" + TrinketsRegistryNames.ModRaces.TITAN;
        public static final String TEXTURES_RACES_DRAGON = TEXTURES_RACES + "/" + TrinketsRegistryNames.ModRaces.DRAGON;
        public static final String TEXTURES_RACES_TAURUS = TEXTURES_RACES + "/" + TrinketsRegistryNames.ModRaces.TAURUS;
        public static final String TEXTURES_RACES_HUMAN = TEXTURES_RACES + "/" + TrinketsRegistryNames.ModRaces.HUMAN;
    }

    public static final String TEXTURES_BLOCKS = TEXTURES + "/block";
    public static final String TEXTURES_ITEMS = TEXTURES + "/item";
    public static final String TEXTURES_POTIONS = TEXTURES + "/potions";
    public static final String TEXTURES_POTIONS_PATH = TEXTURES_PATH + "/potions";
    public static final String TEXTURES_PARTICLES_PATH = TEXTURES_PATH + "/particle";
    public static final String TEXTURES_CLAWS = TEXTURES + "/claws.png";

    // Relative potion icon paths, without the .png extension.
    public static final String TEXTURES_PATH_POTIONS_RACES_FAIRY = TEXTURES_POTIONS_PATH + "/" + TrinketsRegistryNames.ModRaces.FAIRY;
    public static final String TEXTURES_PATH_POTIONS_RACES_DWARF = TEXTURES_POTIONS_PATH + "/" + TrinketsRegistryNames.ModRaces.DWARF;
    public static final String TEXTURES_PATH_POTIONS_RACES_ELF = TEXTURES_POTIONS_PATH + "/" + TrinketsRegistryNames.ModRaces.ELF;
    public static final String TEXTURES_PATH_POTIONS_RACES_FAELIS = TEXTURES_POTIONS_PATH + "/" + TrinketsRegistryNames.ModRaces.FAELIS;
    public static final String TEXTURES_PATH_POTIONS_RACES_GOBLIN = TEXTURES_POTIONS_PATH + "/" + TrinketsRegistryNames.ModRaces.GOBLIN;
    public static final String TEXTURES_PATH_POTIONS_RACES_TITAN = TEXTURES_POTIONS_PATH + "/" + TrinketsRegistryNames.ModRaces.TITAN;
    public static final String TEXTURES_PATH_POTIONS_RACES_DRAGON = TEXTURES_POTIONS_PATH + "/" + TrinketsRegistryNames.ModRaces.DRAGON;
    public static final String TEXTURES_PATH_POTIONS_RACES_DRAGON_FIRE = TEXTURES_POTIONS_PATH + "/" + TrinketsRegistryNames.ModRaces.DRAGON + "_" + TrinketsRegistryNames.ModElements.FIRE;
    public static final String TEXTURES_PATH_POTIONS_RACES_DRAGON_ICE = TEXTURES_POTIONS_PATH + "/" + TrinketsRegistryNames.ModRaces.DRAGON + "_" + TrinketsRegistryNames.ModElements.ICE;
    public static final String TEXTURES_PATH_POTIONS_RACES_DRAGON_LIGHTNING = TEXTURES_POTIONS_PATH + "/" + TrinketsRegistryNames.ModRaces.DRAGON + "_" + TrinketsRegistryNames.ModElements.LIGHTNING;
    public static final String TEXTURES_PATH_POTIONS_RACES_TAURUS = TEXTURES_POTIONS_PATH + "/" + TrinketsRegistryNames.ModRaces.TAURUS;
    public static final String TEXTURES_PATH_POTIONS_RACES_SLIME = TEXTURES_POTIONS_PATH + "/" + TrinketsRegistryNames.ModRaces.SLIME;
    public static final String TEXTURES_PATH_POTIONS_RACES_HUMAN = TEXTURES_POTIONS_PATH + "/" + TrinketsRegistryNames.ModRaces.HUMAN;

}
