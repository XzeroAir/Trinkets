package xzeroair.trinkets.util.config;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityLinkedVitality;
import xzeroair.trinkets.util.config.debug.ConfigDebug;
import xzeroair.trinkets.util.config.gui.ConfigClientTrinketsContainer;
import xzeroair.trinkets.util.config.gui.ConfigRacePropertiesGui;
import xzeroair.trinkets.util.config.mana.ConfigManaBarHud;
import xzeroair.trinkets.util.config.trinkets.files.DamageShieldConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.EnderCrownConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.FaelisClawConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.LinkingLocketConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.SeaStoneConfigFile;

public class ClientConfig {

    private final String LANG_PREFIX = ConstantsConfigLang.CONFIG_CLIENT;

    @Config.Name(ConstantsConfigLang.CONFIG_DEBUG_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DEBUG_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DEBUG)
    public ConfigDebug debug = new ConfigDebug();

    @Config.Name(ConstantsConfigLang.CONFIG_CONTAINER_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_CONTAINER_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_CONTAINER)
    public ConfigClientTrinketsContainer GUI = new ConfigClientTrinketsContainer();

    @Config.Name(ConstantsConfigLang.CONFIG_MAGIC_HUD_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_HUD_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_HUD)
    public ConfigManaBarHud MANA_BAR_HUD = new ConfigManaBarHud();

    @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES)
    public ConfigAbilities ABILITIES = new ConfigAbilities();

    public static class ConfigAbilities {

        @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_LINKED_VITALITY_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_LINKED_VITALITY_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_LINKED_VITALITY)
        public ConfigAbilityLinkedVitality.ClientSettings LINKED_VITALITY = new ConfigAbilityLinkedVitality.ClientSettings();
    }

    @Config.Name(ConstantsConfigLang.CONFIG_RACES_GUI_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_GUI_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_GUI)
    public ConfigRacePropertiesGui raceProperties = new ConfigRacePropertiesGui();

    @Config.Name(ConstantsConfigLang.CONFIG_CAMERA_ADJUSTMENTS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_CAMERA_ADJUSTMENTS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_CAMERA_ADJUSTMENTS)
    public boolean CAMERA_HEIGHT = true;


    @Config.Name(ConstantsConfigLang.CONFIG_RENDERING_MAIN_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RENDERING_MAIN_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RENDERING_MAIN)
    public boolean RENDERING = true;

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS)
    public ClientConfigItems ITEMS = new ClientConfigItems();

    public static class ClientConfigItems {

        @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_ELEMENTS_TOOLTIP_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_ELEMENTS_TOOLTIP_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_ELEMENTS_TOOLTIP)
        public boolean RENDER_ELEMENTS = true;

        @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_SHIELD_OF_HONOR_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_SHIELD_OF_HONOR_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_SHIELD_OF_HONOR)
        @Config.Ignore
        public ClientConfigDamageShield DAMAGE_SHIELD = DamageShieldConfigFile.CLIENT;

        public static class ClientConfigDamageShield {

            @Config.Name(ConstantsConfigLang.CONFIG_RENDERING_NAME)
            @Config.Comment(ConstantsConfigLang.CONFIG_RENDERING_COMMENT)
            @Config.LangKey(ConstantsConfigLang.CONFIG_RENDERING)
            public boolean RENDER = true;

        }

        @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_ENDER_CROWN_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_ENDER_CROWN_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_ENDER_CROWN)
        @Config.Ignore
        public ClientConfigEnderCrown ENDER_CROWN = EnderCrownConfigFile.CLIENT;

        public static class ClientConfigEnderCrown {

            @Config.Name(ConstantsConfigLang.CONFIG_RENDERING_NAME)
            @Config.Comment(ConstantsConfigLang.CONFIG_RENDERING_COMMENT)
            @Config.LangKey(ConstantsConfigLang.CONFIG_RENDERING)
            public boolean RENDER = true;

            @Config.Name(ConstantsConfigLang.CONFIG_RENDERING_HELMET_NAME)
            @Config.Comment(ConstantsConfigLang.CONFIG_RENDERING_HELMET_COMMENT)
            @Config.LangKey(ConstantsConfigLang.CONFIG_RENDERING_HELMET)
            public boolean RENDER_HELMET = true;

        }

        @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_SEA_STONE_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_SEA_STONE_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_SEA_STONE)
        @Config.Ignore
        public ClientConfigSeaStone SEA_STONE = SeaStoneConfigFile.CLIENT;

        public static class ClientConfigSeaStone {

            @Config.Name(ConstantsConfigLang.CONFIG_RENDERING_NAME)
            @Config.Comment(ConstantsConfigLang.CONFIG_RENDERING_COMMENT)
            @Config.LangKey(ConstantsConfigLang.CONFIG_RENDERING)
            public boolean RENDER = true;

        }

        @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_FAELIS_CLAWS_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_FAELIS_CLAWS_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_FAELIS_CLAWS)
        @Config.Ignore
        public ClientConfigFaelisClaw FAELIS_CLAW = FaelisClawConfigFile.CLIENT;

        public static class ClientConfigFaelisClaw {

            @Config.Name(ConstantsConfigLang.CONFIG_RENDERING_NAME)
            @Config.Comment(ConstantsConfigLang.CONFIG_RENDERING_COMMENT)
            @Config.LangKey(ConstantsConfigLang.CONFIG_RENDERING)
            public boolean RENDER = true;

        }

        @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_LINKING_LOCKET_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_LINKING_LOCKET_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_LINKING_LOCKET)
        @Config.Ignore
        public ClientConfigLinkingLocket LINKING_LOCKET = LinkingLocketConfigFile.CLIENT;

        public static class ClientConfigLinkingLocket {

            @Config.Name(ConstantsConfigLang.CONFIG_RENDERING_NAME)
            @Config.Comment(ConstantsConfigLang.CONFIG_RENDERING_COMMENT)
            @Config.LangKey(ConstantsConfigLang.CONFIG_RENDERING)
            public boolean RENDER = true;

        }
    }

    @Config.Name(ConstantsConfigLang.CONFIG_RENDERING_GLIDING_POSE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RENDERING_GLIDING_POSE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RENDERING_GLIDING_POSE)
    public boolean GLIDING_POSE = true;

    @Config.Name(ConstantsConfigLang.CONFIG_RENDERING_SWIMMING_POSE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RENDERING_SWIMMING_POSE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RENDERING_SWIMMING_POSE)
    public boolean SWIMMING_POSE = true;

    @Config.Name(ConstantsConfigLang.CONFIG_CAMERA_SMOOTHING_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_CAMERA_SMOOTHING_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_CAMERA_SMOOTHING)
    public boolean CAMERA_SMOOTHING = true;

    @Config.Name(ConstantsConfigLang.CONFIG_NEAR_PLANE_FIX_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_NEAR_PLANE_FIX_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_NEAR_PLANE_FIX)
    public boolean NEAR_PLANE_FIX = true;
}
