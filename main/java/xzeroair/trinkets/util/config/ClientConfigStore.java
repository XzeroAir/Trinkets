package xzeroair.trinkets.util.config;

import xzeroair.trinkets.util.TrinketsConfig;

public class ClientConfigStore {

    public static final ClientConfigStore INSTANCE = new ClientConfigStore();

    /**
     * Trinket Container
     */
    public boolean TRINKET_CONTAINER_ENABLED = false;
    /**
     * Race Selection
     */
    public String[] RACE_SELECTION_BLACKLIST = new String[0];
    public String[] ELEMENT_SELECTION_BLACKLIST = new String[0];

    /**
     * Mod Compatibility.
     */
    public boolean MOD_COMPAT_BETTER_DIVING = false;
    public boolean MOD_COMPAT_ELENAI_DODGE = false;
    // Retained API fields below mirror local preferences, not server policy.
    public boolean MOD_COMPAT_ENHANCED_VISUALS = false;
    public boolean MOD_COMPAT_TOUGHASNAILS = false;
    public boolean MOD_COMPAT_SIMPLEDIFFICULTY = false;
    public boolean MOD_COMPAT_ICE_AND_FIRE = false;
    // Swimming ownership requires server agreement.
    public boolean MOD_COMPAT_IDO_SWIMMING = false;
    public boolean MOD_COMPAT_TROPICRAFT_SWIMMING = false;
    public boolean MOD_COMPAT_AQUA_ACROBATICS = false;
    // Local-only compatibility mirrors retained for API consumers.
    public boolean MOD_COMPAT_DISTINCT_DAMAGE_DESCRIPTIONS = false;
    public boolean MOD_COMPAT_WIZARDRY = false;
    // One effective server policy, separate from the synchronized mana balance.
    public boolean WIZARDRY_PLAYER_MANA = false;

    /**
     * MISC
     */
    public boolean SWIMMING = false;
    public boolean REACH_FIX = false;

    /**
     * Replaces the previous server's settings, resetting omitted values to defaults.
     * Local compatibility preferences remain available to API callers.
     */
    public void reset() {
        this.TRINKET_CONTAINER_ENABLED = false;
        this.RACE_SELECTION_BLACKLIST = new String[0];
        this.ELEMENT_SELECTION_BLACKLIST = new String[0];
        this.MOD_COMPAT_BETTER_DIVING = false;
        this.MOD_COMPAT_ELENAI_DODGE = false;
        this.MOD_COMPAT_ENHANCED_VISUALS = TrinketsConfig.compat.ENHANCED_VISUALS;
        this.MOD_COMPAT_TOUGHASNAILS = TrinketsConfig.compat.TOUGH_AS_NAILS;
        this.MOD_COMPAT_SIMPLEDIFFICULTY = TrinketsConfig.compat.SIMPLE_DIFFICULTY;
        this.MOD_COMPAT_ICE_AND_FIRE = TrinketsConfig.compat.ICE_AND_FIRE;
        this.MOD_COMPAT_IDO_SWIMMING = false;
        this.MOD_COMPAT_TROPICRAFT_SWIMMING = false;
        this.MOD_COMPAT_AQUA_ACROBATICS = false;
        this.MOD_COMPAT_DISTINCT_DAMAGE_DESCRIPTIONS = TrinketsConfig.compat.DISTINCT_DAMAGE_DESCRIPTIONS;
        this.MOD_COMPAT_WIZARDRY = TrinketsConfig.compat.WIZARDRY;
        this.WIZARDRY_PLAYER_MANA = false;
        this.SWIMMING = false;
        this.REACH_FIX = false;
    }

}
