package xzeroair.trinkets.traits.abilities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.StatList;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.magic.MagicStats;
import xzeroair.trinkets.client.keybinds.ModKeyBindings;
import xzeroair.trinkets.traits.abilities.interfaces.IKeyBindInterface;
import xzeroair.trinkets.util.ConstantsLang;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.TrinketsRegistryNames;
import xzeroair.trinkets.util.config.ConfigHelper;
import xzeroair.trinkets.util.config.abilities.ConfigAbilityEnderQueen;
import xzeroair.trinkets.util.helpers.EntityHelper;
import xzeroair.trinkets.util.helpers.TranslationHelper;
import xzeroair.trinkets.util.helpers.TranslationHelper.KeyBindEntry;
import xzeroair.trinkets.util.helpers.TranslationHelper.LangEntry;
import xzeroair.trinkets.util.helpers.TranslationHelper.OptionEntry;

public class AbilityEnderChest extends Ability implements IKeyBindInterface {

    protected ConfigAbilityEnderQueen CONFIG;
    protected String COST;
    protected boolean USE_AFFINITY;

    public AbilityEnderChest() {
        this(TrinketsConfig.SERVER.ABILITIES.ENDER_QUEEN);
    }

    public AbilityEnderChest(ConfigAbilityEnderQueen config) {
        super(TrinketsRegistryNames.ModAbilities.ENDER_CHEST);
        this.CONFIG = config;
        this.COST = config.CHEST_COST;
        this.USE_AFFINITY = config.CHEST_USE_AFFINITY;
        this.setAbilityEnabled(config.ENABLED && config.ENDER_CHEST);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getKey() {
        return ModKeyBindings.ENDER_CHEST.getDisplayName();
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected String addCustomDescriptionTags(TranslationHelper helper, String text, int renderMode, int renderID, int compatID) {
        return helper.formatAddVariables(text, renderID,
                new KeyBindEntry("chestkey", ModKeyBindings.ENDER_CHEST.getDisplayName()),
                new LangEntry(ConstantsLang.TOOLTIP_MAGIC, "cost"),
                new LangEntry(ConstantsLang.TOOLTIP_MAGIC, "affinity"),
                new LangEntry(ConstantsLang.TOOLTIP_MAGIC, "fixed"),
                new OptionEntry("cost", true, this.COST),
                new OptionEntry("affinity", this.USE_AFFINITY, ""),
                new OptionEntry("fixed", !this.USE_AFFINITY, ""));
    }

    @Override
    public boolean onKeyPress(Entity entity, boolean Aux) {
        if (!(entity instanceof EntityPlayerMP) || !EntityHelper.isServerWorld(entity) || !this.CONFIG.ENABLED || !this.CONFIG.ENDER_CHEST) {
            return true;
        }
        EntityPlayerMP player = (EntityPlayerMP) entity;
        if (!player.isEntityAlive() || player.isSpectator()) {
            return true;
        }
        MagicStats magic = Capabilities.getMagicStats(player);
        if (magic == null) {
            return true;
        }
        float cost = ConfigHelper.resolveManaCost(this.CONFIG.CHEST_COST, magic.getMaxMana());
        if (!Float.isFinite(cost)) {
            player.sendStatusMessage(new TextComponentTranslation(ConstantsLang.ABILITY_INVALID_COST, new TextComponentTranslation(this.getTranslationKey() + ".name")), true);
            return true;
        }
        float payable = magic.getManaCost(cost, this.CONFIG.CHEST_USE_AFFINITY);
        if (!Float.isFinite(payable)) {
            player.sendStatusMessage(new TextComponentTranslation(ConstantsLang.ABILITY_NO_AFFINITY, new TextComponentTranslation(this.getTranslationKey() + ".name")), true);
            return true;
        }
        if (!magic.canSpendMana(cost, this.CONFIG.CHEST_USE_AFFINITY)) {
            player.sendStatusMessage(new TextComponentTranslation(ConstantsLang.ABILITY_NO_MANA, new TextComponentTranslation(this.getTranslationKey() + ".name"), payable, magic.getMana()), true);
            return true;
        }
        if (magic.spendMana(cost, this.CONFIG.CHEST_USE_AFFINITY)) {
            player.displayGUIChest(player.getInventoryEnderChest());
            player.addStat(StatList.ENDERCHEST_OPENED);
        }
        return true;
    }

    @Override
    public NBTTagCompound sendAbilityData() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("COST", this.CONFIG.CHEST_COST);
        tag.setBoolean("USE_AFFINITY", this.CONFIG.CHEST_USE_AFFINITY);
        return tag;
    }

    @Override
    public void loadDataCache(NBTTagCompound tag) {
        if (tag.hasKey("COST", 8)) {
            this.COST = tag.getString("COST");
        }
        if (tag.hasKey("USE_AFFINITY", 1)) {
            this.USE_AFFINITY = tag.getBoolean("USE_AFFINITY");
        }
    }
}
