package xzeroair.trinkets.util.config.potions;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;

public class ConfigPotionMain {

    @Config.RequiresMcRestart
    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_REGISTRY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_REGISTRY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_REGISTRY)
    public boolean ENABLED = true;

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_SURVIVAL_WATER_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_SURVIVAL_WATER_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_SURVIVAL_WATER)
    public boolean THIRST = true;

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_RESISTANCE_ICE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RESISTANCE_ICE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_RESISTANCE_ICE)
    public PotionConfig ICE_RESISTANCE = new PotionConfig("{\"item\":\"minecraft:snow\"}", 3600);

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_RESISTANCE_LIGHTNING_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RESISTANCE_LIGHTNING_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_RESISTANCE_LIGHTNING)
    public PotionConfig LIGHTNING_RESISTANCE = new PotionConfig("{\"item\":\"xat:spark_powder\"}", 3600);

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_RACE_HUMAN_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RACE_HUMAN_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_RACE_HUMAN)
    public PotionConfig HUMAN = new PotionConfig("{\"item\":\"minecraft:apple\"}", 3600);

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_RACE_DWARF_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RACE_DWARF_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_RACE_DWARF)
    public PotionConfig DWARF = new PotionConfig("{\"item\":\"minecraft:iron_block\"}", 1200);

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_RACE_ELF_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RACE_ELF_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_RACE_ELF)
    public PotionConfig ELF = new PotionConfig("{\"item\":\"minecraft:leaves\"}", 1200);

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_RACE_FAIRY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RACE_FAIRY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_RACE_FAIRY)
    public PotionConfig FAIRY = new PotionConfig("{\"item\":\"minecraft:ghast_tear\"}", 1200);

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_RACE_GOBLIN_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RACE_GOBLIN_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_RACE_GOBLIN)
    public PotionConfig GOBLIN = new PotionConfig("{\"item\":\"minecraft:leather\"}", 1200);

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_RACE_TITAN_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RACE_TITAN_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_RACE_TITAN)
    public PotionConfig TITAN = new PotionConfig("{\"item\":\"minecraft:golden_apple\",\"metadata\":0}", 1200);

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_RACE_FAELIS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RACE_FAELIS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_RACE_FAELIS)
    public PotionConfig FAELIS = new PotionConfig("{\"item\":\"xat:faelis_claw\"}", 1200);

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_RACE_DRAGON_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RACE_DRAGON_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_RACE_DRAGON)
    public DragonPotionConfig DRAGON = new DragonPotionConfig();

    public static class DragonPotionConfig {

        @Config.RequiresMcRestart
        @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_CATALYST_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_CATALYST_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_CATALYST)
        public String catalyst = "{\"item\":\"minecraft:dragon_breath\"}";

        @Config.RequiresMcRestart
        @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_DURATION_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_DURATION_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_DURATION)
        public int Duration = 1200;

        @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_RACE_DRAGON_FIRE_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RACE_DRAGON_FIRE_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_RACE_DRAGON_FIRE)
        public PotionConfig FIRE = new PotionConfig("{\"item\":\"minecraft:magma\"}", 1200);

        @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_RACE_DRAGON_ICE_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RACE_DRAGON_ICE_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_RACE_DRAGON_ICE)
        public PotionConfig ICE = new PotionConfig("{\"item\":\"minecraft:packed_ice\"}", 1200);

        @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_RACE_DRAGON_LIGHTNING_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RACE_DRAGON_LIGHTNING_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_RACE_DRAGON_LIGHTNING)
        public PotionConfig LIGHTNING = new PotionConfig("{\"item\":\"xat:spark_powder\"}", 1200);
    }

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_RACE_TAURUS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RACE_TAURUS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_RACE_TAURUS)
    public PotionConfig TAURUS = new PotionConfig("{\"item\":\"minecraft:milk_bucket\"}", 1200);

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_RACE_SLIME_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RACE_SLIME_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_RACE_SLIME)
    public PotionConfig SLIME = new PotionConfig("{\"item\":\"minecraft:slime\"}", 1200);

    @Config.RequiresMcRestart
    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_RACE_REGISTRY_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RACE_REGISTRY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_RACE_REGISTRY)
    public boolean RACE_POTIONS_ENABLED = true;

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_SPARKLING_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RECOVERY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_SPARKLING)
    public PotionRecoveryConfig SPARKLING = new PotionRecoveryConfig(25F, 25F);

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_GLITTERING_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RECOVERY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_GLITTERING)
    public PotionRecoveryConfig GLITTERING = new PotionRecoveryConfig(50F, 50F);

    @Config.Name(ConstantsConfigLang.CONFIG_POTIONS_GLOWING_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_POTIONS_RECOVERY_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_POTIONS_GLOWING)
    public PotionRecoveryConfig GLOWING = new PotionRecoveryConfig(100F, 100F);


}
