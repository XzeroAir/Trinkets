package xzeroair.trinkets.util.compat;

import net.minecraft.world.World;
import net.minecraftforge.fml.common.Loader;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Reads the current Serene Seasons season, or null when it is unavailable. */
public class SeasonCompat {

    protected static Method state, season, dimension;
    protected static Field provider;

    public static String getSeason(World world) {
        if (world == null || world.provider == null || !Loader.isModLoaded("sereneseasons")) {
            return null;
        }
        try {
            if (state == null) {
                Class<?> helper = Class.forName("sereneseasons.api.season.SeasonHelper");
                state = helper.getMethod("getSeasonState", World.class);
                provider = helper.getField("dataProvider");
                season = Class.forName("sereneseasons.api.season.ISeasonState").getMethod("getSeason");
                dimension = Class.forName("sereneseasons.config.SeasonsConfig")
                        .getMethod("isDimensionWhitelisted", int.class);
            }
            if (dimension == null || !Boolean.TRUE.equals(dimension.invoke(null, world.provider.getDimension()))) {
                return null;
            }
            if (state == null || season == null || provider == null || provider.get(null) == null) {
                return null;
            }
            Object current = state.invoke(null, world);
            Object value = current == null ? null : season.invoke(current);
            return value instanceof Enum<?> ? ((Enum<?>) value).name() : null;
        } catch (ReflectiveOperationException | LinkageError e) {
            return null;
        }
    }
}
