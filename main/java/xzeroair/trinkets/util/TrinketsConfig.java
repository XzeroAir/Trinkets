package xzeroair.trinkets.util;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.Config.Type;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.common.config.Configuration;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.util.config.ClientConfig;
import xzeroair.trinkets.util.config.ClientConfigStore;
import xzeroair.trinkets.util.config.ExperimentalMixinConfig;
import xzeroair.trinkets.util.config.ServerConfig;
import xzeroair.trinkets.util.config.compat.CompatibilityConfigs;
import xzeroair.trinkets.util.helpers.DebugHelper;
import xzeroair.trinkets.util.helpers.NBTHelper;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

@Config(name = Reference.configPath, modid = Reference.MODID)
@Config.LangKey("xat.config.title")
public class TrinketsConfig {

    @Config.Name(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_CLIENT_SETTINGS)
    public static ClientConfig CLIENT = new ClientConfig();

    @Config.Name(ConstantsConfigLang.CONFIG_SERVER_SETTINGS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_SERVER_SETTINGS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_SERVER_SETTINGS)
    public static ServerConfig SERVER = new ServerConfig();

    @Config.Name(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EXPERIMENTAL_MIXINS)
    public static ExperimentalMixinConfig EXPERIMENTAL_MIXINS = new ExperimentalMixinConfig();

    @Config.Name(ConstantsConfigLang.CONFIG_COMPAT_SETTINGS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_COMPAT_SETTINGS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_COMPAT_SETTINGS)
    public static CompatibilityConfigs compat = new CompatibilityConfigs();

    public static ClientConfigStore getClientStore() {
        return ClientConfigStore.INSTANCE;
    }

    @Config.Ignore
    private static int configVersion = 0;

    private static void markConfigChanged() {
        configVersion++;
    }

    public static int getConfigVersion() {
        return configVersion;
    }

    @Nonnull
    public static NBTTagCompound writeConfigMap() {
        final NBTTagCompound tag = new NBTTagCompound();
        // Server decisions required by client UI, movement and casting.
        tag.setBoolean("TRINKET_CONTAINER", TrinketsConfig.SERVER.GUI.ENABLED);

        NBTTagCompound races = new NBTTagCompound();
        int index = 0;
        for (String race : TrinketsConfig.SERVER.RACES.BLACKLIST) {
            races.setString(index++ + "", race);
        }
        tag.setTag("RACE_BLACKLIST", races);
        NBTTagCompound elements = new NBTTagCompound();
        index = 0;
        for (String entry : TrinketsConfig.SERVER.RACES.ELEMENT_BLACKLIST) {
            elements.setString(index++ + "", entry);
        }
        tag.setTag("ELEMENT_SELECTION_BLACKLIST", elements);
        tag.setBoolean("COMPAT_IDO_SWIMMING", TrinketsConfig.compat.IDO_SWIMMING);
        tag.setBoolean("COMPAT_TROPICRAFT_SWIMMING", TrinketsConfig.compat.TROPICRAFT_SWIMMING);
        tag.setBoolean("COMPAT_AQUA_ACROBATICS", TrinketsConfig.compat.AQUA_ACROBATICS);
        tag.setBoolean("COMPAT_ELENAI1", Trinkets.MOD_COMPAT.ElenaiDodge1 && TrinketsConfig.compat.ELENAI_DODGE);
        tag.setBoolean("COMPAT_BD", Trinkets.MOD_COMPAT.BetterDiving && TrinketsConfig.compat.BETTER_DIVING);
        tag.setBoolean("WIZARDRY_PLAYER_MANA", Trinkets.MOD_COMPAT.Wizardry && TrinketsConfig.compat.WIZARDRY
                && TrinketsConfig.EXPERIMENTAL_MIXINS.WIZARDRY && TrinketsConfig.SERVER.MAGIC.COMPATIBILITY.WIZARDRY.PLAYER_MANA);
        tag.setBoolean("MISC_SWIMMING", TrinketsConfig.SERVER.MISC.SWIMMING);
        tag.setBoolean("MISC_REACH_FIX", TrinketsConfig.SERVER.MISC.REACH);
        return tag;
    }

    public static void readConfigMap(NBTTagCompound tag) {
        ClientConfigStore.INSTANCE.reset();
        if ((tag != null) && !tag.isEmpty()) {
            DebugHelper.info("[Sync/ConfigReceive] found nonempty server config");
            NBTHelper.hasBoolean(tag, "TRINKET_CONTAINER", (bool) -> ClientConfigStore.INSTANCE.TRINKET_CONTAINER_ENABLED = bool);
            NBTHelper.hasTag(tag, "RACE_BLACKLIST", (t) -> {
                List<String> list = new ArrayList<>();
                for (int i = 0; i < t.getSize(); i++) {
                    if (t.hasKey(i + "")) {
                        list.add(t.getString(i + ""));
                    }
                }
                ClientConfigStore.INSTANCE.RACE_SELECTION_BLACKLIST = list.toArray(new String[0]);
            });
            NBTHelper.hasTag(tag, "ELEMENT_SELECTION_BLACKLIST", (t) -> {
                List<String> list = new ArrayList<>();
                for (int i = 0; i < t.getSize(); i++) {
                    if (t.hasKey(i + "")) {
                        list.add(t.getString(i + ""));
                    }
                }
                ClientConfigStore.INSTANCE.ELEMENT_SELECTION_BLACKLIST = list.toArray(new String[0]);
            });
            NBTHelper.hasBoolean(tag, "COMPAT_IDO_SWIMMING", (bool) -> ClientConfigStore.INSTANCE.MOD_COMPAT_IDO_SWIMMING = bool);
            NBTHelper.hasBoolean(tag, "COMPAT_TROPICRAFT_SWIMMING", (bool) -> ClientConfigStore.INSTANCE.MOD_COMPAT_TROPICRAFT_SWIMMING = bool);
            NBTHelper.hasBoolean(tag, "COMPAT_AQUA_ACROBATICS", (bool) -> ClientConfigStore.INSTANCE.MOD_COMPAT_AQUA_ACROBATICS = bool);
            NBTHelper.hasBoolean(tag, "COMPAT_ELENAI1", (bool) -> ClientConfigStore.INSTANCE.MOD_COMPAT_ELENAI_DODGE = bool);
            NBTHelper.hasBoolean(tag, "COMPAT_BD", (bool) -> ClientConfigStore.INSTANCE.MOD_COMPAT_BETTER_DIVING = bool);
            NBTHelper.hasBoolean(tag, "WIZARDRY_PLAYER_MANA", (bool) -> ClientConfigStore.INSTANCE.WIZARDRY_PLAYER_MANA = bool);
            NBTHelper.hasBoolean(tag, "MISC_SWIMMING", (bool) -> ClientConfigStore.INSTANCE.SWIMMING = bool);
            NBTHelper.hasBoolean(tag, "MISC_REACH_FIX", (bool) -> ClientConfigStore.INSTANCE.REACH_FIX = bool);
        }
    }

    public static void Save() {
        ConfigManager.sync(Reference.MODID, Config.Type.INSTANCE);
        markConfigChanged();
    }

    public static void Load() {
        ConfigManager.load(Reference.MODID, Type.INSTANCE);
    }

    public static Configuration readConfig() {
        final Configuration cfg = Trinkets.config;
        return readConfig(cfg);
    }

    public static Configuration readConfig(Configuration cfg) {
        try {
            cfg.load();
        } catch (final Exception e1) {
            Trinkets.LOGGER.error("Trinkets & Baubles(xat) had a problem loading it's configuration");
        } finally {
            if (cfg.hasChanged()) {
                cfg.save();
            }
        }
        return cfg;
    }

}