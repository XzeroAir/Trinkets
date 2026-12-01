package xzeroair.trinkets.client.events;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.PlayerSPPushOutOfBlocksEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.api.TrinketHelper;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.race.KeybindHandler.keyEnum;
import xzeroair.trinkets.client.keybinds.ModKeyBindings;
import xzeroair.trinkets.entity.EntityAlphaWolf;
import xzeroair.trinkets.events.EventBaseHandler;
import xzeroair.trinkets.init.ModItems;
import xzeroair.trinkets.network.NetworkHandler;
import xzeroair.trinkets.network.trinketcontainer.OpenTrinketGui;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.TrinketsRegistryNames;

import javax.annotation.Nonnull;

@SideOnly(Side.CLIENT)
public class EventHandlerClient extends EventBaseHandler {

    public static final EventHandlerClient instance = new EventHandlerClient();


    @SubscribeEvent
    public void clientTickEvent(TickEvent.ClientTickEvent event) {
        if ((event.side == Side.CLIENT) && (event.phase == Phase.START)) {
            final EntityPlayerSP player = Minecraft.getMinecraft().player;
            this.handleTrinketContainerKeybind(player);
        }
        if (event.phase == Phase.END) {
            final EntityPlayerSP accessoryPlayer = Minecraft.getMinecraft().player;
            if (accessoryPlayer != null && accessoryPlayer.isEntityAlive() && accessoryPlayer.getEntityWorld() != null) {
                TrinketHelper.forEachAccessory(accessoryPlayer, (stack, item) -> item.eventClientTick(stack, accessoryPlayer));
            }
            if (!FMLClientHandler.instance().getClient().inGameHasFocus) {
                return;
            }
            final EntityPlayerSP player = Minecraft.getMinecraft().player;
            if ((player != null) && (player.getEntityWorld() != null)) {
                Capabilities.getEntityProperties(player, prop -> {
                    prop.getKeybindHandler().handleClientInput();
                });
            }
        }
    }

    public void handleTrinketContainerKeybind(EntityPlayerSP player) {
        if ((player != null) && TrinketsConfig.getClientStore().TRINKET_CONTAINER_ENABLED && ModKeyBindings.TRINKET_GUI.isPressed()) {
            NetworkHandler.sendToServer(new OpenTrinketGui(Reference.GUI));
        }
    }

    /** Retained for callers of the old client helper; normal jumping belongs to the mount. */
    public void handleAlphaWolfJump(EntityPlayerSP player) {
        try {
            if (player.isRiding()) {
                final Entity mount = player.getRidingEntity();
                if (mount instanceof EntityAlphaWolf) {
                    final EntityAlphaWolf wolf = (EntityAlphaWolf) mount;
                    wolf.setJumping(Capabilities.getEntityProperties(player, false,
                            (prop, rtn) -> prop.getKeybindHandler().isMovementInputDown(keyEnum.JUMP)));
                }
            }
        } catch (final Exception e) {
            e.printStackTrace();
        }
    }

    @SubscribeEvent
    public void onCollideWithBlock(@Nonnull PlayerSPPushOutOfBlocksEvent event) {
        final EntityPlayer player = event.getEntityPlayer();
        Capabilities.getEntityProperties(player, prop -> {
            // Vanilla samples whole-block headspace, which can reject a fitting resized body.
            // Keep its recovery when the actual box intersects a block or another mod owns size.
            if (prop.getRaceHandler().canApplySize()
                    && (player.width != prop.getDefaultWidth() || player.height != prop.getDefaultHeight())
                    && player.getEntityWorld().getCollisionBoxes(player, player.getEntityBoundingBox()).isEmpty()) {
                this.cancelEvent(event);
            }
        });
    }

    @SubscribeEvent
    public void onSoundPlayback(PlaySoundEvent event) {
        if (!event.getSound().getSoundLocation().toString().contentEquals(Reference.MINECRAFT_ENDER_MAN_SCREAM)) {
            return;
        }
        final EntityPlayerSP player = Minecraft.getMinecraft().player;
        if ((player == null) || (player.getEntityWorld() == null)) {
            return;
        }
        boolean hasAbility = TrinketHelper.entityHasAbility(player, TrinketsRegistryNames.ModAbilities.ENDER_QUEEN);
        if (hasAbility) {
            event.setResultSound(null);
            return;
        }
        boolean hasArmorEquipped = !(TrinketHelper.getHead(player, stack -> (stack.getItem()
                .getRegistryName()
                .toString()
                .compareTo(Reference.MODID + ":" + TrinketsRegistryNames.ModItems.ENDER_TIARA) == 0)).isEmpty());
        if (hasArmorEquipped) {
            event.setResultSound(null);
            return;
        }
        if (TrinketHelper.AccessoryCheck(player, ModItems.trinkets.TrinketEnderTiara)) {
            event.setResultSound(null);
        }
    }
}
