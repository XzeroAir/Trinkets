package xzeroair.trinkets.client.gui.entityPropertiesGui;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Mouse;
import xzeroair.trinkets.attributes.ElementalAttributes;
import xzeroair.trinkets.attributes.MagicAttributes;
import xzeroair.trinkets.capabilities.Capabilities;
import xzeroair.trinkets.capabilities.race.EntityProperties;
import xzeroair.trinkets.client.helpers.AttributeConditionDisplay;
import xzeroair.trinkets.util.ConstantsLang;
import xzeroair.trinkets.util.ConstantsTextTranslations;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;

/** Content for the Stats and Elements tabs in GuiAttributesScreen. */
@SideOnly(Side.CLIENT)
public class GuiPlayerStats extends GuiScreen {

    private final EntityPlayer player;
    private final List<IAttributeInstance> attributes = new ArrayList<>();
    private final List<Row> rows = new ArrayList<>();
    private final List<String> modifiers = new ArrayList<>();
    private final List<String> description = new ArrayList<>();
    private final List<String> damage = new ArrayList<>();
    private final Map<String, Integer> modifierCounts = new HashMap<>();
    private final Map<String, Integer> nameCounts = new HashMap<>();
    private final DecimalFormat numbers = new DecimalFormat("0.0##", DecimalFormatSymbols.getInstance(Locale.ROOT));
    private String selectedStats, selectedElement;
    private boolean elements, showOther;
    private int listScroll, statsScroll, elementScroll, modifierScroll;
    private int split, bottom, modifierTop, refreshTicks, raceDefinitionCount;
    private boolean dragList, dragDetail;
    private static final int LIST_TOP = 102;
    private static final int ROW_HEIGHT = 18;
    private static final int RULES = 1, OTHER = 2, HEADING = 3;

    private static class Row {

        private final IAttributeInstance attribute;
        private final String label;
        private final int kind;

        private Row(IAttributeInstance attribute, String label, int kind) {
            this.attribute = attribute;
            this.label = label;
            this.kind = kind;
        }
    }

    public GuiPlayerStats(EntityPlayer player) {
        this.player = player;
    }

    private String text(String key, Object... args) {
        return new TextComponentTranslation(key, args).getUnformattedComponentText();
    }

    @Override
    public void initGui() {
        this.split = Math.max(138, this.width * 9 / 20);
        this.bottom = this.height - 10;
        this.dragList = false;
        this.dragDetail = false;
        this.refresh();
    }

    public void selectTab(boolean elements) {
        if (this.elements != elements) {
            if (this.elements) {
                this.elementScroll = this.listScroll;
            } else {
                this.statsScroll = this.listScroll;
            }
            this.elements = elements;
            this.listScroll = elements ? this.elementScroll : this.statsScroll;
            this.modifierScroll = 0;
        }
        this.dragList = false;
        this.dragDetail = false;
        this.refresh();
    }

    @Override
    public void updateScreen() {
        if (++this.refreshTicks >= 10) {
            this.refreshTicks = 0;
            this.refresh();
        }
    }

    // Match registered attribute IDs, not translated names; other mods can use the same display name.
    private int coreRank(String id) {
        switch (id) {
            case "generic.maxHealth":
                return 0;
            case "xat.entityMagic.maxMana":
                return 1;
            case "xat.entityMagic.affinity":
                return 2;
            case "xat.entityMagic.regen":
                return 3;
            case "xat.entityMagic.regen.cooldown":
                return 4;
            case "generic.attackDamage":
                return 5;
            case "generic.attackSpeed":
                return 6;
            case "generic.armor":
                return 7;
            case "generic.armorToughness":
                return 8;
            case "generic.knockbackResistance":
                return 9;
            case "generic.movementSpeed":
                return 10;
            case "forge.swimSpeed":
                return 11;
            case "xat.flyspeed":
                return 12;
            case "generic.reachDistance":
                return 13;
            case "xat.jump":
                return 14;
            case "xat.stepheight":
                return 15;
            case "generic.luck":
                return 16;
            case "xat.damage":
                return 17;
            case "xat.damage.projectile":
                return 18;
            case "xat.entityMagic.damage":
                return 19;
            default:
                return -1;
        }
    }

    private boolean isResistance(IAttributeInstance attribute) {
        return ElementalAttributes.RESISTANCE.containsValue(attribute.getAttribute());
    }

    private boolean visibleOptional(double value, int modifiers) {
        return value != 0D || modifiers > 0;
    }

    private void refresh() {
        this.attributes.clear();
        this.attributes.addAll(this.player.getAttributeMap().getAllAttributes());
        this.modifierCounts.clear();
        this.nameCounts.clear();
        for (IAttributeInstance attribute : this.attributes) {
            this.modifierCounts.put(attribute.getAttribute().getName(), attribute.getModifiers().size());
            String name = TextFormatting.getTextWithoutFormattingCodes(this.baseName(attribute))
                    .toLowerCase(Locale.ROOT);
            this.nameCounts.put(name, this.nameCounts.getOrDefault(name, 0) + 1);
        }
        this.attributes.sort(Comparator.comparingInt((IAttributeInstance a) -> this.coreRank(a.getAttribute()
                        .getName()))
                .thenComparing(this::baseName).thenComparing(a -> a.getAttribute().getName()));
        this.rows.clear();
        if (this.elements) {
            this.rows.add(new Row(null, this.text(ConstantsLang.STATS_RULES), RULES));
            this.rows.add(new Row(null, this.text(ConstantsLang.STATS_RESISTANCES), HEADING));
            for (IAttributeInstance attribute : this.attributes) {
                if (this.isResistance(attribute) && this.visibleOptional(attribute.getAttributeValue(), this.modifierCounts.get(attribute.getAttribute()
                        .getName()))) {
                    this.rows.add(new Row(attribute, null, 0));
                }
            }
            if (this.rows.size() == 2) {
                this.rows.add(new Row(null, this.text(ConstantsLang.STATS_NO_RESISTANCES), HEADING));
            }
        } else {
            this.rows.add(new Row(null, this.text(ConstantsLang.STATS_CORE), HEADING));
            for (IAttributeInstance attribute : this.attributes) {
                if (this.coreRank(attribute.getAttribute().getName()) >= 0) {
                    this.rows.add(new Row(attribute, null, 0));
                }
            }
            List<IAttributeInstance> other = new ArrayList<>();
            for (IAttributeInstance attribute : this.attributes) {
                if (this.coreRank(attribute.getAttribute().getName()) < 0 && !this.isResistance(attribute)
                        && this.visibleOptional(attribute.getAttributeValue(), this.modifierCounts.get(attribute.getAttribute()
                        .getName()))) {
                    other.add(attribute);
                }
            }
            this.rows.add(new Row(null, (this.showOther ? "[-] " : "[+] ") + this.text(ConstantsLang.STATS_OTHER, other.size()), OTHER));
            if (this.showOther) {
                for (IAttributeInstance attribute : other) {
                    this.rows.add(new Row(attribute, null, 0));
                }
            }
        }
        IAttributeInstance current = this.current();
        if (!this.elements && current == null) {
            for (Row row : this.rows) {
                if (row.attribute != null) {
                    this.selectedStats = row.attribute.getAttribute().getName();
                    current = row.attribute;
                    this.modifierScroll = 0;
                    break;
                }
            }
        } else if (this.elements && current == null && this.selectedElement != null) {
            this.selectedElement = null;
            this.modifierScroll = 0;
        }
        EntityProperties properties = Capabilities.getEntityProperties(this.player);
        this.raceDefinitionCount = properties == null ? 0 : properties.getRaceHandler().getResolvedAttributes().size();
        this.description.clear();
        this.modifiers.clear();
        this.damage.clear();
        int detailWidth = Math.max(40, this.width - this.split - 28);
        if (current != null) {
            String key = ConstantsLang.STATS_DESCRIPTION + current.getAttribute().getName();
            String explanation = I18n.hasKey(key) ? this.text(key) : this.text(ConstantsLang.STATS_DESCRIPTION_MISSING);
            if (this.isResistance(current)) {
                explanation = this.text(ConstantsLang.STATS_RESISTANCE_DESCRIPTION);
            }
            this.description.addAll(this.fontRenderer.listFormattedStringToWidth(explanation, detailWidth));
            if (current.getAttribute() == MagicAttributes.affinity && current.getAttributeValue() > 0D) {
                this.description.addAll(this.fontRenderer.listFormattedStringToWidth(this.text(ConstantsLang.STATS_MANA_COST, this.numbers.format(100D / current.getAttributeValue())), detailWidth));
            }
            List<AttributeModifier> entries = new ArrayList<>(current.getModifiers());
            entries.sort(Comparator.comparingInt(AttributeModifier::getOperation)
                    .thenComparing(AttributeModifier::getName)
                    .thenComparing(a -> a.getID().toString()));
            for (AttributeModifier modifier : entries) {
                if (!this.addSources(current, modifier, properties, detailWidth)) {
                    this.addModifier(this.source(current, modifier), current, modifier.getAmount(), modifier.getOperation(), detailWidth);
                }
            }
            if (entries.isEmpty()) {
                this.modifiers.add(this.text(ConstantsLang.STATS_NO_MODIFIERS));
            }
        } else if (this.elements) {
            this.description.addAll(this.fontRenderer.listFormattedStringToWidth(this.text(ConstantsLang.STATS_RULES_DESCRIPTION), detailWidth));
            if (properties != null) {
                List<String> rows = new ArrayList<>();
                RaceGuiDetails.addProperties(rows, properties.getRaceHandler(), true);
                for (String row : rows) {
                    if (row == null) {
                        this.damage.add("");
                    } else {
                        this.damage.addAll(this.fontRenderer.listFormattedStringToWidth(row, detailWidth));
                    }
                }
            }
            if (this.damage.isEmpty()) {
                this.damage.add(this.text(ConstantsLang.STATS_NO_RULES));
            }
        }
        this.modifierTop = Math.min(122 + this.description.size() * 10, this.bottom - 54);
        this.listScroll = this.clamp(this.listScroll, this.rows.size(), this.listRows());
        this.modifierScroll = this.clamp(this.modifierScroll, this.detailContent().size(), this.detailRows());
    }

    private List<String> detailContent() {
        return this.elements && this.selectedElement == null ? this.damage : this.modifiers;
    }

    private IAttributeInstance current() {
        String selected = this.elements ? this.selectedElement : this.selectedStats;
        for (Row row : this.rows) {
            if (row.attribute != null && row.attribute.getAttribute().getName().equals(selected)) {
                return row.attribute;
            }
        }
        return null;
    }

    private String baseName(IAttributeInstance attribute) {
        String id = attribute.getAttribute().getName();
        String key = "attribute.name." + id;
        if (I18n.hasKey(key)) {
            return this.text(key);
        }
        if (attribute.getAttribute() instanceof RangedAttribute) {
            String description = ((RangedAttribute) attribute.getAttribute()).getDescription();
            if (description != null && !description.isEmpty()) {
                return description;
            }
        }
        return id;
    }

    private String name(IAttributeInstance attribute) {
        String name = this.baseName(attribute);
        if (this.nameCounts.getOrDefault(TextFormatting.getTextWithoutFormattingCodes(name)
                .toLowerCase(Locale.ROOT), 0) > 1) {
            String id = attribute.getAttribute().getName();
            String prefix = id.split("[.:]", 2)[0];
            // Use the literal ID prefix unless the owner is explicitly known. Never merge same-name attributes.
            name += " [" + (prefix.equals("xat") ? "T&B" : prefix) + "]";
        }
        return name;
    }

    private TextFormatting changeColor(String id, double difference) {
        if (Math.abs(difference) < 0.0000001D) {
            return TextFormatting.GRAY;
        }
        if (this.coreRank(id) < 0 && !id.startsWith("xat.resistance.")) {
            return TextFormatting.AQUA;
        }
        boolean benefit = difference > 0D;
        if (id.equals("xat.entityMagic.regen.cooldown")) {
            benefit = !benefit;
        }
        return benefit ? TextFormatting.GREEN : TextFormatting.RED;
    }

    private String value(IAttributeInstance attribute, double value) {
        return this.numbers.format(this.isResistance(attribute) ? value * 100D : value) + (this.isResistance(attribute) ? "%" : "");
    }

    private void addModifier(String source, IAttributeInstance attribute, double amount, int op, int width) {
        this.modifiers.addAll(this.fontRenderer.listFormattedStringToWidth(source, width));
        double value = op == 0 ? amount : amount * 100D;
        if (op == 0 && this.isResistance(attribute)) {
            value *= 100D;
        }
        String formatted = this.changeColor(attribute.getAttribute().getName(), amount) + (value >= 0D ? "+" : "")
                + this.numbers.format(value) + (op == 0 && !this.isResistance(attribute) ? "" : "%");
        this.modifiers.addAll(this.fontRenderer.listFormattedStringToWidth(formatted + TextFormatting.GRAY + " — "
                + this.text(op == 0 ? ConstantsLang.STATS_OP_FLAT : op == 1 ? ConstantsLang.STATS_OP_BASE : ConstantsLang.STATS_OP_TOTAL)
                + " (OP " + op + ")", width));
        this.modifiers.add("");
    }

    private boolean addSources(IAttributeInstance attribute, AttributeModifier modifier, EntityProperties properties, int width) {
        if (properties == null || !this.isResistance(attribute) || modifier.getOperation() != 0
                || !(ElementalAttributes.RULES.equals(modifier.getID()) || ElementalAttributes.ABILITIES.equals(modifier.getID()))) {
            return false;
        }
        NBTTagList sources = properties.getAttributeSources().getTagList(attribute.getAttribute().getName(), 10);
        List<NBTTagCompound> entries = new ArrayList<>();
        List<String> names = new ArrayList<>();
        double total = 0D;
        for (int i = 0; i < sources.tagCount(); i++) {
            NBTTagCompound source = sources.getCompoundTagAt(i);
            if (modifier.getID().toString().equals(source.getString("Modifier"))) {
                ITextComponent name = ITextComponent.Serializer.jsonToComponent(source.getString("Source"));
                if (name == null) {
                    return false;
                }
                entries.add(source);
                names.add(name.getUnformattedComponentText());
                total += source.getDouble("Amount");
            }
        }
        // Attribute and capability packets can arrive separately. Show source details only when their sum matches the live modifier.
        if (entries.isEmpty() || !Double.isFinite(total)
                || Math.abs(total - modifier.getAmount()) > 1E-9 * Math.max(1D, Math.abs(modifier.getAmount()))) {
            return false;
        }
        for (int i = 0; i < entries.size(); i++) {
            this.addModifier(names.get(i), attribute, entries.get(i).getDouble("Amount"), 0, width);
        }
        return true;
    }

    private String source(IAttributeInstance attribute, AttributeModifier modifier) {
        // These UUIDs identify combined pools, not one particular race, item or ability.
        if (this.isResistance(attribute)) {
            if (ElementalAttributes.RULES.equals(modifier.getID())) {
                return this.text(ConstantsLang.STATS_RULE_SOURCE);
            }
            if (ElementalAttributes.ABILITIES.equals(modifier.getID())) {
                return this.text(ConstantsLang.STATS_ABILITY_SOURCE);
            }
        }
        EntityProperties properties = Capabilities.getEntityProperties(this.player);
        if (properties != null) {
            for (String source : new String[]{
                    "race",
                    "gender"
            }) {
                String key = "xat.raceAttributes.incoming." + source + ":" + attribute.getAttribute()
                        .getName() + ":" + modifier.getOperation();
                for (int occurrence = 0; occurrence < this.raceDefinitionCount; occurrence++) {
                    String name = key + (occurrence == 0 ? "" : ":" + occurrence);
                    if (modifier.getID().equals(UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8)))) {
                        String condition = properties.getAttributeSources()
                                .getCompoundTag("Conditions")
                                .getString(modifier.getID().toString());
                        return this.text(ConstantsLang.STATS_RACE_SOURCE, properties.getRaceHandler().getDisplayName())
                                + (source.equals("gender") ? " — " + this.text(ConstantsLang.TOOLTIP_GENDER) : "")
                                + (condition.isEmpty() ? "" : " — " + AttributeConditionDisplay.format(condition, keyName -> this.text(keyName)));
                    }
                }
            }
        }
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            ItemStack stack = this.player.getItemStackFromSlot(slot);
            if (!stack.isEmpty()) {
                for (AttributeModifier equipped : stack.getAttributeModifiers(slot)
                        .get(attribute.getAttribute().getName())) {
                    if (equipped.getID().equals(modifier.getID())) {
                        return stack.getDisplayName() + " — " + modifier.getName();
                    }
                }
            }
        }
        for (PotionEffect effect : this.player.getActivePotionEffects()) {
            AttributeModifier effectModifier = effect.getPotion()
                    .getAttributeModifierMap()
                    .get(attribute.getAttribute());
            if (effectModifier != null && effectModifier.getID().equals(modifier.getID())) {
                return this.text(effect.getPotion().getName()) + " — " + modifier.getName();
            }
        }
        // Keep the modifier name when its source is unknown; the name alone cannot identify an item or mod.
        return this.text(ConstantsLang.STATS_SOURCE_FALLBACK, modifier.getName());
    }

    private int listTop() {
        return this.elements ? 64 : LIST_TOP;
    }

    private String getGenderName(int gender) {
        switch (gender) {
            case 1:
                return ConstantsTextTranslations.TOOLTIP_MALE.getUnformattedComponentText();
            case 2:
                return ConstantsTextTranslations.TOOLTIP_FEMALE.getUnformattedComponentText();
            default:
                return ConstantsTextTranslations.GUI_RACE_NORMAL.getUnformattedComponentText();
        }
    }

    private int listRows() {
        return Math.max(1, (this.bottom - this.listTop() - 4) / ROW_HEIGHT);
    }

    private int detailRows() {
        return Math.max(1, (this.bottom - this.modifierTop - 8) / 10);
    }

    private int clamp(int value, int size, int visible) {
        return Math.max(0, Math.min(value, Math.max(0, size - visible)));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // Parent owns background and persistent navigation. Both tabs share this exact panel layout.
        drawRect(8, 56, this.split - 4, this.bottom, 0xF2181C22);
        drawRect(this.split + 2, 56, this.width - 8, this.bottom, 0xF2181C22);
        drawRect(8, 56, this.split - 4, 58, 0xFF527E89);
        drawRect(this.split + 2, 56, this.width - 8, 58, 0xFF527E89);
        EntityProperties properties = Capabilities.getEntityProperties(this.player);
        double baseHeight = properties == null ? 1.8D : properties.getDefaultHeight();
        double baseWidth = properties == null ? 0.6D : properties.getDefaultWidth();
        String gender = ConstantsTextTranslations.TOOLTIP_GENDER.getUnformattedComponentText() + ": "
                + this.getGenderName(properties == null ? 0 : properties.getRaceHandler().getGender());
        String height = ConstantsTextTranslations.GUI_HEIGHT.getUnformattedComponentText() + ": " + this.numbers.format(this.player.height)
                + " (" + this.numbers.format(this.player.height / baseHeight * 100D) + "%)";
        String width = ConstantsTextTranslations.GUI_WIDTH.getUnformattedComponentText() + ": " + this.numbers.format(this.player.width)
                + " (" + this.numbers.format(this.player.width / baseWidth * 100D) + "%)";
        if (!this.elements) {
            this.fontRenderer.drawString(this.fontRenderer.trimStringToWidth(gender, this.split - 30), 14, 64, 0xDDDDDD);
            this.fontRenderer.drawString(this.fontRenderer.trimStringToWidth(height, this.split - 30), 14, 76, 0xDDDDDD);
            this.fontRenderer.drawString(this.fontRenderer.trimStringToWidth(width, this.split - 30), 14, 88, 0xDDDDDD);
        }
        IAttributeInstance current = this.current();
        for (int row = 0; row < this.listRows() && row + this.listScroll < this.rows.size(); row++) {
            Row entry = this.rows.get(row + this.listScroll);
            int y = this.listTop() + row * ROW_HEIGHT;
            boolean selected = (entry.attribute != null && entry.attribute == current)
                    || (entry.kind == RULES && this.selectedElement == null);
            drawRect(10, y, this.split - 12, y + ROW_HEIGHT, selected ? 0xFF304A54 : row % 2 == 0 ? 0xFF20262E : 0xFF181C22);
            if (selected) {
                drawRect(10, y, 12, y + ROW_HEIGHT, 0xFF72D0D0);
            }
            if (entry.attribute == null) {
                this.fontRenderer.drawString(this.fontRenderer.trimStringToWidth(entry.label, this.split - 34), 16, y + 5,
                        entry.kind == HEADING ? 0xFFE2BC73 : 0xFF88D5DD);
            } else {
                IAttributeInstance attribute = entry.attribute;
                String id = attribute.getAttribute().getName();
                int count = this.modifierCounts.getOrDefault(id, 0);
                String value = this.value(attribute, attribute.getAttributeValue());
                TextFormatting color = this.changeColor(id, attribute.getAttributeValue() - attribute.getBaseValue());
                if (color == TextFormatting.GRAY && count > 0) {
                    color = TextFormatting.AQUA;
                }
                int valueWidth = Math.min(this.fontRenderer.getStringWidth(value), (this.split - 34) / 2);
                int valueX = this.split - 18 - valueWidth;
                this.fontRenderer.drawString(this.fontRenderer.trimStringToWidth(this.name(attribute), Math.max(0, valueX - 22)), 16, y + 5, 0xE5E5E5);
                this.fontRenderer.drawString(color + this.fontRenderer.trimStringToWidth(value, valueWidth), valueX, y + 5, 0xFFFFFF);
            }
        }
        this.scrollbar(this.split - 12, this.listTop(), this.bottom - 4, this.rows.size(), this.listRows(), this.listScroll);
        int x = this.split + 10;
        String title = current == null ? this.text(ConstantsLang.STATS_RULES) : this.name(current);
        this.fontRenderer.drawString(this.fontRenderer.trimStringToWidth(title, this.width - x - 20), x, 64, 0xFFE2BC73);
        this.drawLines(this.description, 0, Math.max(0, (this.modifierTop - 112) / 10), x, 80);
        if (current != null) {
            this.fontRenderer.drawString(this.text(ConstantsLang.STATS_BASE, this.value(current, current.getBaseValue())), x, this.modifierTop - 28, 0xBBBBBB);
            this.fontRenderer.drawString(this.changeColor(current.getAttribute()
                    .getName(), current.getAttributeValue() - current.getBaseValue())
                    + this.text(ConstantsLang.STATS_CURRENT, this.value(current, current.getAttributeValue())), x, this.modifierTop - 18, 0xFFFFFF);
        }
        this.fontRenderer.drawString(this.text(current == null ? ConstantsLang.STATS_RULE_DETAILS : ConstantsLang.STATS_MODIFIERS), x, this.modifierTop - 8, 0xFFE2BC73);
        this.drawLines(this.detailContent(), this.modifierScroll, this.detailRows(), x, this.modifierTop + 4);
        this.scrollbar(this.width - 16, this.modifierTop + 4, this.bottom - 4, this.detailContent()
                .size(), this.detailRows(), this.modifierScroll);
        // All hover overlays draw after both panels.
        if (!this.elements && mouseX >= 8 && mouseX < this.split && mouseY >= 60 && mouseY < this.listTop()) {
            List<String> tooltip = new ArrayList<>();
            tooltip.add(height);
            tooltip.add(width);
            tooltip.addAll(this.fontRenderer.listFormattedStringToWidth(this.text(ConstantsLang.STATS_SIZE_BASELINE), 220));
            this.drawHoveringText(tooltip, mouseX, mouseY);
        } else if (mouseX >= 8 && mouseX < this.split - 14 && mouseY >= this.listTop() && mouseY < this.listTop() + this.listRows() * ROW_HEIGHT) {
            int index = this.listScroll + (mouseY - this.listTop()) / ROW_HEIGHT;
            if (index < this.rows.size() && this.rows.get(index).attribute != null) {
                IAttributeInstance attribute = this.rows.get(index).attribute;
                List<String> tooltip = new ArrayList<>();
                tooltip.add(this.name(attribute) + ": " + this.value(attribute, attribute.getAttributeValue()));
                tooltip.add(TextFormatting.GRAY + attribute.getAttribute().getName());
                tooltip.add(this.text(ConstantsLang.STATS_MODIFIER_COUNT, this.modifierCounts.getOrDefault(attribute.getAttribute()
                        .getName(), 0)));
                tooltip.addAll(this.fontRenderer.listFormattedStringToWidth(this.text(ConstantsLang.STATS_COLOR_LEGEND), 220));
                tooltip.addAll(this.fontRenderer.listFormattedStringToWidth(this.text(ConstantsLang.STATS_CLIENT_VALUES), 220));
                this.drawHoveringText(tooltip, mouseX, mouseY);
            }
        } else if (mouseX >= this.split + 2 && mouseX < this.width - 8 && mouseY >= 80 && mouseY < this.modifierTop - 28) {
            this.drawHoveringText(this.description, mouseX, mouseY);
        } else if (current != null && mouseX >= this.split + 2 && mouseX < this.width - 8 && mouseY >= this.modifierTop - 8 && mouseY < this.modifierTop + 4) {
            this.drawHoveringText(this.fontRenderer.listFormattedStringToWidth(this.text(ConstantsLang.STATS_OPERATION_ORDER), 220), mouseX, mouseY);
        }
    }

    private void drawLines(List<String> lines, int offset, int count, int x, int y) {
        for (int i = 0; i < count && offset + i < lines.size(); i++) {
            this.fontRenderer.drawString(lines.get(offset + i), x, y + i * 10, 0xDDDDDD);
        }
    }

    private void scrollbar(int x, int top, int bottom, int size, int visible, int offset) {
        if (size <= visible) {
            return;
        }
        drawRect(x, top, x + 4, bottom, 0xFF333D47);
        int thumb = Math.max(8, (bottom - top) * visible / size);
        int y = top + (bottom - top - thumb) * offset / (size - visible);
        drawRect(x, y, x + 4, y + thumb, 0xFF92B7BE);
    }

    @Override
    public void handleMouseInput() throws IOException {
        // Parent dispatches clicks/releases. Read only the wheel here to avoid processing a click twice.
        int wheel = Mouse.getEventDWheel();
        int x = Mouse.getEventX() * this.width / this.mc.displayWidth;
        int y = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
        if (wheel == 0 || y < this.listTop() || y >= this.bottom) {
            return;
        }
        int step = wheel > 0 ? -3 : 3;
        if (x >= 8 && x < this.split) {
            this.listScroll = this.clamp(this.listScroll + step, this.rows.size(), this.listRows());
        } else if (x >= this.split && x < this.width - 8 && y >= this.modifierTop) {
            this.modifierScroll = this.clamp(this.modifierScroll + step, this.detailContent()
                    .size(), this.detailRows());
        }
    }

    @Override
    protected void mouseClicked(int x, int y, int button) {
        if (button != 0 || y >= this.bottom) {
            return;
        }
        this.dragList = x >= this.split - 14 && x < this.split - 4 && y >= this.listTop();
        this.dragDetail = x >= this.width - 18 && x < this.width - 8 && y >= this.modifierTop + 4;
        if (this.dragList || this.dragDetail) {
            this.mouseClickMove(x, y, button, 0);
        } else if (x >= 8 && x < this.split - 14 && y >= this.listTop() && y < this.listTop() + this.listRows() * ROW_HEIGHT) {
            int index = this.listScroll + (y - this.listTop()) / ROW_HEIGHT;
            if (index < this.rows.size()) {
                Row row = this.rows.get(index);
                if (row.kind == OTHER) {
                    this.showOther = !this.showOther;
                } else if (row.kind == RULES) {
                    this.selectedElement = null;
                    this.modifierScroll = 0;
                } else if (row.attribute != null) {
                    if (this.elements) {
                        this.selectedElement = row.attribute.getAttribute().getName();
                    } else {
                        this.selectedStats = row.attribute.getAttribute().getName();
                    }
                    this.modifierScroll = 0;
                }
                this.refresh();
            }
        }
    }

    @Override
    protected void mouseClickMove(int x, int y, int button, long elapsed) {
        if (this.dragList) {
            this.listScroll = this.dragOffset(y, this.listTop(), this.rows.size(), this.listRows());
        }
        if (this.dragDetail) {
            this.modifierScroll = this.dragOffset(y, this.modifierTop + 4, this.detailContent()
                    .size(), this.detailRows());
        }
    }

    private int dragOffset(int y, int top, int size, int visible) {
        return this.clamp((y - top) * Math.max(0, size - visible) / Math.max(1, this.bottom - 4 - top), size, visible);
    }

    @Override
    protected void mouseReleased(int x, int y, int button) {
        this.dragList = false;
        this.dragDetail = false;
    }
}
