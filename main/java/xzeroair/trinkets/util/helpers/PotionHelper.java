package xzeroair.trinkets.util.helpers;

import com.google.gson.JsonObject;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.client.ConstantsTextureResourceLocation;
import xzeroair.trinkets.races.EntityRace;
import xzeroair.trinkets.traits.elements.Element;
import xzeroair.trinkets.util.rules.RuleEffects;
import xzeroair.trinkets.util.rules.RuleJson;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class PotionHelper {

    public static ResourceLocation getPotionIconForRace(EntityRace race, Element element) {
        switch (race.getName().toLowerCase()) {
            case "dwarf":
                return ConstantsTextureResourceLocation.DWARF;
            case "elf":
                return ConstantsTextureResourceLocation.ELF;
            case "fairy":
                return ConstantsTextureResourceLocation.FAIRY;
            case "goblin":
                return ConstantsTextureResourceLocation.GOBLIN;
            case "faelis":
                return ConstantsTextureResourceLocation.FAELIS;
            case "titan":
                return ConstantsTextureResourceLocation.TITAN;
            case "dragon":
                switch (element.getName().toLowerCase()) {
                    case "fire":
                        return ConstantsTextureResourceLocation.DRAGON_FIRE;
                    case "ice":
                        return ConstantsTextureResourceLocation.DRAGON_ICE;
                    case "lightning":
                        return ConstantsTextureResourceLocation.DRAGON_LIGHTNING;
                    default:
                        return ConstantsTextureResourceLocation.DRAGON;
                }
            case "taurus":
                return ConstantsTextureResourceLocation.TAURUS;
            case "slime":
                return ConstantsTextureResourceLocation.SLIME;
            case "human":
            default:
                return ConstantsTextureResourceLocation.HUMAN;

        }
    }

    public static class PotionHolder {

        private Potion potion;
        private PotionEffect effect;
        private int duration;
        private int amplifier;

        public PotionHolder(String configPot) {
            this.initPotion(configPot);
        }

        public Potion getPotion() {
            return this.potion;
        }

        public PotionEffect getPotionEffect() {
            return this.effect;
        }

        public int getDuration() {
            return this.duration;
        }

        public int getAmplifier() {
            return this.amplifier;
        }

        private void initPotion(String config) {
            if (config == null || config.trim().isEmpty()) {
                return;
            }
            try {
                JsonObject root = RuleJson.read(config);
                RuleJson.fields(root, "id", "duration", "amplifier");
                String id = RuleJson.registry(root.get("id"), "id");
                int duration = root.has("duration") ? RuleJson.integer(root.get("duration"), "duration", 0) : 300;
                int amplifier = root.has("amplifier") ? RuleJson.integer(root.get("amplifier"), "amplifier", 0) : 0;
                Potion potion = Potion.getPotionFromResourceLocation(id);
                if (potion != null) {
                    this.potion = potion;
                    this.duration = duration;
                    this.amplifier = amplifier;
                    this.effect = new PotionEffect(potion, duration, amplifier, false, false);
                }
            } catch (IllegalArgumentException e) {
                Trinkets.LOGGER.warn("Invalid potion entry: {}", e.getMessage());
            }
        }
    }

    public static PotionHolder getPotionHolder(String potConfig) {
        return new PotionHolder(potConfig);
    }

    public static boolean isModPotionActive(EntityLivingBase entity, String modID, String potionEffect) {
        Potion potion = getModPotion(modID, potionEffect);
        return (potion != null) && entity.isPotionActive(potion);
    }

    @Nullable
    public static Potion getModPotion(@Nonnull String modID, String potionEffect) {
        if (modID.equalsIgnoreCase("minecraft") || Loader.isModLoaded(modID)) {
            return Potion.getPotionFromResourceLocation(modID + ":" + potionEffect);
        }
        return null;
    }

    public static boolean isPotionEffect(EntityLivingBase entity, PotionEffect effect, @Nonnull String... strings) {
        return effect != null && RuleEffects.blocks(entity, effect, strings);
    }

    public static boolean isPotionEffect(final PotionEffect effect, String modid, String name) {
        if (effect != null) {
            final ResourceLocation e = effect.getPotion().getRegistryName();
            if (e != null) {
                return e.getNamespace().contentEquals(modid) && e.getPath().contentEquals(name);
            }
        }
        return false;
    }

    public static boolean isPotionEffectLazy(final PotionEffect effect, String modid, String name) {
        if (effect != null) {
            final ResourceLocation e = effect.getPotion().getRegistryName();
            final Potion potion = getModPotion(modid, name);
            if (potion != null && e != null && potion.getRegistryName() != null) {
                return e.compareTo(potion.getRegistryName()) == 0;
            }
        }
        return false;
    }

    public static boolean isPotionEffectLazy(final PotionEffect effect, String name) {
        if (effect != null) {
            final ResourceLocation e = effect.getPotion().getRegistryName();
            final Potion potion = Potion.getPotionFromResourceLocation(name);
            if (potion != null && e != null && potion.getRegistryName() != null) {
                return e.compareTo(potion.getRegistryName()) == 0;
            }
        }
        return false;
    }

    @Nullable
    public static Potion getPotionFromConfig(String string) {
        return getPotionHolder(string).getPotion();
    }

    @Nullable
    public static PotionEffect getPotionEffectFromConfig(String string) {
        return getPotionHolder(string).getPotionEffect();
    }

    public static void addAllPotionEffectsFromConfig(EntityLivingBase entity, String... strings) {
        if (entity != null) {
            RuleEffects.receive(entity, strings);
        }
    }

    public static void removeAllPotionEffectsFromConfig(EntityLivingBase entity, String... strings) {
        if (entity != null) {
            RuleEffects.remove(entity, strings);
        }
    }
}
