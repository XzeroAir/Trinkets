package xzeroair.trinkets.util.config.trinkets.shared;

import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.Config.LangKey;
import net.minecraftforge.common.config.Config.Name;
import xzeroair.trinkets.util.Reference;

public class ClimbingConfig {

    private static final String PREFIX = Reference.MODID + ".config.abilities";

    @Config.Comment("Climbing Ability. Set to False to Disable. Default True")
    @Name("Climbing Enabled")
    @LangKey(PREFIX + ".climbing")
    public boolean climbing = true;

    @Name("Climable Blocks")
    @LangKey(PREFIX + ".climbing.blocks.list")
    public String[] allowedBlocks = new String[]{
            "{\"block\":\"minecraft:dirt\"}",
            "{\"block\":\"minecraft:grass\"}",
            "{\"block\":\"minecraft:sand\"}",
            "{\"block\":\"minecraft:cobblestone\"}",
            "{\"block\":\"minecraft:mossy_cobblestone\"}",
            "{\"block\":\"minecraft:oak_stairs\"}",
            "{\"block\":\"minecraft:stone_stairs\"}",
            "{\"block\":\"minecraft:brick_stairs\"}",
            "{\"block\":\"minecraft:stone_brick_stairs\"}",
            "{\"block\":\"minecraft:nether_brick_stairs\"}",
            "{\"block\":\"minecraft:sandstone_stairs\"}",
            "{\"block\":\"minecraft:spruce_stairs\"}",
            "{\"block\":\"minecraft:birch_stairs\"}",
            "{\"block\":\"minecraft:jungle_stairs\"}",
            "{\"block\":\"minecraft:arcacia_stairs\"}",
            "{\"block\":\"minecraft:quartz_stairs\"}",
            "{\"block\":\"minecraft:dark_oak_stairs\"}",
            "{\"block\":\"minecraft:red_sandstone_stairs\"}",
            "{\"block\":\"minecraft:purpur_stairs\"}",
            "{\"block\":\"minecraft:stone_slab\"}",
            "{\"block\":\"minecraft:wooden_slab\"}",
            "{\"block\":\"minecraft:stone_slab2\"}",
            "{\"block\":\"minecraft:purpur_slab\"}"
    };

}
