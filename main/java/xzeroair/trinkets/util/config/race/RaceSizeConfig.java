package xzeroair.trinkets.util.config.race;

import net.minecraftforge.common.config.Config;
import xzeroair.trinkets.util.ConstantsConfigLang;

public class RaceSizeConfig {

    public RaceSizeConfig() {
        this(100, 100);
    }

    public RaceSizeConfig(int height, int width) {
        this(height, width, 0, -8);
    }

    public RaceSizeConfig(int height, int width, int maleOffset, int femaleOffset) {
        this.height = height;
        this.width = width;
        this.male_offset = maleOffset;
        this.female_offset = femaleOffset;
    }

    @Config.Name("00. " + ConstantsConfigLang.CONFIG_HEIGHT_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_HEIGHT_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_HEIGHT)
    @Config.RangeInt(min = 20)
    public int height;

    @Config.Name("01. " + ConstantsConfigLang.CONFIG_WIDTH_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_WIDTH_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_WIDTH)
    @Config.RangeInt(min = 20)
    public int width;

    @Config.Name("02. " + ConstantsConfigLang.CONFIG_RACES_SIZE_MALE_OFFSET_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_SIZE_MALE_OFFSET_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_SIZE_MALE_OFFSET)
    public int male_offset;

    @Config.Name("03. " + ConstantsConfigLang.CONFIG_RACES_SIZE_FEMALE_OFFSET_NAME)
    @Config.Comment(ConstantsConfigLang.CONFIG_RACES_SIZE_FEMALE_OFFSET_COMMENT)
    @Config.LangKey(ConstantsConfigLang.CONFIG_RACES_SIZE_FEMALE_OFFSET)
    public int female_offset;

    public int getGenderOffset(int gender) {
        return gender == 1 ? this.male_offset : gender == 2 ? this.female_offset : 0;
    }

    public static int adjustSize(int baseline, int offset) {
        return Math.max(20, (int) Math.round(baseline * (1D + (offset / 100D))));
    }

}
