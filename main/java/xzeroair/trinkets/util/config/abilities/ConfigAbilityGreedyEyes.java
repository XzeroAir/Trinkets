package xzeroair.trinkets.util.config.abilities;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.enums.ActivationMethod;
import xzeroair.trinkets.util.ConstantsConfigLang;

public class ConfigAbilityGreedyEyes {

    private final String LANG_PREFIX = ConstantsConfigLang.CONFIG_ABILITIES_GREEDY_EYES;
    private final String LANG_BLOCKS = ConstantsConfigLang.CONFIG_ABILITIES_GREEDY_EYES_BLOCKS;

    public ConfigAbilityGreedyEyes() {
        this(0F);
    }

    public ConfigAbilityGreedyEyes(float cost) {
        this.COST = cost;
    }

    @Config.Name(ConstantsConfigLang.CONFIG_CLIENT_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_CLIENT_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_CLIENT)
    public ClientConfig CLIENT = new ClientConfig();

    public class ClientConfig {

        @Config.Name("00. " + ConstantsConfigLang.CONFIG_ABILITIES_GREEDY_EYES_CLIENT_PARTICLES_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_GREEDY_EYES_CLIENT_PARTICLES_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_GREEDY_EYES_CLIENT_PARTICLES)
        @Config.RangeInt(min = 1)
        public int PARTICLES = 255;

        @Config.Name("01. " + ConstantsConfigLang.CONFIG_ABILITIES_GREEDY_EYES_CLIENT_GROWL_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_GREEDY_EYES_CLIENT_GROWL_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_GREEDY_EYES_CLIENT_GROWL)
        public ActivationMethod GROWL_ACTIVATION = ActivationMethod.SNEAK;

        @Config.Name("02. " + ConstantsConfigLang.CONFIG_VOLUME_CONTROL_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_VOLUME_CONTROL_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_VOLUME_CONTROL)
        @Config.RangeInt(min = 0, max = 300)
        public int VOLUME = 100;
    }

    @Config.RequiresWorldRestart
    @Config.Name("00. " + ConstantsConfigLang.REGISTRY_ENABLED_NAME)
    @Config.Comment(ConstantsConfigLang.REGISTRY_ENABLED_COMMENT)
    @Config.LangKey(ConstantsConfigLang.REGISTRY_ENABLED)
    public boolean ENABLED = true;

    @Config.Name("01. " + ConstantsConfigLang.CONFIG_MAGIC_COST_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_COST_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_COST)
    public float COST;

    @Config.Name("02. " + ConstantsConfigLang.CONFIG_ABILITIES_GREEDY_EYES_BLOCKS_CLOSEST_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_GREEDY_EYES_BLOCKS_CLOSEST_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_GREEDY_EYES_BLOCKS_CLOSEST)
    public boolean CLOSEST = true;

    @Config.Name("03. " + ConstantsConfigLang.CONFIG_FREQUENCY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_FREQUENCY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_FREQUENCY)
    @Config.RangeInt(min = 20, max = 360)
    public int FREQUENCY = 79;

    @Config.RequiresWorldRestart
    @Config.Name("04. " + ConstantsConfigLang.CONFIG_ABILITIES_GREEDY_EYES_BLOCKS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_GREEDY_EYES_BLOCKS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_GREEDY_EYES_BLOCKS)
    public String[] BLOCKS = new String[]{
            "{\"ore\":\"oreCoal\",\"color\":\"#464646\"}",
            "{\"ore\":\"oreIron\",\"color\":\"#FFCC99\"}",
            "{\"ore\":\"oreGold\",\"color\":\"#FFD700\"}",
            "{\"ore\":\"oreLapis\",\"color\":\"#26619C\"}",
            "{\"ore\":\"oreRedstone\",\"color\":\"#B02E26\"}",
            "{\"ore\":\"oreDiamond\",\"color\":\"#00E6FF\"}",
            "{\"ore\":\"oreEmerald\",\"color\":\"#00FF4D\"}",
            "{\"ore\":\"oreQuartz\",\"color\":\"#EBEBEB\"}",
            "{\"block\":\"minecraft:chest\",\"color\":\"#FFD700\"}",
            "{\"entity\":\"minecraft:chest_minecart\",\"color\":\"#FFD700\"}"
    };

    @Config.Name(ConstantsConfigLang.CONFIG_RANGE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RANGE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RANGE)
    public DetectionRange RANGE = new DetectionRange();

    @Config.Name("05. " + ConstantsConfigLang.CONFIG_MAGIC_COST_AFFINITY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_COST_AFFINITY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_COST_AFFINITY)
    public boolean USE_AFFINITY = true;

    public class DetectionRange {

        @Config.RequiresWorldRestart
        @Config.Name(ConstantsConfigLang.CONFIG_RANGE_VERTICAL_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_RANGE_VERTICAL_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_RANGE_VERTICAL)
        @Config.RangeInt(min = 0, max = 32)
        public int RANGE_VERTICAL = 6;

        @Config.RequiresWorldRestart
        @Config.Name(ConstantsConfigLang.CONFIG_RANGE_HORIZONTAL_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_RANGE_HORIZONTAL_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_RANGE_HORIZONTAL)
        @Config.RangeInt(min = 0, max = 32)
        public int RANGE_HORIZONTAL = 12;
    }
}
