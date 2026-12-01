package xzeroair.trinkets.items.trinkets;

import com.google.common.collect.Multimap;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.api.TrinketHelper;
import xzeroair.trinkets.api.TrinketHelper.SlotInformation.ItemHandlerType;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.client.model.EnderQueenCrownModel;
import xzeroair.trinkets.init.Elements;
import xzeroair.trinkets.items.base.AccessoryBase;
import xzeroair.trinkets.traits.abilities.AbilityEnderChest;
import xzeroair.trinkets.traits.abilities.AbilityEnderQueen;
import xzeroair.trinkets.traits.abilities.compat.enhancedvisuals.AbilityEnhancedVisualsStatic;
import xzeroair.trinkets.traits.abilities.interfaces.IAbilityInterface;
import xzeroair.trinkets.traits.elements.Element;
import xzeroair.trinkets.util.ConstantsLang;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.compat.enhancedvisuals.EnhancedVisualsCompat;
import xzeroair.trinkets.util.config.ClientConfig.ClientConfigItems.ClientConfigEnderCrown;
import xzeroair.trinkets.util.config.compat.ConfigDDD;
import xzeroair.trinkets.util.config.trinkets.ConfigEnderCrown;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.helpers.StringUtils;
import xzeroair.trinkets.util.helpers.TranslationHelper;
import xzeroair.trinkets.util.helpers.TranslationHelper.KeyEntry;
import xzeroair.trinkets.util.helpers.TranslationHelper.OptionEntry;

import javax.annotation.Nonnull;
import java.util.List;

public class TrinketEnderTiara extends AccessoryBase {

    protected final ConfigEnderCrown CONFIG = TrinketsConfig.SERVER.ITEMS.ENDER_CROWN;
    protected final ClientConfigEnderCrown clientConfig = TrinketsConfig.CLIENT.ITEMS.ENDER_CROWN;

    public TrinketEnderTiara(String name) {
        super(name);
        this.setUUID("a45dbc1c-17e9-40b4-b6a3-09dea74355b7");
    }

    @Override
    public void initAbilities(ItemStack stack, EntityLivingBase entity, @Nonnull List<IAbilityInterface> abilities) {
        abilities.add(new AbilityEnderQueen(this.CONFIG.ABILITIES.ENDER_QUEEN));
        abilities.add(new AbilityEnderChest(this.CONFIG.ABILITIES.ENDER_QUEEN));
        this.addSurvivalAbilities(stack, entity, abilities, this.getPrimaryElement(stack), this.CONFIG.COMPAT.SURVIVAL);
        if (EnhancedVisualsCompat.isModEnabled()) {
            abilities.add(new AbilityEnhancedVisualsStatic(this.CONFIG.ABILITIES.EXTERNAL.ENDER_EYES));
        }
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(@Nonnull World world, @Nonnull EntityPlayer player, @Nonnull EnumHand hand) {
        final ActionResult<ItemStack> result = super.onItemRightClick(world, player, hand);
        if (EntityHelper.isServerWorld(world) && !player.isSneaking()) {
            Capabilities.getTrinketProperties(player.getHeldItem(hand), prop -> {
                final TranslationHelper helper = TranslationHelper.INSTANCE;
                final String mode = new TextComponentTranslation(ConstantsLang.ABILITY_ENDER_QUEEN_TELEPORT).getFormattedText();
                final KeyEntry toggle = new OptionEntry("toggle", true, helper.toggleCheckTranslation(prop.mainAbility()));
                StringUtils.sendStatusMessageToPlayer(player, helper.formatAddVariables(mode, toggle), true);
            });
        }
        return result;
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(@Nonnull EntityEquipmentSlot slot, @Nonnull ItemStack stack) {
        return super.getAttributeModifiers(slot, stack);
    }

    @Override
    public EntityEquipmentSlot getEquipmentSlot(@Nonnull ItemStack stack) {
        return EntityEquipmentSlot.HEAD;
    }

    @Override
    public boolean isValidArmor(@Nonnull ItemStack stack, @Nonnull EntityEquipmentSlot armorType, @Nonnull Entity entity) {
        boolean alreadyEquipped = (entity instanceof EntityLivingBase) && TrinketHelper.AccessoryCheck((EntityLivingBase) entity, this);
        return !alreadyEquipped && super.isValidArmor(stack, armorType, entity);
    }

    @Override
    public boolean canEquipAccessory(ItemStack stack, EntityLivingBase player) {
        return TrinketHelper.getHead(player, (s) -> s.isItemEqual(stack))
                .isEmpty() && super.canEquipAccessory(stack, player);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(@Nonnull EntityLivingBase entityLiving, @Nonnull ItemStack itemStack, @Nonnull EntityEquipmentSlot armorSlot, @Nonnull ModelBiped _default) {
        if (EnderQueenCrownModel.INSTANCE.shouldRenderHelmet() && armorSlot == EntityEquipmentSlot.HEAD && !itemStack.isEmpty()) {
            return EnderQueenCrownModel.INSTANCE.getHelmet(_default);
        }
        return super.getArmorModel(entityLiving, itemStack, armorSlot, _default);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void playerRenderLayer(ItemStack stack, EntityLivingBase player, RenderPlayer renderer, boolean isSlim, float partialTicks, float scale) {
        if (!this.clientConfig.RENDER) {
            return;
        }
        EnderQueenCrownModel.INSTANCE.renderAccessory(player, renderer.getMainModel(), partialTicks, scale);
    }

    @Override
    public Element getPrimaryElement() {
        return Elements.VOID;
    }

    @Override
    public String[] getAttributeConfig() {
        return this.CONFIG.ATTRIBUTES;
    }

    @Override
    public String[] getEffectsToRemove() {
        return this.CONFIG.EFFECTS_TO_REMOVE;
    }

    @Override
    public String[] getEffectsToAdd() {
        return this.CONFIG.EFFECTS_TO_ADD;
    }

    @Override
    public ConfigDDD getDDDConfig(ItemStack stack) {
        return this.CONFIG.COMPAT.DDD;
    }

    @Override
    public String[] getDamageTypesToIgnoreConfig() {
        return this.CONFIG.DAMAGE_TYPES_TO_IGNORE;
    }

    @Override
    public boolean ItemEnabled() {
        return this.CONFIG.ENABLED;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerModels() {
        final ModelResourceLocation normal = new ModelResourceLocation(this.getRegistryName().toString(), "inventory");
        final ModelResourceLocation model = new ModelResourceLocation(this.getRegistryName()
                .toString() + "_model", "inventory");
        ModelBakery.registerItemVariants(this, normal, model);
        ModelLoader.setCustomMeshDefinition(this, stack -> Capabilities.getTrinketProperties(stack, normal, (prop, tex) -> {
            if (prop.getSlotInfo().getHandlerType().equals(ItemHandlerType.HEAD)) {
                return model;
            } else {
                return tex;
            }
        }));
    }
}
