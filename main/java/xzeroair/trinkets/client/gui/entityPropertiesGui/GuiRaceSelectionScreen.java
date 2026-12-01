package xzeroair.trinkets.client.gui.entityPropertiesGui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fml.client.GuiScrollingList;
import net.minecraftforge.fml.client.config.GuiButtonExt;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.registries.ForgeRegistry;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.capabilities.race.RaceCache;
import xzeroair.trinkets.client.gui.ITrinketGuiInterface;
import xzeroair.trinkets.client.gui.entityPropertiesGui.GuiEntityProperties.ColorOption;
import xzeroair.trinkets.client.renderLayers.RaceSelectionPreviewContext;
import xzeroair.trinkets.enums.EnumRenderLocation;
import xzeroair.trinkets.init.Elements;
import xzeroair.trinkets.init.EntityRaces;
import xzeroair.trinkets.network.NetworkHandler;
import xzeroair.trinkets.network.SelectRacePacket;
import xzeroair.trinkets.races.EntityRace;
import xzeroair.trinkets.races.EntityRacePropertiesHandler;
import xzeroair.trinkets.traits.abilities.interfaces.IAbilityInterface;
import xzeroair.trinkets.traits.elements.Element;
import xzeroair.trinkets.util.ConstantsTextTranslations;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.config.ConfigHelper;
import xzeroair.trinkets.util.config.race.RaceSizeConfig;
import xzeroair.trinkets.util.helpers.DrawingHelper;
import xzeroair.trinkets.util.helpers.PotionHelper;

import javax.annotation.Nullable;
import java.awt.*;
import java.io.IOException;
import java.util.*;
import java.util.List;

@SideOnly(Side.CLIENT)
public class GuiRaceSelectionScreen extends GuiScreen implements ITrinketGuiInterface {

    protected final EntityPlayer player;
    public EntityRace selectedRace;
    public Element selectedPrimaryElement;
    public Element selectedSecondaryElement;
    // The server validates gender and saves it in the selected race profile.
    public int selectedGender;
    protected final EntityProperties properties;
    public int buttonPressed;
    public int BACK = 1;
    public int EXIT = 2;
    public int CONFIRM = 3;
    public int OVERVIEW = 4;
    public int STATS = 5;
    public int ABILITIES = 6;
    public int GENDER = 7;
    public int FLIP = 10;
    public int PROPERTIES = 11;
    public int COLOR_OPTION = 12;
    protected ArrayList<RaceCache> raceCaches;
    protected ArrayList<Element> elementCache;

    public GuiRaceSelectionScreen(EntityPlayer player) {
        this.player = player;
        this.properties = Capabilities.getEntityProperties(player);
    }

    public static ResourceLocation background = null;
    private float oldMouseX;
    private float oldMouseY;

    private GuiScrollingList raceSelection, elementSelection, secondaryElementSelection, raceDescriptions, elementDescriptions, abilitySelection;
    private int raceSelected, primaryElementSelected, secondaryElementSelected, abilitySelected = -1;
    private int raceListWidth;
    private int elementListWidth;
    private int selectedTab = this.OVERVIEW;
    private int previewLeft;
    private int previewTop;
    private int previewSize;
    private int contentLeft;
    private int contentWidth;
    private int abilityListLeft;
    private int abilityListWidth = 100;
    private ArrayList<IAbilityInterface> abilityCache;
    @Nullable
    private EntityPlayer previewPlayer;
    @Nullable
    private EntityRacePropertiesHandler previewRaceHandler;
    private boolean previewFlipped;
    private int selectedColorOption;

    private final int buttonMargin = 1;

    public void selectIndex(int index) {
        if (index == this.raceSelected) {
            this.raceSelected = -1;
            this.selectedRace = null;
            this.abilitySelected = -1;
            this.updateElementSelection();
            this.updateCache();
            return;
        }
        this.raceSelected = index;
        this.selectedRace = ((index >= 0) && (index < this.raceCaches.size())) ? this.raceCaches.get(this.raceSelected)
                .getRace() : null;
        this.abilitySelected = -1;
        this.updateElementSelection();
        this.updateCache();
    }

    public boolean indexSelected(int index) {
        return index == this.raceSelected;
    }

    public void selectPrimaryElement(int index) {
        if (index == this.primaryElementSelected) {
            this.primaryElementSelected = -1;
            this.selectedPrimaryElement = null;
            this.abilitySelected = -1;
            this.updateCache();
            return;
        }
        this.primaryElementSelected = index;
        this.selectedPrimaryElement = ((index >= 0) && (index < this.elementCache.size())) ? this.elementCache.get(this.primaryElementSelected) : null;
        this.abilitySelected = -1;
        this.updateCache();
    }

    public boolean primaryElementSelected(int index) {
        return index == this.primaryElementSelected;
    }

    public void selectSecondaryElement(int index) {
        if (index == this.secondaryElementSelected) {
            this.secondaryElementSelected = -1;
            this.selectedSecondaryElement = null;
            this.updateCache();
            return;
        }
        this.secondaryElementSelected = index;
        this.selectedSecondaryElement = ((index >= 0) && (index < this.elementCache.size())) ? this.elementCache.get(this.secondaryElementSelected) : null;
        this.updateCache();
    }

    public boolean secondaryElementSelected(int index) {
        return index == this.secondaryElementSelected;
    }

    @Override
    public void initGui() {
        if (!this.buttonList.isEmpty()) {
            this.buttonList.clear();
        }
        super.initGui();

        this.raceSelected = -1;
        this.primaryElementSelected = -1;
        this.secondaryElementSelected = -1;
        this.raceListWidth = 0;
        this.elementListWidth = 0;
        String[] altSelectionConfig = TrinketsConfig.getClientStore().RACE_SELECTION_BLACKLIST;

        if (!this.properties.isFirstLogin()) {
            this.addButton(new GuiPropertiesButton(this.BACK, 2, 2, 50, 20, "<--"));
        }
        this.addButton(new GuiPropertiesButton(this.EXIT, this.width - (14 + 40), 2, 40, 20, TextFormatting.RED + "X"));
        this.addButton(new GuiPropertiesButton(this.CONFIRM, this.width - (60 + 20), this.height - 32, 60, 20, TextFormatting.GREEN + "CONFIRM"));

        final ForgeRegistry<EntityRace> registryList = EntityRace.Registry;
        this.raceCaches = new ArrayList<>();
        try {
            for (EntityRace entry : registryList.getValuesCollection()) {
                if (entry.getUUID().compareTo(UUID.fromString("00000000-0000-0000-0000-000000000000")) == 0) {
                    continue;
                }
                boolean forbid = false;
                for (final String blkList : altSelectionConfig) {
                    if ((entry.getName().equalsIgnoreCase(blkList)) || (entry.getRegistryName()
                            .toString()
                            .equalsIgnoreCase(blkList))) {
                        forbid = true;
                        break;
                    }
                }
                if (!forbid) {
                    int txtLength = this.getFontRenderer().getStringWidth(entry.getDisplayName().trim());
                    this.raceCaches.add(new RaceCache(entry));
                    if (this.raceListWidth <= txtLength) {
                        this.raceListWidth = txtLength;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        this.raceCaches.sort(Comparator.comparing((RaceCache cache) -> cache.getRace() != EntityRaces.human)
                .thenComparing(cache -> cache.getRace().getDisplayName(), String.CASE_INSENSITIVE_ORDER)
                .thenComparing(cache -> cache.getRace().getRegistryName().toString()));
        int fromTop = 58;
        int fromBottom = 60;

        this.raceListWidth = Math.min(this.raceListWidth + 12, 150);
        this.raceSelection = new RaceSelectionList(4, this, this.raceCaches, this.raceListWidth, this.height, fromTop, this.height - fromBottom, 10, 18);
        this.updateElementSelection();
        this.updateContentLayout();
        final int genderButtonTop = this.previewTop + this.previewSize + 4;
        this.addButton(new GuiButtonExt(this.GENDER, this.previewLeft, genderButtonTop, this.previewSize, 20, this.getSelectedGenderName()));
        this.addButton(new GuiPropertiesButton(this.FLIP, this.previewLeft, genderButtonTop + 22, this.previewSize, 20, ConstantsTextTranslations.GUI_FLIP_PLAYER.getFormattedText()));
        this.addButton(new GuiPropertiesButton(this.COLOR_OPTION, this.previewLeft, genderButtonTop + 44, this.previewSize, 20, ColorOption.color(this.selectedColorOption)
                .name()));
        final int tabLeft = Math.max(10, Math.min(this.raceListWidth + 30, this.width - 230));
        this.addButton(new GuiPropertiesButton(this.OVERVIEW, tabLeft, 32, 54, 20, ConstantsTextTranslations.TOOLTIP_OVERVIEW.getUnformattedComponentText()));
        this.addButton(new GuiPropertiesButton(this.STATS, tabLeft + 56, 32, 42, 20, ConstantsTextTranslations.TOOLTIP_STATS.getUnformattedComponentText()));
        this.addButton(new GuiPropertiesButton(this.ABILITIES, tabLeft + 100, 32, 54, 20, ConstantsTextTranslations.GUI_ABILITIES.getUnformattedComponentText()));
        this.addButton(new GuiPropertiesButton(this.PROPERTIES, tabLeft + 156, 32, 64, 20, ConstantsTextTranslations.TOOLTIP_PROPERTIES.getUnformattedComponentText()));
        this.updateTabButtons();
        this.updateGenderButtons();
        this.updateCache();
    }

    private void updateElementSelection() {
        final Element previous = this.selectedPrimaryElement;
        final List<Element> ordered = Arrays.asList(Elements.NEUTRAL, Elements.AIR, Elements.DARK, Elements.EARTH, Elements.FIRE, Elements.ICE, Elements.LIGHT, Elements.LIGHTNING, Elements.POISON, Elements.VOID, Elements.WATER, Elements.WOOD);
        this.elementCache = new ArrayList<>();
        for (Element element : ordered) {
            if ((this.selectedRace == null) || ConfigHelper.isElementSelectable(this.selectedRace, element, TrinketsConfig.getClientStore().ELEMENT_SELECTION_BLACKLIST)) {
                this.elementCache.add(element);
            }
        }
        final List<Element> additional = new ArrayList<>(Element.Registry.getValuesCollection());
        additional.removeAll(ordered);
        additional.sort(Comparator.comparing(element -> element.getRegistryName().toString()));
        for (Element element : additional) {
            if ((this.selectedRace == null) || ConfigHelper.isElementSelectable(this.selectedRace, element, TrinketsConfig.getClientStore().ELEMENT_SELECTION_BLACKLIST)) {
                this.elementCache.add(element);
            }
        }
        this.primaryElementSelected = this.elementCache.indexOf(previous);
        this.selectedPrimaryElement = this.primaryElementSelected < 0 ? null : previous;
        this.elementListWidth = 0;
        for (Element element : this.elementCache) {
            this.elementListWidth = Math.max(this.elementListWidth, this.getFontRenderer()
                    .getStringWidth(element.getDisplayName().trim()));
        }
        this.elementListWidth = Math.min(this.elementListWidth + 12, 150);
        this.elementSelection = new ElementSelectionList(5, this, this.elementCache, this.elementListWidth, this.height, 58, this.height - 60, this.width - 160, 18, true);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        this.buttonPressed = 0;
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }

    @Override
    protected void mouseClicked(int x, int y, int button) throws IOException {
        super.mouseClicked(x, y, button);
    }

    @Override
    protected void keyTyped(char c, int keyCode) throws IOException {
        super.keyTyped(c, keyCode);
        if (keyCode == Minecraft.getMinecraft().gameSettings.keyBindInventory.getKeyCode()) {
            this.player.closeScreen();
            this.displayNormalInventory();
        }
    }

    public void displayNormalInventory() {
        final GuiInventory gui = new GuiInventory(this.mc.player);
        this.mc.displayGuiScreen(gui);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        this.buttonPressed = button.id;
        super.actionPerformed(button);
        if (button.id == this.GENDER) {
            this.selectedGender = (this.selectedGender + 1) % 3;
            this.updateGenderButtons();
            this.updateCache();
            return;
        }
        if (button.id == this.FLIP) {
            this.previewFlipped = !this.previewFlipped;
            return;
        }
        if (button.id == this.COLOR_OPTION) {
            this.selectedColorOption = (this.selectedColorOption + 1) % ColorOption.getMaxLength();
            button.displayString = ColorOption.color(this.selectedColorOption).name();
            this.updateCache();
            return;
        }
        if ((button.id == this.OVERVIEW) || (button.id == this.STATS) || (button.id == this.ABILITIES) || (button.id == this.PROPERTIES)) {
            this.selectedTab = button.id;
            this.updateTabButtons();
            this.updateCache();
            this.updateGenderButtons();
            return;
        }
        if (button.id == this.CONFIRM) {
            if (this.selectedRace != null) {
                NetworkHandler.sendToServer(new SelectRacePacket(this.selectedRace, this.selectedPrimaryElement, this.selectedGender, this.selectedColorOption));
                this.mc.player.closeScreen();
            }
        }
        if (button.id == this.BACK) {
            this.mc.player.openGui(Trinkets.instance, Reference.GUI_ENTITY, this.mc.player.world, 0, 0, 0);
        }
        if (button.id == this.EXIT) {
            this.mc.player.closeScreen();
        }
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return super.doesGuiPauseGame();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.oldMouseX = mouseX;
        this.oldMouseY = mouseY;
        GlStateManager.translate(0, 0, -500);
        this.drawDefaultBackground();
        GlStateManager.translate(0, 0, 500);
        super.drawScreen(mouseX, mouseY, partialTicks);

        if (this.properties == null) {
            return;
        }

        if (this.raceSelection != null) {
            this.raceSelection.drawScreen(mouseX, mouseY, partialTicks);
        }
        if (this.elementSelection != null) {
            this.elementSelection.drawScreen(mouseX, mouseY, partialTicks);
        }

        if (this.abilitySelection != null) {
            this.abilitySelection.drawScreen(mouseX, mouseY, partialTicks);
        }

        if (this.raceDescriptions != null) {
            this.raceDescriptions.drawScreen(mouseX, mouseY, partialTicks);
        }
        if (this.elementDescriptions != null) {
            this.elementDescriptions.drawScreen(mouseX, mouseY, partialTicks);
        }

        GlStateManager.pushMatrix();
        GlStateManager.translate(0, 0, -200);
        GlStateManager.enableAlpha();
        GlStateManager.enableDepth();
        GlStateManager.depthMask(true);
        GlStateManager.disableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.drawPreview();
        GlStateManager.popMatrix();

        int x = this.width - 60;
        int y = this.height - 30;
        if (this.selectedRace != null) {
            int pX = x - 16;
            int pY = y - 20;
            String name = this.selectedRace.getDisplayName();
            int txtLength = this.fontRenderer.getStringWidth(name);
            int distToAdd = txtLength % 2 == 0 ? 0 : 1;
            DrawingHelper.Draw(pX, pY, -100, 0, 0, 0, 0, (txtLength + distToAdd) + 10, 14, 0, 0, 0, 0, 0, 0.5F);
            this.fontRenderer.drawStringWithShadow(name, pX + 6, pY + 3, 0xFFAA00);
        }
        if (this.selectedPrimaryElement != null) {
            int pX = x - 16;
            int pY = y - 34;
            String name = this.selectedPrimaryElement.getDisplayName();
            int txtLength = this.fontRenderer.getStringWidth(name);
            int distToAdd = txtLength % 2 == 0 ? 0 : 1;
            DrawingHelper.Draw(pX, pY, -100, 0, 0, 0, 0, (txtLength + distToAdd) + 10, 14, 0, 0, 0, 0, 0, 0.5F);
            this.fontRenderer.drawStringWithShadow(name, pX + 6, pY + 3, 0xFFAA00);
        }
        for (final GuiButton button : this.buttonList) {
            if ((button.id == this.GENDER) && button.visible && button.isMouseOver() && (this.fontRenderer.getStringWidth(button.displayString) > button.width - 6)) {
                this.drawHoveringText(Collections.singletonList(button.displayString), mouseX, mouseY);
            }
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        final int mouseX = (Mouse.getEventX() * this.width) / this.mc.displayWidth;
        final int mouseY = this.height - ((Mouse.getEventY() * this.height) / this.mc.displayHeight) - 1;

        super.handleMouseInput();
        if (this.raceSelection != null) {
            this.raceSelection.handleMouseInput(mouseX, mouseY);
        }
        if (this.elementSelection != null) {
            this.elementSelection.handleMouseInput(mouseX, mouseY);
        }
        if (this.abilitySelection != null) {
            this.abilitySelection.handleMouseInput(mouseX, mouseY);
        }
        if (this.raceDescriptions != null) {
            this.raceDescriptions.handleMouseInput(mouseX, mouseY);
        }
    }

    public int drawLine(String line, int offset, int shifty) {
        this.fontRenderer.drawString(line, offset, shifty, 0xd7edea);
        return shifty + 10;
    }

    public Minecraft getMinecraftInstance() {
        return this.mc;
    }

    public FontRenderer getFontRenderer() {
        return this.fontRenderer;
    }

    private void updateCache() {
        this.raceDescriptions = null;
        this.elementDescriptions = null;
        this.abilitySelection = null;
        this.updateContentLayout();
        final Element effectiveElement = this.selectedPrimaryElement == null ? Elements.NEUTRAL : this.selectedPrimaryElement;
        for (GuiButton button : this.buttonList) {
            if (button.id == this.CONFIRM) {
                button.enabled = this.selectedRace != null && ConfigHelper.isElementSelectable(this.selectedRace, effectiveElement, TrinketsConfig.getClientStore().ELEMENT_SELECTION_BLACKLIST);
            }
        }
        if (this.selectedRace == null) {
            this.previewPlayer = null;
            this.previewRaceHandler = null;
            return;
        }
        if (this.selectedRace != null) {
            final List<String> lines = new ArrayList<>();
            final RaceCache cache = new RaceCache(this.selectedRace, this.selectedPrimaryElement == null ? Elements.NEUTRAL : this.selectedPrimaryElement);
            this.updatePreview(cache);
            final EntityRacePropertiesHandler handler = this.previewRaceHandler;
            if (handler == null) {
                return;
            }
            ResourceLocation logoPath = null;
            Dimension logoDims = new Dimension(0, 0);
            if (this.selectedTab == this.OVERVIEW) {
                logoPath = PotionHelper.getPotionIconForRace(this.selectedRace, cache.getPrimaryElement());
                logoDims = new Dimension(18 * 2, 18 * 2);
                handler.getDescription(lines, EnumRenderLocation.ALWAYS.getId(), EnumRenderLocation.GUI.getId());
            } else if (this.selectedTab == this.STATS) {
                this.addStats(lines, handler);
            } else if (this.selectedTab == this.PROPERTIES) {
                handler.registerRaceAbilities();
                RaceGuiDetails.addProperties(lines, handler);
            } else if (this.selectedTab == this.ABILITIES) {
                handler.registerRaceAbilities();
                this.abilityCache = new ArrayList<>();
                for (final IAbilityInterface ability : handler.getRaceAbilities().values()) {
                    if (ability.isAbilityEnabled()) {
                        this.abilityCache.add(ability);
                    }
                }
                this.updateAbilityListWidth();
                this.updateContentLayout();
                if ((this.abilitySelected < 0) || (this.abilitySelected >= this.abilityCache.size())) {
                    this.abilitySelected = this.abilityCache.isEmpty() ? -1 : 0;
                }
                this.abilitySelection = new AbilitySelectionList(6, this, this.abilityCache, this.abilityListWidth, this.height, 58, this.height - 60, this.abilityListLeft, 18);
                if (this.abilitySelected >= 0) {
                    this.addAbilityDetails(lines, this.abilityCache.get(this.abilitySelected));
                } else {
                    lines.add(TextFormatting.GRAY + ConstantsTextTranslations.GUI_NO_ABILITIES.getUnformattedComponentText());
                }
            }
            final int contentTop = this.selectedTab == this.STATS ? 82 : 58;
            this.raceDescriptions = new Info(this.contentWidth, lines, logoPath, logoDims, contentTop, this.height - 60, this.contentLeft);
        }
    }

    private void updateContentLayout() {
        final int centerLeft = this.raceListWidth + 20;
        final int centerRight = this.width - 160;
        final int centerWidth = centerRight - centerLeft;
        if (this.selectedTab == this.OVERVIEW) {
            this.previewSize = Math.max(64, Math.min(120, (centerWidth - 40) / 3));
            this.previewLeft = centerLeft + 10;
            this.previewTop = 62;
            this.contentLeft = this.previewLeft + this.previewSize + 14;
        } else if (this.selectedTab == this.ABILITIES) {
            this.previewSize = 0;
            this.abilityListLeft = centerLeft + 10;
            this.contentLeft = this.abilityListLeft + this.abilityListWidth + 14;
        } else {
            this.previewSize = 0;
            this.contentLeft = centerLeft + 10;
        }
        this.contentWidth = Math.max(0, centerRight - this.contentLeft - 10);
    }

    private void drawPreview() {
        if (this.selectedTab != this.OVERVIEW) {
            return;
        }
        DrawingHelper.Draw(this.previewLeft, this.previewTop, -100, 0, 0, 0, 0, this.previewSize, this.previewSize, 0, 0, 0, 0, 0, 0.5F);
        this.drawRect(this.previewLeft, this.previewTop, this.previewLeft + this.previewSize, this.previewTop + 1, 0xFFB0B0B0);
        this.drawRect(this.previewLeft, this.previewTop + this.previewSize - 1, this.previewLeft + this.previewSize, this.previewTop + this.previewSize, 0xFFB0B0B0);
        this.drawRect(this.previewLeft, this.previewTop, this.previewLeft + 1, this.previewTop + this.previewSize, 0xFFB0B0B0);
        this.drawRect(this.previewLeft + this.previewSize - 1, this.previewTop, this.previewLeft + this.previewSize, this.previewTop + this.previewSize, 0xFFB0B0B0);
        if ((this.previewPlayer != null) && (this.previewRaceHandler != null)) {
            final int centerX = this.previewLeft + (this.previewSize / 2);
            final int bottomY = this.previewTop + this.previewSize - 4;
            final double scale = this.previewSize * 0.45D
                    * (RaceSizeConfig.adjustSize(this.previewRaceHandler.getRace().getRaceHeight(),
                    this.previewRaceHandler.getRace().getRaceInformation().getGenderSizeOffset(this.selectedGender))
                    / (double) this.previewRaceHandler.getRace().getRaceHeight());
            RaceSelectionPreviewContext.begin(this.previewPlayer, this.previewRaceHandler);
            try {
                DrawingHelper.drawEntityOnScreen(centerX, bottomY, scale, this.previewFlipped, 180, centerX - this.oldMouseX, (this.previewTop + (this.previewSize / 2)) - this.oldMouseY, this.previewPlayer);
            } finally {
                RaceSelectionPreviewContext.end();
            }
        }
    }

    private void updatePreview(RaceCache cache) {
        this.previewPlayer = null;
        this.previewRaceHandler = null;
        if (this.mc.world == null) {
            return;
        }
        this.previewPlayer = this.player;
        final EntityProperties previewProperties = new EntityProperties(this.previewPlayer);
        previewProperties.setFake(true);
        previewProperties.setCurrentRaceCache(cache);
        final EntityRacePropertiesHandler previewHandler = this.selectedRace.getRaceHandler(this.previewPlayer, previewProperties, cache);
        previewHandler.setGender(this.selectedGender);
        if (this.selectedRace == EntityRaces.taurus || this.selectedRace == EntityRaces.dwarf) {
            previewHandler.setTraitVariant(this.selectedGender == 1 ? 1 : 0);
        }
        previewHandler.setColorOption(this.selectedColorOption);
        this.previewRaceHandler = previewHandler;
    }

    private void updateTabButtons() {
        for (final GuiButton button : this.buttonList) {
            if ((button.id == this.OVERVIEW) || (button.id == this.STATS) || (button.id == this.ABILITIES) || (button.id == this.PROPERTIES)) {
                button.enabled = button.id != this.selectedTab;
            }
        }
    }

    private void updateGenderButtons() {
        for (final GuiButton button : this.buttonList) {
            if (button.id == this.GENDER) {
                button.visible = (this.selectedTab == this.OVERVIEW) || (this.selectedTab == this.STATS);
                button.enabled = true;
                button.displayString = this.getSelectedGenderName();
                if (button.visible) {
                    button.x = this.selectedTab == this.OVERVIEW ? this.previewLeft : this.contentLeft;
                    button.y = this.selectedTab == this.OVERVIEW ? this.previewTop + this.previewSize + 4 : 58;
                    button.width = this.selectedTab == this.OVERVIEW ? this.previewSize : 120;
                }
            }
        }
        for (final GuiButton button : this.buttonList) {
            if (button.id == this.FLIP) {
                button.visible = this.selectedTab == this.OVERVIEW;
                button.x = this.previewLeft;
                button.y = this.previewTop + this.previewSize + 26;
                button.width = this.previewSize;
            }
            if (button.id == this.COLOR_OPTION) {
                button.visible = this.selectedTab == this.OVERVIEW;
                button.x = this.previewLeft;
                button.y = this.previewTop + this.previewSize + 48;
                button.width = this.previewSize;
            }
        }
    }

    private void addStats(List<String> lines, EntityRacePropertiesHandler handler) {
        lines.add(TextFormatting.GOLD + this.selectedRace.getDisplayName() + " " + ConstantsTextTranslations.TOOLTIP_STATS.getUnformattedComponentText());
        lines.add(ConstantsTextTranslations.TOOLTIP_GENDER.getUnformattedComponentText() + ": " + this.getSelectedGenderName());
        lines.add(null);
        RaceGuiDetails.addStats(lines, handler);
    }

    private String getSelectedGenderName() {
        switch (this.selectedGender) {
            case 1:
                return ConstantsTextTranslations.TOOLTIP_MALE.getUnformattedComponentText();
            case 2:
                return ConstantsTextTranslations.TOOLTIP_FEMALE.getUnformattedComponentText();
            default:
                return ConstantsTextTranslations.GUI_RACE_NORMAL.getUnformattedComponentText();
        }
    }

    private void updateAbilityListWidth() {
        this.abilityListWidth = 100;
        for (final IAbilityInterface ability : this.abilityCache) {
            this.abilityListWidth = Math.max(this.abilityListWidth, this.fontRenderer.getStringWidth(ability.getDisplayName()) + 12);
        }
        this.abilityListWidth = Math.min(this.abilityListWidth, 150);
    }

    private void addAbilityDetails(List<String> lines, IAbilityInterface ability) {
        lines.add(TextFormatting.GOLD + ability.getDisplayName());
        if (!ability.isAbilityEnabled()) {
            lines.add(ConstantsTextTranslations.TOOLTIP_DISABLED.getUnformattedComponentText());
        }
        if (ability.getRequiredElement() != null) {
            lines.add(TextFormatting.GRAY + ConstantsTextTranslations.TOOLTIP_REQUIRES.getUnformattedComponentText() + ": " + ability.getRequiredElement()
                    .getDisplayName());
        }
        lines.add(null);
        ability.getDescription(lines, EnumRenderLocation.ALWAYS.getId(), EnumRenderLocation.GUI.getId());
    }

    public void selectAbility(int index) {
        if (index == this.abilitySelected) {
            return;
        }
        this.abilitySelected = index;
        this.updateCache();
    }

    private class Info extends GuiScrollingList {

        @Nullable
        private final ResourceLocation logoPath;
        private final Dimension logoDims;
        private List<ITextComponent> lines = null;

        public Info(int width, List<String> lines, @Nullable ResourceLocation logoPath, Dimension logoDims, int top, int bottom, int left) {
            super(GuiRaceSelectionScreen.this.getMinecraftInstance(), width, GuiRaceSelectionScreen.this.height, top, bottom, left, 60, GuiRaceSelectionScreen.this.width, GuiRaceSelectionScreen.this.height);
            this.lines = this.resizeContent(lines);
            this.logoPath = logoPath;
            this.logoDims = logoDims;

            this.setHeaderInfo(true, this.getHeaderHeight());
        }

        public Info(int width, List<String> lines, @Nullable ResourceLocation logoPath, Dimension logoDims) {
            super(GuiRaceSelectionScreen.this.getMinecraftInstance(), width, GuiRaceSelectionScreen.this.height, 32, (GuiRaceSelectionScreen.this.height - 18) + 4, GuiRaceSelectionScreen.this.raceListWidth + 20, 60, GuiRaceSelectionScreen.this.width, GuiRaceSelectionScreen.this.height);
            this.lines = this.resizeContent(lines);
            this.logoPath = logoPath;
            this.logoDims = logoDims;

            this.setHeaderInfo(true, this.getHeaderHeight());
        }

        @Override
        protected int getSize() {
            return 0;
        }

        @Override
        protected void elementClicked(int index, boolean doubleClick) {
        }

        @Override
        protected boolean isSelected(int index) {
            return false;
        }

        @Override
        protected void drawBackground() {
        }

        @Override
        protected void drawSlot(int slotIdx, int entryRight, int slotTop, int slotBuffer, Tessellator tess) {
        }

        @Override
        public void drawScreen(int mouseX, int mouseY, float partialTicks) {
            super.drawScreen(mouseX, mouseY, partialTicks);
        }

        private List<ITextComponent> resizeContent(List<String> lines) {
            final List<ITextComponent> ret = new ArrayList<>();
            for (final String line : lines) {
                if (line == null) {
                    ret.add(null);
                    continue;
                }

                final ITextComponent chat = ForgeHooks.newChatWithLinks(line, false);
                final int maxTextLength = this.listWidth - 8;
                if (maxTextLength >= 0) {
                    ret.addAll(GuiUtilRenderComponents.splitText(chat, maxTextLength, GuiRaceSelectionScreen.this.getFontRenderer(), false, true));
                }
            }
            return ret;
        }

        private int getHeaderHeight() {
            int height = 0;
            if (this.logoPath != null) {
                final double scaleX = this.logoDims.width / 200.0;
                final double scaleY = this.logoDims.height / 65.0;
                double scale = 1.0;
                if ((scaleX > 1) || (scaleY > 1)) {
                    scale = 1.0 / Math.max(scaleX, scaleY);
                }
                this.logoDims.width *= scale;
                this.logoDims.height *= scale;

                height += this.logoDims.height;
                height += 10;
            }
            height += (this.lines.size() * 10);
            if (height < (this.bottom - this.top - 8)) {
                height = this.bottom - this.top - 8;
            }
            return height;
        }

        @Override
        protected void drawHeader(int entryRight, int relativeY, Tessellator tess) {
            int top = relativeY;

            if (this.logoPath != null) {
                GlStateManager.enableBlend();
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GuiRaceSelectionScreen.this.getMinecraftInstance().renderEngine.bindTexture(this.logoPath);
                final BufferBuilder wr = tess.getBuffer();
                final int offset = (this.left + (this.listWidth / 2)) - (this.logoDims.width / 2);
                wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
                wr.pos(offset, top + this.logoDims.height, GuiRaceSelectionScreen.this.zLevel).tex(0, 1).endVertex();
                wr.pos(offset + this.logoDims.width, top + this.logoDims.height, GuiRaceSelectionScreen.this.zLevel)
                        .tex(1, 1)
                        .endVertex();
                wr.pos(offset + this.logoDims.width, top, GuiRaceSelectionScreen.this.zLevel).tex(1, 0).endVertex();
                wr.pos(offset, top, GuiRaceSelectionScreen.this.zLevel).tex(0, 0).endVertex();
                tess.draw();
                GlStateManager.disableBlend();
                top += this.logoDims.height + 10;
            }

            for (final ITextComponent line : this.lines) {
                if (line != null) {
                    GlStateManager.enableBlend();
                    GuiRaceSelectionScreen.this.getFontRenderer()
                            .drawStringWithShadow(line.getFormattedText(), this.left + 4, top, 0xFFFFFF);
                    GlStateManager.disableAlpha();
                    GlStateManager.disableBlend();
                }
                top += 10;
            }
        }

        @Override
        protected void clickHeader(int x, int y) {
            int offset = y;
            if (this.logoPath != null) {
                offset -= this.logoDims.height + 10;
            }
            if (offset <= 0) {
                return;
            }

            final int lineIdx = offset / 10;
            if (lineIdx >= this.lines.size()) {
                return;
            }

            final ITextComponent line = this.lines.get(lineIdx);
            if (line != null) {
                int k = -4;
                for (final ITextComponent part : line) {
                    if (!(part instanceof TextComponentString)) {
                        continue;
                    }
                    k += GuiRaceSelectionScreen.this.fontRenderer.getStringWidth(((TextComponentString) part).getText());
                    if (k >= x) {
                        GuiRaceSelectionScreen.this.handleComponentClick(part);
                        break;
                    }
                }
            }
        }
    }


    public class RaceSelectionList extends GuiScrollingList {

        private final GuiRaceSelectionScreen parent;
        private final ArrayList<RaceCache> cache;

        private final int id;

        public RaceSelectionList(int ID, GuiRaceSelectionScreen parent, ArrayList<RaceCache> cache, int width, int height, int top, int bottom, int left, int slotHeight) {
            super(parent.mc, width, height, top, bottom, left, slotHeight, parent.width, parent.height);
            this.id = ID;
            this.parent = parent;
            this.cache = cache;
        }

        public RaceSelectionList(int ID, GuiRaceSelectionScreen parent, ArrayList<RaceCache> cache, int listWidth, int slotHeight) {
            this(ID, parent, cache, listWidth, parent.height, 32, (parent.height - 88) + 4, 10, slotHeight);
        }

        @Override
        protected int getSize() {
            return this.cache.size();
        }

        @Override
        protected void elementClicked(int index, boolean doubleClick) {
            this.parent.selectIndex(index);
        }

        @Override
        protected boolean isSelected(int index) {
            return this.parent.indexSelected(index);
        }

        @Override
        protected void drawBackground() {
        }

        @Override
        protected int getContentHeight() {
            return ((this.getSize()) * this.slotHeight) + 1;
        }

        ArrayList<RaceCache> getRaces() {
            return this.cache;
        }

        @Override
        protected void drawSlot(int idx, int right, int top, int height, Tessellator tess) {
            if (idx >= this.cache.size()) {
                return;
            }
            final RaceCache race = this.cache.get(idx);
            final String name = race == null ? "ERROR" : TextFormatting.GOLD + race.getRace().getDisplayName();
            final FontRenderer font = this.parent.getFontRenderer();
            font.drawString(font.trimStringToWidth(name, this.listWidth - 10), this.left + 3, top + 2, 0xFFFFFF);
        }
    }

    public class AbilitySelectionList extends GuiScrollingList {

        private final GuiRaceSelectionScreen parent;
        private final ArrayList<IAbilityInterface> cache;

        public AbilitySelectionList(int ID, GuiRaceSelectionScreen parent, ArrayList<IAbilityInterface> cache, int width, int height, int top, int bottom, int left, int slotHeight) {
            super(parent.mc, width, height, top, bottom, left, slotHeight, parent.width, parent.height);
            this.parent = parent;
            this.cache = cache;
        }

        @Override
        protected int getSize() {
            return this.cache.size();
        }

        @Override
        protected void elementClicked(int index, boolean doubleClick) {
            this.parent.selectAbility(index);
        }

        @Override
        protected boolean isSelected(int index) {
            return index == this.parent.abilitySelected;
        }

        @Override
        protected void drawBackground() {
        }

        @Override
        protected int getContentHeight() {
            return (this.getSize() * this.slotHeight) + 1;
        }

        @Override
        protected void drawSlot(int idx, int right, int top, int height, Tessellator tess) {
            if (idx >= this.cache.size()) {
                return;
            }
            final IAbilityInterface ability = this.cache.get(idx);
            final FontRenderer font = this.parent.getFontRenderer();
            font.drawString(font.trimStringToWidth(ability.getDisplayName(), this.listWidth - 10), this.left + 3, top + 2, 0xFFAA00);
        }
    }

    public class ElementSelectionList extends GuiScrollingList {

        private final GuiRaceSelectionScreen parent;
        private final ArrayList<Element> cache;

        private final int id;
        private final boolean primary;

        public ElementSelectionList(int ID, GuiRaceSelectionScreen parent, ArrayList<Element> cache, int width, int height, int top, int bottom, int left, int slotHeight, boolean primary) {
            super(parent.mc, width, height, top, bottom, left, slotHeight, parent.width, parent.height);
            this.id = ID;
            this.parent = parent;
            this.cache = cache;
            this.primary = primary;
        }

        public ElementSelectionList(int ID, GuiRaceSelectionScreen parent, ArrayList<Element> cache, int listWidth, int slotHeight, boolean primary) {
            this(ID, parent, cache, listWidth, parent.height, 32, (parent.height - 88) + 4, 10, slotHeight, primary);
        }

        @Override
        protected int getSize() {
            return this.cache.size();
        }

        @Override
        protected void elementClicked(int index, boolean doubleClick) {
            if (this.primary) {
                this.parent.selectPrimaryElement(index);
            } else {
                this.parent.selectSecondaryElement(index);
            }
        }

        @Override
        protected boolean isSelected(int index) {
            if (this.primary) {
                return this.parent.primaryElementSelected(index);
            } else {
                return this.parent.secondaryElementSelected(index);
            }
        }

        @Override
        protected void drawBackground() {
        }

        @Override
        protected int getContentHeight() {
            return ((this.getSize()) * this.slotHeight) + 1;
        }

        ArrayList<Element> getElements() {
            return this.cache;
        }

        @Override
        protected void drawSlot(int idx, int right, int top, int height, Tessellator tess) {
            if (idx >= this.cache.size()) {
                return;
            }
            final Element ele = this.cache.get(idx);
            final String name = ele == null ? "ERROR" : TextFormatting.GOLD + ele.getDisplayName();
            final FontRenderer font = this.parent.getFontRenderer();
            font.drawString(font.trimStringToWidth(name, this.listWidth - 10), this.left + 3, top + 2, 0xFFFFFF);
        }

    }

}
