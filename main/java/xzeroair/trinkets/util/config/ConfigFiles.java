package xzeroair.trinkets.util.config;

import xzeroair.trinkets.util.config.race.DragonConfigFile;
import xzeroair.trinkets.util.config.race.DwarfConfigFile;
import xzeroair.trinkets.util.config.race.ElfConfigFile;
import xzeroair.trinkets.util.config.race.FaelisConfigFile;
import xzeroair.trinkets.util.config.race.FairyConfigFile;
import xzeroair.trinkets.util.config.race.GoblinConfigFile;
import xzeroair.trinkets.util.config.race.HumanConfigFile;
import xzeroair.trinkets.util.config.race.SlimeConfigFile;
import xzeroair.trinkets.util.config.race.TaurusConfigFile;
import xzeroair.trinkets.util.config.race.TitanConfigFile;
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

/** File owners grouped by their in-game menu parent, not by their disk directory. */
public class ConfigFiles {

    public static Class<?>[] getRaceFiles() {
        return new Class<?>[]{
                HumanConfigFile.class,
                ElfConfigFile.class,
                DwarfConfigFile.class,
                FairyConfigFile.class,
                FaelisConfigFile.class,
                GoblinConfigFile.class,
                SlimeConfigFile.class,
                TitanConfigFile.class,
                TaurusConfigFile.class,
                DragonConfigFile.class
        };
    }

    public static Class<?>[] getItemFiles() {
        return new Class<?>[]{
                DragonEyeConfigFile.class,
                EnderCrownConfigFile.class,
                DamageShieldConfigFile.class,
                GlowRingConfigFile.class,
                PoisonStoneConfigFile.class,
                WitherRingConfigFile.class,
                PolarizedStoneConfigFile.class,
                SeaStoneConfigFile.class,
                InertiaNullConfigFile.class,
                GreaterInertiaConfigFile.class,
                WeightlessStoneConfigFile.class,
                ArcingOrbConfigFile.class,
                TeddyBearConfigFile.class,
                LinkingLocketConfigFile.class,
                FaelisClawConfigFile.class
        };
    }

    public static Class<?>[] getTransformationFiles() {
        return new Class<?>[]{
                DwarfRingConfigFile.class,
                ElfRingConfigFile.class,
                FairyRingConfigFile.class,
                GoblinRingConfigFile.class,
                TitanRingConfigFile.class,
                FaelisRingConfigFile.class,
                DragonRingConfigFile.class,
                TaurusRingConfigFile.class,
                SlimeRingConfigFile.class
        };
    }
}
