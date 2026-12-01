package xzeroair.trinkets.util.config.trinkets;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.config.trinkets.dragoneye.ConfigDragonsEye;
import xzeroair.trinkets.util.config.trinkets.files.ArcingOrbConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.DamageShieldConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.DragonEyeConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.DragonRingConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.DwarfRingConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.ElfRingConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.EnderCrownConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.FaelisClawConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.FaelisRingConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.FairyRingConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.GlowRingConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.GoblinRingConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.GreaterInertiaConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.InertiaNullConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.LinkingLocketConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.PoisonStoneConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.PolarizedStoneConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.SeaStoneConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.SlimeRingConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.TaurusRingConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.TeddyBearConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.TitanRingConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.WeightlessStoneConfigFile;
import xzeroair.trinkets.util.config.trinkets.files.WitherRingConfigFile;
import xzeroair.trinkets.util.config.trinkets.shared.TransformationRingConfig;

public class TrinketItemsConfig {

    public TrinketItemsConfig() {
    }

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_TRANSFORMATION_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_TRANSFORMATION_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_TRANSFORMATION)
    @Config.Ignore
    public ConfigTransformItems TRANSFORMATION = new ConfigTransformItems();

    public class ConfigTransformItems {

        @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_DWARF_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_DWARF_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_DWARF)
        @Config.Ignore
        public TransformationRingConfig DWARF_RING = DwarfRingConfigFile.DWARF_RING;

        @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_ELF_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_ELF_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_ELF)
        @Config.Ignore
        public TransformationRingConfig ELF_RING = ElfRingConfigFile.ELF_RING;

        @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_FAIRY_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_FAIRY_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_FAIRY)
        @Config.Ignore
        public TransformationRingConfig FAIRY_RING = FairyRingConfigFile.FAIRY_RING;

        @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_GOBLIN_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_GOBLIN_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_GOBLIN)
        @Config.Ignore
        public TransformationRingConfig GOBLIN_RING = GoblinRingConfigFile.GOBLIN_RING;

        @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_TITAN_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_TITAN_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_TITAN)
        @Config.Ignore
        public TransformationRingConfig TITAN_RING = TitanRingConfigFile.TITAN_RING;

        @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_FAELIS_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_FAELIS_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_FAELIS)
        @Config.Ignore
        public TransformationRingConfig FAELIS_RING = FaelisRingConfigFile.FAELIS_RING;

        @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_DRAGON_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_DRAGON_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_DRAGON)
        @Config.Ignore
        public TransformationRingConfig DRAGON_RING = DragonRingConfigFile.DRAGON_RING;

        @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_TAURUS_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_TAURUS_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_TAURUS)
        @Config.Ignore
        public TransformationRingConfig TAURUS_RING = TaurusRingConfigFile.TAURUS_RING;

        @Config.Ignore
        @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_SUCCUBUS_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_SUCCUBUS_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_SUCCUBUS)
        public TransformationRingConfig SUCCUBUS_RING = new TransformationRingConfig();

        @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_RING_SLIME_NAME)
        @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_RING_SLIME_COMMENT)
        @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_RING_SLIME)
        @Config.Ignore
        public TransformationRingConfig SLIME_RING = SlimeRingConfigFile.SLIME_RING;

    }

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_DRAGONS_EYE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_DRAGONS_EYE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_DRAGONS_EYE)
    @Config.Ignore
    public ConfigDragonsEye DRAGON_EYE = DragonEyeConfigFile.DRAGON_EYE;

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_ENDER_CROWN_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_ENDER_CROWN_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_ENDER_CROWN)
    @Config.Ignore
    public ConfigEnderCrown ENDER_CROWN = EnderCrownConfigFile.ENDER_CROWN;

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_SHIELD_OF_HONOR_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_SHIELD_OF_HONOR_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_SHIELD_OF_HONOR)
    @Config.Ignore
    public ConfigDamageShield DAMAGE_SHIELD = DamageShieldConfigFile.DAMAGE_SHIELD;

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_GLOW_RING_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_GLOW_RING_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_GLOW_RING)
    @Config.Ignore
    public ConfigGlowRing GLOW_RING = GlowRingConfigFile.GLOW_RING;

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_POISON_STONE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_POISON_STONE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_POISON_STONE)
    @Config.Ignore
    public ConfigPoisonStone POISON_STONE = PoisonStoneConfigFile.POISON_STONE;

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_WITHER_RING_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_WITHER_RING_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_WITHER_RING)
    @Config.Ignore
    public ConfigWitherRing WITHER_RING = WitherRingConfigFile.WITHER_RING;

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_POLARIZED_STONE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_POLARIZED_STONE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_POLARIZED_STONE)
    @Config.Ignore
    public ConfigPolarizedStone POLARIZED_STONE = PolarizedStoneConfigFile.POLARIZED_STONE;

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_SEA_STONE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_SEA_STONE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_SEA_STONE)
    @Config.Ignore
    public ConfigSeaStone SEA_STONE = SeaStoneConfigFile.SEA_STONE;

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_NULL_STONE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_NULL_STONE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_NULL_STONE)
    @Config.Ignore
    public ConfigInertiaNull INERTIA_NULL = InertiaNullConfigFile.INERTIA_NULL;

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_INERTIA_STONE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_INERTIA_STONE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_INERTIA_STONE)
    @Config.Ignore
    public ConfigGreaterInertia GREATER_INERTIA = GreaterInertiaConfigFile.GREATER_INERTIA;

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_WEIGHTLESS_STONE_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_WEIGHTLESS_STONE_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_WEIGHTLESS_STONE)
    @Config.Ignore
    public ConfigWeightlessStone WEIGHTLESS_STONE = WeightlessStoneConfigFile.WEIGHTLESS_STONE;

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_ARCING_ORB_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_ARCING_ORB_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_ARCING_ORB)
    @Config.Ignore
    public ConfigArcingOrb ARCING_ORB = ArcingOrbConfigFile.ARCING_ORB;

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_TEDDY_BEAR_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_TEDDY_BEAR_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_TEDDY_BEAR)
    @Config.Ignore
    public ConfigTeddyBear TEDDY_BEAR = TeddyBearConfigFile.TEDDY_BEAR;

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_LINKING_LOCKET_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_LINKING_LOCKET_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_LINKING_LOCKET)
    @Config.Ignore
    public ConfigLinkingLocket LINKING_LOCKET = LinkingLocketConfigFile.LINKING_LOCKET;

    @Config.Name(ConstantsConfigLang.CONFIG_ITEMS_FAELIS_CLAWS_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_ITEMS_FAELIS_CLAWS_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_ITEMS_FAELIS_CLAWS)
    @Config.Ignore
    public ConfigFaelisClaw FAELIS_CLAW = FaelisClawConfigFile.FAELIS_CLAW;


}
