package goldenapple.rfdrills.client.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.common.config.Configuration;

import cpw.mods.fml.client.config.DummyConfigElement;
import cpw.mods.fml.client.config.GuiConfig;
import cpw.mods.fml.client.config.IConfigElement;
import goldenapple.rfdrills.config.ConfigHandler;
import goldenapple.rfdrills.item.ToolTier;
import goldenapple.rfdrills.reference.Reference;

public class RFDrillsGuiConfig extends GuiConfig {

    public RFDrillsGuiConfig(GuiScreen parentScreen) {
        super(parentScreen, getConfigElements(), Reference.MOD_ID, false, false, Reference.MOD_NAME);
    }

    @SuppressWarnings("unchecked")
    private static List<IConfigElement> getConfigElements() {
        List<IConfigElement> list = new ArrayList<IConfigElement>();
        list.addAll(
            new ConfigElement(ConfigHandler.config.getCategory(Configuration.CATEGORY_GENERAL)).getChildElements());

        for (ToolTier tier : ToolTier.values()) {
            list.add(getCategoryElement(tier.configCategory, tier.configLangKey));
        }
        return list;
    }

    @SuppressWarnings("unchecked")
    private static IConfigElement getCategoryElement(String category, String langKey) {
        return new DummyConfigElement.DummyCategoryElement(
            StatCollector.translateToLocal(langKey),
            langKey,
            new ConfigElement(ConfigHandler.config.getCategory(category)).getChildElements());
    }
}
