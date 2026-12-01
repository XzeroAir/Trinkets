package xzeroair.trinkets.items.base;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.api.MagicHelper;
import xzeroair.trinkets.init.ModPotionTypes;
import xzeroair.trinkets.util.ConstantsResourceLocations;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.compat.SurvivalCompat;
import xzeroair.trinkets.util.config.potions.PotionRecoveryConfig;

public class BasePotion extends Potion {

    protected final ResourceLocation ICON;

    protected String name;
    protected int maxDuration;
    protected int indexX;
    protected int indexY;

    public BasePotion(String name, int color, int duration, boolean isBadEffect) {
        this(Reference.MODID, name, color, duration, isBadEffect);
    }

    public BasePotion(String modid, String name, int color, int duration, boolean isBadEffect) {
        this(modid, name, color, duration, isBadEffect, -1, -1, new ResourceLocation(modid, ConstantsResourceLocations.TEXTURES_POTIONS_PATH + "/" + name + ".png"));
    }

    public BasePotion(String modid, String name, int color, int duration, boolean isBadEffect, int IconX, int IconY, ResourceLocation texture) {
        super(isBadEffect, color);
        this.indexX = IconX;
        this.indexY = IconY;
        this.name = name;
        this.ICON = texture;
        this.maxDuration = duration;
        this.setPotionName(modid + ".effect." + name);
        this.setRegistryName(new ResourceLocation(modid, name));
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderInventoryEffect(PotionEffect effect, Gui gui, int x, int y, float z) {
        this.renderInventoryEffect(x, y, effect, Minecraft.getMinecraft());
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderInventoryEffect(int x, int y, PotionEffect effect, Minecraft mc) {
        if (this.getTexture() == null) {
            return;
        }
        mc.getTextureManager().bindTexture(this.getTexture());
        if ((this.indexX >= 0) && (this.indexY >= 0)) {
            Gui.drawModalRectWithCustomSizedTexture(x + 6, y + 7, this.indexX * 18, 198 + (this.indexY * 18), 18, 18, 256, 256);
        } else {
            Gui.drawModalRectWithCustomSizedTexture(x + 6, y + 7, 0, 0, 18, 18, 18, 18);
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderHUDEffect(PotionEffect effect, Gui gui, int x, int y, float z, float alpha) {
        this.renderHUDEffect(x, y, effect, Minecraft.getMinecraft(), alpha);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderHUDEffect(int x, int y, PotionEffect effect, Minecraft mc, float alpha) {
        if (this.getTexture() == null) {
            return;
        }
        mc.getTextureManager().bindTexture(this.getTexture());
        if ((this.indexX >= 0) && (this.indexY >= 0)) {
            Gui.drawModalRectWithCustomSizedTexture(x + 3, y + 3, this.indexX * 18, 198 + (this.indexY * 18), 18, 18, 256, 256);
        } else {
            Gui.drawModalRectWithCustomSizedTexture(x + 3, y + 3, 0, 0, 18, 18, 18, 18);
        }
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return duration <= 1;
    }

    @Override
    public boolean isInstant() {
        return this.maxDuration <= 0;
    }

    @Override
    public void affectEntity(Entity source, Entity indirectSource, EntityLivingBase entity, int amplifier, double health) {
        PotionRecoveryConfig recovery;
        int thirst = 0;
        int saturation = 0;
        if (this.name.equals(ModPotionTypes.advancedGlowing)) {
            recovery = TrinketsConfig.SERVER.POTIONS.GLOWING;
            thirst = 20;
            saturation = 20;
        } else if (this.name.equals(ModPotionTypes.enhancedGlittering)) {
            recovery = TrinketsConfig.SERVER.POTIONS.GLITTERING;
            thirst = 10;
            saturation = 10;
        } else if (this.name.equals(ModPotionTypes.baseSparkling)) {
            recovery = TrinketsConfig.SERVER.POTIONS.SPARKLING;
            thirst = 5;
            saturation = 0;
        } else {
            return;
        }
        MagicHelper.refillManaByPercentage(entity, recovery.manaRecovery / 100F);
        if (this.name.equals(ModPotionTypes.enhancedGlittering)) {
            entity.addPotionEffect(new PotionEffect(MobEffects.ABSORPTION, 300, 0, false, false));
        }
        float heals = entity.getMaxHealth() * (recovery.healthRecovery / 100F);
        if (heals > 0) {
            entity.heal(heals);
        }
        if (TrinketsConfig.SERVER.POTIONS.THIRST) {
            if (entity instanceof EntityPlayer) {
                SurvivalCompat.addThirst(entity, thirst, saturation);
                SurvivalCompat.clearThirst(entity);
            }
        }
    }

    public ResourceLocation getTexture() {
        return this.ICON;
    }

    @Override
    public boolean hasStatusIcon() {
        return this.ICON != null;
    }

    @Override
    public boolean shouldRenderHUD(PotionEffect effect) {
        return this.hasStatusIcon();
    }

    @Override
    public boolean shouldRender(PotionEffect effect) {
        return this.hasStatusIcon();
    }

    @Override
    public boolean shouldRenderInvText(PotionEffect effect) {
        return this.hasStatusIcon();
    }
}