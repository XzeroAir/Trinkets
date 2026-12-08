package xzeroair.trinkets.util.config.migration;

import java.util.Arrays;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.common.versioning.ArtifactVersion;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.config.ConfigFiles;

/**
 * Migrates the config files from older versions. Files of released versions up to 0.33.4 have no version, so
 * for those the steps check the content of the file themselves.
 */
public final class TrinketsConfigMigration {

    private static final String SERVER = "general.server settings";

    /**
     * The migration steps, oldest first. Each one runs on files older than its version.
     */
    private enum Step {
        TO_0_33("0.33", To0_33::migrate),
        TO_0_33_2("0.33.2", TrinketsConfigMigration::renameSkilledMiner),
        TO_0_34("0.34", To0_34::migrate);

        private final String version;
        private final Consumer<Configuration> migration;

        Step(String version, Consumer<Configuration> migration) {
            this.version = version;
            this.migration = migration;
        }
    }

    /** Version of the newest step, written into the config files */
    private static final String CONFIG_VERSION = Step.values()[Step.values().length - 1].version;

    private TrinketsConfigMigration() {
    }

    /**
     * Migrates all config files of the mod. Has to be called before Forge loads them, so from the constructor of the mod.
     */
    public static void migrateAll() {
        ConfigMigrator.migrateAnnotationConfig(Reference.configPath, CONFIG_VERSION, TrinketsConfigMigration::migrate);
        // The item and race files are created by the 0.34 step and have no migration steps yet, but get a version so later migrations know where they start from
        for (Class<?>[] files : new Class<?>[][]{ConfigFiles.getRaceFiles(), ConfigFiles.getItemFiles(), ConfigFiles.getTransformationFiles()}) {
            for (Class<?> file : files) {
                ConfigMigrator.setAnnotationConfigVersion(file.getAnnotation(Config.class).name(), Step.TO_0_34.version);
            }
        }
        To0_34.applyPending();
    }

    public static void migrate(Configuration config, @Nullable ArtifactVersion fileVersion) {
        for (Step step : Step.values()) {
            if (ConfigMigrator.isOlderThan(fileVersion, step.version)) {
                step.migration.accept(config);
            }
        }
    }

    private static void renameSkilledMiner(Configuration config) {
        final String skilledMiner = SERVER + ".race configuration.dwarf.abilities.skilled miner";
        moveOrRemove(config, skilledMiner, "01. Skilled Miner", skilledMiner, "01. Natural Fortune");
        moveOrRemove(config, skilledMiner, "02. Skilled Miner", skilledMiner, "02. Fortune Stacks");
    }

    /**
     * Moves the property, or removes it if the destination already exists
     */
    static void moveOrRemove(Configuration config, String srcCategory, String srcName, String dstCategory, String dstName) {
        if (config.hasKey(dstCategory, dstName)) {
            ConfigMigrator.removeProperty(config, srcCategory, srcName);
        } else {
            ConfigMigrator.moveProperty(config, srcCategory, srcName, dstCategory, dstName);
        }
    }

    static void move(Configuration config, String srcCategory, String srcName, String dstCategory, String dstName) {
        ConfigMigrator.moveProperty(config, srcCategory, srcName, dstCategory, dstName);
    }

    /**
     * Only moves the property if it was changed from its old default, so it gets the new default otherwise
     */
    static void moveIfChanged(Configuration config, String srcCategory, String srcName, String dstCategory, String dstName, String... oldDefault) {
        final Property property = ConfigMigrator.getProperty(config, srcCategory, srcName);
        if (property == null) {
            return;
        }
        final String[] values = property.isList() ? property.getStringList() : new String[]{property.getString()};
        if (Arrays.equals(values, oldDefault)) {
            ConfigMigrator.removeProperty(config, srcCategory, srcName);
        } else {
            move(config, srcCategory, srcName, dstCategory, dstName);
        }
    }

    /**
     * For a value that used to be turned off with a separate toggle and is now turned off with a special value
     */
    static void moveUnlessDisabled(Configuration config, String srcCategory, String toggleName, boolean toggleDefault, String srcName,
                                   String dstCategory, String dstName, Property.Type type, String disabledValue) {
        if (config.hasKey(srcCategory, toggleName) && !getBoolean(config, srcCategory, toggleName, toggleDefault)) {
            set(config, dstCategory, dstName, type, disabledValue);
        } else {
            move(config, srcCategory, srcName, dstCategory, dstName);
        }
    }

    static boolean getBoolean(Configuration config, String category, String name, boolean fallback) {
        return Boolean.parseBoolean(ConfigMigrator.getValue(config, category, name, String.valueOf(fallback)).trim());
    }

    /**
     * Adds the property unless it already exists
     */
    static void set(Configuration config, String category, String name, Property.Type type, String value) {
        if (!config.hasKey(category, name)) {
            config.getCategory(category).put(name, new Property(name, value, type));
        }
    }

    static void set(Configuration config, String category, String name, String[] values) {
        if (!config.hasKey(category, name)) {
            config.getCategory(category).put(name, new Property(name, values, Property.Type.STRING));
        }
    }
}
