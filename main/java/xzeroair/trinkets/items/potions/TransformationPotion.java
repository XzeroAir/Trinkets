package xzeroair.trinkets.items.potions;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AbstractAttributeMap;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.capabilities.race.RaceCache;
import xzeroair.trinkets.items.base.BasePotion;
import xzeroair.trinkets.traits.elements.Element;
import xzeroair.trinkets.util.handlers.Counter;
import xzeroair.trinkets.util.helpers.EntityHelper;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

public class TransformationPotion extends BasePotion {

    protected RaceCache race;
    protected Element primary, secondary;

    public TransformationPotion(String modid, String name, int color, int duration, @Nonnull RaceCache cache, ResourceLocation texture) {
        super(modid, name, color, duration, false, -1, -1, texture);
        this.race = cache;
        this.primary = cache.getPrimaryElement();
        this.secondary = cache.getSecondaryElement();
    }

    @Override
    public void applyAttributesModifiersToEntity(EntityLivingBase entity, @Nonnull AbstractAttributeMap attributeMapIn, int amplifier) {
        List<Potion> removal = new ArrayList<>();
        for (Entry<Potion, PotionEffect> effect : entity.getActivePotionMap().entrySet()) {
            if (effect.getKey() instanceof TransformationPotion) {
                TransformationPotion pot = (TransformationPotion) effect.getKey();
                boolean matches = this.getRaceCache().compare(pot.getRaceCache());
                if (!matches) {
                    removal.add(pot);
                }
            }
        }
        for (Potion pot : removal) {
            entity.removePotionEffect(pot);
        }
        Capabilities.getEntityProperties(entity, prop -> {
            final PotionEffect effect = entity.getActivePotionEffect(this);
            if (effect != null) {
                this.refreshTransformation(prop, effect);
            }
        });
        super.applyAttributesModifiersToEntity(entity, attributeMapIn, amplifier);
    }

    @Override
    public void affectEntity(Entity source, Entity indirectSource, EntityLivingBase entity, int amplifier, double health) {

    }

    @Override
    public void performEffect(@Nonnull EntityLivingBase entity, int amplifier) {
        if (EntityHelper.isServerWorld(entity)) {
            // Loading active effects from NBT does not run their application hook.
            Capabilities.getEntityProperties(entity, prop -> {
                if (!prop.getPotionRaceCache().compare(this.getRaceCache()) || prop.getTickHandler()
                        .getCounter("TempRace") == null) {
                    final PotionEffect effect = entity.getActivePotionEffect(this);
                    if (effect != null) {
                        this.refreshTransformation(prop, effect);
                    }
                }
            });
        }
    }

    protected void refreshTransformation(EntityProperties properties, PotionEffect effect) {
        final RaceCache cache = this.getRaceCache();
        final int duration = effect.getDuration();
        properties.setPotionRaceCache(new RaceCache(cache.getRace(), cache.getPrimaryElement(), cache.getSecondaryElement(), true, duration, this.getRegistryName()
                .toString()));
        final Counter counter = properties.getTickHandler().getCounter("TempRace", duration, true, true, true, true);
        // Existing counters retain their old length unless explicitly updated.
        counter.setLength(duration).setCountdown(true).resetTick();
    }

    @Override
    public void removeAttributesModifiersFromEntity(@Nonnull EntityLivingBase entity, @Nonnull AbstractAttributeMap attributeMapIn, int amplifier) {
        super.removeAttributesModifiersFromEntity(entity, attributeMapIn, amplifier);
        Capabilities.getEntityProperties(entity, prop -> {
            prop.setPotionRaceCache(null);
            prop.getTickHandler().removeCounter("TempRace");
        });
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean isInstant() {
        return false;
    }

    @Override
    public boolean isBadEffect() {
        return super.isBadEffect();
    }

    @Override
    public boolean isBeneficial() {
        return super.isBeneficial();
    }

    @Override
    public List<ItemStack> getCurativeItems() {
        List<ItemStack> cures = new ArrayList<>();
        return cures;
    }

    public RaceCache getRaceCache() {
        return this.race;
    }

    public String getRaceUUID() {
        return this.getRaceCache().getRace().getUUID().toString();
    }
}