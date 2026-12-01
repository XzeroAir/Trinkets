package xzeroair.trinkets.util;

public class ConstantsConfigLang {

    // Root language namespace
    public static final String CONFIG = Reference.MODID + ".config";

    // Top-level configuration sections
    public static final String CONFIG_COMPAT = CONFIG + ".compat";
    public static final String CONFIG_COMPAT_NAME = "Compatibility";
    public static final String CONFIG_COMPAT_COMMENT = "";
    public static final String CONFIG_COMPAT_SETTINGS = CONFIG_COMPAT + ".settings";
    public static final String CONFIG_COMPAT_SETTINGS_NAME = "Compatibility Settings";
    public static final String CONFIG_COMPAT_SETTINGS_COMMENT = "";

    public static final String CONFIG_EXTERNAL = CONFIG + ".external";
    public static final String CONFIG_EXTERNAL_NAME = "External";
    public static final String CONFIG_EXTERNAL_COMMENT = "";

    public static final String CONFIG_CLIENT = CONFIG + ".client";
    public static final String CONFIG_CLIENT_NAME = "Client Configuration";
    public static final String CONFIG_CLIENT_COMMENT = "";
    public static final String CONFIG_CLIENT_SETTINGS = CONFIG_CLIENT + ".settings";
    public static final String CONFIG_CLIENT_SETTINGS_NAME = "Client Settings";
    public static final String CONFIG_CLIENT_SETTINGS_COMMENT = "Settings applied locally on this client.";

    public static final String CONFIG_SERVER = CONFIG + ".server";
    public static final String CONFIG_SERVER_NAME = "Server Configuration";
    public static final String CONFIG_SERVER_COMMENT = "";
    public static final String CONFIG_SERVER_SETTINGS = CONFIG_SERVER + ".settings";
    public static final String CONFIG_SERVER_SETTINGS_NAME = "Server Settings";
    public static final String CONFIG_SERVER_SETTINGS_COMMENT = "";

    // Optional Mixin controls
    public static final String CONFIG_EXPERIMENTAL_MIXINS = CONFIG + ".experimental_mixins";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_NAME = "Experimental Mixins";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_COMMENT = "Optional Mixin-based behavior changes. All options require a game restart.";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_ARROW_ITEM_ACCESS = CONFIG_EXPERIMENTAL_MIXINS + ".arrow_item_access";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_ARROW_ITEM_ACCESS_NAME = "Arrow Item Access";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_ARROW_ITEM_ACCESS_COMMENT = "Let Trinkets read the ammunition item represented by vanilla arrows. Requires Mixin 0.7/0.8 and restart.";

    public static final String CONFIG_EXPERIMENTAL_MIXINS_RACE_SCALED_PLAYER_DIMENSIONS = CONFIG_EXPERIMENTAL_MIXINS + ".race_scaled_player_dimensions";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_RACE_SCALED_PLAYER_DIMENSIONS_NAME = "Race-Scaled Player Dimensions";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_RACE_SCALED_PLAYER_DIMENSIONS_COMMENT = "Apply race-adjusted player dimensions through the Player Size Mixin, including collision and bounding boxes. Requires restart.";

    public static final String CONFIG_EXPERIMENTAL_MIXINS_RACE_SCALED_PLAYER_SHADOWS = CONFIG_EXPERIMENTAL_MIXINS + ".race_scaled_player_shadows";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_RACE_SCALED_PLAYER_SHADOWS_NAME = "Race-Scaled Player Shadows";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_RACE_SCALED_PLAYER_SHADOWS_COMMENT = "Scale player shadows to the current race-adjusted width. Requires restart.";

    public static final String CONFIG_EXPERIMENTAL_MIXINS_AQUA_ACROBATICS_PLAYER_SIZE = CONFIG_EXPERIMENTAL_MIXINS + ".aqua_acrobatics_player_size";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_AQUA_ACROBATICS_PLAYER_SIZE_NAME = "Aqua Acrobatics Player Size";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_AQUA_ACROBATICS_PLAYER_SIZE_COMMENT = "Extend Aqua Acrobatics pose dimensions and eye height with independent race sizing. Disable to use its public-API compatibility fallback. Requires restart.";

    public static final String CONFIG_EXPERIMENTAL_MIXINS_FIRE_RESISTANCE = CONFIG_EXPERIMENTAL_MIXINS + ".fire_resistance";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_FIRE_RESISTANCE_NAME = "Fire Resistance";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_FIRE_RESISTANCE_COMMENT = "Make Fire Resistance provide 100% base resistance to native fire damage. Weaknesses can reduce that protection; a fully resisted attack is canceled. Fire damage flags remain unchanged. Fire Resistance Tiers retains control when installed. Requires restart.";

    public static final String CONFIG_EXPERIMENTAL_MIXINS_LYCANITES_SPLIT_ATTACKS = CONFIG_EXPERIMENTAL_MIXINS + ".lycanites_split_attacks";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_LYCANITES_SPLIT_ATTACKS_NAME = "Lycanites Split Attacks";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_LYCANITES_SPLIT_ATTACKS_COMMENT = "Share one Ender Crown and Shield of Honor reaction across the piercing and normal portions of a Lycanites creature's ranged damage call. Separate projectiles and pulses remain independent. Requires Mixin 0.7/0.8 and restart.";

    public static final String CONFIG_EXPERIMENTAL_MIXINS_WOLF_ARMOR_HOOKS = CONFIG_EXPERIMENTAL_MIXINS + ".wolf_armor_hooks";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_WOLF_ARMOR_HOOKS_NAME = "Wolf Armor Hooks";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_WOLF_ARMOR_HOOKS_COMMENT = "Enable optional Wolf Armor and Storage compatibility Mixins. Turning this off also disables the Alpha Wolf display and Mo' Bends bridge Mixins. Requires Mixin 0.7/0.8 and restart.";

    public static final String CONFIG_EXPERIMENTAL_MIXINS_ALPHA_WOLF_ARMOR = CONFIG_EXPERIMENTAL_MIXINS + ".alpha_wolf_armor";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_ALPHA_WOLF_ARMOR_NAME = "Alpha Wolf Armor";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_ALPHA_WOLF_ARMOR_COMMENT = "Render the original wolf's armor and backpack on Alpha Wolves using Wolf Armor and Storage's native layers. Display only; no inventory access and disabling this does not change armor protection. Requires Mixin 0.7/0.8 and restart.";

    public static final String CONFIG_EXPERIMENTAL_MIXINS_CAMERA_DISTANCE = CONFIG_EXPERIMENTAL_MIXINS + ".race_scaled_camera_distance";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_CAMERA_DISTANCE_NAME = "Race-Scaled Camera Distance";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_CAMERA_DISTANCE_COMMENT = "Scale third-person camera distance before vanilla obstruction checks. Disable to use the existing camera-event fallback. Requires Mixin 0.7/0.8 and restart.";

    public static final String CONFIG_EXPERIMENTAL_MIXINS_CAMERA_BOBBING = CONFIG_EXPERIMENTAL_MIXINS + ".race_scaled_camera_bobbing";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_CAMERA_BOBBING_NAME = "Race-Scaled Camera Bobbing";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_CAMERA_BOBBING_COMMENT = "Scale camera and hand bobbing translation to player width/height. Slow the bobbing cycle for taller players without speeding up small players. Preserve vanilla rotation strength and the View Bobbing option. Requires Mixin 0.7/0.8 and restart.";

    public static final String CONFIG_EXPERIMENTAL_MIXINS_FIRST_PERSON_CAMERA = CONFIG_EXPERIMENTAL_MIXINS + ".race_scaled_first_person_camera";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_FIRST_PERSON_CAMERA_NAME = "Race-Scaled First-Person Camera";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_FIRST_PERSON_CAMERA_COMMENT = "Use the optional Mixin to scale first-person forward offset and world near clipping distance for smaller and larger bodies, using actual collision dimensions. When off or unavailable, the separate Near-plane fix option controls the public-event fallback. Leaves FOV, physical eyes, reach and third-person views unchanged. Changing this Mixin option requires restart.";

    public static final String CONFIG_EXPERIMENTAL_MIXINS_WIZARDRY = CONFIG_EXPERIMENTAL_MIXINS + ".wizardry";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_WIZARDRY_NAME = "Electroblob's Wizardry";
    public static final String CONFIG_EXPERIMENTAL_MIXINS_WIZARDRY_COMMENT = "Install wand casting hooks for Electroblob's Wizardry. Enabled by default. Requires an installed Mixin runtime and a client/server restart. Cast Spells with Player Mana is configured under Server Settings > Magic Settings > Compatibility > Electroblob's Wizardry. Wand recharging and damage classification do not require these hooks.";

    // Shared option labels and descriptions
    public static final String REGISTRY = CONFIG + ".registry";
    public static final String REGISTRY_ENABLED = REGISTRY + ".enabled";
    public static final String REGISTRY_ENABLED_NAME = "Enabled";
    public static final String REGISTRY_ENABLED_COMMENT = "Enable this entry.";

    public static final String CONFIG_BUTTON = CONFIG + ".button";
    public static final String CONFIG_BUTTON_NAME = "Button";
    public static final String CONFIG_BUTTON_COMMENT = "";
    public static final String CONFIG_BUTTON_ENABLED = CONFIG_BUTTON + ".enabled";
    public static final String CONFIG_BUTTON_ENABLED_NAME = "Button Enabled";
    public static final String CONFIG_BUTTON_ENABLED_COMMENT = "";
    public static final String CONFIG_BUTTON_ID = CONFIG_BUTTON + ".id";
    public static final String CONFIG_BUTTON_ID_NAME = "Button ID";
    public static final String CONFIG_BUTTON_ID_COMMENT = "ID used by this button. Change it if another mod uses the same ID on this screen.";

    public static final String CONFIG_WHITELIST = CONFIG + ".whitelist";
    public static final String CONFIG_WHITELIST_NAME = "Whitelist";
    public static final String CONFIG_WHITELIST_COMMENT = "";
    public static final String CONFIG_WHITELIST_INVERTED = CONFIG_WHITELIST + ".inverted";
    public static final String CONFIG_WHITELIST_INVERTED_NAME = "Invert Whitelist";
    public static final String CONFIG_WHITELIST_INVERTED_COMMENT = "";
    public static final String CONFIG_BLACKLIST = CONFIG + ".blacklist";
    public static final String CONFIG_BLACKLIST_NAME = "Blacklist";
    public static final String CONFIG_BLACKLIST_COMMENT = "";
    public static final String CONFIG_BLACKLIST_INVERTED = CONFIG_BLACKLIST + ".inverted";
    public static final String CONFIG_BLACKLIST_INVERTED_NAME = "Invert Blacklist";
    public static final String CONFIG_BLACKLIST_INVERTED_COMMENT = "";
    public static final String CONFIG_COOLDOWN = CONFIG + ".cooldown";
    public static final String CONFIG_COOLDOWN_NAME = "Cooldown";
    public static final String CONFIG_COOLDOWN_COMMENT = "";
    public static final String CONFIG_AMOUNT = CONFIG + ".amount";
    public static final String CONFIG_AMOUNT_NAME = "Amount";
    public static final String CONFIG_AMOUNT_COMMENT = "";

    public static final String CONFIG_MULTIPLIER = CONFIG + ".multi";
    public static final String CONFIG_MULTIPLIER_NAME = "Multiplier";
    public static final String CONFIG_MULTIPLIER_COMMENT = "";

    public static final String CONFIG_VELOCITY = CONFIG + ".velocity";
    public static final String CONFIG_VELOCITY_NAME = "Velocity";
    public static final String CONFIG_VELOCITY_COMMENT = "";
    public static final String CONFIG_VELOCITY_MIN = CONFIG_VELOCITY + ".min";
    public static final String CONFIG_VELOCITY_MIN_NAME = "Minimum Velocity";
    public static final String CONFIG_VELOCITY_MIN_COMMENT = "";
    public static final String CONFIG_VELOCITY_MAX = CONFIG_VELOCITY + ".max";
    public static final String CONFIG_VELOCITY_MAX_NAME = "Maximum Velocity";
    public static final String CONFIG_VELOCITY_MAX_COMMENT = "";

    public static final String CONFIG_CHARGE_TIME = CONFIG + ".charge";
    public static final String CONFIG_CHARGE_TIME_NAME = "Charge Time";
    public static final String CONFIG_CHARGE_TIME_COMMENT = "Time needed to reach a full charge, in ticks. 20 ticks is one second at normal game speed.";
    public static final String CONFIG_DAMAGE = CONFIG + ".damage";
    public static final String CONFIG_DAMAGE_NAME = "Damage";
    public static final String CONFIG_DAMAGE_COMMENT = "";
    public static final String CONFIG_DAMAGE_MIN = CONFIG_DAMAGE + ".min";
    public static final String CONFIG_DAMAGE_MIN_NAME = "Damage Dealt Min";
    public static final String CONFIG_DAMAGE_MIN_COMMENT = "";
    public static final String CONFIG_DAMAGE_MAX = CONFIG_DAMAGE + ".max";
    public static final String CONFIG_DAMAGE_MAX_NAME = "Damage Dealt Max";
    public static final String CONFIG_DAMAGE_MAX_COMMENT = "";
    public static final String CONFIG_DAMAGE_TAKEN = CONFIG_DAMAGE + ".taken";
    public static final String CONFIG_DAMAGE_TAKEN_NAME = "Damage Received";
    public static final String CONFIG_DAMAGE_TAKEN_COMMENT = "";
    public static final String CONFIG_DAMAGE_TAKEN_MIN = CONFIG_DAMAGE_TAKEN + ".min";
    public static final String CONFIG_DAMAGE_TAKEN_MIN_NAME = "Damage Received Min";
    public static final String CONFIG_DAMAGE_TAKEN_MIN_COMMENT = "";
    public static final String CONFIG_DAMAGE_TAKEN_MAX = CONFIG_DAMAGE_TAKEN + ".max";
    public static final String CONFIG_DAMAGE_TAKEN_MAX_NAME = "Damage Received Max";
    public static final String CONFIG_DAMAGE_TAKEN_MAX_COMMENT = "";

    public static final String CONFIG_FREQUENCY = CONFIG + ".frequency";
    public static final String CONFIG_FREQUENCY_NAME = "Frequency";
    public static final String CONFIG_FREQUENCY_COMMENT = "Ticks between activations. 20 ticks is one second at normal game speed.";
    public static final String CONFIG_FORCE = CONFIG + ".force";
    public static final String CONFIG_FORCE_NAME = "Force";
    public static final String CONFIG_FORCE_COMMENT = "";
    public static final String CONFIG_WEIGHT = CONFIG + ".weight";
    public static final String CONFIG_WEIGHT_NAME = "Weight";
    public static final String CONFIG_WEIGHT_COMMENT = "";
    public static final String CONFIG_WIDTH = CONFIG + ".width";
    public static final String CONFIG_WIDTH_NAME = "Width";
    public static final String CONFIG_WIDTH_COMMENT = "";
    public static final String CONFIG_HEIGHT = CONFIG + ".height";
    public static final String CONFIG_HEIGHT_NAME = "Height";
    public static final String CONFIG_HEIGHT_COMMENT = "";
    public static final String CONFIG_HORIZONTAL = CONFIG + ".horizontal";
    public static final String CONFIG_HORIZONTAL_NAME = "Horizontal";
    public static final String CONFIG_HORIZONTAL_COMMENT = "";
    public static final String CONFIG_VERTICAL = CONFIG + ".vertical";
    public static final String CONFIG_VERTICAL_NAME = "Vertical";
    public static final String CONFIG_VERTICAL_COMMENT = "";
    public static final String CONFIG_DEPTH = CONFIG + ".depth";
    public static final String CONFIG_DEPTH_NAME = "Depth";
    public static final String CONFIG_DEPTH_COMMENT = "";
    public static final String CONFIG_RANGE = CONFIG + ".range";
    public static final String CONFIG_RANGE_NAME = "Range";
    public static final String CONFIG_RANGE_COMMENT = "Larger search ranges can reduce performance.";
    public static final String CONFIG_RANGE_HORIZONTAL = CONFIG_RANGE + ".horizontal";
    public static final String CONFIG_RANGE_HORIZONTAL_NAME = "Horizontal Distance";
    public static final String CONFIG_RANGE_HORIZONTAL_COMMENT = "Horizontal distance in blocks, measured outward from the entity.";
    public static final String CONFIG_RANGE_VERTICAL = CONFIG_RANGE + ".vertical";
    public static final String CONFIG_RANGE_VERTICAL_NAME = "Vertical Distance";
    public static final String CONFIG_RANGE_VERTICAL_COMMENT = "Vertical distance in blocks, measured above and below the entity.";
    // Camera and rendering
    public static final String CONFIG_CAMERA_ADJUSTMENTS = CONFIG + ".camera.adjustments";
    public static final String CONFIG_CAMERA_ADJUSTMENTS_NAME = "Camera POV Adjustments";
    public static final String CONFIG_CAMERA_ADJUSTMENTS_COMMENT = "";
    public static final String CONFIG_CAMERA_SMOOTHING = CONFIG + ".camera.smoothing";
    public static final String CONFIG_CAMERA_SMOOTHING_NAME = "Camera Smoothing";
    public static final String CONFIG_CAMERA_SMOOTHING_COMMENT = "Smooth first-person eye-height changes. Disable if the camera jerks when looking up or down while sneaking.";
    public static final String CONFIG_NEAR_PLANE_FIX = CONFIG + ".camera.near_plane_fix";
    public static final String CONFIG_NEAR_PLANE_FIX_NAME = "Near-plane fix";
    public static final String CONFIG_NEAR_PLANE_FIX_COMMENT = "Scale first-person near clipping distance and forward offset to the player's actual size when the camera Mixin is off or unavailable. Disable this fallback if it conflicts with another camera or rendering mod. Does not disable the separately configured camera Mixin, change eye height or affect third-person views.";
    public static final String CONFIG_VOLUME_CONTROL = CONFIG + ".volume";
    public static final String CONFIG_VOLUME_CONTROL_NAME = "Volume";
    public static final String CONFIG_VOLUME_CONTROL_COMMENT = "";
    public static final String CONFIG_VOLUME_CONTROL_PITCH = CONFIG_VOLUME_CONTROL + ".pitch";
    public static final String CONFIG_VOLUME_CONTROL_PITCH_NAME = "Pitch";
    public static final String CONFIG_VOLUME_CONTROL_PITCH_COMMENT = "";
    public static final String CONFIG_RENDERING = CONFIG + ".render";
    public static final String CONFIG_RENDERING_NAME = "Rendering";
    public static final String CONFIG_RENDERING_COMMENT = "Enable this renderer.";
    public static final String CONFIG_RENDERING_MAIN = CONFIG_RENDERING + ".main";
    public static final String CONFIG_RENDERING_MAIN_NAME = "Rendering Main";
    public static final String CONFIG_RENDERING_MAIN_COMMENT = "Enable this renderer.";
    public static final String CONFIG_RENDERING_GLIDING_POSE = CONFIG_RENDERING + ".gliding_pose";
    public static final String CONFIG_RENDERING_GLIDING_POSE_NAME = "Gliding Pose";
    public static final String CONFIG_RENDERING_GLIDING_POSE_COMMENT = "Rotate the player model and suppress walking animation while Trinkets gliding. Disable if another mod supplies the pose.";
    public static final String CONFIG_RENDERING_SWIMMING_POSE = CONFIG_RENDERING + ".swimming_pose";
    public static final String CONFIG_RENDERING_SWIMMING_POSE_NAME = "Swimming Pose";
    public static final String CONFIG_RENDERING_SWIMMING_POSE_COMMENT = "Rotate the player model and suppress walking animation while Trinkets swimming. Does not disable swimming movement or size.";
    public static final String CONFIG_RENDERING_HELMET = CONFIG_RENDERING + ".helmet";
    public static final String CONFIG_RENDERING_HELMET_NAME = "Render Helmet";
    public static final String CONFIG_RENDERING_HELMET_COMMENT = "Render the crown when equipped in the helmet slot.";

    // Positions, offsets and textures
    public static final String CONFIG_LOCATION = CONFIG + ".location";
    public static final String CONFIG_LOCATION_NAME = "Location";
    public static final String CONFIG_LOCATION_COMMENT = "";
    public static final String CONFIG_LOCATION_X = CONFIG_LOCATION + ".x";
    public static final String CONFIG_LOCATION_X_NAME = "Location X";
    public static final String CONFIG_LOCATION_X_COMMENT = "";
    public static final String CONFIG_LOCATION_Y = CONFIG_LOCATION + ".y";
    public static final String CONFIG_LOCATION_Y_NAME = "Location Y";
    public static final String CONFIG_LOCATION_Y_COMMENT = "";
    public static final String CONFIG_LOCATION_Z = CONFIG_LOCATION + ".z";
    public static final String CONFIG_LOCATION_Z_NAME = "Location Z";
    public static final String CONFIG_LOCATION_Z_COMMENT = "";

    public static final String CONFIG_OFFSET_X = CONFIG + ".offset.x";
    public static final String CONFIG_OFFSET_X_NAME = "Offset X";
    public static final String CONFIG_OFFSET_X_COMMENT = "";
    public static final String CONFIG_OFFSET_Y = CONFIG + ".offset.y";
    public static final String CONFIG_OFFSET_Y_NAME = "Offset Y";
    public static final String CONFIG_OFFSET_Y_COMMENT = "";
    public static final String CONFIG_OFFSET_Z = CONFIG + ".offset.z";
    public static final String CONFIG_OFFSET_Z_NAME = "Offset Z";
    public static final String CONFIG_OFFSET_Z_COMMENT = "";

    public static final String CONFIG_TEXTURE = CONFIG + ".texture";
    public static final String CONFIG_TEXTURE_NAME = "Texture";
    public static final String CONFIG_TEXTURE_COMMENT = "";
    public static final String CONFIG_TEXTURE_ATLAS = CONFIG_TEXTURE + ".atlas";
    public static final String CONFIG_TEXTURE_ATLAS_NAME = "Atlas Size";
    public static final String CONFIG_TEXTURE_ATLAS_COMMENT = "";
    public static final String CONFIG_TEXTURE_ATLAS_WIDTH = CONFIG_TEXTURE_ATLAS + ".width";
    public static final String CONFIG_TEXTURE_ATLAS_WIDTH_NAME = "Atlas Width";
    public static final String CONFIG_TEXTURE_ATLAS_WIDTH_COMMENT = "";
    public static final String CONFIG_TEXTURE_ATLAS_HEIGHT = CONFIG_TEXTURE_ATLAS + ".height";
    public static final String CONFIG_TEXTURE_ATLAS_HEIGHT_NAME = "Atlas Height";
    public static final String CONFIG_TEXTURE_ATLAS_HEIGHT_COMMENT = "";
    public static final String CONFIG_TEXTURE_WIDTH = CONFIG_TEXTURE + ".width";
    public static final String CONFIG_TEXTURE_WIDTH_NAME = "Texture Width";
    public static final String CONFIG_TEXTURE_WIDTH_COMMENT = "";
    public static final String CONFIG_TEXTURE_HEIGHT = CONFIG_TEXTURE + ".height";
    public static final String CONFIG_TEXTURE_HEIGHT_NAME = "Texture Height";
    public static final String CONFIG_TEXTURE_HEIGHT_COMMENT = "";


    /**
     * xat.config.container
     */
    // Trinkets inventory
    public static final String CONFIG_CONTAINER = CONFIG + ".container";
    public static final String CONFIG_CONTAINER_NAME = "Trinkets Container";
    public static final String CONFIG_CONTAINER_COMMENT = "";
    public static final String CONFIG_CONTAINER_ENABLED = CONFIG_CONTAINER + ".enabled";
    public static final String CONFIG_CONTAINER_ENABLED_NAME = "Enable T&B Container";
    public static final String CONFIG_CONTAINER_ENABLED_COMMENT = "";
    public static final String CONFIG_CONTAINER_SLOTS = CONFIG_CONTAINER + ".slots";
    public static final String CONFIG_CONTAINER_SLOTS_NAME = "T&B Container Slots";
    public static final String CONFIG_CONTAINER_SLOTS_COMMENT = "Number of slots in the Trinkets inventory.";
    public static final String CONFIG_CONTAINER_TRINKETS_ONLY = CONFIG_CONTAINER + ".limited";
    public static final String CONFIG_CONTAINER_TRINKETS_ONLY_NAME = "Accessories Use T&B Container Only";
    public static final String CONFIG_CONTAINER_TRINKETS_ONLY_COMMENT = "Should Trinkets & Baubles Items only work in the T&B Container";
    public static final String CONFIG_CONTAINER_POTIONS = CONFIG_CONTAINER + ".potions";
    public static final String CONFIG_CONTAINER_POTIONS_NAME = "Show Potion Icons";
    public static final String CONFIG_CONTAINER_POTIONS_COMMENT = "Show active potion effects in the Trinkets inventory screen.";
    // Color values
    public static final String CONFIG_COLOR_DECIMAL = CONFIG + ".color";
    public static final String CONFIG_COLOR_DECIMAL_NAME = "Decimal Color";
    public static final String CONFIG_COLOR_DECIMAL_COMMENT = "RGB color as a decimal number. Example: 16777215 is white.";
    public static final String CONFIG_COLOR_HEX = CONFIG_COLOR_DECIMAL + ".hex";
    public static final String CONFIG_COLOR_HEX_NAME = "Hex Color";
    public static final String CONFIG_COLOR_HEX_COMMENT = "Color in hexadecimal, such as #FFFFFF for white. Include an alpha value where the option requires one.";

    /**
     * xat.config.elements
     */
    // Elements
    public static final String CONFIG_ELEMENTS = CONFIG + ".elements";
    public static final String CONFIG_ELEMENTS_NAME = "Elements";
    public static final String CONFIG_ELEMENTS_COMMENT = "";

    public static final String CONFIG_ELEMENTS_VOID = CONFIG_ELEMENTS + "." + TrinketsRegistryNames.ModElements.VOID;
    public static final String CONFIG_ELEMENTS_VOID_NAME = "Void";
    public static final String CONFIG_ELEMENTS_VOID_COMMENT = "";
    public static final String CONFIG_ELEMENTS_VOID_DAMAGE = CONFIG_ELEMENTS_VOID + ".damage";
    public static final String CONFIG_ELEMENTS_VOID_DAMAGE_NAME = "Void";
    public static final String CONFIG_ELEMENTS_VOID_DAMAGE_COMMENT = "";
    public static final String CONFIG_ELEMENTS_WOOD = CONFIG_ELEMENTS + "." + TrinketsRegistryNames.ModElements.WOOD;
    public static final String CONFIG_ELEMENTS_WOOD_NAME = "Wood";
    public static final String CONFIG_ELEMENTS_WOOD_COMMENT = "";
    public static final String CONFIG_ELEMENTS_WOOD_DAMAGE = CONFIG_ELEMENTS_WOOD + ".damage";
    public static final String CONFIG_ELEMENTS_WOOD_DAMAGE_NAME = "Wood";
    public static final String CONFIG_ELEMENTS_WOOD_DAMAGE_COMMENT = "";

    public static final String CONFIG_ELEMENTS_POISON = CONFIG_ELEMENTS + "." + TrinketsRegistryNames.ModElements.POISON;
    public static final String CONFIG_ELEMENTS_POISON_NAME = "Poison";
    public static final String CONFIG_ELEMENTS_POISON_COMMENT = "";
    public static final String CONFIG_ELEMENTS_POISON_DAMAGE = CONFIG_ELEMENTS_POISON + ".damage";
    public static final String CONFIG_ELEMENTS_POISON_DAMAGE_NAME = "Poison";
    public static final String CONFIG_ELEMENTS_POISON_DAMAGE_COMMENT = "";

    public static final String CONFIG_ELEMENTS_LIGHT = CONFIG_ELEMENTS + "." + TrinketsRegistryNames.ModElements.LIGHT;
    public static final String CONFIG_ELEMENTS_LIGHT_NAME = "Light";
    public static final String CONFIG_ELEMENTS_LIGHT_COMMENT = "";
    public static final String CONFIG_ELEMENTS_LIGHT_DAMAGE = CONFIG_ELEMENTS_LIGHT + ".damage";
    public static final String CONFIG_ELEMENTS_LIGHT_DAMAGE_NAME = "Light";
    public static final String CONFIG_ELEMENTS_LIGHT_DAMAGE_COMMENT = "";

    public static final String CONFIG_ELEMENTS_DARK = CONFIG_ELEMENTS + "." + TrinketsRegistryNames.ModElements.DARK;
    public static final String CONFIG_ELEMENTS_DARK_NAME = "Dark";
    public static final String CONFIG_ELEMENTS_DARK_COMMENT = "";
    public static final String CONFIG_ELEMENTS_DARK_DAMAGE = CONFIG_ELEMENTS_DARK + ".damage";
    public static final String CONFIG_ELEMENTS_DARK_DAMAGE_NAME = "Dark";
    public static final String CONFIG_ELEMENTS_DARK_DAMAGE_COMMENT = "";

    public static final String CONFIG_ELEMENTS_EARTH = CONFIG_ELEMENTS + "." + TrinketsRegistryNames.ModElements.EARTH;
    public static final String CONFIG_ELEMENTS_EARTH_NAME = "Earth";
    public static final String CONFIG_ELEMENTS_EARTH_COMMENT = "";
    public static final String CONFIG_ELEMENTS_EARTH_DAMAGE = CONFIG_ELEMENTS_EARTH + ".damage";
    public static final String CONFIG_ELEMENTS_EARTH_DAMAGE_NAME = "Earth";
    public static final String CONFIG_ELEMENTS_EARTH_DAMAGE_COMMENT = "";

    public static final String CONFIG_ELEMENTS_WATER = CONFIG_ELEMENTS + "." + TrinketsRegistryNames.ModElements.WATER;
    public static final String CONFIG_ELEMENTS_WATER_NAME = "Water";
    public static final String CONFIG_ELEMENTS_WATER_COMMENT = "";
    public static final String CONFIG_ELEMENTS_WATER_DAMAGE = CONFIG_ELEMENTS_WATER + ".damage";
    public static final String CONFIG_ELEMENTS_WATER_DAMAGE_NAME = "Water";
    public static final String CONFIG_ELEMENTS_WATER_DAMAGE_COMMENT = "";

    public static final String CONFIG_ELEMENTS_AIR = CONFIG_ELEMENTS + "." + TrinketsRegistryNames.ModElements.AIR;
    public static final String CONFIG_ELEMENTS_AIR_NAME = "Air";
    public static final String CONFIG_ELEMENTS_AIR_COMMENT = "";
    public static final String CONFIG_ELEMENTS_AIR_DAMAGE = CONFIG_ELEMENTS_AIR + ".damage";
    public static final String CONFIG_ELEMENTS_AIR_DAMAGE_NAME = "Air";
    public static final String CONFIG_ELEMENTS_AIR_DAMAGE_COMMENT = "";

    public static final String CONFIG_ELEMENTS_FIRE = CONFIG_ELEMENTS + "." + TrinketsRegistryNames.ModElements.FIRE;
    public static final String CONFIG_ELEMENTS_FIRE_NAME = "Fire";
    public static final String CONFIG_ELEMENTS_FIRE_COMMENT = "";
    public static final String CONFIG_ELEMENTS_FIRE_DAMAGE = CONFIG_ELEMENTS_FIRE + ".damage";
    public static final String CONFIG_ELEMENTS_FIRE_DAMAGE_NAME = "Fire";
    public static final String CONFIG_ELEMENTS_FIRE_DAMAGE_COMMENT = "";

    public static final String CONFIG_ELEMENTS_ICE = CONFIG_ELEMENTS + "." + TrinketsRegistryNames.ModElements.ICE;
    public static final String CONFIG_ELEMENTS_ICE_NAME = "Ice";
    public static final String CONFIG_ELEMENTS_ICE_COMMENT = "";
    public static final String CONFIG_ELEMENTS_ICE_DAMAGE = CONFIG_ELEMENTS_ICE + ".damage";
    public static final String CONFIG_ELEMENTS_ICE_DAMAGE_NAME = "Ice";
    public static final String CONFIG_ELEMENTS_ICE_DAMAGE_COMMENT = "";

    public static final String CONFIG_ELEMENTS_LIGHTNING = CONFIG_ELEMENTS + "." + TrinketsRegistryNames.ModElements.LIGHTNING;
    public static final String CONFIG_ELEMENTS_LIGHTNING_NAME = "Lightning";
    public static final String CONFIG_ELEMENTS_LIGHTNING_COMMENT = "";
    public static final String CONFIG_ELEMENTS_LIGHTNING_DAMAGE = CONFIG_ELEMENTS_LIGHTNING + ".damage";
    public static final String CONFIG_ELEMENTS_LIGHTNING_DAMAGE_NAME = "Lightning";
    public static final String CONFIG_ELEMENTS_LIGHTNING_DAMAGE_COMMENT = "";

    // Damage classification and equipment
    public static final String CONFIG_DAMAGE_PROPERTIES = CONFIG + ".damage_properties";
    public static final String CONFIG_DAMAGE_PROPERTIES_NAME = "Damage Properties";
    public static final String CONFIG_DAMAGE_PROPERTIES_COMMENT = "Damage classification and equipment/potion rules. Entries starting with # are inactive examples.";
    public static final String CONFIG_DAMAGE_ENTITY_ELEMENTS = CONFIG_DAMAGE + ".entity_elements";
    public static final String CONFIG_DAMAGE_ENTITY_ELEMENTS_NAME = "06. Entity Elements";
    public static final String CONFIG_DAMAGE_ENTITY_ELEMENTS_COMMENT = "Assign a primary element to each listed entity. Used by element conditions, not attack classification.";
    public static final String CONFIG_ELECTROBLOBS_WIZARDRY = CONFIG_COMPAT + ".ebwizardry";
    public static final String CONFIG_ELECTROBLOBS_WIZARDRY_NAME = "Electroblob's Wizardry";
    public static final String CONFIG_ELECTROBLOBS_WIZARDRY_COMMENT = "Compatibility with Electroblob's Wizardry. The global Compatibility Settings toggle controls all integration and defaults to on when the mod is installed. Mana settings are under Server Settings > Magic Settings > Compatibility; damage settings are under Server Settings > Damage Properties > Compatibility.";

    public static final String CONFIG_DAMAGE_POTION_LABELS = CONFIG_DAMAGE + ".potion_labels";
    public static final String CONFIG_DAMAGE_POTION_LABELS_NAME = "04. Potion Labels";
    public static final String CONFIG_DAMAGE_POTION_LABELS_COMMENT = "Assign labels to potion effects so potion rules can match them.";

    public static final String CONFIG_DAMAGE_POTION_PROTECTION = CONFIG_DAMAGE + ".potion_protection";
    public static final String CONFIG_DAMAGE_POTION_PROTECTION_NAME = "05. Potion Protection";
    public static final String CONFIG_DAMAGE_POTION_PROTECTION_COMMENT = "Block potion effects that match these rules. Applies to all living entities and does not remove existing effects.";

    public static final String CONFIG_DAMAGE_WIZARDRY_DAMAGE = CONFIG_DAMAGE + ".wizardry_damage";
    public static final String CONFIG_DAMAGE_WIZARDRY_DAMAGE_NAME = "Wizardry Damage Classification";
    public static final String CONFIG_DAMAGE_WIZARDRY_DAMAGE_COMMENT = "Classify Wizardry attacks using the Wizardry Types mappings.";

    public static final String CONFIG_DAMAGE_WIZARDRY_TYPES = CONFIG_DAMAGE + ".wizardry_types";
    public static final String CONFIG_DAMAGE_WIZARDRY_TYPES_NAME = "Wizardry Types";
    public static final String CONFIG_DAMAGE_WIZARDRY_TYPES_COMMENT = "Assign damage labels, shares or bonuses to each Wizardry damage type.";
    public static final String CONFIG_DAMAGE_SOURCES = CONFIG_DAMAGE + ".sources";
    public static final String CONFIG_DAMAGE_SOURCES_NAME = "00. Damage Sources";
    public static final String CONFIG_DAMAGE_SOURCES_COMMENT = "Classify damage sources and run matching actions. The first matching entry wins.";
    public static final String CONFIG_DAMAGE_IMMUNITY_OVERHEAL = CONFIG_DAMAGE + ".immunity_overheal";
    public static final String CONFIG_DAMAGE_IMMUNITY_OVERHEAL_NAME = "09. Overheal With Immunity";
    public static final String CONFIG_DAMAGE_IMMUNITY_OVERHEAL_COMMENT = "Controls excess-resistance healing on hits blocked by immunity. OFF: no excess healing on immune hits. NUMERIC: use resistance only. INCLUDE_IMMUNITY: also count immunity as full resistance.";
    public static final String CONFIG_DAMAGE_LABELS = CONFIG_DAMAGE_PROPERTIES + ".custom_labels";
    public static final String CONFIG_DAMAGE_LABELS_NAME = "10. Custom Labels";
    public static final String CONFIG_DAMAGE_LABELS_COMMENT = "Additional labels available to damage rules. One unique name per entry; built-in labels are already provided.";
    public static final String CONFIG_DAMAGE_WEAPONS = CONFIG_DAMAGE_PROPERTIES + ".weapons";
    public static final String CONFIG_DAMAGE_WEAPONS_NAME = "01. Weapons";
    public static final String CONFIG_DAMAGE_WEAPONS_COMMENT = "Classify direct melee attacks by the main-hand item. The first matching entry wins.";
    public static final String CONFIG_DAMAGE_ARMOR = CONFIG_DAMAGE_PROPERTIES + ".armor";
    public static final String CONFIG_DAMAGE_ARMOR_NAME = "02. Armor";
    public static final String CONFIG_DAMAGE_ARMOR_COMMENT = "Add resistance or weakness while matching armor is worn. All matching entries contribute.";
    public static final String CONFIG_DAMAGE_ACCESSORY_ATTACKS = CONFIG_DAMAGE_PROPERTIES + ".accessory_attacks";
    public static final String CONFIG_DAMAGE_ACCESSORY_ATTACKS_NAME = "07. Accessory Attacks";
    public static final String CONFIG_DAMAGE_ACCESSORY_ATTACKS_COMMENT = "Add damage labels, shares or bonuses while matching accessories are equipped. Applies to direct melee attacks, including empty-handed attacks.";
    public static final String CONFIG_DAMAGE_ACCESSORY_DEFENSES = CONFIG_DAMAGE_PROPERTIES + ".accessory_defenses";
    public static final String CONFIG_DAMAGE_ACCESSORY_DEFENSES_NAME = "08. Accessory Defenses";
    public static final String CONFIG_DAMAGE_ACCESSORY_DEFENSES_COMMENT = "Add resistance or weakness while matching accessories are equipped. All matching entries contribute.";
    public static final String CONFIG_DAMAGE_PROJECTILES = CONFIG_DAMAGE_PROPERTIES + ".projectiles";
    public static final String CONFIG_DAMAGE_PROJECTILES_NAME = "03. Projectiles";
    public static final String CONFIG_DAMAGE_PROJECTILES_COMMENT = "Classify attacks by the projectile entity or ammunition item. The first matching entry wins.";

    /**
     * xat.config.abilities
     */
    // Abilities
    public static final String CONFIG_ABILITIES = CONFIG + ".abilities";
    public static final String CONFIG_ABILITIES_NAME = "Abilities";
    public static final String CONFIG_ABILITIES_COMMENT = "";

    public static final String CONFIG_ABILITIES_SKILLED_ARCHER = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.SKILLED_ARCHER;
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_NAME = "Skilled Archer";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_COMMENT = "";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_COST = CONFIG_ABILITIES_SKILLED_ARCHER + ".cost";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_COST_NAME = "Charge Shot Cost";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_COST_COMMENT = "Initial mana cost of a charged shot.";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_EXPLODES = CONFIG_ABILITIES_SKILLED_ARCHER + ".explode";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_EXPLODES_NAME = "Full Charge Explodes";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_EXPLODES_COMMENT = "Make fully charged shots explode on impact, dealing splash damage.";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_SCALING_MODE = CONFIG_ABILITIES_SKILLED_ARCHER + ".scaling.mode";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_SCALING_MODE_NAME = "Scaling Mode";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_SCALING_MODE_COMMENT = "How charged-shot damage is calculated.";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_DRAW_TIME = CONFIG_ABILITIES_SKILLED_ARCHER + ".max.draw";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_DRAW_TIME_NAME = "Draw Time";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_DRAW_TIME_COMMENT = "Ticks needed to fully draw the bow, adjusted by draw weight. 20 ticks is one second at normal game speed.";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_DAMAGE_MULTIPLIER = CONFIG_ABILITIES_SKILLED_ARCHER + ".base.multiplier";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_DAMAGE_MULTIPLIER_NAME = "Damage Multiplier";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_DAMAGE_MULTIPLIER_COMMENT = "";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_MINIMUM_DAMAGE_MULTIPLIER = CONFIG_ABILITIES_SKILLED_ARCHER + ".minimum.damage.multiplier";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_MINIMUM_DAMAGE_MULTIPLIER_NAME = "Minimum Damage Multiplier";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_MINIMUM_DAMAGE_MULTIPLIER_COMMENT = "";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_MANA_DAMAGE_MULTIPLIER = CONFIG_ABILITIES_SKILLED_ARCHER + ".mana.damage.multiplier";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_MANA_DAMAGE_MULTIPLIER_NAME = "Mana Usage Bonus";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_MANA_DAMAGE_MULTIPLIER_COMMENT = "";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_DEFAULT_WEIGHT = CONFIG_ABILITIES_SKILLED_ARCHER + ".bow.weights.default";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_DEFAULT_WEIGHT_NAME = "Default Bow Weight";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_DEFAULT_WEIGHT_COMMENT = "Fallback bow draw weight in pounds. Used for matching entries with weight 1 or less, or when the item type cannot be determined. A recognized item type without a matching entry uses 0 instead.";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_BOW_BLACKLIST = CONFIG_ABILITIES_SKILLED_ARCHER + ".bow.blacklist";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_BOW_BLACKLIST_NAME = "Bow Blacklist";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_BOW_BLACKLIST_COMMENT = "Item selector JSON for items that do not count as bows. Example: {\"item\":\"*:*crossbow*\"}. Optional metadata.";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_BOW_WEIGHTS = CONFIG_ABILITIES_SKILLED_ARCHER + ".bow.weights";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_BOW_WEIGHTS_NAME = "Bow Weights";
    public static final String CONFIG_ABILITIES_SKILLED_ARCHER_BOW_WEIGHTS_COMMENT = "Bow draw weights in pounds, not physical item mass. Use JSON with an item or material selector and weight, for example {\"item\":\"minecraft:bow\",\"weight\":40.0}. Optional metadata, slot and equipmentType are supported. Omitted metadata matches all.";

    public static final String CONFIG_ABILITIES_SKILLED_MINER = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.SKILLED_MINER;
    public static final String CONFIG_ABILITIES_SKILLED_MINER_NAME = "Skilled Miner";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_COMMENT = "";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_FORTUNE = CONFIG_ABILITIES_SKILLED_MINER + ".fortune";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_FORTUNE_NAME = "Natural Fortune";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_FORTUNE_COMMENT = "";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_FORTUNE_STACKS = CONFIG_ABILITIES_SKILLED_MINER_FORTUNE + ".stacks";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_FORTUNE_STACKS_NAME = "Fortune Stacks";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_FORTUNE_STACKS_COMMENT = "";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_FORTUNE_WHITELIST = CONFIG_ABILITIES_SKILLED_MINER_FORTUNE + ".whitelist";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_FORTUNE_WHITELIST_NAME = "Fortune Whitelist";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_FORTUNE_WHITELIST_COMMENT = "Natural Fortune block selector JSON, for example {\"block\":\"minecraft:coal_ore\"}. Optional metadata.";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_REDUCED_REQUIREMENT = CONFIG_ABILITIES_SKILLED_MINER + ".pick";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_REDUCED_REQUIREMENT_NAME = "Reduced Requirement";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_REDUCED_REQUIREMENT_COMMENT = "Lower the pickaxe harvest-level requirement, allowing an iron pickaxe to mine obsidian.";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_STATIC_MINING = CONFIG_ABILITIES_SKILLED_MINER + ".speed";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_STATIC_MINING_NAME = "Static Speed";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_STATIC_MINING_COMMENT = "Adjust mining speed using block hardness, with a cap to avoid instant-break desynchronization.";

    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_BONUS = CONFIG_ABILITIES_SKILLED_MINER + ".xp";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_BONUS_NAME = "Mining XP";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_BONUS_COMMENT = "";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_BONUS_MIN = CONFIG_ABILITIES_SKILLED_MINER_EXP_BONUS + ".min";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_BONUS_MIN_NAME = "Min Bonus";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_BONUS_MIN_COMMENT = "";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_BONUS_MAX = CONFIG_ABILITIES_SKILLED_MINER_EXP_BONUS + ".max";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_BONUS_MAX_NAME = "Max Bonus";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_BONUS_MAX_COMMENT = "";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_WHITELIST = CONFIG_ABILITIES_SKILLED_MINER_EXP_BONUS + ".whitelist";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_WHITELIST_NAME = "Mining XP Whitelist";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_WHITELIST_COMMENT = "Bonus experience block selector JSON, for example {\"block\":\"minecraft:iron_ore\"}. Optional metadata.";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_GAIN_MIN = CONFIG_ABILITIES_SKILLED_MINER_EXP_BONUS + ".alt.min";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_GAIN_MIN_NAME = "Minimal XP Gain";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_GAIN_MIN_COMMENT = "Make blocks in the minimum-experience list grant at least 1 XP.";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_GAIN_MIN_WHITELIST = CONFIG_ABILITIES_SKILLED_MINER_EXP_GAIN_MIN + ".whitelist";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_GAIN_MIN_WHITELIST_NAME = "Minimal XP Gain Whitelist";
    public static final String CONFIG_ABILITIES_SKILLED_MINER_EXP_GAIN_MIN_WHITELIST_COMMENT = "Blocks that grant at least 1 experience when broken. Use block selector JSON, for example {\"block\":\"minecraft:stone\"}.";

    public static final String CONFIG_ABILITIES_NIGHT_VISION = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.NIGHT_VISION;
    public static final String CONFIG_ABILITIES_NIGHT_VISION_NAME = "Night Vision";
    public static final String CONFIG_ABILITIES_NIGHT_VISION_COMMENT = "";

    public static final String CONFIG_ABILITIES_CREATIVE_FLIGHT = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.CREATIVE_FLIGHT;
    public static final String CONFIG_ABILITIES_CREATIVE_FLIGHT_NAME = "Creative Flight";
    public static final String CONFIG_ABILITIES_CREATIVE_FLIGHT_COMMENT = "Creative flight in Survival mode. Mana cost is the base cost per second of flight, before Magic Affinity is applied.";

    public static final String CONFIG_ABILITIES_ELYTRA_FLIGHT = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.ELYTRA_FLIGHT;
    public static final String CONFIG_ABILITIES_ELYTRA_FLIGHT_NAME = "Elytra Flight";
    public static final String CONFIG_ABILITIES_ELYTRA_FLIGHT_COMMENT = "Allows Elytra-style gliding without wearing an Elytra";
    public static final String CONFIG_ABILITIES_ELYTRA_FLIGHT_LIFT_ENABLED = CONFIG_ABILITIES_ELYTRA_FLIGHT + ".lift_enabled";
    public static final String CONFIG_ABILITIES_ELYTRA_FLIGHT_LIFT_ENABLED_NAME = "Enable Lift";
    public static final String CONFIG_ABILITIES_ELYTRA_FLIGHT_LIFT_ENABLED_COMMENT = "Allows pressing jump while gliding for a burst of altitude at the cost of Mana. Disable to mimic vanilla Elytra gliding.";
    public static final String CONFIG_ABILITIES_ELYTRA_FLIGHT_COLLISION_DAMAGE = CONFIG_ABILITIES_ELYTRA_FLIGHT + ".collision_damage";
    public static final String CONFIG_ABILITIES_ELYTRA_FLIGHT_COLLISION_DAMAGE_NAME = "Enable Collision Damage";
    public static final String CONFIG_ABILITIES_ELYTRA_FLIGHT_COLLISION_DAMAGE_COMMENT = "Applies vanilla-style wall collision damage while custom Elytra flight is active. Disable when another mod handles collision damage.";
    public static final String CONFIG_ABILITIES_ELYTRA_FLIGHT_LIFT_COST = CONFIG_ABILITIES_ELYTRA_FLIGHT + ".lift_cost";
    public static final String CONFIG_ABILITIES_ELYTRA_FLIGHT_LIFT_COST_NAME = "Lift Mana Cost";
    public static final String CONFIG_ABILITIES_ELYTRA_FLIGHT_LIFT_COST_COMMENT = "Mana cost per lift pulse";
    public static final String CONFIG_ABILITIES_ELYTRA_FLIGHT_LIFT_STRENGTH = CONFIG_ABILITIES_ELYTRA_FLIGHT + ".lift_strength";
    public static final String CONFIG_ABILITIES_ELYTRA_FLIGHT_LIFT_STRENGTH_NAME = "Lift Strength";
    public static final String CONFIG_ABILITIES_ELYTRA_FLIGHT_LIFT_STRENGTH_COMMENT = "Upward velocity added by each lift pulse during Elytra-style gliding";

    public static final String CONFIG_ABILITIES_GREEDY_EYES = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.GREEDY_EYES;
    public static final String CONFIG_ABILITIES_GREEDY_EYES_NAME = "Greedy Eyes";
    public static final String CONFIG_ABILITIES_GREEDY_EYES_COMMENT = "";
    public static final String CONFIG_ABILITIES_GREEDY_EYES_BLOCKS = CONFIG_ABILITIES_GREEDY_EYES + ".blocks";
    public static final String CONFIG_ABILITIES_GREEDY_EYES_BLOCKS_NAME = "Treasure";
    public static final String CONFIG_ABILITIES_GREEDY_EYES_BLOCKS_COMMENT = "Treasure entries in JSON. Select a block, entity, ore dictionary entry or material. Optional color accepts hexadecimal text or decimal RGB. Example: {\"ore\":\"oreCoal\",\"color\":\"#464646\"}. Block entries may include metadata.";
    public static final String CONFIG_ABILITIES_GREEDY_EYES_BLOCKS_CLOSEST = CONFIG_ABILITIES_GREEDY_EYES_BLOCKS + ".closest";
    public static final String CONFIG_ABILITIES_GREEDY_EYES_BLOCKS_CLOSEST_NAME = "Find Closest";
    public static final String CONFIG_ABILITIES_GREEDY_EYES_BLOCKS_CLOSEST_COMMENT = "Detect only the closest matching treasure. Disable to collect all matching results within range.";
    public static final String CONFIG_ABILITIES_GREEDY_EYES_CLIENT_PARTICLES = CONFIG_ABILITIES_GREEDY_EYES + ".client.particles";
    public static final String CONFIG_ABILITIES_GREEDY_EYES_CLIENT_PARTICLES_NAME = "Particle Count";
    public static final String CONFIG_ABILITIES_GREEDY_EYES_CLIENT_PARTICLES_COMMENT = "Maximum number of treasure particles shown at once.";
    public static final String CONFIG_ABILITIES_GREEDY_EYES_CLIENT_GROWL = CONFIG_ABILITIES_GREEDY_EYES + ".client.growl";
    public static final String CONFIG_ABILITIES_GREEDY_EYES_CLIENT_GROWL_NAME = "Dragon's Growl";
    public static final String CONFIG_ABILITIES_GREEDY_EYES_CLIENT_GROWL_COMMENT = "When to play the treasure-detection growl: SNEAK, STAND, ALWAYS or NEVER.";

    public static final String CONFIG_ABILITIES_CLIMBING = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.CLIMBING;
    public static final String CONFIG_ABILITIES_CLIMBING_NAME = "Climbing";
    public static final String CONFIG_ABILITIES_CLIMBING_COMMENT = "";
    public static final String CONFIG_ABILITIES_CLIMBING_BLOCKS = CONFIG_ABILITIES_CLIMBING + ".blocks";
    public static final String CONFIG_ABILITIES_CLIMBING_BLOCKS_NAME = "Climbable Blocks";
    public static final String CONFIG_ABILITIES_CLIMBING_BLOCKS_COMMENT = "Climbable block selector JSON, for example {\"block\":\"minecraft:stone\"}. Optional metadata; omitted metadata matches all.";

    public static final String CONFIG_ABILITIES_RESTORATION_FIELD = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.RESTORATION_FIELD;
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_NAME = "Mending Bloom";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_COMMENT = "Casts Mending Bloom at the targeted location";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_RADIUS = CONFIG_ABILITIES_RESTORATION_FIELD + ".radius";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_RADIUS_NAME = "Radius";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_RADIUS_COMMENT = "Horizontal radius of Mending Bloom in blocks";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_VERTICAL_RADIUS = CONFIG_ABILITIES_RESTORATION_FIELD + ".vertical_radius";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_VERTICAL_RADIUS_NAME = "Vertical Radius";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_VERTICAL_RADIUS_COMMENT = "Vertical radius above and below the Mending Bloom center";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_WAIT_TIME = CONFIG_ABILITIES_RESTORATION_FIELD + ".wait_time";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_WAIT_TIME_NAME = "Wait Time";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_WAIT_TIME_COMMENT = "Delay in ticks before Mending Bloom starts pulsing";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_PULSE_INTERVAL = CONFIG_ABILITIES_RESTORATION_FIELD + ".pulse_interval";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_PULSE_INTERVAL_NAME = "Pulse Interval";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_PULSE_INTERVAL_COMMENT = "How often Mending Bloom checks entities and blocks, in ticks";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_REAPPLICATION_DELAY = CONFIG_ABILITIES_RESTORATION_FIELD + ".reapplication_delay";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_REAPPLICATION_DELAY_NAME = "Reapplication Delay";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_REAPPLICATION_DELAY_COMMENT = "Minimum ticks before Mending Bloom can affect the same entity, item, or block again";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_REPAIR_AMOUNT = CONFIG_ABILITIES_RESTORATION_FIELD + ".repair_amount";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_REPAIR_AMOUNT_NAME = "Repair Amount";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_REPAIR_AMOUNT_COMMENT = "Durability repaired from dropped damaged item entities when affected by a Mending Bloom pulse. Set to 0 to disable repair";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_GROWTH_ATTEMPTS = CONFIG_ABILITIES_RESTORATION_FIELD + ".growth_attempts";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_GROWTH_ATTEMPTS_NAME = "Growth Attempts Per Pulse";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_GROWTH_ATTEMPTS_COMMENT = "Maximum nearby blocks Mending Bloom may grow each pulse. Set to 0 to disable growth";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_CAST_RANGE = CONFIG_ABILITIES_RESTORATION_FIELD + ".cast_range";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_CAST_RANGE_NAME = "Cast Range";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_CAST_RANGE_COMMENT = "Maximum targeted cast range in blocks. If no direct hit is found at the range limit, Mending Bloom tries to snap down to nearby ground instead of floating in midair";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_COST_PER_SECOND = CONFIG_ABILITIES_RESTORATION_FIELD + ".cost_per_second";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_COST_PER_SECOND_NAME = "Mana Cost Per Second";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_COST_PER_SECOND_COMMENT = "Mana cost for each second Mending Bloom remains active";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_COST_PER_POTION_EFFECT = CONFIG_ABILITIES_RESTORATION_FIELD + ".cost_per_potion_effect";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_COST_PER_POTION_EFFECT_NAME = "Mana Cost Per Potion Effect";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_COST_PER_POTION_EFFECT_COMMENT = "Additional mana cost for each configured potion effect applied by Mending Bloom";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_COST_PER_EFFECT_LEVEL = CONFIG_ABILITIES_RESTORATION_FIELD + ".cost_per_effect_level";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_COST_PER_EFFECT_LEVEL_NAME = "Mana Cost Per Effect Level";
    public static final String CONFIG_ABILITIES_RESTORATION_FIELD_COST_PER_EFFECT_LEVEL_COMMENT = "Additional mana cost per potion amplifier step above level 1 applied by Mending Bloom";

    public static final String CONFIG_ABILITIES_WELL_RESTED = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.WELL_RESTED;
    public static final String CONFIG_ABILITIES_WELL_RESTED_NAME = "Well Rested";
    public static final String CONFIG_ABILITIES_WELL_RESTED_COMMENT = "";
    public static final String CONFIG_ABILITIES_WELL_RESTED_BUFFS = CONFIG_ABILITIES_WELL_RESTED + ".buffs";
    public static final String CONFIG_ABILITIES_WELL_RESTED_BUFFS_NAME = "Sleep Effects";
    public static final String CONFIG_ABILITIES_WELL_RESTED_BUFFS_COMMENT = "Potion effects granted after a full night of sleep.";
    public static final String CONFIG_ABILITIES_WELL_RESTED_BUFFS_RANDOM = CONFIG_ABILITIES_WELL_RESTED_BUFFS + ".random";
    public static final String CONFIG_ABILITIES_WELL_RESTED_BUFFS_RANDOM_NAME = "Random Effects";
    public static final String CONFIG_ABILITIES_WELL_RESTED_BUFFS_RANDOM_COMMENT = "Number of random effects to choose from the list. Set to 0 to grant every listed effect.";

    public static final String CONFIG_ABILITIES_WEIGHTLESS = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.WEIGHTLESS;
    public static final String CONFIG_ABILITIES_WEIGHTLESS_NAME = "Weightless";
    public static final String CONFIG_ABILITIES_WEIGHTLESS_COMMENT = "";

    public static final String CONFIG_ABILITIES_NULL_KINETIC = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.NULLIFY_KINETIC;
    public static final String CONFIG_ABILITIES_NULL_KINETIC_NAME = "Null Kinetic Energy";
    public static final String CONFIG_ABILITIES_NULL_KINETIC_COMMENT = "";
    public static final String CONFIG_ABILITIES_REDUCE_KINETIC = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.REDUCE_KINETIC;
    public static final String CONFIG_ABILITIES_REDUCE_KINETIC_NAME = "Reduce Kinetic Energy";
    public static final String CONFIG_ABILITIES_REDUCE_KINETIC_COMMENT = "";

    public static final String CONFIG_ABILITIES_SAFE_GUARD = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.SAFE_GUARD;
    public static final String CONFIG_ABILITIES_SAFE_GUARD_NAME = "Safe Guard";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_COMMENT = "";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_EXPLOSION = CONFIG_ABILITIES_SAFE_GUARD + ".explosion";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_EXPLOSION_NAME = "Explosion Resistance";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_EXPLOSION_COMMENT = "Multiplier for explosion damage taken. Set to 1 to disable this reduction.";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_RESIST = CONFIG_ABILITIES_SAFE_GUARD + ".resist";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_RESIST_NAME = "Resistance";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_RESIST_COMMENT = "Potion effect granted by Safe Guard, using its registry ID.";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_RESIST_LEVEL = CONFIG_ABILITIES_SAFE_GUARD_RESIST + ".amp";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_RESIST_LEVEL_NAME = "Default Amplifier";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_RESIST_LEVEL_COMMENT = "Potion amplifier for the granted effect. 0 is level I, 1 is level II, and so on.";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_RESIST_STACKS = CONFIG_ABILITIES_SAFE_GUARD_RESIST + ".stacks";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_RESIST_STACKS_NAME = "Effect Stacks";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_RESIST_STACKS_COMMENT = "Allow the granted effect to stack with an existing effect.";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_RESIST_STACKS_MAX = CONFIG_ABILITIES_SAFE_GUARD_RESIST_STACKS + ".max";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_RESIST_STACKS_MAX_NAME = "Max Stacks";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_RESIST_STACKS_MAX_COMMENT = "Maximum stacked potion amplifier. 0 is level I, 1 is level II, and so on.";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_HIT = CONFIG_ABILITIES_SAFE_GUARD + ".hit";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_HIT_NAME = "Required Hits";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_HIT_COMMENT = "Number of qualifying hits taken before blocking the next qualifying hit. The minimum-damage settings control which hits count and trigger a block.";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_HIT_MIN = CONFIG_ABILITIES_SAFE_GUARD_HIT + ".min";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_HIT_MIN_NAME = "Damage Min";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_HIT_MIN_COMMENT = "Minimum damage needed for a hit to count toward the next block, in health points. 2 health points is one heart.";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_HIT_TRIGGER = CONFIG_ABILITIES_SAFE_GUARD_HIT + ".trigger";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_HIT_TRIGGER_NAME = "Damage Trigger";
    public static final String CONFIG_ABILITIES_SAFE_GUARD_HIT_TRIGGER_COMMENT = "Minimum damage needed to trigger a ready block, in health points. The hit must also meet the counting threshold. 2 health points is one heart.";

    public static final String CONFIG_ABILITIES_ENDER_QUEEN = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.ENDER_QUEEN;
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_NAME = "Ender Queen";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_COMMENT = "";

    public static final String CONFIG_ABILITIES_ENDER_QUEEN_CHEST = CONFIG_ABILITIES_ENDER_QUEEN + ".chest";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_CHEST_NAME = "Remote Ender Chest";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_CHEST_COMMENT = "Allow access to the Ender Chest without placing one.";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_TELEPORT_COST_NAME = "Teleport Mana Cost";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_HURT_TELEPORT_COST_NAME = "Teleport on Hurt Mana Cost";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_CHEST_COST_NAME = "Ender Chest Mana Cost";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_CHEST_AFFINITY_NAME = "Ender Chest Affected by Magic Affinity";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_WATER_HURTS = CONFIG_ABILITIES_ENDER_QUEEN + ".waterhurts";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_WATER_HURTS_NAME = "Water Hurts";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_WATER_HURTS_COMMENT = "Take damage while wet when this ability is active.";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_DAMAGED = CONFIG_ABILITIES_ENDER_QUEEN + ".damaged";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_DAMAGED_NAME = "Ignore Damage";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_DAMAGED_COMMENT = "1 in 'num' chance to ignore damage entirely";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_SPAWN_CHANCE = CONFIG_ABILITIES_ENDER_QUEEN_DAMAGED + ".spawn";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_SPAWN_CHANCE_NAME = "Spawn Enderman";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_SPAWN_CHANCE_COMMENT = "1 in 'num' chance to summon an Enderman to protect you when taking damage";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_TELEPORT_ON_HURT = CONFIG_ABILITIES_ENDER_QUEEN_DAMAGED + ".teleport";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_TELEPORT_ON_HURT_NAME = "Teleport on Hurt";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_TELEPORT_ON_HURT_COMMENT = "1 in 'num' chance to teleport when taking indirect damage";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_FOLLOW = CONFIG_ABILITIES_ENDER_QUEEN + ".followers";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_FOLLOW_NAME = "Follower Enderman";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_FOLLOW_COMMENT = "Make nearby Endermen follow the ability holder.";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_RETALIATION = CONFIG_ABILITIES_ENDER_QUEEN + ".retaliate";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_RETALIATION_NAME = "Enderman Retaliate";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_RETALIATION_COMMENT = "Allow Endermen to retaliate when attacked by the ability holder.";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_DROP_EXP = CONFIG_ABILITIES_ENDER_QUEEN + ".drop.exp";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_DROP_EXP_NAME = "Block Exp Drops";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_DROP_EXP_COMMENT = "Allow Endermen killed by the ability holder to drop experience. True allows drops; false prevents them.";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_DROP_ITEMS = CONFIG_ABILITIES_ENDER_QUEEN + ".drop.items";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_DROP_ITEMS_NAME = "Block Item Drops";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_DROP_ITEMS_COMMENT = "Allow Endermen killed by the ability holder to drop items. True allows drops; false prevents them.";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_BLOCK_TELEPORT = CONFIG_ABILITIES_ENDER_QUEEN + ".block.teleport";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_BLOCK_TELEPORT_NAME = "Block Enderman Teleportation";
    public static final String CONFIG_ABILITIES_ENDER_QUEEN_BLOCK_TELEPORT_COMMENT = "Block nearby Enderman teleportation while the ability is active. Does not prevent escape from water.";

    public static final String CONFIG_ABILITIES_VICIOUS_STRIKE = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.VICIOUS_STRIKE;
    public static final String CONFIG_ABILITIES_VICIOUS_STRIKE_NAME = "Vicious Strike";
    public static final String CONFIG_ABILITIES_VICIOUS_STRIKE_COMMENT = "";
    public static final String CONFIG_ABILITIES_VICIOUS_STRIKE_CHANCE = CONFIG_ABILITIES_VICIOUS_STRIKE + ".chance";
    public static final String CONFIG_ABILITIES_VICIOUS_STRIKE_CHANCE_NAME = "Bleed Chance";
    public static final String CONFIG_ABILITIES_VICIOUS_STRIKE_CHANCE_COMMENT = "";

    public static final String CONFIG_ABILITIES_MAGNETIC = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.MAGNETIC;
    public static final String CONFIG_ABILITIES_MAGNETIC_NAME = "Magnetic";
    public static final String CONFIG_ABILITIES_MAGNETIC_COMMENT = "";

    public static final String CONFIG_ABILITIES_MAGNETIC_XP = CONFIG_ABILITIES_MAGNETIC + ".xp";
    public static final String CONFIG_ABILITIES_MAGNETIC_XP_NAME = "Collect Exp";
    public static final String CONFIG_ABILITIES_MAGNETIC_XP_COMMENT = "Attract experience orbs as well as items.";
    public static final String CONFIG_ABILITIES_MAGNETIC_INSTANT = CONFIG_ABILITIES_MAGNETIC + ".instant";
    public static final String CONFIG_ABILITIES_MAGNETIC_INSTANT_NAME = "Instant Pickup";
    public static final String CONFIG_ABILITIES_MAGNETIC_INSTANT_COMMENT = "Collect items immediately instead of pulling them toward the ability holder.";
    public static final String CONFIG_ABILITIES_MAGNETIC_INSTANT_XP = CONFIG_ABILITIES_MAGNETIC_INSTANT + ".xp";
    public static final String CONFIG_ABILITIES_MAGNETIC_INSTANT_XP_NAME = "Instant XP";
    public static final String CONFIG_ABILITIES_MAGNETIC_INSTANT_XP_COMMENT = "Collect experience orbs immediately instead of pulling them toward the ability holder.";

    public static final String CONFIG_ABILITIES_REPEL = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.REPEL;
    public static final String CONFIG_ABILITIES_REPEL_NAME = "Repel";
    public static final String CONFIG_ABILITIES_REPEL_COMMENT = "";

    public static final String CONFIG_ABILITIES_DODGE = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.DODGING;
    public static final String CONFIG_ABILITIES_DODGE_NAME = "Dodging";
    public static final String CONFIG_ABILITIES_DODGE_COMMENT = "";
    public static final String CONFIG_ABILITIES_DODGE_KEYBIND_MOVEMENT = CONFIG_ABILITIES_DODGE + ".keybind_movement";
    public static final String CONFIG_ABILITIES_DODGE_KEYBIND_MOVEMENT_NAME = "Keybind + Movement";
    public static final String CONFIG_ABILITIES_DODGE_KEYBIND_MOVEMENT_COMMENT = "Use the configured Dodge key plus a movement key instead of double-tapping movement to Dodge";
    public static final String CONFIG_ABILITIES_DODGE_STUN = CONFIG_ABILITIES_DODGE + ".stuns";
    public static final String CONFIG_ABILITIES_DODGE_STUN_NAME = "Dodge Stuns";
    public static final String CONFIG_ABILITIES_DODGE_STUN_COMMENT = "Stun nearby entities when dodging.";
    public static final String CONFIG_ABILITIES_DODGE_STUN_RANGE = CONFIG_ABILITIES_DODGE_STUN + ".radius";
    public static final String CONFIG_ABILITIES_DODGE_STUN_RANGE_NAME = "Stun Radius";
    public static final String CONFIG_ABILITIES_DODGE_STUN_RANGE_COMMENT = "Radius of the dodge stun, in blocks.";

    public static final String CONFIG_ABILITIES_BREATH = CONFIG_ABILITIES + ".breath";
    public static final String CONFIG_ABILITIES_BREATH_NAME = "Breath";
    public static final String CONFIG_ABILITIES_BREATH_COMMENT = "";
    public static final String CONFIG_ABILITIES_BREATH_SOUND_VOLUME_COMMENT = "Volume of this Breath's cast sound. Set to 0 to mute it. Other ability sounds are unaffected.";

    public static final String CONFIG_ABILITIES_BREATH_SOUND_PITCH_COMMENT = "Base pitch of this Breath's cast sound. Neutral and Fire Breath vary the pitch slightly between casts.";

    public static final String CONFIG_ABILITIES_BREATH_EFFECTS = CONFIG_ABILITIES_BREATH + ".effects";
    public static final String CONFIG_ABILITIES_BREATH_EFFECTS_NAME = "Breath Effects";
    public static final String CONFIG_ABILITIES_BREATH_EFFECTS_COMMENT = "Effects applied to entities hit by the breath";
    public static final String CONFIG_ABILITIES_BREATH_TERRAIN = CONFIG_ABILITIES_BREATH + ".terrain";
    public static final String CONFIG_ABILITIES_BREATH_TERRAIN_NAME = "Terrain Effects";
    public static final String CONFIG_ABILITIES_BREATH_TERRAIN_COMMENT = "Allow the breath to affect blocks.";

    public static final String CONFIG_ABILITIES_BREATH_LIGHTNING = CONFIG_ABILITIES_BREATH + "." + TrinketsRegistryNames.ModAbilities.BREATH_LIGHTNING;
    public static final String CONFIG_ABILITIES_BREATH_LIGHTNING_NAME = "Lightning Breath";
    public static final String CONFIG_ABILITIES_BREATH_LIGHTNING_COMMENT = "";
    public static final String CONFIG_ABILITIES_BREATH_LIGHT = CONFIG_ABILITIES_BREATH + "." + TrinketsRegistryNames.ModAbilities.BREATH_LIGHT;
    public static final String CONFIG_ABILITIES_BREATH_LIGHT_NAME = "Light Breath";
    public static final String CONFIG_ABILITIES_BREATH_LIGHT_COMMENT = "";
    public static final String CONFIG_ABILITIES_BREATH_FIRE = CONFIG_ABILITIES_BREATH + "." + TrinketsRegistryNames.ModAbilities.BREATH_FIRE;
    public static final String CONFIG_ABILITIES_BREATH_FIRE_NAME = "Fire Breath";
    public static final String CONFIG_ABILITIES_BREATH_FIRE_COMMENT = "";
    public static final String CONFIG_ABILITIES_BREATH_ICE = CONFIG_ABILITIES_BREATH + "." + TrinketsRegistryNames.ModAbilities.BREATH_ICE;
    public static final String CONFIG_ABILITIES_BREATH_ICE_NAME = "Ice Breath";
    public static final String CONFIG_ABILITIES_BREATH_ICE_COMMENT = "";
    public static final String CONFIG_ABILITIES_BREATH_DRAGON = CONFIG_ABILITIES_BREATH + "." + TrinketsRegistryNames.ModAbilities.BREATH_DRAGON;
    public static final String CONFIG_ABILITIES_BREATH_DRAGON_NAME = "Dragon Breath";
    public static final String CONFIG_ABILITIES_BREATH_DRAGON_COMMENT = "";

    public static final String CONFIG_ABILITIES_PROTECTION = CONFIG_ABILITIES + ".elemental_protection";
    public static final String CONFIG_ABILITIES_PROTECTION_NAME = "Protection";
    public static final String CONFIG_ABILITIES_PROTECTION_COMMENT = "Choose how this ability protects against its damage type.";
    public static final String CONFIG_ABILITIES_PROTECTION_MODE = CONFIG_ABILITIES_PROTECTION + ".mode";
    public static final String CONFIG_ABILITIES_PROTECTION_MODE_NAME = "Protection Mode";
    public static final String CONFIG_ABILITIES_PROTECTION_MODE_COMMENT = "IMMUNITY blocks this damage type. RESISTANCE reduces it. RESISTANCE_WITH_OVERHEAL also lets excess resistance restore health. CONVERSION turns a share of this damage into healing instead.";
    public static final String CONFIG_ABILITIES_PROTECTION_AMOUNT = CONFIG_ABILITIES_PROTECTION + ".amount";
    public static final String CONFIG_ABILITIES_PROTECTION_AMOUNT_NAME = "Resistance Percentage";
    public static final String CONFIG_ABILITIES_PROTECTION_AMOUNT_COMMENT = "How much resistance this ability provides, or the percentage of damage turned into healing in CONVERSION mode (up to 100%). IMMUNITY ignores this setting.";
    public static final String CONFIG_ABILITIES_PROTECTION_CALCULATION = CONFIG_ABILITIES_PROTECTION + ".overheal_basis";
    public static final String CONFIG_ABILITIES_PROTECTION_CALCULATION_NAME = "Overheal Basis";
    public static final String CONFIG_ABILITIES_PROTECTION_CALCULATION_COMMENT = "ARMOR: armor reduces healing from excess resistance. INCOMING: armor does not reduce it. Only affects RESISTANCE_WITH_OVERHEAL; conversion always uses incoming damage.";

    public static final String CONFIG_ABILITIES_IMMUNITY_FIRE = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.IMMUNITY_FIRE;
    public static final String CONFIG_ABILITIES_IMMUNITY_FIRE_NAME = "Fire Immunity";
    public static final String CONFIG_ABILITIES_IMMUNITY_FIRE_COMMENT = "";
    public static final String CONFIG_ABILITIES_IMMUNITY_ICE = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.IMMUNITY_ICE;
    public static final String CONFIG_ABILITIES_IMMUNITY_ICE_NAME = "Ice Immunity";
    public static final String CONFIG_ABILITIES_IMMUNITY_ICE_COMMENT = "";
    public static final String CONFIG_ABILITIES_IMMUNITY_LIGHTNING = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.IMMUNITY_LIGHTNING;
    public static final String CONFIG_ABILITIES_IMMUNITY_LIGHTNING_NAME = "Lightning Immunity";
    public static final String CONFIG_ABILITIES_IMMUNITY_LIGHTNING_COMMENT = "";
    public static final String CONFIG_ABILITIES_IMMUNITY_POISON = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.IMMUNITY_POISON;
    public static final String CONFIG_ABILITIES_IMMUNITY_POISON_NAME = "Poison Immunity";
    public static final String CONFIG_ABILITIES_IMMUNITY_POISON_COMMENT = "";
    public static final String CONFIG_ABILITIES_IMMUNITY_DARK = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.IMMUNITY_DARK;
    public static final String CONFIG_ABILITIES_IMMUNITY_DARK_NAME = "Dark Immunity";
    public static final String CONFIG_ABILITIES_IMMUNITY_DARK_COMMENT = "";
    public static final String CONFIG_ABILITIES_IMMUNITY_WATER = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.IMMUNITY_WATER;
    public static final String CONFIG_ABILITIES_IMMUNITY_WATER_NAME = "Water Immunity";
    public static final String CONFIG_ABILITIES_IMMUNITY_WATER_COMMENT = "";
    public static final String CONFIG_ABILITIES_IMMUNITY_AIR = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.IMMUNITY_AIR;
    public static final String CONFIG_ABILITIES_IMMUNITY_AIR_NAME = "Air Immunity";
    public static final String CONFIG_ABILITIES_IMMUNITY_AIR_COMMENT = "";
    public static final String CONFIG_ABILITIES_IMMUNITY_EARTH = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.IMMUNITY_EARTH;
    public static final String CONFIG_ABILITIES_IMMUNITY_EARTH_NAME = "Earth Immunity";
    public static final String CONFIG_ABILITIES_IMMUNITY_EARTH_COMMENT = "";
    public static final String CONFIG_ABILITIES_IMMUNITY_LIGHT = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.IMMUNITY_LIGHT;
    public static final String CONFIG_ABILITIES_IMMUNITY_LIGHT_NAME = "Light Immunity";
    public static final String CONFIG_ABILITIES_IMMUNITY_LIGHT_COMMENT = "";
    public static final String CONFIG_ABILITIES_IMMUNITY_VOID = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.IMMUNITY_VOID;
    public static final String CONFIG_ABILITIES_IMMUNITY_VOID_NAME = "Void Immunity";
    public static final String CONFIG_ABILITIES_IMMUNITY_VOID_COMMENT = "";

    public static final String CONFIG_ABILITIES_AFFINITY_WATER = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.AFFINITY_WATER;
    public static final String CONFIG_ABILITIES_AFFINITY_WATER_NAME = "Water Affinity";
    public static final String CONFIG_ABILITIES_AFFINITY_WATER_COMMENT = "";
    public static final String CONFIG_ABILITIES_AFFINITY_WATER_VANILLA = CONFIG_ABILITIES_AFFINITY_WATER + ".vanilla";
    public static final String CONFIG_ABILITIES_AFFINITY_WATER_VANILLA_NAME = "Use Vanilla Effect";
    public static final String CONFIG_ABILITIES_AFFINITY_WATER_VANILLA_COMMENT = "Use the Water Breathing effect instead of maintaining the entity's oxygen directly. Better Diving compatibility also uses this effect. Requires Bubbles greater than 0.";
    public static final String CONFIG_ABILITIES_AFFINITY_WATER_BUBBLES = CONFIG_ABILITIES_AFFINITY_WATER + ".bubbles";
    public static final String CONFIG_ABILITIES_AFFINITY_WATER_BUBBLES_NAME = "Bubbles";
    public static final String CONFIG_ABILITIES_AFFINITY_WATER_BUBBLES_COMMENT = "Minimum oxygen bubbles maintained while underwater. Set to 0 to disable underwater breathing, including the Water Breathing effect.";
    public static final String CONFIG_ABILITIES_AFFINITY_WATER_MINING = CONFIG_ABILITIES_AFFINITY_WATER + ".mining";
    public static final String CONFIG_ABILITIES_AFFINITY_WATER_MINING_NAME = "Underwater Mining";
    public static final String CONFIG_ABILITIES_AFFINITY_WATER_MINING_COMMENT = "Remove underwater mining speed penalties when Aqua Affinity is not already active.";

    public static final String CONFIG_ABILITIES_AFFINITY_POISON = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.AFFINITY_POISON;
    public static final String CONFIG_ABILITIES_AFFINITY_POISON_NAME = "Poison Affinity";
    public static final String CONFIG_ABILITIES_AFFINITY_POISON_COMMENT = "";
    public static final String CONFIG_ABILITIES_AFFINITY_POISON_CHANCE = CONFIG_ABILITIES_AFFINITY_POISON + ".chance";
    public static final String CONFIG_ABILITIES_AFFINITY_POISON_CHANCE_NAME = "Poison Chance";
    public static final String CONFIG_ABILITIES_AFFINITY_POISON_CHANCE_COMMENT = "One-in-N chance to poison the target when attacking, where N is this value.";
    public static final String CONFIG_ABILITIES_AFFINITY_POISON_MULTI = CONFIG_ABILITIES_AFFINITY_POISON + ".multi";
    public static final String CONFIG_ABILITIES_AFFINITY_POISON_MULTI_NAME = "Poison Damage Multiplier";
    public static final String CONFIG_ABILITIES_AFFINITY_POISON_MULTI_COMMENT = "Damage multiplier when attacking a poisoned target.";

    public static final String CONFIG_ABILITIES_AFFINITY_DARK = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.AFFINITY_DARK;
    public static final String CONFIG_ABILITIES_AFFINITY_DARK_NAME = "Dark Affinity";
    public static final String CONFIG_ABILITIES_AFFINITY_DARK_COMMENT = "";
    public static final String CONFIG_ABILITIES_AFFINITY_DARK_LEECH = CONFIG_ABILITIES_AFFINITY_DARK + ".leech";
    public static final String CONFIG_ABILITIES_AFFINITY_DARK_LEECH_NAME = "True Leeching";
    public static final String CONFIG_ABILITIES_AFFINITY_DARK_LEECH_COMMENT = "Heal for the damage dealt to a withered target instead of using the Leech Amount limit. Leeching has a one-second cooldown.";
    public static final String CONFIG_ABILITIES_AFFINITY_DARK_LEECH_AMOUNT = CONFIG_ABILITIES_AFFINITY_DARK_LEECH + ".amount";
    public static final String CONFIG_ABILITIES_AFFINITY_DARK_LEECH_AMOUNT_NAME = "Leech amount";
    public static final String CONFIG_ABILITIES_AFFINITY_DARK_LEECH_AMOUNT_COMMENT = "Maximum health points restored per hit against a withered target when True Leeching is disabled, capped by the hit damage. Leeching has a one-second cooldown.";
    public static final String CONFIG_ABILITIES_AFFINITY_DARK_WITHER_CHANCE = CONFIG_ABILITIES_AFFINITY_DARK + ".chance";
    public static final String CONFIG_ABILITIES_AFFINITY_DARK_WITHER_CHANCE_NAME = "Wither Chance";
    public static final String CONFIG_ABILITIES_AFFINITY_DARK_WITHER_CHANCE_COMMENT = "1 in X chance to apply Wither when attacking a target that is not already withered. Set to 0 to disable.";
    public static final String CONFIG_ABILITIES_AFFINITY_DARK_WITHER_DURATION = CONFIG_ABILITIES_AFFINITY_DARK + ".duration";
    public static final String CONFIG_ABILITIES_AFFINITY_DARK_WITHER_DURATION_NAME = "Wither Duration";
    public static final String CONFIG_ABILITIES_AFFINITY_DARK_WITHER_DURATION_COMMENT = "Wither duration in ticks. 20 ticks is one second at normal server speed.";

    public static final String CONFIG_ABILITIES_LIGHTNING_BOLT = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.LIGHTNING_BOLT;
    public static final String CONFIG_ABILITIES_LIGHTNING_BOLT_NAME = "Lightning Bolt";
    public static final String CONFIG_ABILITIES_LIGHTNING_BOLT_COMMENT = "";

    public static final String CONFIG_ABILITIES_FROST_WALKER = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.FROST_WALKER;
    public static final String CONFIG_ABILITIES_FROST_WALKER_NAME = "Frost Walker";
    public static final String CONFIG_ABILITIES_FROST_WALKER_COMMENT = "";

    public static final String CONFIG_ABILITIES_LARGE_HANDS = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.LARGE_HANDS;
    public static final String CONFIG_ABILITIES_LARGE_HANDS_NAME = "Large Hards";
    public static final String CONFIG_ABILITIES_LARGE_HANDS_COMMENT = "";
    public static final String CONFIG_ABILITIES_LARGE_HANDS_MINING = CONFIG_ABILITIES_LARGE_HANDS + ".mining";
    public static final String CONFIG_ABILITIES_LARGE_HANDS_MINING_NAME = "AoE Mining";
    public static final String CONFIG_ABILITIES_LARGE_HANDS_MINING_COMMENT = "Allow mining a 3x3 area.";
    public static final String CONFIG_ABILITIES_LARGE_HANDS_MINING_BLACKLIST = CONFIG_ABILITIES_LARGE_HANDS_MINING + ".blacklist";
    public static final String CONFIG_ABILITIES_LARGE_HANDS_MINING_BLACKLIST_NAME = "AoE Mining Blacklist";
    public static final String CONFIG_ABILITIES_LARGE_HANDS_MINING_BLACKLIST_COMMENT = "Block selector JSON, for example {\"block\":\"dynamictrees:*\"}. Optional metadata; omitted metadata matches all.";

    public static final String CONFIG_ABILITIES_HEAVY = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.HEAVY;
    public static final String CONFIG_ABILITIES_HEAVY_NAME = "Heavy";
    public static final String CONFIG_ABILITIES_HEAVY_COMMENT = "Make the ability holder sink in fluids.";
    public static final String CONFIG_ABILITIES_HEAVY_TRAMPLE = CONFIG_ABILITIES_HEAVY + ".trample";
    public static final String CONFIG_ABILITIES_HEAVY_TRAMPLE_NAME = "Trample Farmland";
    public static final String CONFIG_ABILITIES_HEAVY_TRAMPLE_COMMENT = "Allow the ability holder to trample farmland.";
    public static final String CONFIG_ABILITIES_LEVELING = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.LEVELING;
    public static final String CONFIG_ABILITIES_LEVELING_NAME = "Leveling";
    public static final String CONFIG_ABILITIES_LEVELING_COMMENT = "";
    public static final String CONFIG_ABILITIES_SKILLED_RIDER = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.SKILLED_RIDER;
    public static final String CONFIG_ABILITIES_SKILLED_RIDER_NAME = "Skilled Rider";
    public static final String CONFIG_ABILITIES_SKILLED_RIDER_COMMENT = "";
    public static final String CONFIG_ABILITIES_WOLF_RIDER = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.WOLF_RIDER;
    public static final String CONFIG_ABILITIES_WOLF_RIDER_NAME = "Wolf Rider";
    public static final String CONFIG_ABILITIES_WOLF_RIDER_COMMENT = "";
    public static final String CONFIG_ABILITIES_SKILLED_SWIMMER = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.SKILLED_SWIMMER;
    public static final String CONFIG_ABILITIES_SKILLED_SWIMMER_NAME = "Skilled Swimmer";
    public static final String CONFIG_ABILITIES_SKILLED_SWIMMER_COMMENT = "";
    public static final String CONFIG_ABILITIES_SKILLED_SWIMMER_OLD_TWEAKS = CONFIG_ABILITIES_SKILLED_SWIMMER + ".old";
    public static final String CONFIG_ABILITIES_SKILLED_SWIMMER_OLD_TWEAKS_NAME = "Use old Tweaks";
    public static final String CONFIG_ABILITIES_SKILLED_SWIMMER_OLD_TWEAKS_COMMENT = "Use old version of Swimming Tweaks. Not recommended";

    public static final String CONFIG_ABILITIES_STAMPEDE = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.STAMPEDE;
    public static final String CONFIG_ABILITIES_STAMPEDE_NAME = "Stampede";
    public static final String CONFIG_ABILITIES_STAMPEDE_COMMENT = "";

    public static final String CONFIG_ABILITIES_LINKED_VITALITY = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.LINKED_VITALITY;
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_NAME = "Linked Vitality";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_COMMENT = "";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_DAMAGE_SHARE = CONFIG_ABILITIES_LINKED_VITALITY + ".damage_share";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_DAMAGE_SHARE_NAME = "Partner Damage Share";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_DAMAGE_SHARE_COMMENT = "The percentage of incoming damage transferred to the linked partner.";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_BALANCE_HEALTH = CONFIG_ABILITIES_LINKED_VITALITY + ".balance_health";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_BALANCE_HEALTH_NAME = "Balance Health";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_BALANCE_HEALTH_COMMENT = "Continuously transfers health from the healthier linked partner until their health matches or the lower-health partner is full.";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_PROTECT_PARTNER = CONFIG_ABILITIES_LINKED_VITALITY + ".protect_partner";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_PROTECT_PARTNER_NAME = "Protect Linked Partner";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_PROTECT_PARTNER_COMMENT = "Limit transferred damage to leave the partner at least 1 health. Any original damage they cannot safely receive stays with the wearer before the partner multiplier is applied, even if it kills the wearer. This does not prevent hardcore death-link damage.";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_EXPERIENCE_BONUS = CONFIG_ABILITIES_LINKED_VITALITY + ".experience_bonus";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_EXPERIENCE_BONUS_NAME = "Nearby Experience Bonus";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_EXPERIENCE_BONUS_COMMENT = "Additional experience earned from kills while your bound partner is within 32 blocks. Set to 0 to disable.";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_DIRECT_DAMAGE = CONFIG_ABILITIES_LINKED_VITALITY + ".direct_damage";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_DIRECT_DAMAGE_NAME = "Direct Partner Damage";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_DIRECT_DAMAGE_COMMENT = "Deduct shared damage directly from the linked partner's health to avoid damage-triggered effects. Lethal shared damage still uses the normal damage path for death and Totem handling.";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_REQUIRE_NEARBY_PARTNER = CONFIG_ABILITIES_LINKED_VITALITY + ".require_nearby_partner";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_REQUIRE_NEARBY_PARTNER_NAME = "Require Nearby Partner";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_REQUIRE_NEARBY_PARTNER_COMMENT = "Require the linked partner to be within 32 blocks in the same world before sharing damage or balancing health.";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_PARTNER_DAMAGE_MULTIPLIER = CONFIG_ABILITIES_LINKED_VITALITY + ".partner_damage_multiplier";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_PARTNER_DAMAGE_MULTIPLIER_NAME = "Partner Damage Multiplier";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_PARTNER_DAMAGE_MULTIPLIER_COMMENT = "Multiply the linked partner's share of incoming damage. The wearer still receives the remaining original damage.";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_SHARE_HEALING = CONFIG_ABILITIES_LINKED_VITALITY + ".share_healing";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_SHARE_HEALING_NAME = "Share Healing";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_SHARE_HEALING_COMMENT = "Split healing between linked partners. Any portion the partner cannot receive remains with the original recipient.";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_HEAL_SHARE = CONFIG_ABILITIES_LINKED_VITALITY + ".heal_share";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_HEAL_SHARE_NAME = "Partner Healing Share";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_HEAL_SHARE_COMMENT = "The percentage of received healing redirected to the linked partner.";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_DIRECT_HEAL = CONFIG_ABILITIES_LINKED_VITALITY + ".direct_heal";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_DIRECT_HEAL_NAME = "Direct Partner Healing";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_DIRECT_HEAL_COMMENT = "Apply shared healing directly to the linked partner instead of using the normal healing-event path.";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_HARDCORE = CONFIG_ABILITIES_LINKED_VITALITY + ".hardcore";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_HARDCORE_NAME = "Hardcore Death Link";
    public static final String CONFIG_ABILITIES_LINKED_VITALITY_HARDCORE_COMMENT = "When an actively linked partner dies, deal one Float.MAX_VALUE hit to the surviving partner, bypassing armor and ordinary damage reductions. Ignores Partner Protection and the sharing cooldown, but respects Require Nearby Partner. Offline partners are not queued. Other mods may still block the hit or save the survivor.";
    public static final String CONFIG_ABILITIES_BOUNCY = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.BOUNCY;
    public static final String CONFIG_ABILITIES_BOUNCY_NAME = "Bouncy";
    public static final String CONFIG_ABILITIES_BOUNCY_COMMENT = "Settings for landing bounces.";
    public static final String CONFIG_ABILITIES_BOUNCY_BOUNCE_MULTIPLIER = CONFIG_ABILITIES_BOUNCY + ".bounce_multiplier";
    public static final String CONFIG_ABILITIES_BOUNCY_BOUNCE_MULTIPLIER_NAME = "Bounce Multiplier";
    public static final String CONFIG_ABILITIES_BOUNCY_BOUNCE_MULTIPLIER_COMMENT = "Multiplier applied to landing velocity when bouncing. Lower values make each bounce decay faster.";
    public static final String CONFIG_ABILITIES_BOUNCY_FALL_DISTANCE_MULTIPLIER = CONFIG_ABILITIES_BOUNCY + ".fall_distance_multiplier";
    public static final String CONFIG_ABILITIES_BOUNCY_FALL_DISTANCE_MULTIPLIER_NAME = "Fall Distance Multiplier";
    public static final String CONFIG_ABILITIES_BOUNCY_FALL_DISTANCE_MULTIPLIER_COMMENT = "Minimum bounce velocity gained per block of fall distance when landing velocity is unavailable.";
    public static final String CONFIG_ABILITIES_BOUNCY_MAX_BOUNCE_VELOCITY = CONFIG_ABILITIES_BOUNCY + ".max_bounce_velocity";
    public static final String CONFIG_ABILITIES_BOUNCY_MAX_BOUNCE_VELOCITY_NAME = "Maximum Bounce Velocity";
    public static final String CONFIG_ABILITIES_BOUNCY_MAX_BOUNCE_VELOCITY_COMMENT = "Maximum upward velocity a bounce can apply.";
    public static final String CONFIG_ABILITIES_BOUNCY_MINIMUM_REPEAT_BOUNCE_VELOCITY = CONFIG_ABILITIES_BOUNCY + ".minimum_repeat_bounce_velocity";
    public static final String CONFIG_ABILITIES_BOUNCY_MINIMUM_REPEAT_BOUNCE_VELOCITY_NAME = "Minimum Repeat Bounce Velocity";
    public static final String CONFIG_ABILITIES_BOUNCY_MINIMUM_REPEAT_BOUNCE_VELOCITY_COMMENT = "A bounce weaker than this will not trigger another bounce when it lands.";
    public static final String CONFIG_ABILITIES_BOUNCY_MINIMUM_FALL_DISTANCE = CONFIG_ABILITIES_BOUNCY + ".minimum_fall_distance";
    public static final String CONFIG_ABILITIES_BOUNCY_MINIMUM_FALL_DISTANCE_NAME = "Minimum Fall Distance";
    public static final String CONFIG_ABILITIES_BOUNCY_MINIMUM_FALL_DISTANCE_COMMENT = "Bounce only begins after falling farther than this distance.";
    public static final String CONFIG_ABILITIES_BOUNCY_FALL_DAMAGE_MULTIPLIER = CONFIG_ABILITIES_BOUNCY + ".fall_damage_multiplier";
    public static final String CONFIG_ABILITIES_BOUNCY_FALL_DAMAGE_MULTIPLIER_NAME = "Bounce Fall Damage Multiplier";
    public static final String CONFIG_ABILITIES_BOUNCY_FALL_DAMAGE_MULTIPLIER_COMMENT = "The fraction of normal fall damage taken when a landing triggers a bounce. Set to 0 to prevent fall damage.";

    public static final String CONFIG_ABILITIES_SUMMON_SLIME = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.SUMMON_SLIME;
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_NAME = "Summon Slime";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_COMMENT = "Settings for the Slime race's summoned Slime companion.";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_HEALTH_COST_PERCENTAGE = CONFIG_ABILITIES_SUMMON_SLIME + ".health_cost_percentage";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_HEALTH_COST_PERCENTAGE_NAME = "Health Cost Percentage";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_HEALTH_COST_PERCENTAGE_COMMENT = "Fraction of the summoner's maximum health paid when summoning a Slime. 0.25 costs 25%.";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_SHOULDER_DISMOUNT_MODE = CONFIG_ABILITIES_SUMMON_SLIME + ".shoulder_dismount_mode";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_SHOULDER_DISMOUNT_MODE_NAME = "Shoulder Dismount Mode";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_SHOULDER_DISMOUNT_MODE_COMMENT = "How a perched Slime summon dismounts. SNEAK releases while sneaking; VANILLA releases after a fall, in water, while riding, or while flying.";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_HEALTH_PER_KILL = CONFIG_ABILITIES_SUMMON_SLIME + ".health_per_kill";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_HEALTH_PER_KILL_NAME = "Health Per Kill";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_HEALTH_PER_KILL_COMMENT = "Maximum and current health gained when the Slime summon deals a killing blow.";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_MAXIMUM_SUMMON_HEALTH = CONFIG_ABILITIES_SUMMON_SLIME + ".maximum_summon_health";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_MAXIMUM_SUMMON_HEALTH_NAME = "Maximum Summon Health";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_MAXIMUM_SUMMON_HEALTH_COMMENT = "Maximum health the Slime summon can reach through direct kills.";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_FOLLOW_TELEPORT_DISTANCE = CONFIG_ABILITIES_SUMMON_SLIME + ".follow_teleport_distance";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_FOLLOW_TELEPORT_DISTANCE_NAME = "Follow Teleport Distance";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_FOLLOW_TELEPORT_DISTANCE_COMMENT = "Distance in blocks at which a Slime summon safely teleports near its summoner.";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_KILL_REGENERATION_DURATION = CONFIG_ABILITIES_SUMMON_SLIME + ".kill_regeneration_duration";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_KILL_REGENERATION_DURATION_NAME = "Kill Regeneration Duration";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_KILL_REGENERATION_DURATION_COMMENT = "Regeneration duration in ticks granted after a Slime summon deals a killing blow.";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_SLIMEBALL_HEALING = CONFIG_ABILITIES_SUMMON_SLIME + ".slimeball_healing";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_SLIMEBALL_HEALING_NAME = "Slimeball Healing";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_SLIMEBALL_HEALING_COMMENT = "Health restored when feeding the Slime summon its configured food item.";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_MAXIMUM_ACTIVE_SUMMONS = CONFIG_ABILITIES_SUMMON_SLIME + ".maximum_active_summons";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_MAXIMUM_ACTIVE_SUMMONS_NAME = "Maximum Retained Summons";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_MAXIMUM_ACTIVE_SUMMONS_COMMENT = "Maximum number of Slime summons a player may retain, whether active or unsummoned. A Slime that dies frees its slot.";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_SUMMON_FOOD_ITEM = CONFIG_ABILITIES_SUMMON_SLIME + ".summon_food_item";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_SUMMON_FOOD_ITEM_NAME = "Summon Food Item";
    public static final String CONFIG_ABILITIES_SUMMON_SLIME_SUMMON_FOOD_ITEM_COMMENT = "Item selector JSON used to heal the Slime summon, for example {\"item\":\"minecraft:slime_ball\"}. Optional metadata; omitted metadata matches all.";

    // External compatibility

    // Survival mods
    public static final String CONFIG_ABILITIES_SURVIVAL_IMMUNITY_HEAT = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.SURVIVAL_HEAT_IMMUNITY;
    public static final String CONFIG_ABILITIES_SURVIVAL_IMMUNITY_HEAT_NAME = "Immune to Heat";
    public static final String CONFIG_ABILITIES_SURVIVAL_IMMUNITY_HEAT_COMMENT = "Should the player be immune to Heat";
    public static final String CONFIG_ABILITIES_SURVIVAL_IMMUNITY_COLD = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.SURVIVAL_COLD_IMMUNITY;
    public static final String CONFIG_ABILITIES_SURVIVAL_IMMUNITY_COLD_NAME = "Immune to Cold";
    public static final String CONFIG_ABILITIES_SURVIVAL_IMMUNITY_COLD_COMMENT = "Should the player be immune to Cold";
    public static final String CONFIG_ABILITIES_SURVIVAL_THIRST = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.SURVIVAL_THIRST_IMMUNITY;
    public static final String CONFIG_ABILITIES_SURVIVAL_THIRST_NAME = "Immune to Thirst Poisoning";
    public static final String CONFIG_ABILITIES_SURVIVAL_THIRST_COMMENT = "Prevent thirst poisoning from supported survival mods.";
    public static final String CONFIG_ABILITIES_SURVIVAL_THIRST_ABSORPTION = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.SURVIVAL_THIRST_ABSORPTION;
    public static final String CONFIG_ABILITIES_SURVIVAL_THIRST_ABSORPTION_NAME = "Water Absorption";
    public static final String CONFIG_ABILITIES_SURVIVAL_THIRST_ABSORPTION_COMMENT = "Refill thirst while in water.";
    public static final String CONFIG_ABILITIES_SURVIVAL_THIRST_ABSORPTION_AMOUNT = CONFIG_ABILITIES_SURVIVAL_THIRST_ABSORPTION + ".amount";
    public static final String CONFIG_ABILITIES_SURVIVAL_THIRST_ABSORPTION_AMOUNT_NAME = "Absorption Amount";
    public static final String CONFIG_ABILITIES_SURVIVAL_THIRST_ABSORPTION_AMOUNT_COMMENT = "Amount of thirst restored per activation while in water.";
    public static final String CONFIG_ABILITIES_SURVIVAL_PARASITES = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.SURVIVAL_PARASITES_IMMUNITY;
    public static final String CONFIG_ABILITIES_SURVIVAL_PARASITES_NAME = "Immune to Parasites";
    public static final String CONFIG_ABILITIES_SURVIVAL_PARASITES_COMMENT = "Prevent parasites from drinking tainted water in supported survival mods.";

    // First Aid
    public static final String CONFIG_ABILITIES_FIRST_AID_HARD_HEAD = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.FIRST_AID_HARD_HEAD;
    public static final String CONFIG_ABILITIES_FIRST_AID_HARD_HEAD_NAME = "Hard Head";
    public static final String CONFIG_ABILITIES_FIRST_AID_HARD_HEAD_COMMENT = "";
    public static final String CONFIG_ABILITIES_FIRST_AID_HARD_HEAD_CHANCE = CONFIG_ABILITIES_FIRST_AID_HARD_HEAD + ".chance";
    public static final String CONFIG_ABILITIES_FIRST_AID_HARD_HEAD_CHANCE_NAME = "Headshots Ignore Chance";
    public static final String CONFIG_ABILITIES_FIRST_AID_HARD_HEAD_CHANCE_COMMENT = "One-in-N chance to ignore a headshot when First Aid is installed, where N is this value.";

    // Enhanced Visuals
    public static final String CONFIG_ABILITIES_ENHANCED_VISUALS_ENDER_EYES = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.ENHANCED_VISUALS_STATIC;
    public static final String CONFIG_ABILITIES_ENHANCED_VISUALS_ENDER_EYES_NAME = "Ender Eyes";
    public static final String CONFIG_ABILITIES_ENHANCED_VISUALS_ENDER_EYES_COMMENT = "Remove the static effect added by Enhanced Visuals.";
    public static final String CONFIG_ABILITIES_ENHANCED_VISUALS_CLEAR_VISION = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.ENHANCED_VISUALS_BLUR;
    public static final String CONFIG_ABILITIES_ENHANCED_VISUALS_CLEAR_VISION_NAME = "Clear Vision";
    public static final String CONFIG_ABILITIES_ENHANCED_VISUALS_CLEAR_VISION_COMMENT = "Remove the blur effect added by Enhanced Visuals.";
    public static final String CONFIG_ABILITIES_ENHANCED_VISUALS_GRITLESS = CONFIG_ABILITIES + "." + TrinketsRegistryNames.ModAbilities.ENHANCED_VISUALS_GRITLESS;
    public static final String CONFIG_ABILITIES_ENHANCED_VISUALS_GRITLESS_NAME = "Gritless Vision";
    public static final String CONFIG_ABILITIES_ENHANCED_VISUALS_GRITLESS_COMMENT = "Removes Enhanced Visuals on-screen fire and smoke effects.";

    /**
     * xat.config.races
     */
    public static final String CONFIG_RACES_SIZE_MALE_OFFSET = "xat.config.races.size.male_offset";
    public static final String CONFIG_RACES_SIZE_MALE_OFFSET_NAME = "Male Size Offset";
    public static final String CONFIG_RACES_SIZE_MALE_OFFSET_COMMENT = "Percent change to this race's configured height and width for Male.";

    public static final String CONFIG_RACES_SIZE_FEMALE_OFFSET = "xat.config.races.size.female_offset";
    public static final String CONFIG_RACES_SIZE_FEMALE_OFFSET_NAME = "Female Size Offset";
    public static final String CONFIG_RACES_SIZE_FEMALE_OFFSET_COMMENT = "Percent change to this race's configured height and width for Female.";

    // Races and race-specific settings
    public static final String CONFIG_RACES = CONFIG + ".races";
    public static final String CONFIG_RACES_NAME = "Race Configuration";
    public static final String CONFIG_RACES_COMMENT = "";
    public static final String CONFIG_RACES_GUI = CONFIG_RACES + ".gui";
    public static final String CONFIG_RACES_GUI_NAME = "Race Informational GUI";
    public static final String CONFIG_RACES_GUI_COMMENT = "";
    public static final String CONFIG_RACES_MENU = CONFIG_RACES + ".menu";
    public static final String CONFIG_RACES_MENU_NAME = "Race Selection Menu";
    public static final String CONFIG_RACES_MENU_COMMENT = "Prompt new players to choose a race when they first join a world.";
    public static final String CONFIG_RACES_MENU_BLACKLIST = CONFIG_RACES_MENU + ".blacklist";
    public static final String CONFIG_RACES_MENU_BLACKLIST_NAME = "Blacklisted Races";
    public static final String CONFIG_RACES_MENU_BLACKLIST_COMMENT = "Races unavailable in the Race Selection menu.";
    public static final String CONFIG_RACES_MENU_ELEMENT_BLACKLIST = CONFIG_RACES_MENU + ".element_blacklist";
    public static final String CONFIG_RACES_MENU_ELEMENT_BLACKLIST_NAME = "Element Selection Blacklist";
    public static final String CONFIG_RACES_MENU_ELEMENT_BLACKLIST_COMMENT = "Race/element pairs unavailable in Race Selection. Example: Race=Fairy;Ele=Fire. Use * for any race or element.";
    public static final String CONFIG_RACES_DEFAULT_HUMAN = CONFIG_RACES + ".default_human";
    public static final String CONFIG_RACES_DEFAULT_HUMAN_NAME = "Default Human";
    public static final String CONFIG_RACES_DEFAULT_HUMAN_COMMENT = "Sets Human as the original race for new players. Requires restart.";

    public static final String CONFIG_RACES_SIZE = CONFIG_RACES + ".size";
    public static final String CONFIG_RACES_SIZE_NAME = "Size";
    public static final String CONFIG_RACES_SIZE_COMMENT = "";
    public static final String CONFIG_RACES_MOUNT_CONTROL = CONFIG_RACES + ".mount";
    public static final String CONFIG_RACES_MOUNT_CONTROL_NAME = "Mount Entities";
    public static final String CONFIG_RACES_MOUNT_CONTROL_COMMENT = "Allow this race to ride entities, including horses and boats.";
    public static final String CONFIG_RACES_MOUNT_CONTROL_BOAT = CONFIG_RACES_MOUNT_CONTROL + ".boat";
    public static final String CONFIG_RACES_MOUNT_CONTROL_BOAT_NAME = "Control Boats";
    public static final String CONFIG_RACES_MOUNT_CONTROL_BOAT_COMMENT = "Allow this race to control boats. When disabled, another entity must occupy the driver seat before this race can board.";
    public static final String CONFIG_RACES_MOUNT_CONTROL_BLACKLIST = CONFIG_RACES_MOUNT_CONTROL + ".blacklist";
    public static final String CONFIG_RACES_MOUNT_CONTROL_BLACKLIST_NAME = "Mount Blacklist";
    public static final String CONFIG_RACES_MOUNT_CONTROL_BLACKLIST_COMMENT = "Entity registry IDs this race cannot ride.";
    public static final String CONFIG_RACES_EQUIPMENT_WEIGHT = CONFIG_RACES + ".equipment.weight";
    public static final String CONFIG_RACES_EQUIPMENT_WEIGHT_NAME = "Equipment Weight";
    public static final String CONFIG_RACES_EQUIPMENT_WEIGHT_COMMENT = "Configure movement and jump penalties from weighted equipment for this race.";
    public static final String CONFIG_RACES_EQUIPMENT_WEIGHT_ENABLED = CONFIG_RACES_EQUIPMENT_WEIGHT + ".enabled";
    public static final String CONFIG_RACES_EQUIPMENT_WEIGHT_ENABLED_NAME = "Enabled";
    public static final String CONFIG_RACES_EQUIPMENT_WEIGHT_ENABLED_COMMENT = "Apply movement and jump penalties from equipment weight to this race.";
    public static final String CONFIG_RACES_EQUIPMENT_WEIGHT_LIST = CONFIG_RACES_EQUIPMENT_WEIGHT + ".list";
    public static final String CONFIG_RACES_EQUIPMENT_WEIGHT_LIST_NAME = "Weighted Equipment";
    public static final String CONFIG_RACES_EQUIPMENT_WEIGHT_LIST_COMMENT = "List of equipment entries and their weight values.";

    public static final String CONFIG_RACES_HUMAN = CONFIG_RACES + "." + TrinketsRegistryNames.ModRaces.HUMAN;
    public static final String CONFIG_RACES_HUMAN_NAME = "Human";
    public static final String CONFIG_RACES_HUMAN_COMMENT = "";
    public static final String CONFIG_RACES_ELF = CONFIG_RACES + "." + TrinketsRegistryNames.ModRaces.ELF;
    public static final String CONFIG_RACES_ELF_NAME = "Elf";
    public static final String CONFIG_RACES_ELF_COMMENT = "";
    public static final String CONFIG_RACES_DWARF = CONFIG_RACES + "." + TrinketsRegistryNames.ModRaces.DWARF;
    public static final String CONFIG_RACES_DWARF_NAME = "Dwarf";
    public static final String CONFIG_RACES_DWARF_COMMENT = "";
    public static final String CONFIG_RACES_FAIRY = CONFIG_RACES + "." + TrinketsRegistryNames.ModRaces.FAIRY;
    public static final String CONFIG_RACES_FAIRY_NAME = "Fairy";
    public static final String CONFIG_RACES_FAIRY_COMMENT = "";

    public static final String CONFIG_RACES_GOBLIN = CONFIG_RACES + "." + TrinketsRegistryNames.ModRaces.GOBLIN;
    public static final String CONFIG_RACES_GOBLIN_NAME = "Goblin";
    public static final String CONFIG_RACES_GOBLIN_COMMENT = "";
    public static final String CONFIG_RACES_GOBLIN_RESISTANCE = CONFIG_RACES_GOBLIN + ".resistance";
    public static final String CONFIG_RACES_GOBLIN_RESISTANCE_NAME = "Natural Resistance";
    public static final String CONFIG_RACES_GOBLIN_RESISTANCE_COMMENT = "Should Goblins be naturally resistant to explosives and Fire Damage";
    public static final String CONFIG_RACES_GOBLIN_CREEPERS_FRIENDLY = CONFIG_RACES_GOBLIN + ".creeper.friendly";
    public static final String CONFIG_RACES_GOBLIN_CREEPERS_FRIENDLY_NAME = "Friendly Creepers";
    public static final String CONFIG_RACES_GOBLIN_CREEPERS_FRIENDLY_COMMENT = "Make Creepers ignore Goblins.";
    public static final String CONFIG_RACES_GOBLIN_CREEPERS_EXPLODE = CONFIG_RACES_GOBLIN + ".creeper.explode";
    public static final String CONFIG_RACES_GOBLIN_CREEPERS_EXPLODE_NAME = "Creepers Instantly Explode";
    public static final String CONFIG_RACES_GOBLIN_CREEPERS_EXPLODE_COMMENT = "Make Creepers explode immediately when hit by a Goblin.";

    public static final String CONFIG_RACES_SLIME = CONFIG_RACES + "." + TrinketsRegistryNames.ModRaces.SLIME;
    public static final String CONFIG_RACES_SLIME_NAME = "Slime";
    public static final String CONFIG_RACES_SLIME_COMMENT = "";
    public static final String CONFIG_RACES_SLIME_HEALTH_SIZE = CONFIG_RACES_SLIME + ".size.health";
    public static final String CONFIG_RACES_SLIME_HEALTH_SIZE_NAME = "Scale Size With Health";
    public static final String CONFIG_RACES_SLIME_HEALTH_SIZE_COMMENT = "Scale the Slime's configured size from 25% at 10% health or lower to 100% at full health.";


    public static final String CONFIG_RACES_FAELIS = CONFIG_RACES + "." + TrinketsRegistryNames.ModRaces.FAELIS;
    public static final String CONFIG_RACES_FAELIS_NAME = "Faelis";
    public static final String CONFIG_RACES_FAELIS_COMMENT = "";

    public static final String CONFIG_RACES_FAELIS_MILK = CONFIG_RACES_FAELIS + ".milk";
    public static final String CONFIG_RACES_FAELIS_MILK_NAME = "?";
    public static final String CONFIG_RACES_FAELIS_MILK_COMMENT = "";
    public static final String CONFIG_RACES_FAELIS_MILK_BUFF = CONFIG_RACES_FAELIS_MILK + ".buff";
    public static final String CONFIG_RACES_FAELIS_MILK_BUFF_NAME = "Milk Bonus";
    public static final String CONFIG_RACES_FAELIS_MILK_BUFF_COMMENT = "Grant Faelis bonuses when drinking milk.";
    public static final String CONFIG_RACES_FAELIS_MILK_BUFF_LIST = CONFIG_RACES_FAELIS_MILK_BUFF + ".list";
    public static final String CONFIG_RACES_FAELIS_MILK_BUFF_LIST_NAME = "Milk Effects";
    public static final String CONFIG_RACES_FAELIS_MILK_BUFF_LIST_COMMENT = "Potion effects granted when drinking milk.";
    public static final String CONFIG_RACES_FAELIS_MILK_DURATION = CONFIG_RACES_FAELIS_MILK_BUFF_LIST + ".duration";
    public static final String CONFIG_RACES_FAELIS_MILK_DURATION_NAME = "Milk Bonus Duration";
    public static final String CONFIG_RACES_FAELIS_MILK_DURATION_COMMENT = "Duration of milk bonuses, in ticks. 20 ticks is one second at normal game speed.";
    public static final String CONFIG_RACES_FAELIS_MILK_LIST = CONFIG_RACES_FAELIS_MILK + ".list";
    public static final String CONFIG_RACES_FAELIS_MILK_LIST_NAME = "Milk";
    public static final String CONFIG_RACES_FAELIS_MILK_LIST_COMMENT = "Milk item JSON: item, optional metadata, amplifier and duration in ticks. Omitted metadata matches all; omitted duration uses Milk Bonus Duration. Example: {\"item\":\"minecraft:milk_bucket\",\"amplifier\":0,\"duration\":600}.";

    public static final String CONFIG_RACES_FAELIS_HEAVY = CONFIG_RACES_FAELIS + ".heavy";
    public static final String CONFIG_RACES_FAELIS_HEAVY_NAME = "Heavy";
    public static final String CONFIG_RACES_FAELIS_HEAVY_COMMENT = "Apply a movement penalty for heavy equipment.";
    public static final String CONFIG_RACES_FAELIS_HEAVY_LIST = CONFIG_RACES_FAELIS_HEAVY + ".list";
    public static final String CONFIG_RACES_FAELIS_HEAVY_LIST_NAME = "Heavy Equipment";
    public static final String CONFIG_RACES_FAELIS_HEAVY_LIST_COMMENT = "Equipment entries and their weight values.";
    public static final String CONFIG_RACES_FAELIS_HEAVY_INVIGORATED = CONFIG_RACES_FAELIS_HEAVY + ".invigorated";
    public static final String CONFIG_RACES_FAELIS_HEAVY_INVIGORATED_NAME = "Milk removes Heavy Penalty";
    public static final String CONFIG_RACES_FAELIS_HEAVY_INVIGORATED_COMMENT = "Temporarily remove equipment-weight penalties after drinking milk.";

    public static final String CONFIG_RACES_FAELIS_BARE_HAND = CONFIG_RACES_FAELIS + ".barehand";
    public static final String CONFIG_RACES_FAELIS_BARE_HAND_NAME = "Bare Handed Combat";
    public static final String CONFIG_RACES_FAELIS_BARE_HAND_COMMENT = "";
    public static final String CONFIG_RACES_FAELIS_BARE_HAND_BONUS = CONFIG_RACES_FAELIS_BARE_HAND + ".bonus";
    public static final String CONFIG_RACES_FAELIS_BARE_HAND_BONUS_NAME = "Bare Handed Bonus";
    public static final String CONFIG_RACES_FAELIS_BARE_HAND_BONUS_COMMENT = "";
    public static final String CONFIG_RACES_FAELIS_BARE_HAND_LIST = CONFIG_RACES_FAELIS_BARE_HAND + ".list";
    public static final String CONFIG_RACES_FAELIS_BARE_HAND_LIST_NAME = "Bare handed equipment";
    public static final String CONFIG_RACES_FAELIS_BARE_HAND_LIST_COMMENT = "";

    public static final String CONFIG_RACES_TITAN = CONFIG_RACES + "." + TrinketsRegistryNames.ModRaces.TITAN;
    public static final String CONFIG_RACES_TITAN_NAME = "Titan";
    public static final String CONFIG_RACES_TITAN_COMMENT = "";
    public static final String CONFIG_RACES_DRAGON = CONFIG_RACES + "." + TrinketsRegistryNames.ModRaces.DRAGON;
    public static final String CONFIG_RACES_DRAGON_NAME = "Dragon";
    public static final String CONFIG_RACES_DRAGON_COMMENT = "";
    public static final String CONFIG_RACES_TAURUS = CONFIG_RACES + "." + TrinketsRegistryNames.ModRaces.TAURUS;
    public static final String CONFIG_RACES_TAURUS_NAME = "Taurus";
    public static final String CONFIG_RACES_TAURUS_COMMENT = "";

    // Shared race and item rule lists
    public static final String CONFIG_DAMAGE_TYPES = CONFIG + ".damagetypes";
    public static final String CONFIG_DAMAGE_TYPES_NAME = "Damage Types";
    public static final String CONFIG_DAMAGE_TYPES_COMMENT = "Incoming-damage rules in JSON. Entries select attacks and conditions, then apply the specified damage effect. See docs/damage-rule-syntax.md for fields and examples.";

    public static final String CONFIG_EFFECTS = CONFIG + ".effects";
    public static final String CONFIG_EFFECTS_NAME = "Potion Effects";
    public static final String CONFIG_EFFECTS_COMMENT = "Potion effects and actions in JSON. A single potion uses {\"id\":\"minecraft:regeneration\",\"duration\":200,\"amplifier\":0}. Duration is in ticks (20 ticks is one second); amplifier 0 is level I. Race/item effect lists wrap potion entries in a potions array and can also contain actions. Conditions control when entries apply. Action intervalTicks omitted or 0 runs when conditions become true; a positive value repeats at that interval. Optional mana settings charge for actions or for preventing them. See docs/shared-rule-conditions.md for formats and limits.";

    public static final String CONFIG_RESISTANCES = CONFIG + ".resistances";
    public static final String CONFIG_RESISTANCES_NAME = "Potion Resistances";
    public static final String CONFIG_RESISTANCES_COMMENT = "Potion effects to block or remove while this race or item is active. A potion ID matches that effect; JSON can limit levels and add conditions. Example: {\"potion\":{\"id\":\"minecraft:poison\",\"maxAmplifier\":0}} matches Poison I. Optional tags match Potion Labels; resistance conditions use the receiver's unconditional resistance attributes.";

    public static final String CONFIG_ATTRIBUTES = CONFIG + ".attributes";
    public static final String CONFIG_ATTRIBUTES_NAME = "Attributes";
    public static final String CONFIG_ATTRIBUTES_COMMENT = "Attribute modifiers in JSON. Example: {\"attribute\":\"generic.attackDamage\",\"amount\":0.05,\"operation\":2}. Operation 0 adds an amount, 1 adds a fraction of the base after flat modifiers, and 2 multiplies by 1 + amount. Matching entries stack. Optional conditions.entity can filter by gender (Normal, Male or Female). Use saved:true to save the modifier to entity NBT; the default is false. See docs/shared-rule-conditions.md for conditions.";

    /**
     * xat.config.magic
     */
    // Mana, HUD and Wizardry mana integration
    public static final String CONFIG_MAGIC = CONFIG + ".magic";
    public static final String CONFIG_MAGIC_NAME = "Magic";
    public static final String CONFIG_MAGIC_COMMENT = "";
    public static final String CONFIG_MAGIC_ENABLED = CONFIG_MAGIC + ".enabled";
    public static final String CONFIG_MAGIC_ENABLED_NAME = "Magic System Enabled";
    public static final String CONFIG_MAGIC_ENABLED_COMMENT = "Require mana for item and race abilities.";
    public static final String CONFIG_MAGIC_DEFAULT_MAX_MANA = CONFIG_MAGIC + ".default_max_mp";
    public static final String CONFIG_MAGIC_DEFAULT_MAX_MANA_NAME = "Default Max MP";
    public static final String CONFIG_MAGIC_DEFAULT_MAX_MANA_COMMENT = "Base maximum MP before race, equipment and permanent bonuses. Applied when living entities join a server world. Changing this shifts every race's baseline. Requires world restart.";
    public static final String CONFIG_MAGIC_DEFAULT_AFFINITY = CONFIG_MAGIC + ".default_affinity";
    public static final String CONFIG_MAGIC_DEFAULT_AFFINITY_NAME = "Default Affinity";
    public static final String CONFIG_MAGIC_DEFAULT_AFFINITY_COMMENT = "Base Magic Affinity before modifiers. 1.0 gives normal mana costs. Applied when living entities join a server world. Changing this shifts every race's baseline. Requires world restart.";
    public static final String CONFIG_MAGIC_HUD = CONFIG_MAGIC + ".hud";
    public static final String CONFIG_MAGIC_HUD_NAME = "Mana Hud";
    public static final String CONFIG_MAGIC_HUD_COMMENT = "";
    public static final String CONFIG_MAGIC_HUD_ENABLED = CONFIG_MAGIC_HUD + ".enabled";
    public static final String CONFIG_MAGIC_HUD_ENABLED_NAME = "Show Mana Bar";
    public static final String CONFIG_MAGIC_HUD_ENABLED_COMMENT = "Disable to hide the Mana Bar";
    public static final String CONFIG_MAGIC_HUD_ENABLED_ALWAYS = CONFIG_MAGIC_HUD_ENABLED + ".always";
    public static final String CONFIG_MAGIC_HUD_ENABLED_ALWAYS_NAME = "Show Always";
    public static final String CONFIG_MAGIC_HUD_ENABLED_ALWAYS_COMMENT = "Show the Mana Bar even when full";
    public static final String CONFIG_MAGIC_HUD_TEXT = CONFIG_MAGIC_HUD + ".text";
    public static final String CONFIG_MAGIC_HUD_TEXT_NAME = "Show Values";
    public static final String CONFIG_MAGIC_HUD_TEXT_COMMENT = "Should the Mana Bar show values";
    public static final String CONFIG_MAGIC_HUD_PRE = CONFIG_MAGIC_HUD + ".pre";
    public static final String CONFIG_MAGIC_HUD_PRE_NAME = "Render in Pre-Event";
    public static final String CONFIG_MAGIC_HUD_PRE_COMMENT = "Draw the mana bar behind the hotbar instead of in front of it.";
    public static final String CONFIG_MAGIC_HUD_TEXTURE = CONFIG_MAGIC_HUD + ".texture";
    public static final String CONFIG_MAGIC_HUD_TEXTURE_NAME = "Mana Bar Texture";
    public static final String CONFIG_MAGIC_HUD_TEXTURE_COMMENT = "Texture used for the mana bar.";
    public static final String CONFIG_MAGIC_HUD_POSITION_MODE = CONFIG_MAGIC_HUD + ".position.mode";
    public static final String CONFIG_MAGIC_HUD_POSITION_MODE_NAME = "Use Pixel Position";
    public static final String CONFIG_MAGIC_HUD_POSITION_MODE_COMMENT = "Use fixed pixel X/Y coordinates instead of percentage-based screen position";
    public static final String CONFIG_MAGIC_HUD_POSITION_PIXELS_X = CONFIG_MAGIC_HUD + ".position.x";
    public static final String CONFIG_MAGIC_HUD_POSITION_PIXELS_X_NAME = "X Position (Pixels)";
    public static final String CONFIG_MAGIC_HUD_POSITION_PIXELS_X_COMMENT = "Absolute X position in scaled-screen pixels";
    public static final String CONFIG_MAGIC_HUD_POSITION_PIXELS_Y = CONFIG_MAGIC_HUD + ".position.y";
    public static final String CONFIG_MAGIC_HUD_POSITION_PIXELS_Y_NAME = "Y Position (Pixels)";
    public static final String CONFIG_MAGIC_HUD_POSITION_PIXELS_Y_COMMENT = "Absolute Y position in scaled-screen pixels";

    public static final String CONFIG_MAGIC_COST = CONFIG_MAGIC + ".cost";
    public static final String CONFIG_MAGIC_COST_NAME = "Mana Cost";
    public static final String CONFIG_MAGIC_COST_COMMENT = "";
    public static final String CONFIG_MAGIC_COST_HURT = CONFIG_MAGIC_COST + ".hurt";
    public static final String CONFIG_MAGIC_COST_HURT_NAME = "Mana Cost on Hurt";
    public static final String CONFIG_MAGIC_COST_HURT_COMMENT = "Mana cost when this ability reacts to incoming damage.";
    public static final String CONFIG_MAGIC_COST_AFFINITY = CONFIG_MAGIC_COST + ".affinity";
    public static final String CONFIG_MAGIC_COST_AFFINITY_NAME = "Affected by Magic Affinity";
    public static final String CONFIG_MAGIC_COST_AFFINITY_COMMENT = "Apply Magic Affinity to this ability's mana cost. Disable to pay the configured base cost without affinity scaling.";
    public static final String CONFIG_MAGIC_COST_MIN = CONFIG_MAGIC_COST + ".min";
    public static final String CONFIG_MAGIC_COST_MIN_NAME = "Mana Cost Min";
    public static final String CONFIG_MAGIC_COST_MIN_COMMENT = "";
    public static final String CONFIG_MAGIC_COST_MAX = CONFIG_MAGIC_COST + ".max";
    public static final String CONFIG_MAGIC_COST_MAX_NAME = "Mana Cost Max";
    public static final String CONFIG_MAGIC_COST_MAX_COMMENT = "";
    public static final String CONFIG_MAGIC_AFFINITY = CONFIG_MAGIC + ".affinity";
    public static final String CONFIG_MAGIC_AFFINITY_NAME = "Magic Affinity";
    public static final String CONFIG_MAGIC_AFFINITY_COMMENT = "";
    public static final String CONFIG_MAGIC_BONUS = CONFIG_MAGIC + ".bonus";
    public static final String CONFIG_MAGIC_BONUS_NAME = "Default Bonus";
    public static final String CONFIG_MAGIC_BONUS_COMMENT = "Permanent mana gained per bonus point from sources such as Mana Crystals and Moon Rose meditation.";
    public static final String CONFIG_MAGIC_BONUS_MAX = CONFIG_MAGIC_BONUS + ".cap";
    public static final String CONFIG_MAGIC_BONUS_MAX_NAME = "Max Bonuses";
    public static final String CONFIG_MAGIC_BONUS_MAX_COMMENT = "Maximum bonus mana gained from consumables and meditation.";

    public static final String CONFIG_MAGIC_MAX = CONFIG_MAGIC + ".cap";
    public static final String CONFIG_MAGIC_MAX_NAME = "Cap Mana";
    public static final String CONFIG_MAGIC_MAX_COMMENT = "Limit maximum mana before affinity bonuses are applied.";
    public static final String CONFIG_MAGIC_MAX_AMOUNT = CONFIG_MAGIC_MAX + ".amount";
    public static final String CONFIG_MAGIC_MAX_AMOUNT_NAME = "Max Mana";
    public static final String CONFIG_MAGIC_MAX_AMOUNT_COMMENT = "Maximum mana the player can have before affinity bonuses are applied";
    public static final String CONFIG_MAGIC_MAX_AFFINITY = CONFIG_MAGIC_MAX + ".affinity";
    public static final String CONFIG_MAGIC_MAX_AFFINITY_NAME = "Cap Affinity";
    public static final String CONFIG_MAGIC_MAX_AFFINITY_COMMENT = "Cap Mana Affinity, bonuses are normally applied on top of Maximum Mana";

    public static final String CONFIG_MAGIC_REGEN = CONFIG_MAGIC + ".regen";
    public static final String CONFIG_MAGIC_REGEN_NAME = "Mana Regeneration";
    public static final String CONFIG_MAGIC_REGEN_COMMENT = "";
    public static final String CONFIG_MAGIC_REGEN_FREQUENCY = CONFIG_MAGIC_REGEN + ".frequency";
    public static final String CONFIG_MAGIC_REGEN_FREQUENCY_NAME = "Default Regeneration Frequency";
    public static final String CONFIG_MAGIC_REGEN_FREQUENCY_COMMENT = "Ticks between mana regeneration updates. 20 ticks is one second at normal game speed.";
    public static final String CONFIG_MAGIC_REGEN_TIMEOUT = CONFIG_MAGIC_REGEN + ".timeout";
    public static final String CONFIG_MAGIC_REGEN_TIMEOUT_NAME = "Default Regeneration Timeout";
    public static final String CONFIG_MAGIC_REGEN_TIMEOUT_COMMENT = "Ticks to wait after spending mana before regeneration resumes. 20 ticks is one second at normal game speed.";

    public static final String CONFIG_WIZARDRY_PLAYER_MANA = CONFIG_MAGIC + ".compat.ebwizardry.player_mana";
    public static final String CONFIG_WIZARDRY_PLAYER_MANA_NAME = "Cast Spells with Player Mana";
    public static final String CONFIG_WIZARDRY_PLAYER_MANA_COMMENT = "Pay wand spell costs with T&B player mana instead of wand charge. Affinity adjusts the cost. Enabled by default. Requires global Wizardry compatibility and the Electroblob's Wizardry Mixin hooks on both client and server, followed by restart. When active, wand recharging is skipped; otherwise normal wand charge is used.";

    public static final String CONFIG_WIZARDRY_RECHARGE_ENABLED = CONFIG_MAGIC + ".compat.ebwizardry.recharge.enabled";
    public static final String CONFIG_WIZARDRY_RECHARGE_ENABLED_NAME = "Recharge Wands from Player Mana";
    public static final String CONFIG_WIZARDRY_RECHARGE_ENABLED_COMMENT = "Automatically transfer T&B player mana into an idle held wand. Enabled by default; no Mixins required. Main hand takes priority. In Survival, 1 MP restores 1 wand mana without affinity adjustments. Skipped while the wand casts directly from player mana. Requires global Wizardry compatibility.";
    public static final String CONFIG_WIZARDRY_RECHARGE_AMOUNT = CONFIG_MAGIC + ".compat.ebwizardry.recharge.amount";
    public static final String CONFIG_WIZARDRY_RECHARGE_AMOUNT_NAME = "MP Transferred Per Recharge";
    public static final String CONFIG_WIZARDRY_RECHARGE_AMOUNT_COMMENT = "Maximum player MP transferred into one held wand each recharge. In Survival, 1 MP restores 1 wand mana. Limited by available MP and empty wand capacity. Default: 1.";
    public static final String CONFIG_WIZARDRY_RECHARGE_TICKS = CONFIG_MAGIC + ".compat.ebwizardry.recharge.ticks";
    public static final String CONFIG_WIZARDRY_RECHARGE_TICKS_NAME = "Time Between Recharges (Ticks)";
    public static final String CONFIG_WIZARDRY_RECHARGE_TICKS_COMMENT = "Time between wand recharge attempts. 20 ticks is one second at normal server speed. This is separate from player MP regeneration. Default: 20 ticks.";

    public static final String CONFIG_MAGIC_ITEMS = CONFIG_MAGIC + ".items";
    public static final String CONFIG_MAGIC_ITEMS_NAME = "Magic Items";
    public static final String CONFIG_MAGIC_ITEMS_COMMENT = "";

    public static final String CONFIG_MAGIC_ITEMS_RECOVERY = CONFIG_MAGIC_ITEMS + ".recovery";
    public static final String CONFIG_MAGIC_ITEMS_RECOVERY_NAME = "Recovery Items";
    public static final String CONFIG_MAGIC_ITEMS_RECOVERY_COMMENT = "Items that restore mana, in JSON. Example: {\"item\":\"minecraft:golden_apple\",\"metadata\":0,\"amount\":20}. Omit metadata or use * to match all metadata values. Add percent:true to restore a percentage instead of a fixed amount. Exact metadata matches take priority over wildcard metadata, followed by wildcard item IDs.";

    public static final String CONFIG_MAGIC_ITEMS_CRYSTAL = CONFIG_MAGIC_ITEMS + ".crystal";
    public static final String CONFIG_MAGIC_ITEMS_CRYSTAL_NAME = "Mana Crystal";
    public static final String CONFIG_MAGIC_ITEMS_CRYSTAL_COMMENT = "";
    public static final String CONFIG_MAGIC_ITEMS_CRYSTAL_EXPLODE = CONFIG_MAGIC_ITEMS_CRYSTAL + ".explode";
    public static final String CONFIG_MAGIC_ITEMS_CRYSTAL_EXPLODE_NAME = "Explosive Crystals";
    public static final String CONFIG_MAGIC_ITEMS_CRYSTAL_EXPLODE_COMMENT = "Allow Mana Crystals to explode when smashed.";
    public static final String CONFIG_MAGIC_ITEMS_REAGENT = CONFIG_MAGIC_ITEMS + ".reagent";
    public static final String CONFIG_MAGIC_ITEMS_REAGENT_NAME = "Mana Reagent";
    public static final String CONFIG_MAGIC_ITEMS_REAGENT_COMMENT = "";
    public static final String CONFIG_MAGIC_ITEMS_REAGENT_HARMFUL = CONFIG_MAGIC_ITEMS_REAGENT + ".harmful";
    public static final String CONFIG_MAGIC_ITEMS_REAGENT_HARMFUL_NAME = "Harmful consumption";
    public static final String CONFIG_MAGIC_ITEMS_REAGENT_HARMFUL_COMMENT = "Allow Mana Reagent to cause negative effects when consumed.";

    /**
     * xat.config.blocks
     */
    // Blocks
    public static final String CONFIG_BLOCKS = CONFIG + ".blocks";
    public static final String CONFIG_BLOCKS_NAME = "Blocks";
    public static final String CONFIG_BLOCKS_COMMENT = "";

    public static final String CONFIG_BLOCKS_MOON_ROSE = CONFIG_BLOCKS + "." + TrinketsRegistryNames.ModBlocks.MOON_ROSE;
    public static final String CONFIG_BLOCKS_MOON_ROSE_NAME = "Moon Rose";
    public static final String CONFIG_BLOCKS_MOON_ROSE_COMMENT = "";
    public static final String CONFIG_BLOCKS_MOON_ROSE_ESSENCE = CONFIG_BLOCKS_MOON_ROSE + ".essence";
    public static final String CONFIG_BLOCKS_MOON_ROSE_ESSENCE_NAME = "Magic Essence";
    public static final String CONFIG_BLOCKS_MOON_ROSE_ESSENCE_COMMENT = "Amount of magical essence stored by a Moon Rose.";
    public static final String CONFIG_BLOCKS_MOON_ROSE_ESSENCE_COOLDOWN = CONFIG_BLOCKS_MOON_ROSE_ESSENCE + ".cooldown";
    public static final String CONFIG_BLOCKS_MOON_ROSE_ESSENCE_COOLDOWN_NAME = "Absorption Cooldown";
    public static final String CONFIG_BLOCKS_MOON_ROSE_ESSENCE_COOLDOWN_COMMENT = "Ticks of meditation needed to absorb magical essence from a Moon Rose. 20 ticks is one second at normal game speed.";
    public static final String CONFIG_BLOCKS_TEDDY_BEAR = CONFIG_BLOCKS + "." + TrinketsRegistryNames.ModBlocks.TEDDY_BEAR;
    public static final String CONFIG_BLOCKS_TEDDY_BEAR_NAME = "Teddy Bear";
    public static final String CONFIG_BLOCKS_TEDDY_BEAR_COMMENT = "";

    /**
     * xat.config.items
     */
    // Accessories and transformation items
    public static final String CONFIG_ITEMS = CONFIG + ".items";
    public static final String CONFIG_ITEMS_NAME = "Items";
    public static final String CONFIG_ITEMS_COMMENT = "";

    public static final String CONFIG_ITEMS_ELEMENTS_TOOLTIP = CONFIG_ITEMS + ".tooltip.elements";
    public static final String CONFIG_ITEMS_ELEMENTS_TOOLTIP_NAME = "Element Tooltips";
    public static final String CONFIG_ITEMS_ELEMENTS_TOOLTIP_COMMENT = "";

    public static final String CONFIG_ITEMS_ARCING_ORB = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.ARCING_ORB;
    public static final String CONFIG_ITEMS_ARCING_ORB_COMMENT = "";
    public static final String CONFIG_ITEMS_ARCING_ORB_NAME = "Arcing Orb";
    public static final String CONFIG_ITEMS_DRAGONS_EYE = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.DRAGONS_EYE;
    public static final String CONFIG_ITEMS_DRAGONS_EYE_COMMENT = "";
    public static final String CONFIG_ITEMS_DRAGONS_EYE_NAME = "Dragons Eye";
    public static final String CONFIG_ITEMS_ENDER_CROWN = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.ENDER_TIARA;
    public static final String CONFIG_ITEMS_ENDER_CROWN_COMMENT = "";
    public static final String CONFIG_ITEMS_ENDER_CROWN_NAME = "Ender Queens Crown";
    public static final String CONFIG_ITEMS_FAELIS_CLAWS = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.FAELIS_CLAWS;
    public static final String CONFIG_ITEMS_FAELIS_CLAWS_COMMENT = "";
    public static final String CONFIG_ITEMS_FAELIS_CLAWS_NAME = "Faelis Claws";
    public static final String CONFIG_ITEMS_GLOW_RING = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.GLOW_RING;
    public static final String CONFIG_ITEMS_GLOW_RING_COMMENT = "";
    public static final String CONFIG_ITEMS_GLOW_RING_NAME = "Ring of Enchanted Eyes";
    public static final String CONFIG_ITEMS_INERTIA_STONE = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.GREATER_INERTIA_STONE;
    public static final String CONFIG_ITEMS_INERTIA_STONE_COMMENT = "";
    public static final String CONFIG_ITEMS_INERTIA_STONE_NAME = "Stone of Greater Inertia";
    public static final String CONFIG_ITEMS_NULL_STONE = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.INERTIA_NULL_STONE;
    public static final String CONFIG_ITEMS_NULL_STONE_COMMENT = "";
    public static final String CONFIG_ITEMS_NULL_STONE_NAME = "Stone of Inertia Null";
    public static final String CONFIG_ITEMS_POISON_STONE = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.POISON_STONE;
    public static final String CONFIG_ITEMS_POISON_STONE_COMMENT = "";
    public static final String CONFIG_ITEMS_POISON_STONE_NAME = "Poison Stone";
    public static final String CONFIG_ITEMS_POLARIZED_STONE = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.POLARIZED_STONE;
    public static final String CONFIG_ITEMS_POLARIZED_STONE_COMMENT = "";
    public static final String CONFIG_ITEMS_POLARIZED_STONE_NAME = "Polarized Stone";
    public static final String CONFIG_ITEMS_SEA_STONE = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.SEA_STONE;
    public static final String CONFIG_ITEMS_SEA_STONE_COMMENT = "";
    public static final String CONFIG_ITEMS_SEA_STONE_NAME = "Stone of The Sea";
    public static final String CONFIG_ITEMS_SHIELD_OF_HONOR = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.HONOR_SHIELD;
    public static final String CONFIG_ITEMS_SHIELD_OF_HONOR_COMMENT = "";
    public static final String CONFIG_ITEMS_SHIELD_OF_HONOR_NAME = "Shield of Honor";
    public static final String CONFIG_ITEMS_TEDDY_BEAR = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.TEDDY_BEAR;
    public static final String CONFIG_ITEMS_TEDDY_BEAR_COMMENT = "";
    public static final String CONFIG_ITEMS_TEDDY_BEAR_NAME = "Teddy Bear";
    public static final String CONFIG_ITEMS_LINKING_LOCKET = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.LINKING_LOCKET;
    public static final String CONFIG_ITEMS_LINKING_LOCKET_COMMENT = "";
    public static final String CONFIG_ITEMS_LINKING_LOCKET_NAME = "Linking Locket";
    public static final String CONFIG_ITEMS_WEIGHTLESS_STONE = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.WEIGHTLESS_STONE;
    public static final String CONFIG_ITEMS_WEIGHTLESS_STONE_COMMENT = "";
    public static final String CONFIG_ITEMS_WEIGHTLESS_STONE_NAME = "Stone of Weightlessness";
    public static final String CONFIG_ITEMS_WITHER_RING = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.WITHER_RING;
    public static final String CONFIG_ITEMS_WITHER_RING_COMMENT = "";
    public static final String CONFIG_ITEMS_WITHER_RING_NAME = "Wither Ring";

    public static final String CONFIG_ITEMS_TRANSFORMATION = CONFIG_ITEMS + ".transformation";
    public static final String CONFIG_ITEMS_TRANSFORMATION_NAME = "Transformation Items";
    public static final String CONFIG_ITEMS_TRANSFORMATION_COMMENT = "";

    public static final String CONFIG_ITEMS_RING_DRAGON = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.RING_DRAGON;
    public static final String CONFIG_ITEMS_RING_DRAGON_COMMENT = "";
    public static final String CONFIG_ITEMS_RING_DRAGON_NAME = "Dragon Ring";
    public static final String CONFIG_ITEMS_RING_DWARF = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.RING_DWARF;
    public static final String CONFIG_ITEMS_RING_DWARF_COMMENT = "";
    public static final String CONFIG_ITEMS_RING_DWARF_NAME = "Dwarf Ring";
    public static final String CONFIG_ITEMS_RING_ELF = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.RING_ELF;
    public static final String CONFIG_ITEMS_RING_ELF_COMMENT = "";
    public static final String CONFIG_ITEMS_RING_ELF_NAME = "Elf Ring";
    public static final String CONFIG_ITEMS_RING_FAELIS = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.RING_FAELIS;
    public static final String CONFIG_ITEMS_RING_FAELIS_COMMENT = "";
    public static final String CONFIG_ITEMS_RING_FAELIS_NAME = "Faelis Ring";
    public static final String CONFIG_ITEMS_RING_FAIRY = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.RING_FAIRY;
    public static final String CONFIG_ITEMS_RING_FAIRY_COMMENT = "";
    public static final String CONFIG_ITEMS_RING_FAIRY_NAME = "Fairy Ring";
    public static final String CONFIG_ITEMS_RING_GOBLIN = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.RING_GOBLIN;
    public static final String CONFIG_ITEMS_RING_GOBLIN_COMMENT = "";
    public static final String CONFIG_ITEMS_RING_GOBLIN_NAME = "Goblin Ring";
    public static final String CONFIG_ITEMS_RING_SLIME = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.RING_SLIME;
    public static final String CONFIG_ITEMS_RING_SLIME_COMMENT = "";
    public static final String CONFIG_ITEMS_RING_SLIME_NAME = "Slime Ring";
    public static final String CONFIG_ITEMS_RING_SUCCUBUS = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.RING_SUCCUBUS;
    public static final String CONFIG_ITEMS_RING_SUCCUBUS_COMMENT = "";
    public static final String CONFIG_ITEMS_RING_SUCCUBUS_NAME = "Succubus Ring";
    public static final String CONFIG_ITEMS_RING_TAURUS = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.RING_TAURUS;
    public static final String CONFIG_ITEMS_RING_TAURUS_COMMENT = "";
    public static final String CONFIG_ITEMS_RING_TAURUS_NAME = "Taurus Ring";
    public static final String CONFIG_ITEMS_RING_TITAN = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.RING_TITAN;
    public static final String CONFIG_ITEMS_RING_TITAN_COMMENT = "";
    public static final String CONFIG_ITEMS_RING_TITAN_NAME = "Titan Ring";

    public static final String CONFIG_ITEMS_COSMETIC = CONFIG_ITEMS + "." + TrinketsRegistryNames.ModItems.COSMETIC;
    public static final String CONFIG_ITEMS_COSMETIC_NAME = "Cosmetic Item";
    public static final String CONFIG_ITEMS_COSMETIC_COMMENT = "";
    /**
     * xat.config.items.registry
     */
    public static final String CONFIG_ITEMS_REGISTRY = CONFIG_ITEMS + ".registry";

    /**
     * xat.config.food
     */
    // Magical food
    public static final String CONFIG_FOOD = CONFIG_ITEMS + ".food";
    public static final String CONFIG_FOOD_NAME = "Magical Foods";
    public static final String CONFIG_FOOD_COMMENT = "";
    public static final String CONFIG_FOOD_TRANSFORMATION = CONFIG_FOOD + ".transformation";
    public static final String CONFIG_FOOD_TRANSFORMATION_NAME = "Food Transformations";
    public static final String CONFIG_FOOD_TRANSFORMATION_COMMENT = "Allow magical foods to transform the eater into their associated race.";
    public static final String CONFIG_FOOD_TRANSFORMATION_KEEP = CONFIG_FOOD_TRANSFORMATION + ".keep";
    public static final String CONFIG_FOOD_TRANSFORMATION_KEEP_NAME = "Keep Transformations";
    public static final String CONFIG_FOOD_TRANSFORMATION_KEEP_COMMENT = "Keep food-granted race transformations after death.";

    /**
     * xat.config.food.registry
     */
    public static final String CONFIG_FOOD_REGISTRY = CONFIG_FOOD + ".registry";
    public static final String CONFIG_FOOD_REGISTRY_NAME = "Magical Food Registry";
    public static final String CONFIG_FOOD_REGISTRY_COMMENT = "";

    public static final String CONFIG_FOOD_REGISTRY_ENABLED = CONFIG_FOOD_REGISTRY + ".enabled";
    public static final String CONFIG_FOOD_REGISTRY_ENABLED_NAME = "Enable Magical Foods";
    public static final String CONFIG_FOOD_REGISTRY_ENABLED_COMMENT = "Register the mod's magical food items. Requires a game restart.";

    /**
     * xat.config.potions
     */
    // Potions and brewing
    public static final String CONFIG_POTIONS = CONFIG + ".potions";
    public static final String CONFIG_POTIONS_NAME = "Potion Configuration";
    public static final String CONFIG_POTIONS_COMMENT = "";
    public static final String CONFIG_POTIONS_DURATION = CONFIG_POTIONS + ".duration";
    public static final String CONFIG_POTIONS_DURATION_NAME = "Duration";
    public static final String CONFIG_POTIONS_DURATION_COMMENT = "Effect duration in ticks. 20 ticks is one second at normal game speed.";
    public static final String CONFIG_POTIONS_TICKS = CONFIG_POTIONS + ".ticks";
    public static final String CONFIG_POTIONS_TICKS_NAME = "Ticks";
    public static final String CONFIG_POTIONS_TICKS_COMMENT = "";
    public static final String CONFIG_POTIONS_CATALYST = CONFIG_POTIONS + ".catalyst";
    public static final String CONFIG_POTIONS_CATALYST_NAME = "Catalyst";
    public static final String CONFIG_POTIONS_CATALYST_COMMENT = "Brewing catalyst item JSON, for example {\"item\":\"minecraft:golden_apple\",\"metadata\":0}. Omitted metadata matches all.";
    public static final String CONFIG_POTIONS_AMPLIFIER = CONFIG_POTIONS + ".amplifier";
    public static final String CONFIG_POTIONS_AMPLIFIER_NAME = "Amplifier";
    public static final String CONFIG_POTIONS_AMPLIFIER_COMMENT = "";
    public static final String CONFIG_POTIONS_SURVIVAL_WATER = CONFIG_POTIONS + ".water";
    public static final String CONFIG_POTIONS_SURVIVAL_WATER_NAME = "Potions give water";
    public static final String CONFIG_POTIONS_SURVIVAL_WATER_COMMENT = "Allow potions to restore thirst when a supported survival mod is installed.";

    public static final String CONFIG_POTIONS_RECOVERY_COMMENT = "";
    public static final String CONFIG_POTIONS_SPARKLING = CONFIG_POTIONS + ".sparkling";
    public static final String CONFIG_POTIONS_SPARKLING_NAME = "Sparkling Potion";
    public static final String CONFIG_POTIONS_GLITTERING = CONFIG_POTIONS + ".glittering";
    public static final String CONFIG_POTIONS_GLITTERING_NAME = "Glittering Potion";
    public static final String CONFIG_POTIONS_GLOWING = CONFIG_POTIONS + ".glowing";
    public static final String CONFIG_POTIONS_GLOWING_NAME = "Glowing Potion";
    public static final String CONFIG_POTIONS_HEALTH_RECOVERY = CONFIG_POTIONS + ".health_recovery";
    public static final String CONFIG_POTIONS_HEALTH_RECOVERY_NAME = "Health Recovery";
    public static final String CONFIG_POTIONS_HEALTH_RECOVERY_COMMENT = "Health restored as a percentage of maximum health. Set to 0 to disable health recovery.";
    public static final String CONFIG_POTIONS_MANA_RECOVERY = CONFIG_POTIONS + ".mana_recovery";
    public static final String CONFIG_POTIONS_MANA_RECOVERY_NAME = "Mana Recovery";
    public static final String CONFIG_POTIONS_MANA_RECOVERY_COMMENT = "Mana restored as a percentage of maximum mana. Set to 0 to disable mana recovery.";

    public static final String CONFIG_POTIONS_RESISTANCE = CONFIG_POTIONS + ".resistance";
    public static final String CONFIG_POTIONS_RESISTANCE_ICE = CONFIG_POTIONS_RESISTANCE + ".ice";
    public static final String CONFIG_POTIONS_RESISTANCE_ICE_NAME = "Ice Resistance Potion";
    public static final String CONFIG_POTIONS_RESISTANCE_ICE_COMMENT = "";
    public static final String CONFIG_POTIONS_RESISTANCE_LIGHTNING = CONFIG_POTIONS_RESISTANCE + ".lightning";
    public static final String CONFIG_POTIONS_RESISTANCE_LIGHTNING_NAME = "Lightning Resistance Potion";
    public static final String CONFIG_POTIONS_RESISTANCE_LIGHTNING_COMMENT = "";

    public static final String CONFIG_POTIONS_RACE = CONFIG_POTIONS + ".race";
    public static final String CONFIG_POTIONS_RACE_DRAGON = CONFIG_POTIONS_RACE + "." + TrinketsRegistryNames.ModRaces.DRAGON;
    public static final String CONFIG_POTIONS_RACE_DRAGON_NAME = "Potion of Dragons";
    public static final String CONFIG_POTIONS_RACE_DRAGON_COMMENT = "";
    public static final String CONFIG_POTIONS_RACE_DRAGON_FIRE = CONFIG_POTIONS_RACE + "." + TrinketsRegistryNames.ModRaces.DRAGON + "." + TrinketsRegistryNames.ModElements.FIRE;
    public static final String CONFIG_POTIONS_RACE_DRAGON_FIRE_NAME = "Potion of Fire Dragons";
    public static final String CONFIG_POTIONS_RACE_DRAGON_FIRE_COMMENT = "";
    public static final String CONFIG_POTIONS_RACE_DRAGON_ICE = CONFIG_POTIONS_RACE + "." + TrinketsRegistryNames.ModRaces.DRAGON + "." + TrinketsRegistryNames.ModElements.ICE;
    public static final String CONFIG_POTIONS_RACE_DRAGON_ICE_NAME = "Potion of Ice Dragons";
    public static final String CONFIG_POTIONS_RACE_DRAGON_ICE_COMMENT = "";
    public static final String CONFIG_POTIONS_RACE_DRAGON_LIGHTNING = CONFIG_POTIONS_RACE + "." + TrinketsRegistryNames.ModRaces.DRAGON + "." + TrinketsRegistryNames.ModElements.LIGHTNING;
    public static final String CONFIG_POTIONS_RACE_DRAGON_LIGHTNING_NAME = "Potion of Lightning Dragons";
    public static final String CONFIG_POTIONS_RACE_DRAGON_LIGHTNING_COMMENT = "";
    public static final String CONFIG_POTIONS_RACE_DWARF = CONFIG_POTIONS_RACE + "." + TrinketsRegistryNames.ModRaces.DWARF;
    public static final String CONFIG_POTIONS_RACE_DWARF_NAME = "Potion of Dwarves";
    public static final String CONFIG_POTIONS_RACE_DWARF_COMMENT = "";
    public static final String CONFIG_POTIONS_RACE_ELF = CONFIG_POTIONS_RACE + "." + TrinketsRegistryNames.ModRaces.ELF;
    public static final String CONFIG_POTIONS_RACE_ELF_NAME = "Potion of Elves";
    public static final String CONFIG_POTIONS_RACE_ELF_COMMENT = "";
    public static final String CONFIG_POTIONS_RACE_FAELIS = CONFIG_POTIONS_RACE + "." + TrinketsRegistryNames.ModRaces.FAELIS;
    public static final String CONFIG_POTIONS_RACE_FAELIS_NAME = "Potion of Faelis";
    public static final String CONFIG_POTIONS_RACE_FAELIS_COMMENT = "";
    public static final String CONFIG_POTIONS_RACE_FAIRY = CONFIG_POTIONS_RACE + "." + TrinketsRegistryNames.ModRaces.FAIRY;
    public static final String CONFIG_POTIONS_RACE_FAIRY_NAME = "Potion of Fairies";
    public static final String CONFIG_POTIONS_RACE_FAIRY_COMMENT = "";
    public static final String CONFIG_POTIONS_RACE_GOBLIN = CONFIG_POTIONS_RACE + "." + TrinketsRegistryNames.ModRaces.GOBLIN;
    public static final String CONFIG_POTIONS_RACE_GOBLIN_NAME = "Potion of Goblins";
    public static final String CONFIG_POTIONS_RACE_GOBLIN_COMMENT = "";
    public static final String CONFIG_POTIONS_RACE_HUMAN = CONFIG_POTIONS_RACE + "." + TrinketsRegistryNames.ModRaces.HUMAN;
    public static final String CONFIG_POTIONS_RACE_HUMAN_NAME = "Potion of Normie";
    public static final String CONFIG_POTIONS_RACE_HUMAN_COMMENT = "";
    public static final String CONFIG_POTIONS_RACE_TAURUS = CONFIG_POTIONS_RACE + "." + TrinketsRegistryNames.ModRaces.TAURUS;
    public static final String CONFIG_POTIONS_RACE_TAURUS_NAME = "Potion of Taurus";
    public static final String CONFIG_POTIONS_RACE_TAURUS_COMMENT = "";
    public static final String CONFIG_POTIONS_RACE_SLIME = CONFIG_POTIONS_RACE + "." + TrinketsRegistryNames.ModRaces.SLIME;
    public static final String CONFIG_POTIONS_RACE_SLIME_NAME = "Potion of Slimes";
    public static final String CONFIG_POTIONS_RACE_SLIME_COMMENT = "";
    public static final String CONFIG_POTIONS_RACE_TITAN = CONFIG_POTIONS_RACE + "." + TrinketsRegistryNames.ModRaces.TITAN;
    public static final String CONFIG_POTIONS_RACE_TITAN_NAME = "Potion of Titans";
    public static final String CONFIG_POTIONS_RACE_TITAN_COMMENT = "";
    /**
     * xat.config.potions.registry
     */
    public static final String CONFIG_POTIONS_REGISTRY = CONFIG_POTIONS + ".registry";
    public static final String CONFIG_POTIONS_REGISTRY_NAME = "Potions Registry";
    public static final String CONFIG_POTIONS_REGISTRY_COMMENT = "Register resistance and race transformation potions. Sparkling, Glittering, and Glowing remain registered.";
    public static final String CONFIG_POTIONS_RACE_REGISTRY = CONFIG_POTIONS_RACE + ".enabled";
    public static final String CONFIG_POTIONS_RACE_REGISTRY_NAME = "Race Potions Registry";
    public static final String CONFIG_POTIONS_RACE_REGISTRY_COMMENT = "Register race transformation potions. Base and resistance potions are unaffected. Requires restart.";

    /**
     * xat.config.misc
     */
    // General compatibility and miscellaneous settings
    public static final String CONFIG_MISC = CONFIG + ".misc";
    public static final String CONFIG_MISC_NAME = "Misc Settings";
    public static final String CONFIG_MISC_COMMENT = "";
    public static final String CONFIG_MISC_SWIMMING = CONFIG_MISC + ".swimming";
    public static final String CONFIG_MISC_SWIMMING_NAME = "Swimming";
    public static final String CONFIG_MISC_SWIMMING_COMMENT = "Enable Trinkets sprint-swimming, including the swimming pose, size, buoyancy, and movement. Disable when another mod owns swimming.";

    public static final String CONFIG_FIRE_TIERS = CONFIG + ".firetiers";
    public static final String CONFIG_FIRE_TIERS_NAME = "Fire Resistance Tiers";
    public static final String CONFIG_FIRE_TIERS_COMMENT = "";
    public static final String CONFIG_ARTEMIS_LIB = CONFIG + ".artemislib";
    public static final String CONFIG_ARTEMIS_LIB_NAME = "Artemis Lib";
    public static final String CONFIG_ARTEMIS_LIB_COMMENT = "";
    public static final String CONFIG_FIRST_AID = CONFIG + ".firstaid";
    public static final String CONFIG_FIRST_AID_NAME = "First Aid";
    public static final String CONFIG_FIRST_AID_COMMENT = "";
    public static final String CONFIG_ELENAI_DODGE = CONFIG + ".elenaidodge";
    public static final String CONFIG_ELENAI_DODGE_NAME = "Elenai Dodge";
    public static final String CONFIG_ELENAI_DODGE_COMMENT = "";
    public static final String CONFIG_TOUGH_AS_NAILS = CONFIG + ".toughasnails";
    public static final String CONFIG_TOUGH_AS_NAILS_NAME = "Tough as Nails";
    public static final String CONFIG_TOUGH_AS_NAILS_COMMENT = "";
    public static final String CONFIG_SIMPLE_DIIFFICULTY = CONFIG + ".simpledifficulty";
    public static final String CONFIG_SIMPLE_DIIFFICULTY_NAME = "Simple Difficulty";
    public static final String CONFIG_SIMPLE_DIIFFICULTY_COMMENT = "";
    public static final String CONFIG_ENHANCED_VISUALS = CONFIG + ".enhancedvisuals";
    public static final String CONFIG_ENHANCED_VISUALS_NAME = "Enhanced Visuals";
    public static final String CONFIG_ENHANCED_VISUALS_COMMENT = "";
    public static final String CONFIG_BETTER_DIVING = CONFIG + ".betterdiving";
    public static final String CONFIG_BETTER_DIVING_NAME = "Better Diving";
    public static final String CONFIG_BETTER_DIVING_COMMENT = "Disable Trinkets swimming mechanics while Better Diving owns player swimming.";
    public static final String CONFIG_AQUA_ACROBATICS = CONFIG_COMPAT + ".aqua_acrobatics";
    public static final String CONFIG_AQUA_ACROBATICS_NAME = "Aqua Acrobatics Compatibility";
    public static final String CONFIG_AQUA_ACROBATICS_COMMENT = "Let Aqua Acrobatics control player movement and temporary player dimensions.";
    public static final String CONFIG_DISTINCT_DAMAGE_DESCRIPTIONS = CONFIG_COMPAT + ".distinct_damage_descriptions";
    public static final String CONFIG_DISTINCT_DAMAGE_DESCRIPTIONS_NAME = "Distinct Damage Descriptions Compatibility";
    public static final String CONFIG_DISTINCT_DAMAGE_DESCRIPTIONS_COMMENT = "Enable compatibility with Distinct Damage Descriptions when the mod is installed.";
    public static final String CONFIG_MO_BENDS = CONFIG + ".mobends";
    public static final String CONFIG_MO_BENDS_NAME = "Mo Bends";
    public static final String CONFIG_MO_BENDS_COMMENT = "";
    public static final String CONFIG_IDO_SWIMMING = CONFIG_COMPAT + ".ido_swimming";
    public static final String CONFIG_IDO_SWIMMING_NAME = "Ido Swimming Compatibility";
    public static final String CONFIG_IDO_SWIMMING_COMMENT = "Let Ido control player swimming and temporary swimming dimensions.";
    public static final String CONFIG_TROPICRAFT_SWIMMING = CONFIG_COMPAT + ".tropicraft_swimming";
    public static final String CONFIG_TROPICRAFT_SWIMMING_NAME = "Tropicraft Swimming Compatibility";
    public static final String CONFIG_TROPICRAFT_SWIMMING_COMMENT = "Let Tropicraft control player swimming and temporary swimming dimensions.";
    /**
     * xat.config.debug
     */
    public static final String CONFIG_MISC_DEPTH = "xat.config.misc.depth";
    public static final String CONFIG_MISC_DEPTH_NAME = "Depth Strider Stacks";
    public static final String CONFIG_MISC_DEPTH_COMMENT = "Allow unrestricted stacking of Depth Strider with accessory swim-speed bonuses. When disabled, Depth Strider counts toward the accessory's stacking budget.";

    public static final String CONFIG_MISC_UNDERWATER_STRIDER = "xat.config.misc.sme.underwaterstrider";
    public static final String CONFIG_MISC_UNDERWATER_STRIDER_NAME = "Underwater Strider Stacks";
    public static final String CONFIG_MISC_UNDERWATER_STRIDER_COMMENT = "Allow Underwater Strider to stack freely with accessory swim-speed bonuses. When disabled and the enchantment is equipped, reduce or skip our positive bonus if existing swimming boosts are already high.";

    public static final String CONFIG_MISC_REACH = "xat.config.misc.interaction.fix";
    public static final String CONFIG_MISC_REACH_NAME = "Reach Interaction Fix";
    public static final String CONFIG_MISC_REACH_COMMENT = "Fix interactions when the player's reach is increased.";

    public static final String CONFIG_MISC_VIP = "xat.config.misc.vip";
    public static final String CONFIG_MISC_VIP_NAME = "VIP";
    public static final String CONFIG_MISC_VIP_COMMENT = "Load the VIP list during startup. Disable if the list is unreachable and delays launching the game.";

    public static final String CONFIG_MISC_BLESSINGS = "xat.config.misc.blessings";
    public static final String CONFIG_MISC_BLESSINGS_NAME = "Blessings";
    public static final String CONFIG_MISC_BLESSINGS_COMMENT = "Add any entry to disable the hidden feature.";

    // Diagnostics
    public static final String CONFIG_DEBUG = CONFIG + ".debug";
    public static final String CONFIG_DEBUG_NAME = "Debug";
    public static final String CONFIG_DEBUG_COMMENT = "";

    public static final String CONFIG_DEBUG_LOGGING = CONFIG_DEBUG + ".logging";
    public static final String CONFIG_DEBUG_LOGGING_NAME = "Debug Logging";
    public static final String CONFIG_DEBUG_LOGGING_COMMENT = "Optional diagnostic messages in latest.log. OFF disables them; INFO, WARN and ERROR select only that severity; ALL enables all three.\n" + "Local to this game or server process, not synchronized to other machines. Ordinary warnings and errors are unaffected.\n" + "May produce many messages at instrumented points. Turn OFF after testing.";

    // Baubles, content-mod and survival compatibility
    public static final String CONFIG_BAUBLES = CONFIG + ".baubles";
    public static final String CONFIG_BAUBLES_NAME = "Baubles";
    public static final String CONFIG_BAUBLES_COMMENT = "If the mod Baubles is installed what bauble slot should it use\\n,Available Types:\\n,Trinket, Any, All\\n,Amulet, Necklace, Pendant\\n,Ring, Rings\\n,Belt\\n,Head, Hat\\n,Body, Chest\\n,Charm";

    public static final String CONFIG_ICE_AND_FIRE = CONFIG_COMPAT + ".iceandfire";
    public static final String CONFIG_ICE_AND_FIRE_NAME = "Ice and Fire";
    public static final String CONFIG_ICE_AND_FIRE_COMMENT = "Enable compatibility with Ice and Fire";

    public static final String CONFIG_ICE_AND_FIRE_STAGE = CONFIG_ICE_AND_FIRE + ".recipe.stage";
    public static final String CONFIG_ICE_AND_FIRE_STAGE_NAME = "Skull Stage";
    public static final String CONFIG_ICE_AND_FIRE_STAGE_COMMENT = "Dragon skull stage required by Dragon's Eye recipes when Ice and Fire is installed. Set to 0 to accept any stage.";

    public static final String CONFIG_DEFILED_LANDS = CONFIG_COMPAT + ".defiledlands";
    public static final String CONFIG_DEFILED_LANDS_NAME = "Defiled Lands";
    public static final String CONFIG_DEFILED_LANDS_COMMENT = "";

    public static final String CONFIG_LYCANITES_MOBS = CONFIG_COMPAT + ".lycanitesmobs";
    public static final String CONFIG_LYCANITES_MOBS_NAME = "Lycanites Mobs";
    public static final String CONFIG_LYCANITES_MOBS_COMMENT = "";

    public static final String CONFIG_SURVIVAL = CONFIG_COMPAT + ".survival";
    public static final String CONFIG_SURVIVAL_NAME = "Survival Mods";
    public static final String CONFIG_SURVIVAL_COMMENT = "Compatibility settings for supported survival mods, including Simple Difficulty and Tough As Nails.";
    public static final String CONFIG_SURVIVAL_HEAT = CONFIG_SURVIVAL + ".heat";
    public static final String CONFIG_SURVIVAL_HEAT_NAME = "Heat";
    public static final String CONFIG_SURVIVAL_HEAT_COMMENT = "";
    public static final String CONFIG_SURVIVAL_COLD = CONFIG_SURVIVAL + ".cold";
    public static final String CONFIG_SURVIVAL_COLD_NAME = "Cold";
    public static final String CONFIG_SURVIVAL_COLD_COMMENT = "";
    public static final String CONFIG_SURVIVAL_THIRST = CONFIG_SURVIVAL + ".thirst";
    public static final String CONFIG_SURVIVAL_THIRST_NAME = "Thirst";
    public static final String CONFIG_SURVIVAL_THIRST_COMMENT = "";
    public static final String CONFIG_SURVIVAL_PARASITES = CONFIG_SURVIVAL + ".parasites";
    public static final String CONFIG_SURVIVAL_PARASITES_NAME = "Parasites";
    public static final String CONFIG_SURVIVAL_PARASITES_COMMENT = "";
    public static final String CONFIG_SURVIVAL_THIRST_ABSORPTION = CONFIG_SURVIVAL_THIRST + ".absorption";
    public static final String CONFIG_SURVIVAL_THIRST_ABSORPTION_NAME = "Water Absorption";
    public static final String CONFIG_SURVIVAL_THIRST_ABSORPTION_COMMENT = "";

    // Distinct Damage Descriptions rules
    public static final String CONFIG_DDD = CONFIG + ".compat.ddd";
    public static final String CONFIG_DDD_NAME = "Distinct Damage Descriptions";
    public static final String CONFIG_DDD_COMMENT = "Configure damage types, resistances and immunities supplied to Distinct Damage Descriptions (DDD).";

    public static final String CONFIG_DDD_MELEE = CONFIG + ".compat.ddd.melee";
    public static final String CONFIG_DDD_MELEE_NAME = "Direct melee attacks only";
    public static final String CONFIG_DDD_MELEE_COMMENT = "Restrict outgoing damage contributions to direct melee attacks. Held weapons are allowed.";


    public static final String CONFIG_DDD_MODE = CONFIG + ".compat.ddd.mode";
    public static final String CONFIG_DDD_MODE_NAME = "Attack operation";
    public static final String CONFIG_DDD_MODE_COMMENT = "ADD adds the listed damage to the hit. REPLACE uses the listed damage instead.";

    public static final String CONFIG_DDD_BASIC = CONFIG + ".compat.ddd.basic";
    public static final String CONFIG_DDD_BASIC_NAME = "Basic attacks only";
    public static final String CONFIG_DDD_BASIC_COMMENT = "Restrict outgoing damage contributions to direct melee attacks with both hands empty.";

    public static final String CONFIG_DDD_DAMAGE = CONFIG + ".compat.ddd.damage";
    public static final String CONFIG_DDD_DAMAGE_NAME = "Attack damage";
    public static final String CONFIG_DDD_DAMAGE_COMMENT = "Outgoing damage by DDD type. Percentages use the original hit amount; plain values are damage points.";

    public static final String CONFIG_DDD_RESISTANCES = CONFIG + ".compat.ddd.resistances";
    public static final String CONFIG_DDD_RESISTANCES_NAME = "Resistances";
    public static final String CONFIG_DDD_RESISTANCES_COMMENT = "Adds to existing DDD resistance. Entries use registered_type=value, where value is a percentage or fraction. Negative values add weakness.";

    public static final String CONFIG_DDD_IMMUNITIES = CONFIG + ".compat.ddd.immunities";
    public static final String CONFIG_DDD_IMMUNITIES_NAME = "Immunities";
    public static final String CONFIG_DDD_IMMUNITIES_COMMENT = "DDD immunity to the listed damage types, independent of numeric resistance.";


}
