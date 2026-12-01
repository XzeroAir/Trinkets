package xzeroair.trinkets.client.events;


import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.EntityViewRenderEvent.FogDensity;
import net.minecraftforge.client.event.RenderBlockOverlayEvent;
import net.minecraftforge.client.event.RenderBlockOverlayEvent.OverlayType;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import xzeroair.trinkets.api.TrinketHelper;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.magic.MagicStats;
import xzeroair.trinkets.client.gui.hud.link.LinkedVitalityHud;
import xzeroair.trinkets.client.gui.hud.mana.ManaGui;
import xzeroair.trinkets.client.gui.hud.mana.ManaHud;
import xzeroair.trinkets.events.DamageModifierEventHandler;
import xzeroair.trinkets.events.EventBaseHandler;
import xzeroair.trinkets.items.trinkets.TrinketSeaStone;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.TrinketsRegistryNames;

public class ScreenOverlayEvents extends EventBaseHandler {

    public static ScreenOverlayEvents instance = new ScreenOverlayEvents();

    private final Minecraft mc = Minecraft.getMinecraft();
    private final ManaGui manaGui = new ManaGui(this.mc);
    private final LinkedVitalityHud linkedVitalityHud = new LinkedVitalityHud(this.mc);

    private float mana = 0;
    private float maxMana = 0;

    private float manaCost = 0;
    private int manaCostSyncTimeout = 0;
    private int manaCostFlashTicks = 0;
    private boolean manaCostFlashing;
    private boolean manaCostAffinity = true;
    private float manaCostFlashInterval = 10F;

    private int updateCounter = 0;

    public void SyncMana(float mana, int bonusMana, float maxMana) {
        this.setMana(mana);
        this.setMaxMana(maxMana);
    }

    public void SyncCost(float cost) {
        this.setCost(cost);
    }

    public void SyncCost(float cost, boolean flashing) {
        this.setCost(cost, flashing);
    }

    public void SyncCost(float cost, boolean flashing, boolean useAffinity) {
        this.setCost(cost, flashing);
        this.manaCostAffinity = useAffinity;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (this.mc.player == null || this.mc.world == null) {
            this.setCost(0);
            return;
        }
        if (this.mc.isGamePaused()) {
            return;
        }
        this.updateManaCostSyncTimeout();
        if (this.manaCostFlashing) {
            // Render partial ticks provide the timing between client ticks.
            this.manaCostFlashTicks = (this.manaCostFlashTicks + 1) % 20;
        }
    }


    @SubscribeEvent
    public void renderGameOverlayPreEvent(RenderGameOverlayEvent.Pre event) {
        if (TrinketsConfig.CLIENT.MANA_BAR_HUD.rendLocPre) {
            this.renderManaBar(event);
        }
    }

    @SubscribeEvent
    public void renderGameOverlayPostEvent(RenderGameOverlayEvent.Post event) {
        if (!this.isEventCanceled(event) && event.getType() == RenderGameOverlayEvent.ElementType.ALL) {
            this.linkedVitalityHud.render(event.getResolution());
        }
        if (!TrinketsConfig.CLIENT.MANA_BAR_HUD.rendLocPre) {
            this.renderManaBar(event);
        }
    }

    private void renderManaBar(RenderGameOverlayEvent event) {
        if (this.isEventCanceled(event) || !(event.getType() == RenderGameOverlayEvent.ElementType.ALL) || !TrinketsConfig.CLIENT.MANA_BAR_HUD.shown || !TrinketsConfig.SERVER.MAGIC.mana_enabled) {
            return;
        }
        final MagicStats stats = Capabilities.getMagicStats(Minecraft.getMinecraft().player);
        if (stats != null) {
            this.setMana(stats.getMana());
            this.setMaxMana(stats.getMaxMana());
        }
        if (!this.needMana() && (this.getCost() <= 0)) {
            if (this.updateCounter()) {
                if (!(Minecraft.getMinecraft().currentScreen instanceof ManaHud)) {
                    if ((this.getMaxMana() <= 0) || !TrinketsConfig.CLIENT.MANA_BAR_HUD.always_shown) {
                        return;
                    }
                }
            }
        } else {
            this.resetCounter();
        }
        final int h = event.getResolution().getScaledHeight();
        final int w = event.getResolution().getScaledWidth();
        final int xPos;
        final int yPos;
        if (TrinketsConfig.CLIENT.MANA_BAR_HUD.usePixelPosition) {
            xPos = TrinketsConfig.CLIENT.MANA_BAR_HUD.xPixels;
            yPos = TrinketsConfig.CLIENT.MANA_BAR_HUD.yPixels;
        } else {
            final double x = TrinketsConfig.CLIENT.MANA_BAR_HUD.translatedX;
            final double y = TrinketsConfig.CLIENT.MANA_BAR_HUD.translatedY;
            xPos = (int) Math.round(w * x);
            yPos = (int) Math.round(h * y);
        }
        GlStateManager.pushMatrix();
        float cost = this.getDisplayedCost(event.getPartialTicks());
        if (stats != null && cost > 0F) {
            cost = stats.getManaCost(cost, this.manaCostAffinity);
        }
        this.manaGui.renderManaGui(event, MathHelper.clamp(xPos, 0, w), MathHelper.clamp(yPos, 0, h), this.updateCounter, this.getMana(), this.getMaxMana(), cost);
        GlStateManager.popMatrix();
    }

    private boolean updateCounter() {
        if (this.updateCounter < 80) {
            ++this.updateCounter;
        }
        return this.updateCounter >= 80;
    }

    public int getUpdateCounter() {
        return this.updateCounter;
    }

    private void resetCounter() {
        this.updateCounter = 0;
    }

    private void updateManaCostSyncTimeout() {
        if ((this.manaCost > 0) && (this.manaCostSyncTimeout > 0) && (--this.manaCostSyncTimeout <= 0)) {
            this.setCost(0);
        }
    }

    private void setMana(float mana) {
        if (this.mana != mana) {
            this.mana = mana;
            this.resetCounter();
        }
    }

    private void setMaxMana(float maxMana) {
        if (this.maxMana != maxMana) {
            this.maxMana = maxMana;
            this.resetCounter();
        }
    }

    private boolean needMana() {
        return this.getMana() != this.getMaxMana();
    }

    private float getMana() {
        return this.mana;
    }

    private float getMaxMana() {
        return this.maxMana;
    }

    private float getCost() {
        return this.manaCost;
    }

    private float getDisplayedCost(float partialTicks) {
        float phase = (this.manaCostFlashTicks + partialTicks) % (this.manaCostFlashInterval * 2F);
        return !this.manaCostFlashing || phase < this.manaCostFlashInterval ? this.getCost() : 0F;
    }

    private void setCost(float cost) {
        this.setCost(cost, false);
    }

    private void setCost(float cost, boolean flashing) {
        this.manaCostAffinity = true;
        flashing = cost > 0F && flashing;
        this.manaCostSyncTimeout = cost > 0 ? 20 : 0;
        if (this.manaCostFlashing != flashing || (this.manaCost > 0F) != (cost > 0F)) {
            this.manaCostFlashTicks = 0;
        }
        this.manaCostFlashing = flashing;
        if (this.manaCost != cost) {
            this.manaCost = cost;
            this.resetCounter();
        }
    }

    public void renderFogDensityEvent(FogDensity event) {
        if (event.getEntity() instanceof EntityPlayer && event.getState().getMaterial() == Material.WATER) {
            final EntityPlayer player = (EntityPlayer) event.getEntity();
            final boolean hasAffinity = TrinketHelper.entityHasAbility(player, TrinketsRegistryNames.ModAbilities.AFFINITY_WATER);
            if (hasAffinity) {
                // A canceled FogDensity event bypasses vanilla's water fog-mode setup.
                GlStateManager.setFog(GlStateManager.FogMode.EXP);
                this.cancelEvent(event);
                event.setDensity(0);
            }
        }
    }

    @SubscribeEvent
    public void renderBlockOverlay(RenderBlockOverlayEvent event) {
        final OverlayType overlay = event.getOverlayType();
        if (overlay == OverlayType.FIRE) {
            if (Capabilities.getEntityProperties(event.getPlayer(), false, (properties, protectedFromBurning) -> DamageModifierEventHandler.isProtectedFromBurning(properties))) {
                this.cancelEvent(event);
            }
        } else if (overlay == OverlayType.WATER) {
            final boolean hasSeaStone = !TrinketHelper.getAccessory(event.getPlayer(), acc -> acc.getItem() instanceof TrinketSeaStone)
                    .isEmpty();
            final boolean hasWaterAffinity = TrinketHelper.entityHasAbility(event.getPlayer(), TrinketsRegistryNames.ModAbilities.AFFINITY_WATER);
            if (hasSeaStone || hasWaterAffinity) {
                this.cancelEvent(event);
            }
        }
    }
}
