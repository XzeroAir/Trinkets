package xzeroair.trinkets.client.gui;

import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.DefaultGuiFactory;
import net.minecraftforge.fml.client.config.DummyConfigElement.DummyCategoryElement;
import net.minecraftforge.fml.client.config.GuiConfig;
import net.minecraftforge.fml.client.config.IConfigElement;
import xzeroair.trinkets.Trinkets;
import xzeroair.trinkets.util.ConstantsConfigLang;
import xzeroair.trinkets.util.Reference;
import xzeroair.trinkets.util.TrinketsConfig;
import xzeroair.trinkets.util.config.ConfigFiles;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TrinketsGuiFactory extends DefaultGuiFactory {

    public TrinketsGuiFactory() {
        super(Reference.MODID, GuiConfig.getAbridgedConfigPath(Trinkets.config.toString()));
    }

    @Override
    public boolean hasConfigGui() {
        return super.hasConfigGui();
    }

    @Override
    public GuiScreen createConfigGui(GuiScreen parent) {
        return new GuiConfig(parent, getConfigElements(), Reference.MODID, false, false, GuiConfig.getAbridgedConfigPath(Trinkets.config.toString()));
    }

    @Nonnull
    private static List<IConfigElement> getConfigElements() {
        return getConfigElements(ConfigElement.from(TrinketsConfig.class));
    }

    protected static List<IConfigElement> getConfigElements(IConfigElement main) {
        List<IConfigElement> list = new ArrayList<>();
        Map<String, IConfigElement> files = new LinkedHashMap<>();
        String server = Configuration.CATEGORY_GENERAL + "." + ConstantsConfigLang.CONFIG_SERVER_SETTINGS_NAME + ".";
        addFileConfigs(files, server + ConstantsConfigLang.CONFIG_RACES_NAME, ConfigFiles.getRaceFiles());
        addFileConfigs(files, server + ConstantsConfigLang.CONFIG_ITEMS_NAME, ConfigFiles.getItemFiles());
        String itemsPath = (server + ConstantsConfigLang.CONFIG_ITEMS_NAME).toLowerCase(Locale.ENGLISH);
        List<IConfigElement> items = new ArrayList<>();
        for (Map.Entry<String, IConfigElement> file : files.entrySet()) {
            if (file.getKey().startsWith(itemsPath + ".") && file.getValue() != null) {
                items.add(file.getValue());
            }
        }
        Map<String, IConfigElement> rings = new LinkedHashMap<>();
        addFileConfigs(rings, itemsPath + "." + ConstantsConfigLang.CONFIG_ITEMS_TRANSFORMATION_NAME, ConfigFiles.getTransformationFiles());
        // These are navigation only; neither parent needs a category in the main file.
        items.add(new DummyCategoryElement(ConstantsConfigLang.CONFIG_ITEMS_TRANSFORMATION_NAME.toLowerCase(Locale.ENGLISH), ConstantsConfigLang.CONFIG_ITEMS_TRANSFORMATION, new ArrayList<>(rings.values())));
        files.put(itemsPath, new DummyCategoryElement(ConstantsConfigLang.CONFIG_ITEMS_NAME.toLowerCase(Locale.ENGLISH), ConstantsConfigLang.CONFIG_ITEMS, items));
        for (IConfigElement element : main.getChildElements()) {
            list.add(withFileConfigs(element, files));
        }
        return list;
    }

    protected static void addFileConfigs(Map<String, IConfigElement> files, String parent, Class<?>[] roots) {
        String clientName = ConstantsConfigLang.CONFIG_CLIENT_SETTINGS_NAME.toLowerCase(Locale.ENGLISH);
        for (Class<?> root : roots) {
            List<IConfigElement> elements = ConfigElement.from(root).getChildElements();
            IConfigElement client = null;
            for (IConfigElement element : elements) {
                if (element.getName().equals(clientName)) {
                    client = element;
                }
            }
            for (IConfigElement element : elements) {
                if (element == client) {
                    continue;
                }
                IConfigElement settings = element;
                if (client != null) {
                    List<IConfigElement> children = new ArrayList<>(element.getChildElements());
                    children.add(client);
                    settings = category(element, children);
                    // Item-local render controls now live with the item, not in a second menu.
                    files.put((Configuration.CATEGORY_GENERAL + "." + ConstantsConfigLang.CONFIG_CLIENT_SETTINGS_NAME + "." + ConstantsConfigLang.CONFIG_ITEMS_NAME + "." + element.getName()).toLowerCase(Locale.ENGLISH), null);
                }
                files.put((parent + "." + element.getName()).toLowerCase(Locale.ENGLISH), settings);
            }
        }
    }

    /** Reuse file-backed properties at their menu locations without editing saved old entries. */
    protected static IConfigElement withFileConfigs(IConfigElement element, Map<String, IConfigElement> files) {
        if (element.isProperty()) {
            return element;
        }
        String prefix = element.getQualifiedName() + ".";
        boolean changed = false;
        for (String path : files.keySet()) {
            if (path.startsWith(prefix)) {
                changed = true;
                break;
            }
        }
        if (!changed) {
            return element;
        }
        List<IConfigElement> children = new ArrayList<>();
        List<String> present = new ArrayList<>();
        for (IConfigElement child : element.getChildElements()) {
            String path = child.getQualifiedName();
            present.add(path);
            if (files.containsKey(path)) {
                if (files.get(path) != null) {
                    children.add(files.get(path));
                }
            } else {
                children.add(withFileConfigs(child, files));
            }
        }
        for (Map.Entry<String, IConfigElement> file : files.entrySet()) {
            String path = file.getKey();
            if (file.getValue() != null && path.startsWith(prefix) && path.indexOf('.', prefix.length()) == -1 && !present.contains(path)) {
                children.add(file.getValue());
            }
        }
        return category(element, children);
    }

    protected static IConfigElement category(IConfigElement element, List<IConfigElement> children) {
        DummyCategoryElement category = new DummyCategoryElement(element.getName(), element.getLanguageKey(), children) {
            @Override
            public String getQualifiedName() {
                return element.getQualifiedName();
            }

            @Override
            public String getComment() {
                return element.getComment();
            }
        };
        category.setRequiresMcRestart(element.requiresMcRestart());
        category.setRequiresWorldRestart(element.requiresWorldRestart());
        return category;
    }
}
