package xzeroair.trinkets.client.gui;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.network.IGuiHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.container.TrinketInventoryContainer;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.helpers.EntityHelper;

public class GuiHandler implements IGuiHandler {

    @Override
    @SideOnly(Side.CLIENT)
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (world instanceof WorldClient) {
            switch (ID) {
                case Reference.GUI:
                    return new TrinketGui(player);
            }
        }
        return null;
    }

    @Override
    @SideOnly(Side.SERVER)
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (world instanceof WorldServer) {
            switch (ID) {
                case Reference.GUI:
                    return new TrinketInventoryContainer(player.inventory, EntityHelper.isServerWorld(world), player);
            }
        }
        return null;
    }
}