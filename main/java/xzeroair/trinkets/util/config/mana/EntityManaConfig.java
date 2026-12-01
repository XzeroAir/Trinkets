package xzeroair.trinkets.util.config.mana;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.config.compat.ConfigWizardryCompat;

public class EntityManaConfig {

    @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_ENABLED_COMMENT)
    @Config.Name(ConstantsConfigLang.CONFIG_MAGIC_ENABLED_NAME)
    @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_ENABLED)
    public boolean mana_enabled = true;

    @Config.Name(ConstantsConfigLang.CONFIG_MAGIC_REGEN_FREQUENCY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_REGEN_FREQUENCY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_REGEN_FREQUENCY)
    public int mana_update_ticks = 20;

    @Config.Name(ConstantsConfigLang.CONFIG_MAGIC_REGEN_TIMEOUT_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_REGEN_TIMEOUT_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_REGEN_TIMEOUT)
    public int mana_regen_timeout = 60;

    @Config.Name(ConstantsConfigLang.CONFIG_MAGIC_BONUS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_BONUS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_BONUS)
    @Config.RangeDouble(min = 0)
    public float bonus = 10;

    @Config.Name(ConstantsConfigLang.CONFIG_MAGIC_BONUS_MAX_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_BONUS_MAX_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_BONUS_MAX)
    @Config.RangeInt(min = 0)
    public int bonus_max = 90;

    @Config.Name(ConstantsConfigLang.CONFIG_MAGIC_ITEMS_RECOVERY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_ITEMS_RECOVERY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_ITEMS_RECOVERY)
    public String[] recovery = new String[]{
            "{\"item\":\"xat:dwarf_stout\",\"amount\":100,\"percent\":true}",
            "{\"item\":\"xat:elf_sap\",\"amount\":100,\"percent\":true}",
            "{\"item\":\"xat:faelis_food\",\"amount\":100,\"percent\":true}",
            "{\"item\":\"xat:fairy_dew\",\"amount\":100,\"percent\":true}",
            "{\"item\":\"xat:goblin_soup\",\"amount\":100,\"percent\":true}",
            "{\"item\":\"xat:titan_spirit\",\"amount\":100,\"percent\":true}",
            "{\"item\":\"xat:taurus_tea\",\"amount\":100,\"percent\":true}",
            "{\"item\":\"xat:dragon_gem\",\"amount\":100,\"percent\":true}",
            "{\"item\":\"xat:mana_crystal\",\"amount\":100,\"percent\":true}",
            "{\"item\":\"xat:mana_reagent\",\"amount\":100,\"percent\":true}",
            "{\"item\":\"xat:mana_candy\",\"amount\":50}",
            "{\"item\":\"minecraft:golden_apple\",\"metadata\":0,\"amount\":20}",
            "{\"item\":\"minecraft:golden_apple\",\"metadata\":1,\"amount\":50}",
            "{\"item\":\"simpledifficulty:juice\",\"metadata\":0,\"amount\":10,\"percent\":true}",
            "{\"item\":\"simpledifficulty:juice\",\"metadata\":5,\"amount\":50,\"percent\":true}",
            "{\"item\":\"botania:manacookie\",\"metadata\":0,\"amount\":10,\"percent\":true}",
            };

    @Config.Name(ConstantsConfigLang.CONFIG_MAGIC_ITEMS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_ITEMS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_ITEMS)
    public MagicItemsConfig MAGIC_ITEMS = new MagicItemsConfig();

    @Config.Name(ConstantsConfigLang.CONFIG_COMPAT_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_COMPAT_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_COMPAT)
    public Compatibility COMPATIBILITY = new Compatibility();

    @Config.Name(ConstantsConfigLang.CONFIG_MAGIC_DEFAULT_MAX_MANA_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_DEFAULT_MAX_MANA_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_DEFAULT_MAX_MANA)
    @Config.RangeDouble(min = 0, max = Float.MAX_VALUE)
    @Config.RequiresWorldRestart
    public float default_max_mana = 100F;

    @Config.Name(ConstantsConfigLang.CONFIG_MAGIC_DEFAULT_AFFINITY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_DEFAULT_AFFINITY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_DEFAULT_AFFINITY)
    @Config.RangeDouble(min = 0)
    @Config.RequiresWorldRestart
    public double default_affinity = 1D;

    public static class Compatibility {

        @Config.Name(ConstantsConfigLang.CONFIG_ELECTROBLOBS_WIZARDRY_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ELECTROBLOBS_WIZARDRY_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ELECTROBLOBS_WIZARDRY)
        public ConfigWizardryCompat WIZARDRY = new ConfigWizardryCompat();
    }

    public class MagicItemsConfig {

        @Config.Name(ConstantsConfigLang.CONFIG_MAGIC_ITEMS_CRYSTAL_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_ITEMS_CRYSTAL_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_ITEMS_CRYSTAL)
        public ManaCrystalConfig MAGIC_CRYSTAL = new ManaCrystalConfig();

        public class ManaCrystalConfig {

            @Config.Name(ConstantsConfigLang.CONFIG_MAGIC_ITEMS_CRYSTAL_EXPLODE_NAME)
            @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_ITEMS_CRYSTAL_EXPLODE_COMMENT)
            @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_ITEMS_CRYSTAL_EXPLODE)
            public boolean crystalExplodes = false;

        }

        @Config.Name(ConstantsConfigLang.CONFIG_MAGIC_ITEMS_REAGENT_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_ITEMS_REAGENT_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_ITEMS_REAGENT)
        public ManaReagentConfig MAGIC_REAGENT = new ManaReagentConfig();

        public class ManaReagentConfig {

            @Config.Name(ConstantsConfigLang.CONFIG_MAGIC_ITEMS_REAGENT_HARMFUL_NAME)
            @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_ITEMS_REAGENT_HARMFUL_COMMENT)
            @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_ITEMS_REAGENT_HARMFUL)
            public boolean reagentHarmful = true;

        }

    }

}
