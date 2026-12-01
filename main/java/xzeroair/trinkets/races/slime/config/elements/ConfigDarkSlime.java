package xzeroair.trinkets.races.slime.config.elements;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityImmunityDark;
import xzeroair.trinkets.util.config.abilities.ConfigElementalProtection;
import xzeroair.trinkets.util.config.compat.ConfigDDD;
import xzeroair.trinkets.util.config.compat.ConfigSurvivalCompat;

public class ConfigDarkSlime {

    public ConfigDarkSlime() {
        this.ABILITIES.DARK_IMMUNITY.PROTECTION = new ConfigElementalProtection();
    }

    @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES)
    public ConfigAbilities ABILITIES = new ConfigAbilities();

    public class ConfigAbilities {

        @Config.Name(ConstantsConfigLang.CONFIG_ABILITIES_IMMUNITY_DARK_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ABILITIES_IMMUNITY_DARK_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ABILITIES_IMMUNITY_DARK)
        public ConfigAbilityImmunityDark DARK_IMMUNITY = new ConfigAbilityImmunityDark();
    }

    @Config.Name("01. " + ConstantsConfigLang.CONFIG_EFFECTS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_EFFECTS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_EFFECTS)
    public String[] EFFECTS_TO_ADD = {};

    @Config.Name("02. " + ConstantsConfigLang.CONFIG_RESISTANCES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RESISTANCES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RESISTANCES)
    public String[] EFFECTS_TO_REMOVE = {};

    @Config.Name("03. " + ConstantsConfigLang.CONFIG_DAMAGE_TYPES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DAMAGE_TYPES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DAMAGE_TYPES)
    public String[] DAMAGE_TYPES_TO_IGNORE = {
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Dark\"]}},\"effect\":{\"type\":\"heal\",\"percent\":100.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Light\"]}},\"effect\":{\"type\":\"weak\",\"percent\":100.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Magic\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Air\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Earth\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Fire\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Ice\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Lightning\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Poison\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Void\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Water\"]}},\"effect\":{\"type\":\"resist\",\"percent\":15.0}",
            "\"attack\":{\"damage\":\"*\",\"tags\":{\"all\":[\"Neutral\"]}},\"effect\":{\"type\":\"resist\",\"percent\":20.0}"
    };

    @Config.Name("90. " + ConstantsConfigLang.CONFIG_ATTRIBUTES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ATTRIBUTES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ATTRIBUTES)
    public String[] ATTRIBUTES = {
            "{\"attribute\":\"xat.entityMagic.affinity\",\"amount\":1.0,\"operation\":0}",
            "{\"attribute\":\"xat.entityMagic.maxMana\",\"amount\":0,\"operation\":0}",
            "{\"attribute\":\"generic.knockbackResistance\",\"amount\":0.2,\"operation\":1}"
    };

    @Config.Name(ConstantsConfigLang.CONFIG_COMPAT_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_COMPAT_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_COMPAT)
    public Compatibility COMPAT = new Compatibility();

    public class Compatibility {

        @Config.Name(ConstantsConfigLang.CONFIG_SURVIVAL_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_SURVIVAL_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_SURVIVAL)
        public ConfigSurvivalCompat SURVIVAL = new ConfigSurvivalCompat();
        @Config.Name(ConstantsConfigLang.CONFIG_DDD_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_DDD_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_DDD)
        public ConfigDDD DDD = new ConfigDDD(ConfigDDD.AttackMode.REPLACE, true, new String[]{}, new String[]{
                "ddd_necrotic=115%",
                "ddd_radiant=-85%",
                "ddd_acid=15%",
                "ddd_cold=30%",
                "ddd_fire=30%",
                "ddd_force=15%",
                "ddd_lightning=30%",
                "ddd_poison=30%",
                "ddd_psychic=15%",
                "ddd_thunder=15%",
                "ddd_bludgeoning=20%",
                "ddd_piercing=20%",
                "ddd_slashing=20%",
                "ddd_normal=20%"
        }, new String[]{});

    }
}
