package xzeroair.trinkets.util.helpers;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.PlayerDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.api.TrinketHelper;
import xzeroair.trinkets.api.TrinketHelper.SlotInformation.ItemHandlerType;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.InventoryContainerCapability.TrinketContainerProvider;
import xzeroair.trinkets.container.TrinketContainerHandler;
import xzeroair.trinkets.network.NetworkHandler;
import xzeroair.trinkets.network.SyncItemDataPacket;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.compat.baubles.BaublesHelper;

import java.util.List;
import java.util.function.BiConsumer;

public class TrinketContainerHelper {

    private static boolean shouldHandleBaubles() {
        return Trinkets.MOD_COMPAT.Baubles;
    }

    private static boolean shouldHandleTrinkets() {
        return !Trinkets.MOD_COMPAT.Baubles || TrinketsConfig.SERVER.GUI.ENABLED;
    }

    private static void forEachTrinketSlot(EntityLivingBase entity, BiConsumer<ItemStack, Integer> consumer) {
        TrinketHelper.getTrinketHandler(entity, handler -> {
            for (int i = 0; i < handler.getSlots(); i++) {
                consumer.accept(handler.getStackInSlot(i), i);
            }
        });
    }

    public static void onPlayerLogin(PlayerLoggedInEvent event) {
        final EntityPlayer player = event.player;
        final World world = player.getEntityWorld();
        if (world != null) {
            final boolean client = EntityHelper.isClientWorld(world);
            TrinketHelper.forEachAccessory(player, (stack, item) -> {
                if (!client && (world instanceof WorldServer)) {
                    Capabilities.getTrinketProperties(stack, properties -> properties.itemEquipped(player));
                }
                item.eventPlayerLogin(stack, player);
            });

        }
    }

    public static void onEntityJoin(EntityJoinWorldEvent event) {
        if (!shouldHandleTrinkets()) {
            return;
        }
        final Entity entity = event.getEntity();
        if (entity instanceof EntityPlayerMP) {
            final EntityPlayerMP player = (EntityPlayerMP) entity;
            final World world = event.getWorld();
            if (world != null) {
                final boolean client = EntityHelper.isClientWorld(world);
                forEachTrinketSlot(player, (stack, slot) -> {
                    if (!client && (world instanceof WorldServer)) {
                        if (stack.isEmpty()) {
                            final SyncItemDataPacket packet = new SyncItemDataPacket(player, stack, stack.getTagCompound(), slot, ItemHandlerType.TRINKETS, true, false);
                            NetworkHandler.sendTo(packet, player);
                        } else {
                            Capabilities.getTrinketProperties(stack, properties -> properties.sendInformationToPlayer(player));
                        }
                    }
                });

            }
        }
    }

    public static void onPlayerLogout(PlayerLoggedOutEvent event) {
        final EntityPlayer player = event.player;
        TrinketHelper.forEachAccessory(player, (stack, item) -> item.eventPlayerLogout(stack, player));

    }

    public static void onStartTracking(PlayerEvent.StartTracking event) {
        final EntityPlayer player = event.getEntityPlayer();
        final Entity target = event.getTarget();
        final World world = player.getEntityWorld();
        if (EntityHelper.isServerWorld(world) && (world instanceof WorldServer) && (target instanceof EntityPlayer)) {
            final EntityPlayer targetPlayer = (EntityPlayer) target;
            if (shouldHandleBaubles()) {
                BaublesHelper.syncSlots(targetPlayer, player);
            }
            if (shouldHandleTrinkets()) {
                forEachTrinketSlot(targetPlayer, (stack, slot) -> {
                    if (stack.isEmpty()) {
                        final SyncItemDataPacket packet = new SyncItemDataPacket(targetPlayer, stack, stack.getTagCompound(), slot, ItemHandlerType.TRINKETS, true, false);
                        NetworkHandler.sendTo(packet, (EntityPlayerMP) player);
                    } else {
                        Capabilities.getTrinketProperties(stack, properties -> properties.sendInformationToPlayer(targetPlayer, player));
                    }
                });
            }
        }
    }

    public static void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
        final EntityPlayer player = event.player;
        TrinketHelper.forEachAccessory(player, (stack, item) -> item.eventPlayerChangedDimension(stack, player, event.fromDim, event.toDim));

    }

    public static void onPlayerDrops(PlayerDropsEvent event) {
        if (shouldHandleTrinkets() && (event.getEntity() instanceof EntityPlayer) && EntityHelper.isServerWorld(event.getEntity()) && !event.getEntity()
                .getEntityWorld()
                .getGameRules()
                .getBoolean("keepInventory")) {
            dropItemsAt(event.getEntityPlayer(), event.getDrops(), event.getEntityPlayer());
        }
    }

    public static void dropItemsAt(EntityPlayer player, List<EntityItem> drops, Entity entity) {
        TrinketHelper.getTrinketHandler(player, trinkets -> {
            for (int i = 0; i < trinkets.getSlots(); i++) {
                final ItemStack stack = trinkets.getStackInSlot(i);
                if (!stack.isEmpty()) {
                    final EntityItem item = new EntityItem(entity.getEntityWorld(), entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ, stack.copy());
                    item.setPickupDelay(40);
                    final float f1 = entity.getEntityWorld().rand.nextFloat() * 0.5F;
                    final float f2 = entity.getEntityWorld().rand.nextFloat() * (float) Math.PI * 2.0F;
                    item.motionX = -MathHelper.sin(f2) * f1;
                    item.motionZ = MathHelper.cos(f2) * f1;
                    item.motionY = 0.20000000298023224D;
                    drops.add(item);
                    trinkets.setStackInSlot(i, ItemStack.EMPTY);
                }
            }
        });
    }

    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!shouldHandleTrinkets()) {
            return;
        }
        try {
            final TrinketContainerHandler original = (TrinketContainerHandler) event.getOriginal()
                    .getCapability(TrinketContainerProvider.containerCap, null);
            final NBTTagCompound nbt = original.serializeNBT();
            final TrinketContainerHandler clone = (TrinketContainerHandler) event.getEntityPlayer()
                    .getCapability(TrinketContainerProvider.containerCap, null);
            clone.deserializeNBT(nbt);
        } catch (final Exception e) {

        }
    }
}
