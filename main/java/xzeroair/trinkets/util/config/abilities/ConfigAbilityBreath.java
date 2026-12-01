package xzeroair.trinkets.util.config.abilities;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;

public class ConfigAbilityBreath {

    private final String LANG_PREFIX = ConstantsConfigLang.CONFIG_ABILITIES_BREATH;

    public ConfigAbilityBreath() {
        this(1F, 10F);
    }

    public ConfigAbilityBreath(int frequency) {
        this(1F, 10F, frequency);
    }

    public ConfigAbilityBreath(String... effects) {
        this(1F, 10F, effects);
    }

    public ConfigAbilityBreath(float breath_damage, float breath_cost, String... effects) {
        this(breath_damage, breath_cost, 3, effects);
    }

    public ConfigAbilityBreath(float breath_damage, float breath_cost, int frequency, String... effects) {
        this.DAMAGE = breath_damage;
        this.COST = breath_cost;
        if (effects == null) {
            effects = new String[0];
        }
        this.EFFECTS = effects;
        this.FREQUENCY = frequency;
    }

    @Config.RequiresWorldRestart
    @Config.Name("00. " + ConstantsConfigLang.REGISTRY_ENABLED_NAME)
    @Config.Comment(ConstantsConfigLang.REGISTRY_ENABLED_COMMENT)
    @Config.LangKey(ConstantsConfigLang.REGISTRY_ENABLED)
    public boolean ENABLED = true;

    @Config.Name("01. " + ConstantsConfigLang.CONFIG_ABILITIES_BREATH_TERRAIN_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_BREATH_TERRAIN_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_BREATH_TERRAIN)
    public boolean TERRAIN = true;

    @Config.Name("02. " + ConstantsConfigLang.CONFIG_DAMAGE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE)
    public float DAMAGE;

    @Config.Name("03. " + ConstantsConfigLang.CONFIG_MAGIC_COST_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_COST_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_COST)
    public float COST;

    @Config.Name("04. " + ConstantsConfigLang.CONFIG_FREQUENCY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_FREQUENCY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_FREQUENCY)
    @Config.RangeInt(min = 3)
    public int FREQUENCY;

    @Config.Name("05. " + ConstantsConfigLang.CONFIG_ABILITIES_BREATH_EFFECTS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_BREATH_EFFECTS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_BREATH_EFFECTS)
    public String[] EFFECTS;

    @Config.Name("06. " + ConstantsConfigLang.CONFIG_VOLUME_CONTROL_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_BREATH_SOUND_VOLUME_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_VOLUME_CONTROL)
    @Config.RangeDouble(min = 0, max = 1)
    public float SOUND_VOLUME = 0.5F;

    @Config.Name("07. " + ConstantsConfigLang.CONFIG_VOLUME_CONTROL_PITCH_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_BREATH_SOUND_PITCH_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_VOLUME_CONTROL_PITCH)
    @Config.RangeDouble(min = 0.1, max = 2)
    public float SOUND_PITCH = 0.4F;

    @Config.Name("08. " + ConstantsConfigLang.CONFIG_MAGIC_COST_AFFINITY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_MAGIC_COST_AFFINITY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_MAGIC_COST_AFFINITY)
    public boolean USE_AFFINITY = true;

}
