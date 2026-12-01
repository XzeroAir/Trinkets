package xzeroair.trinkets.traits.elements;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryEntry;
import xzeroair.trinkets.Registries;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.interfaces.IDescriptionInterface;

import javax.annotation.Nullable;

public class Element extends IForgeRegistryEntry.Impl<Element> implements IDescriptionInterface {

    public static final ForgeRegistry<Element> Registry = Registries.getElementRegistry();
    /*----------------------------------Constructor----------------------------------------*/

    protected final String name;
    private int primaryColor;
    private int secondaryColor;
    private String translationKey;

    public Element(String name, int primaryColor, int secondaryColor) {
        this.name = name;
        this.setTranslationKey(name);
        this.setRegistryName(name);
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
    }

    public Element(String name) {
        this(name, 16777215, 16777215);
    }

    public String getName() {
        return this.name;
    }

    protected Element setTranslationKey(String translationKey) {
        this.translationKey = translationKey;
        return this;
    }

    public String getTranslationKey() {
        return Reference.MODID + ".element." + this.translationKey;
    }

    @Override
    public String getDisplayName() {
        return new TextComponentTranslation(this.getTranslationKey().toLowerCase() + ".name").getFormattedText();
    }

    public int getPrimaryColor() {
        return primaryColor;
    }

    public int getSecondaryColor() {
        return secondaryColor;
    }

    /*----------------------------------Registry----------------------------------------*/

    public int getID() {
        return Registry.getID(this);
    }

    public static int getIdFromElement(Element element) {
        return element == null ? 0 : Registry.getID(element);
    }

    public static Element getById(int id) {
        return Registry.getValue(id);
    }

    @Nullable
    public static Element getByNameOrId(String id) {
        Element item = Registry.getValue(new ResourceLocation(id));
        if (item == null) {
            try {
                return getById(Integer.parseInt(id));
            } catch (NumberFormatException ignored) {
            }
        }
        return item;
    }

    public static void registerElements() {
        Registry.register(new Element("Neutral"));
        Registry.register(new Element("Air", 10610356, 13816530));
        Registry.register(new Element("Dark", 3289650, 1644825));
        Registry.register(new Element("Earth", 4795939, 9136703));
        Registry.register(new Element("Fire", 16711680, 16737832));
        Registry.register(new Element("Ice", 1999615, 15132415));
        Registry.register(new Element("Light", 16777215, 14474240));
        Registry.register(new Element("Lightning", 4915275, 14381019));
        Registry.register(new Element("Poison", 3307570, 38912));
        Registry.register(new Element("Void", 3289650, 9509561));
        Registry.register(new Element("Water", 100, 20680));
        Registry.register(new Element("Wood", 6765824, 5277000));
    }

}