package xzeroair.trinkets.traits.abilities.elements.lightning;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.api.TrinketHelper.SlotInformation.ItemHandlerType;
import xzeroair.trinkets.init.ModPotionTypes;
import xzeroair.trinkets.traits.AbilityHandler.AbilityHolder;
import xzeroair.trinkets.traits.abilities.elements.AbilityElementalImmunity;
import xzeroair.trinkets.traits.abilities.interfaces.IElementalImmunityAbility;
import xzeroair.trinkets.traits.abilities.interfaces.ILightningStrikeAbility;
import xzeroair.trinkets.traits.abilities.interfaces.ITickableAbility;
import xzeroair.trinkets.util.ConstantsTextTranslations;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.TrinketsRegistryNames;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityImmunityLightning;
import xzeroair.trinkets.util.damage.DamageRulePool.ProtectionMode;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.helpers.TranslationHelper;

import javax.annotation.Nonnull;

public class AbilityLightningImmunity extends AbilityElementalImmunity implements ITickableAbility, ILightningStrikeAbility, IElementalImmunityAbility {

    protected final ConfigAbilityImmunityLightning CONFIG;
    private final Potion lightning_resist;

    public AbilityLightningImmunity() {
        this(TrinketsConfig.SERVER.ABILITIES.LIGHTNING_IMMUNITY);
    }

    public AbilityLightningImmunity(@Nonnull ConfigAbilityImmunityLightning config) {
        super(TrinketsRegistryNames.ModAbilities.IMMUNITY_LIGHTNING, "isLightning", config.ENABLED, config.PROTECTION);
        this.CONFIG = config;
        this.setAbilityEnabled(config.ENABLED);
        this.lightning_resist = ModPotionTypes.TrinketPotions.get(ModPotionTypes.lightningResist);
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected String addCustomDescriptionTags(@Nonnull TranslationHelper helper, String key, int rendMod, int renderID, int compatID) {
        String langKey = this.getTranslationKey();
        final TranslationHelper.KeyEntry key1 = new TranslationHelper.OptionEntry("potion", ConstantsTextTranslations.LIGHTNING_IMMUNITY.getFormattedText());
        return super.addCustomDescriptionTags(helper, helper.formatAddVariables(key, renderID, key1), rendMod, renderID, compatID);
    }

    @Override
    public void tickAbility(EntityLivingBase entity) {
        final AbilityHolder holder = this.getAbilityHolder();
        if (holder.getInfo().getHandlerType() == ItemHandlerType.POTION) {
            return;
        }
        if (this.lightning_resist != null) {
            final boolean client = EntityHelper.isClientWorld(entity);
            if (EntityHelper.isServerWorld(entity)) {
                if (!entity.isPotionActive(this.lightning_resist)) {
                    entity.addPotionEffect(new PotionEffect(this.lightning_resist, 400, 0, false, false));
                }
            }
            if (client) {
                if (entity.isPotionActive(this.lightning_resist)) {
                    PotionEffect pot = entity.getActivePotionEffect(this.lightning_resist);
                    if (pot != null) {
                        pot.setPotionDurationMax(true);
                    }
                }
            }
        }
    }

    @Override
    public void onAbilityRemoved(EntityLivingBase entity) {
        if (this.lightning_resist != null) {
            entity.removePotionEffect(this.lightning_resist);
        }
    }

    @Override
    public boolean onStruckByLightning(EntityLivingBase entity, boolean cancel) {
        entity.addPotionEffect(new PotionEffect(MobEffects.FIRE_RESISTANCE, 20, 1));
        // Let the shared Attack handler apply resistance and overheal once for this hit.
        return this.getProtectionMode() == ProtectionMode.IMMUNITY || cancel;
    }
}