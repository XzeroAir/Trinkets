package xzeroair.trinkets.util.compat.wizardry;

import com.google.gson.JsonObject;
import electroblob.wizardry.util.IElementalDamage;
import electroblob.wizardry.util.MagicDamage.DamageType;
import net.minecraft.util.DamageSource;
import net.minecraftforge.fml.common.Loader;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.damage.DamageClassification;
import xzeroair.trinkets.util.damage.DamageComposition;
import xzeroair.trinkets.util.rules.RuleJson;

import java.util.*;

/** Maps Wizardry damage types to their configured damage labels and bonuses. */
public class WizardryDamageCompat {

    private static final Set<String> TYPES = new HashSet<>(Arrays.asList("MAGIC", "FIRE", "FROST", "SHOCK", "WITHER", "POISON", "FORCE", "BLAST", "RADIANT"));
    private static final DamageComposition EMPTY = new DamageComposition(Collections.emptySet(), Collections.emptyMap(), 0D, Collections.emptyMap());
    private static String[] requested;
    private static Map<String, DamageComposition> mappings = Collections.emptyMap();

    public static DamageComposition classification(DamageSource source) {
        if (!TrinketsConfig.compat.WIZARDRY || !TrinketsConfig.SERVER.DAMAGE.COMPATIBILITY.WIZARDRY.WIZARDRY_DAMAGE || !Loader.isModLoaded("ebwizardry")) {
            return EMPTY;
        }
        String type = Bridge.type(source);
        if (type == null) {
            return EMPTY;
        }
        synchronized (WizardryDamageCompat.class) {
            String[] next = TrinketsConfig.SERVER.DAMAGE.COMPATIBILITY.WIZARDRY.WIZARDRY_TYPES;
            if (!Arrays.equals(requested, next)) {
                requested = next.clone();
                try {
                    Map<String, DamageComposition> prepared = new LinkedHashMap<>();
                    for (String text : next) {
                        if (RuleJson.isReference(text)) {
                            continue;
                        }
                        JsonObject root = RuleJson.read(text);
                        RuleJson.fields(root, "type", "classification");
                        String key = RuleJson.string(root.get("type"), "type");
                        if (!TYPES.contains(key) || prepared.containsKey(key)) {
                            throw new IllegalArgumentException("Unknown or duplicate Wizardry type: " + key);
                        }
                        prepared.put(key, DamageClassification.composition(RuleJson.object(root.get("classification"), "classification")));
                    }
                    mappings = prepared;
                } catch (IllegalArgumentException e) {
                    Trinkets.LOGGER.warn("Invalid Wizardry mappings; keeping last valid list: {}", e.getMessage());
                }
            }
            return mappings.getOrDefault(type, EMPTY);
        }
    }

    /** Loaded after the Wizardry checks so the outer class can load without Wizardry installed. */
    private static class Bridge {

        static String type(DamageSource source) {
            if (!(source instanceof IElementalDamage)) {
                return null;
            }
            DamageType type = ((IElementalDamage) source).getType();
            return type == null ? null : type.name();
        }
    }
}
