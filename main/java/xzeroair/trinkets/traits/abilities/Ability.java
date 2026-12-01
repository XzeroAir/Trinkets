package xzeroair.trinkets.traits.abilities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import xzeroair.trinkets.enums.EnumModCompat;
import xzeroair.trinkets.enums.EnumRenderLocation;
import xzeroair.trinkets.traits.AbilityHandler.AbilityHolder;
import xzeroair.trinkets.traits.abilities.interfaces.IAbilityInterface;
import xzeroair.trinkets.traits.elements.Element;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.handlers.TickHandler;
import xzeroair.trinkets.util.helpers.TranslationHelper;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class Ability implements IAbilityInterface {


    protected static final String UNKNOWN_SOURCE = "UNKNOWN_SOURCE";
    protected static final String REMOVE_TAG = "BEGONE_THOT";
    protected static final String COST_TAG = "COST";
    protected static final String DAMAGE_TAG = "DAMAGE";
    protected static final String FREQUENCY_TAG = "FREQUENCY";
    protected static final String COOLDOWN_TAG = "COOLDOWN";

    protected ResourceLocation regName;
    private String uuid, translationKey;
    private boolean enabled, changed, firstUpdate, removeAbility;
    protected Random random = Reference.random;
    protected TickHandler tickHandler;
    protected AbilityHolder abilityHolder;
    protected Element requiredElement;
    protected String SOURCE;

    public Ability() {
        this.tickHandler = new TickHandler();
        this.enabled = true;
        this.firstUpdate = true;
        this.changed = false;
        this.SOURCE = UNKNOWN_SOURCE;
        this.removeAbility = false;
        this.setTranslationKey(this.getClass().getSimpleName());
        this.setRegistryName(this.getClass().getCanonicalName());
    }

    public Ability(String name) {
        this(Reference.MODID, name);
    }

    public Ability(String modID, String name) {
        this.tickHandler = new TickHandler();
        this.enabled = true;
        this.firstUpdate = true;
        this.changed = false;
        this.SOURCE = UNKNOWN_SOURCE;
        this.removeAbility = false;
        this.setTranslationKey(name);
        this.setRegistryName(modID, name);
    }


    @Override
    public boolean hasChanged() {
        return this.changed;
    }

    @Override
    public IAbilityInterface setChanged(boolean change) {
        if (this.changed != change) {
            this.changed = change;
        }
        return this;
    }

    @Override
    public boolean isAbilityEnabled() {
        return enabled;
    }

    @Override
    public IAbilityInterface setAbilityEnabled(boolean enabled) {
        if (this.enabled != enabled) {
            this.enabled = enabled;
        }
        return this;
    }

    @Override
    public boolean isFirstUpdate() {
        return this.firstUpdate;
    }

    @Override
    public IAbilityInterface setFirstUpdate(boolean firstUpdate) {
        if (this.firstUpdate != firstUpdate) {
            this.firstUpdate = firstUpdate;
        }
        return this;
    }


    @Override
    public Ability setRequiredElement(Element requiredElement) {
        if (this.requiredElement != requiredElement) {
            this.requiredElement = requiredElement;
        }
        return this;
    }

    @Nullable
    @Override
    public Element getRequiredElement() {
        return this.requiredElement;
    }

    @Override
    public boolean shouldRemove() {
        return this.removeAbility;
    }

    @Override
    public Ability scheduleRemoval() {
        this.removeAbility = true;
        return this;
    }

    @Override
    public Ability cacheAbilityHolder(AbilityHolder holder) {
        this.abilityHolder = holder;
        return this;
    }

    @Override
    public AbilityHolder getAbilityHolder() {
        return this.abilityHolder;
    }

    @Nullable
    @Override
    public NBTTagCompound sendAbilityData() {
        return null;
    }

    public boolean sendMessageToPlayer(Entity entity) {
        return false;
    }

    @Override
    public void loadStorage(NBTTagCompound compound) {
    }


    @Override
    public ResourceLocation getRegistryName() {
        return this.regName;
    }

    protected Ability setRegistryName(String name) {
        String[] astring = new String[]{
                Reference.MODID,
                name
        };
        int i = name.indexOf(58);

        if (i >= 0) {
            astring[1] = name.substring(i + 1, name.length());

            if (i > 1) {
                astring[0] = name.substring(0, i);
            }
        }

        String modID = (astring[0] == null) || (astring.length == 0) ? Reference.MODID : astring[0].toLowerCase(Locale.ROOT);
        String abilityname = astring[1].toLowerCase(Locale.ROOT);

        return this.setRegistryName(modID, abilityname);
    }

    protected Ability setRegistryName(ResourceLocation name) {
        if (regName != null) {
            throw new IllegalStateException("Attempted to set registry name with existing registry name! New: " + name + " Old: " + this.getRegistryName());
        }
        regName = name;
        return this;
    }

    protected Ability setRegistryName(String modID, String name) {
        return this.setRegistryName(new ResourceLocation(modID, name));
    }

    @Override
    public String getUUID() {
        return this.uuid;
    }

    protected Ability setUUID(String uuid) {
        this.uuid = uuid;
        return this;
    }

    protected Ability setTranslationKey(String translationKey) {
        this.translationKey = translationKey;
        return this;
    }

    @Override
    public String getTranslationKey() {
        return Reference.MODID + ".ability." + this.translationKey;
    }

    @Override
    public String getDisplayName() {
        return new TextComponentTranslation(this.getTranslationKey() + ".name").getFormattedText();
    }

    @SideOnly(Side.CLIENT)
    protected String addCustomDescriptionTags(TranslationHelper helper, String key, int rendMod, int renderID, int compatID) {
        return helper.formatAddVariables(key, renderID);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getDescription(List<String> tooltips, int rendMod, int rendID) {
        final TranslationHelper helper = TranslationHelper.INSTANCE;

        if (rendID == EnumRenderLocation.ITEM.getId()) {
            String before_item = addCustomDescriptionTags(helper, "", rendMod, EnumRenderLocation.ITEM_BEFORE.getId(), EnumModCompat.NONE.getId());
            if (!before_item.isEmpty()) {
                tooltips.add(before_item);
            }
        } else if (rendID == EnumRenderLocation.GUI.getId()) {
            String before = addCustomDescriptionTags(helper, "", rendMod, EnumRenderLocation.GUI_BEFORE.getId(), EnumModCompat.NONE.getId());
            if (!before.isEmpty()) {
                tooltips.add(before);
            }
        } else {

        }

        for (int i = 1; i <= 10; i++) {
            final String string = helper.getLangTranslation(this.getTranslationKey() + ".tooltip" + i, (lang) -> {
                return addCustomDescriptionTags(helper, lang, rendMod, rendID, EnumModCompat.NONE.getId());
            });
            if (!helper.isStringEmpty(string)) {
                tooltips.add(string);
            }
        }

        if (rendID == EnumRenderLocation.ITEM.getId()) {
            String after_item = addCustomDescriptionTags(helper, "", rendMod, EnumRenderLocation.ITEM_AFTER.getId(), EnumModCompat.NONE.getId());
            if (!after_item.isEmpty()) {
                tooltips.add(after_item);
            }
        } else if (rendID == EnumRenderLocation.GUI.getId()) {
            String after_gui = addCustomDescriptionTags(helper, "", rendMod, EnumRenderLocation.GUI_AFTER.getId(), EnumModCompat.NONE.getId());
            if (!after_gui.isEmpty()) {
                tooltips.add(after_gui);
            }
        } else {

        }
    }


    public boolean isCreativePlayer(Entity entity) {
        final boolean flag = (entity instanceof EntityPlayer) && this.isCreativePlayer((EntityPlayer) entity);
        return flag;
    }

    public boolean isCreativePlayer(@Nonnull EntityPlayer player) {
        final boolean flag = player.isCreative() || player.isSpectator();
        return flag;
    }

    public boolean isCreativeFlying(Entity entity) {
        final boolean flag = (entity instanceof EntityPlayer) && this.isCreativeFlying(((EntityPlayer) entity));
        return flag;
    }

    public boolean isCreativeFlying(@Nonnull EntityPlayer player) {
        final boolean flag = player.capabilities.isFlying;
        return flag;
    }

    public boolean isSpectator(Entity entity) {
        final boolean flag = (entity instanceof EntityPlayer) && this.isSpectator(((EntityPlayer) entity));
        return flag;
    }

    public boolean isSpectator(@Nonnull EntityPlayer player) {
        final boolean flag = player.isSpectator();
        return flag;
    }


}
