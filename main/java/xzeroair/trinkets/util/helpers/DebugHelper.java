package xzeroair.trinkets.util.helpers;

import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.util.TrinketsConfig;

import java.util.function.Supplier;

/** Optional diagnostics only. Ordinary warnings and errors must not depend on this gate. */
public final class DebugHelper {

    public enum Mode {
        OFF,
        INFO,
        WARN,
        ERROR,
        ALL
    }

    private DebugHelper() {
    }

    public static boolean isEnabled(Mode severity) {
        Mode mode = TrinketsConfig.SERVER.MISC.DEBUG_LOGGING;
        return mode == Mode.ALL || mode == severity;
    }

    public static void info(String message) {
        info(() -> message);
    }

    /** Build the message only when INFO or ALL is selected. */
    public static void info(Supplier<String> message) {
        try {
            if (isEnabled(Mode.INFO)) {
                Trinkets.LOGGER.info("[Debug] {}", message.get());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void warn(String message) {
        warn(() -> message);
    }

    public static void warn(Supplier<String> message) {
        try {
            if (isEnabled(Mode.WARN)) {
                Trinkets.LOGGER.warn("[Debug] {}", message.get());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void error(String message) {
        error(() -> message);
    }

    public static void error(Supplier<String> message) {
        try {
            if (isEnabled(Mode.ERROR)) {
                Trinkets.LOGGER.error("[Debug] {}", message.get());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
