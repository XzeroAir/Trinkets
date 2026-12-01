package xzeroair.trinkets.client.model;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.TrinketsRegistryNames;

@SideOnly(Side.CLIENT)
public class EnderQueenCrownModel extends HeadItemModel {

    public static EnderQueenCrownModel INSTANCE = new EnderQueenCrownModel();

    public EnderQueenCrownModel() {
        super(new ResourceLocation(Reference.MODID, TrinketsRegistryNames.ModItems.ENDER_TIARA),
                new ResourceLocation(Reference.MODID, TrinketsRegistryNames.ModItems.ENDER_TIARA + "_model"));
        this.offsetX = -8F;
        this.offsetY = 1.8F;
        this.offsetZ = -4.8F;
        this.helmetOffsetY = 0.07D;
        this.helmetOffsetZ = -0.04D;
    }

    @Override
    public boolean shouldRenderHelmet() {
        return super.shouldRenderHelmet() && TrinketsConfig.CLIENT.ITEMS.ENDER_CROWN.RENDER && TrinketsConfig.CLIENT.ITEMS.ENDER_CROWN.RENDER_HELMET;
    }

    public static void bakeModels(ModelBakeEvent event) {
        INSTANCE.bake(event);
    }
}
