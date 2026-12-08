package xzeroair.trinkets;

import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModClassLoader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.relauncher.IFMLCallHook;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.config.migration.ConfigMigrator;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

@IFMLLoadingPlugin.MCVersion("1.12.2")
public class XatMixinsPlugin implements IFMLLoadingPlugin, IFMLCallHook {

    private static final Logger LOGGER = LogManager.getLogger("XAT");
    private static final Map<String, String[]> MOD_MIXINS = new LinkedHashMap<>();
    private static boolean configurationsRegistered;
    private boolean mixinAvailable;

    public XatMixinsPlugin() {
        this.mixinAvailable = this.initializeMixinSupport();
    }

    private boolean initializeMixinSupport() {
        try {
            final Class<?> bootstrap = Class.forName("org.spongepowered.asm.launch.MixinBootstrap");
            final String version = (String) bootstrap.getField("VERSION").get(null);
            if (!this.isSupportedMixinVersion(version, 7)) {
                return false;
            }
            bootstrap.getMethod("init").invoke(null);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        } catch (Exception | LinkageError e) {
            LOGGER.error("Could not initialize optional Trinkets Mixin support.", e);
            return false;
        }
    }

    @Override
    public Void call() {
        if (!this.mixinAvailable || configurationsRegistered) {
            return null;
        }
        try {
            // Forge has finished discovering coremods before this setup hook runs.
            final Configuration config = new Configuration(new File(Launch.minecraftHome, "config/trinkets/Trinkets_And_Baubles.cfg"));
            config.load();
            final String category = "general.experimental mixins";
            final String comment = "Experimental Mixin option. Requires restart.";
            final String version = (String) Class.forName("org.spongepowered.asm.launch.MixinBootstrap")
                    .getField("VERSION")
                    .get(null);
            final boolean arrows = config.getBoolean(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_ARROW_ITEM_ACCESS_NAME, category, true, comment);
            final boolean dimensions = config.getBoolean(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_RACE_SCALED_PLAYER_DIMENSIONS_NAME, category, true, comment);
            final boolean shadows = config.getBoolean(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_RACE_SCALED_PLAYER_SHADOWS_NAME, category, true, comment);
            final boolean fireResistance = config.getBoolean(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_FIRE_RESISTANCE_NAME, category, true, comment);
            final boolean lycanitesSplitAttacks = config.getBoolean(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_LYCANITES_SPLIT_ATTACKS_NAME, category, true, comment);
            final boolean aquaAcrobatics = this.isSupportedMixinVersion(version, 8) && config.getBoolean(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_AQUA_ACROBATICS_PLAYER_SIZE_NAME, category, true, comment) && Launch.classLoader.getResource("com/fuzs/aquaacrobatics/entity/player/IPlayerResizeable.class") != null;
            final boolean wolfArmorAvailable = config.getBoolean(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_WOLF_ARMOR_HOOKS_NAME, category, true, comment) && Launch.classLoader.getResource("dev/satyrn/wolfarmor/api/entity/passive/IArmoredWolf.class") != null;
            final boolean wolfArmor = config.getBoolean(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_ALPHA_WOLF_ARMOR_NAME, category, true, comment) && wolfArmorAvailable;
            final boolean cameraDistance = config.getBoolean(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_CAMERA_DISTANCE_NAME, category, true, comment);
            final boolean cameraBobbing = config.getBoolean(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_CAMERA_BOBBING_NAME, category, true, comment);
            final boolean firstPersonCamera = config.getBoolean(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_FIRST_PERSON_CAMERA_NAME, category, true, comment);
            final boolean wizardryRequested = config.getBoolean(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_WIZARDRY_NAME, category, true, ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_WIZARDRY_COMMENT);
            if (config.hasChanged()) {
                // Keeps the version marker for the config migration, which runs later
                ConfigMigrator.setVersion(config, config.getLoadedConfigVersion());
                config.save();
            }
            final Method register = Class.forName("org.spongepowered.asm.mixin.Mixins")
                    .getMethod("addConfiguration", String.class);
            if (arrows) {
                register.invoke(null, "mixins.trinkets.arrows.json");
            }
            if (dimensions) {
                register.invoke(null, "mixins.trinkets.json");
            }
            if (shadows) {
                register.invoke(null, "mixins.trinkets.shadows.json");
            }
            if (fireResistance) {
                register.invoke(null, "mixins.trinkets.fire_resistance.json");
            }
            if (aquaAcrobatics) {
                register.invoke(null, "mixins.trinkets.aquaacrobatics.json");
            }
            if (lycanitesSplitAttacks) {
                MOD_MIXINS.put("mixins.trinkets.lycanites.json", new String[]{"com/lycanitesmobs/core/entity/BaseCreatureEntity.class"});
            }
            if (wolfArmorAvailable) {
                register.invoke(null, "mixins.trinkets.wolfarmor.json");
                MOD_MIXINS.put("mixins.trinkets.wolfarmor_bends.json", new String[]{
                        "goblinbob/mobends/core/client/model/ModelPart.class",
                        "dev/satyrn/wolfarmor/compatibility/mobends/mutators/ArmoredWolfMutator.class"
                });
            }
            if (wolfArmor) {
                MOD_MIXINS.put("mixins.trinkets.wolfarmor_rendering.json", new String[]{
                        "dev/satyrn/wolfarmor/client/renderer/entity/layer/LayerWolfArmor.class",
                        "dev/satyrn/wolfarmor/client/renderer/entity/layer/LayerWolfBackpack.class"
                });
            }
            if (wizardryRequested) {
                MOD_MIXINS.put("mixins.trinkets.wizardry.json", new String[]{"electroblob/wizardry/item/ItemWand.class"});
            }
            if (cameraDistance) {
                register.invoke(null, "mixins.trinkets.camera_distance.json");
            }
            if (cameraBobbing) {
                register.invoke(null, "mixins.trinkets.camera_bobbing.json");
            }
            if (firstPersonCamera) {
                register.invoke(null, "mixins.trinkets.first_person_camera.json");
            }
            configurationsRegistered = true;
            LOGGER.info("Registered early Trinkets Mixin configurations with Mixin {}; queued mod configurations: {}.", version, MOD_MIXINS.keySet());
        } catch (Exception | LinkageError e) {
            if (!MOD_MIXINS.isEmpty()) {
                MOD_MIXINS.clear();
            }
            LOGGER.error("Could not register optional Trinkets Mixin configurations.", e);
        }
        return null;
    }

    public static void initializeModMixins(ModClassLoader loader) {
        if (MOD_MIXINS.isEmpty()) {
            return;
        }
        try {
            // Discovery is complete. Expose active mod bytes without constructing their classes.
            final Set<File> sources = new HashSet<>(Arrays.asList(loader.getParentSources()));
            for (ModContainer mod : Loader.instance().getActiveModList()) {
                final File source = mod.getSource();
                if (source != null && source.exists() && sources.add(source)) {
                    loader.addFile(source);
                }
            }
            final List<String> configurations = new ArrayList<>();
            for (Map.Entry<String, String[]> entry : MOD_MIXINS.entrySet()) {
                boolean available = true;
                for (String resource : entry.getValue()) {
                    if (Launch.classLoader.getResource(resource) == null) {
                        available = false;
                        break;
                    }
                }
                LOGGER.info("Trinkets mod Mixin selection: config={}, targetsVisible={}.", entry.getKey(), available);
                if (available) {
                    configurations.add(entry.getKey());
                }
            }
            if (!configurations.isEmpty()) {
                prepareModMixins(configurations);
                LOGGER.info("Prepared Trinkets mod Mixin configurations: {}. Target application is reported separately by Mixin.", configurations);
            }
        } catch (Exception | LinkageError e) {
            LOGGER.error("Could not prepare optional Trinkets mod Mixins; those hooks are unavailable.", e);
        } finally {
            if (!MOD_MIXINS.isEmpty()) {
                MOD_MIXINS.clear();
            }
        }
    }

    private static void prepareModMixins(List<String> configurations) throws ReflectiveOperationException {
        final Class<?> environmentClass = Class.forName("org.spongepowered.asm.mixin.MixinEnvironment");
        final Object environment = environmentClass.getMethod("getCurrentEnvironment").invoke(null);
        final Object transformer = environmentClass.getMethod("getActiveTransformer").invoke(environment);
        Object processor = transformer;
        try {
            final Field field = transformer.getClass().getDeclaredField("processor");
            field.setAccessible(true);
            processor = field.get(transformer);
        } catch (NoSuchFieldException e) {
            // Mixin 0.7 keeps preparation on the transformer; 0.8 uses a processor.
        }
        final Method select = processor.getClass().getDeclaredMethod("selectConfigs", environmentClass);
        select.setAccessible(true);
        Method prepare;
        Object extensions = null;
        try {
            prepare = processor.getClass().getDeclaredMethod("prepareConfigs", environmentClass);
        } catch (NoSuchMethodException e) {
            // Newer Mixin 0.8 also takes the processor's existing extensions.
            final Field field = processor.getClass().getDeclaredField("extensions");
            field.setAccessible(true);
            extensions = field.get(processor);
            prepare = processor.getClass().getDeclaredMethod("prepareConfigs", environmentClass, field.getType());
        }
        prepare.setAccessible(true);
        final Method register = Class.forName("org.spongepowered.asm.mixin.Mixins")
                .getMethod("addConfiguration", String.class);
        // Resolve the supported preparation path before placing anything in Mixin's queue.
        for (String configuration : configurations) {
            register.invoke(null, configuration);
        }
        select.invoke(processor, environment);
        if (extensions == null) {
            prepare.invoke(processor, environment);
        } else {
            prepare.invoke(processor, environment, extensions);
        }
    }

    private boolean isSupportedMixinVersion(String version, int minimum) {
        if (version == null) {
            return false;
        }
        final String[] parts = version.split("\\.");
        if (parts.length < 2) {
            return false;
        }
        try {
            final int major = Integer.parseInt(parts[0]);
            final int minor = Integer.parseInt(parts[1]);
            return major == 0 && minor >= minimum && minor <= 8;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public String[] getASMTransformerClass() {
        return new String[0];
    }

    @Override
    public String getModContainerClass() {
        return MOD_MIXINS.isEmpty() ? null : "xzeroair.trinkets.XatMixinContainer";
    }

    @Override
    public String getSetupClass() {
        return this.mixinAvailable ? "xzeroair.trinkets.XatMixinsPlugin" : null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
