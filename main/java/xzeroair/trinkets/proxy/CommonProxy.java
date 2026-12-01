package xzeroair.trinkets.proxy;


import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.IGuiHandler;
import net.minecraftforge.fml.relauncher.Side;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.container.TrinketInventoryContainer;
import xzeroair.trinkets.events.*;
import xzeroair.trinkets.init.ModEntities;
import xzeroair.trinkets.init.ModSounds;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.compat.OreDictionaryCompat;
import xzeroair.trinkets.util.compat.ddd.DDDCompat;
import xzeroair.trinkets.util.compat.elenaidodge.ElenaiDodgeCompat;
import xzeroair.trinkets.util.compat.firstaid.FirstAidDamageEvent;
import xzeroair.trinkets.util.helpers.EntityHelper;

@EventBusSubscriber
public class CommonProxy implements IGuiHandler {

    public Side getSide() {
        return Side.SERVER;
    }

    public void preInit(FMLPreInitializationEvent e) {

        // Register T&B content

        // Event handlers
        ModEntities.registerEntities();
        // Optional mod compatibility

    }

    public void init(FMLInitializationEvent e) {
        OreDictionaryCompat.registerOres();

        ModSounds.init();

        this.registerEvent(PlayerEventHandler.instance);
        this.registerEvent(InteractionHandler.instance);
        this.registerEvent(PotionHandler.instance);

        this.registerEvent(EnderQueenHandler.instance);

        this.registerEvent(CombatHandler.instance);

        this.registerEvent(MovementHandler.instance);

        this.registerEvent(BlockBreakEvents.instance);

        DDDCompat.init();
        if (Trinkets.MOD_COMPAT.FirstAid) {
            this.registerEvent(FirstAidDamageEvent.instance);
        }
        if (Trinkets.MOD_COMPAT.ElenaiDodge1 && TrinketsConfig.compat.ELENAI_DODGE) {
            this.registerEvent(ElenaiDodgeCompat.instance);
        }
    }

    public void postInit(FMLPostInitializationEvent e) {
    }

    public void renderEffect(int effectID, World world, double x, double y, double z, double x2, double y2, double z2, int color, float alpha, float intensity) {
    }

    public void registerItemRenderer(Item item, int meta, String id) {
    }

    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }

    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (world instanceof WorldServer) {
            switch (ID) {
                case Reference.GUI:
                    return new TrinketInventoryContainer(player.inventory, EntityHelper.isServerWorld(world), player);
                default:
                    return null;
            }
        }
        return null;
    }

    protected void registerClientOnlyEvent(Object object) {
    }

    protected void registerServerOnlyEvent(Object object) {
        if (FMLCommonHandler.instance().getSide() == Side.SERVER) {
            this.registerEvent(object);
        }
    }

    protected void registerEvent(Object object) {
        MinecraftForge.EVENT_BUS.register(object);
    }
}
