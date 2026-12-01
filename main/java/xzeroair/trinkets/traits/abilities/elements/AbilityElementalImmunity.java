package xzeroair.trinkets.traits.abilities.elements;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.client.helpers.DamageRuleDisplay;
import xzeroair.trinkets.traits.abilities.Ability;
import xzeroair.trinkets.traits.abilities.interfaces.IElementalImmunityAbility;
import xzeroair.trinkets.util.config.abilities.ConfigElementalProtection;
import xzeroair.trinkets.util.damage.DamageRulePool.HealingBasis;
import xzeroair.trinkets.util.damage.DamageRulePool.ProtectionMode;
import xzeroair.trinkets.util.damage.DamageTypeConfigParser;
import xzeroair.trinkets.util.helpers.NBTHelper;
import xzeroair.trinkets.util.helpers.TranslationHelper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/** Configured attack protection. The shared damage handler calculates the result. */
public abstract class AbilityElementalImmunity extends Ability implements IElementalImmunityAbility {

    private final String damageTypeCheck;
    private ProtectionMode protectionMode;
    private double protectionAmount;
    private HealingBasis overhealCalculation;

    protected AbilityElementalImmunity(String registryName, String damageTypeCheck, boolean enabled, ConfigElementalProtection protection) {
        super(registryName);
        this.damageTypeCheck = damageTypeCheck;
        this.protectionMode = protection.MODE;
        this.protectionAmount = protection.AMOUNT;
        this.overhealCalculation = protection.OVERHEAL_CALCULATION;
        this.setAbilityEnabled(enabled);
    }

    @Override
    public ProtectionMode getProtectionMode() {
        return this.protectionMode;
    }

    @Override
    public double getProtectionAmount() {
        return this.protectionAmount;
    }

    @Override
    public HealingBasis getOverhealBasis() {
        return this.overhealCalculation;
    }

    @Override
    public String getResistanceCategory() {
        return this.damageTypeCheck.substring(2);
    }

    @Override
    public boolean grantsResistance(DamageSource source) {
        return DamageTypeConfigParser.parseDamageTypeMatchesType(source, this.damageTypeCheck);
    }

    @Override
    public NBTTagCompound sendAbilityData() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("protection_mode", this.protectionMode.name());
        tag.setDouble("protection_amount", this.protectionAmount);
        tag.setString("overheal_basis", this.overhealCalculation.name());
        return tag;
    }

    @Override
    public void loadDataCache(NBTTagCompound tag) {
        NBTHelper.hasString(tag, "protection_mode", name -> {
            for (ProtectionMode mode : ProtectionMode.values()) {
                if (mode.name().equals(name)) {
                    this.protectionMode = mode;
                    break;
                }
            }
        });
        NBTHelper.hasString(tag, "overheal_basis", name -> {
            for (HealingBasis basis : HealingBasis.values()) {
                if (basis.name().equals(name)) {
                    this.overhealCalculation = basis;
                    break;
                }
            }
        });
        NBTHelper.hasDouble(tag, "protection_amount", amount -> {
            if (Double.isFinite(amount) && amount >= 0D) {
                this.protectionAmount = amount;
            }
        });
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected String addCustomDescriptionTags(TranslationHelper helper, String key, int rendMod, int renderID, int compatID) {
        return helper.formatAddVariables(key, renderID, new TranslationHelper.OptionEntry("absolute", this.protectionMode == ProtectionMode.IMMUNITY, ""));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getDescription(List<String> tooltips, int rendMod, int rendID) {
        if (!this.isAbilityEnabled()) {
            return;
        }
        super.getDescription(tooltips, rendMod, rendID);
        String category = DamageRuleDisplay.typeName(this.damageTypeCheck);
        if (category == null) {
            category = this.getResistanceCategory();
        }
        double amount = this.protectionMode == ProtectionMode.CONVERSION ? Math.min(100D, this.protectionAmount) : this.protectionAmount;
        String percentage = Double.isFinite(amount) ? BigDecimal.valueOf(amount)
                .stripTrailingZeros()
                .toPlainString() : Double.toString(amount);
        // Keep the lang's inline colors across arguments without inserting component resets.
        tooltips.add(new TextComponentTranslation("xat.ability.elemental_protection." + this.protectionMode.name()
                .toLowerCase(Locale.ROOT), category, percentage).getUnformattedComponentText());
    }
}
