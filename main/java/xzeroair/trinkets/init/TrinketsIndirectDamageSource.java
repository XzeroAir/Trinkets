package xzeroair.trinkets.init;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.ITextComponent;
import xzeroair.trinkets.util.interfaces.IElementalDamageSource;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class TrinketsIndirectDamageSource extends EntityDamageSourceIndirect implements IElementalDamageSource {

    private boolean isAirDamage;
    private boolean isDarkDamage;
    private boolean isEarthDamage;
    private boolean isIceDamage;
    private boolean isLightDamage;
    private boolean isLightningDamage;
    private boolean isPoisonDamage;
    private boolean isVoidDamage;
    private boolean isWaterDamage;
    private boolean isWoodDamage;

    public TrinketsIndirectDamageSource(String name, @Nullable Entity damageSource, @Nullable Entity indirectSource) {
        super(name, damageSource, indirectSource);
    }

    @Override
    @Nullable
    public Vec3d getDamageLocation() {
        return this.damageSourceEntity == null ? null : super.getDamageLocation();
    }

    public boolean isPoisonDamage() {
        return this.isPoisonDamage;
    }

    public TrinketsIndirectDamageSource setIsPoisonDamage(boolean isPoison) {
        this.isPoisonDamage = isPoison;
        return this;
    }

    public boolean isAirDamage() {
        return this.isAirDamage;
    }

    public TrinketsIndirectDamageSource setIsAirDamage(boolean isAir) {
        this.isAirDamage = isAir;
        return this;
    }

    public boolean isDarkDamage() {
        return this.isDarkDamage;
    }

    public TrinketsIndirectDamageSource setIsDarkDamage(boolean isDark) {
        this.isDarkDamage = isDark;
        return this;
    }

    public boolean isEarthDamage() {
        return this.isEarthDamage;
    }

    public TrinketsIndirectDamageSource setIsEarthDamage(boolean isEarth) {
        this.isEarthDamage = isEarth;
        return this;
    }

    public boolean isIceDamage() {
        return this.isIceDamage;
    }

    public TrinketsIndirectDamageSource setIsIceDamage(boolean isIce) {
        this.isIceDamage = isIce;
        return this;
    }

    public boolean isLightDamage() {
        return this.isLightDamage;
    }

    public TrinketsIndirectDamageSource setIsLightDamage(boolean isLight) {
        this.isLightDamage = isLight;
        return this;
    }

    public boolean isLightningDamage() {
        return this.isLightningDamage;
    }

    public TrinketsIndirectDamageSource setIsLightningDamage(boolean isLightning) {
        this.isLightningDamage = isLightning;
        return this;
    }

    public boolean isVoidDamage() {
        return this.isVoidDamage;
    }

    public TrinketsIndirectDamageSource setIsVoidDamage(boolean isVoid) {
        this.isVoidDamage = isVoid;
        return this;
    }

    public boolean isWaterDamage() {
        return this.isWaterDamage;
    }

    public TrinketsIndirectDamageSource setIsWaterDamage(boolean isWater) {
        this.isWaterDamage = isWater;
        return this;
    }

    public boolean isWoodDamage() {
        return this.isWoodDamage;
    }

    public TrinketsIndirectDamageSource setIsWoodDamage(boolean isWood) {
        this.isWoodDamage = isWood;
        return this;
    }

    @Override
    public ITextComponent getDeathMessage(@Nonnull EntityLivingBase entity) {
        return TrinketsDamageSource.getDeathMessage(entity, this.damageType, TrinketsDamageSource.isCrownDeath(entity, this.damageType));
    }
}
