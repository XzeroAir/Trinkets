package xzeroair.trinkets.util.config.compat;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;

public class ConfigDDD {

    public enum AttackMode {
        ADD,
        REPLACE
    }

    public ConfigDDD() {
    }

    public ConfigDDD(AttackMode mode, boolean basicAttacks, String[] damage, String[] resistances, String[] immunities) {
        this.ATTACK_MODE = mode;
        this.BASIC_ATTACKS_ONLY = basicAttacks;
        this.ATTACK_DAMAGE = damage;
        this.RESISTANCES = resistances;
        this.IMMUNITIES = immunities;
    }

    @Config.Name(ConstantsConfigLang.CONFIG_DDD_MODE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DDD_MODE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DDD_MODE)
    public AttackMode ATTACK_MODE = AttackMode.ADD;

    @Config.Name(ConstantsConfigLang.CONFIG_DDD_MELEE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DDD_MELEE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DDD_MELEE)
    public boolean MELEE_ONLY = true;

    @Config.Name(ConstantsConfigLang.CONFIG_DDD_BASIC_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DDD_BASIC_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DDD_BASIC)
    public boolean BASIC_ATTACKS_ONLY = false;

    @Config.Name(ConstantsConfigLang.CONFIG_DDD_DAMAGE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DDD_DAMAGE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DDD_DAMAGE)
    public String[] ATTACK_DAMAGE = {};

    @Config.Name(ConstantsConfigLang.CONFIG_DDD_RESISTANCES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DDD_RESISTANCES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DDD_RESISTANCES)
    public String[] RESISTANCES = {};

    @Config.Name(ConstantsConfigLang.CONFIG_DDD_IMMUNITIES_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_DDD_IMMUNITIES_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_DDD_IMMUNITIES)
    public String[] IMMUNITIES = {};
}
