package goldenapple.rfdrills.config;

import static net.minecraftforge.common.config.Configuration.CATEGORY_GENERAL;

import java.io.File;
import java.util.Map;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import cpw.mods.fml.client.event.ConfigChangedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import goldenapple.rfdrills.item.ToolTier;
import goldenapple.rfdrills.reference.Reference;
import goldenapple.rfdrills.util.LogHelper;

public class ConfigHandler {

    public static Configuration config;

    public static boolean integrateTE;
    public static boolean integrateEIO;
    public static boolean integrateRArs;

    public static boolean shearsDefault;
    public static boolean modeShiftClickTE;
    public static boolean modeShiftClickEIO;
    public static int animationType;

    public ConfigHandler(File file) {
        if (config == null) config = new Configuration(file);
        loadConfig();
    }

    private void loadConfig() {
        migrateLegacyEntries();

        integrateTE = config.get(CATEGORY_GENERAL, "Integrate TE", true)
            .setLanguageKey("config.integrateTE")
            .setRequiresMcRestart(true)
            .getBoolean();
        integrateEIO = config.get(CATEGORY_GENERAL, "Integrate EIO", true)
            .setLanguageKey("config.integrateEIO")
            .setRequiresMcRestart(true)
            .getBoolean();
        integrateRArs = config.get(CATEGORY_GENERAL, "Integrate Redstone Arsenal", true)
            .setLanguageKey("config.integrateRArs")
            .setRequiresMcRestart(true)
            .getBoolean();

        shearsDefault = config.get(CATEGORY_GENERAL, "Shears Default", true)
            .setLanguageKey("config.shearsDefault")
            .getBoolean();
        modeShiftClickTE = config.get(CATEGORY_GENERAL, "TE Mode Switch Shift+Click", false)
            .setLanguageKey("config.modeShiftClickTE")
            .getBoolean();
        modeShiftClickEIO = config.get(CATEGORY_GENERAL, "EIO Mode Switch Shift+Click", true)
            .setLanguageKey("config.modeShiftClickEIO")
            .getBoolean();
        animationType = config.get(CATEGORY_GENERAL, "Mining Animation Type", 2)
            .setLanguageKey("config.animationType")
            .setMinValue(0)
            .setMaxValue(2)
            .setRequiresMcRestart(true)
            .getInt();

        for (ToolTier tier : ToolTier.values()) {
            tier.loadFromConfig(config);
        }

        if (config.hasChanged()) config.save();
    }

    private static void migrateLegacyEntries() {
        if (config.hasCategory("hoe_tier1")) renameCategory("hoe_tier1", "hoe");
        if (config.hasCategory("drill_tier5")) renameCategory("drill_tier5", "fluxcrusher");

        for (String categoryName : config.getCategoryNames()) {
            for (Map.Entry<String, Property> entry : config.getCategory(categoryName)
                .entrySet()) {
                String key = entry.getKey();
                if (key.equals("Enchantablility") || key.equals("Enchantibility")) {
                    renameProperty(categoryName, key, "Enchantability");
                }
            }
        }
        removeProperty(CATEGORY_GENERAL, "TE Mode Switch Sound");
        removeProperty(CATEGORY_GENERAL, "EIO Mode Switch Sound");
    }

    private static void removeProperty(String category, String name) {
        if (config.hasCategory(category) && config.getCategory(category)
            .containsKey(name)) {
            LogHelper.info("Outdated config contains property %s in category %s! Removing..", name, category);
            config.getCategory(category)
                .remove(name);
        }
    }

    private static void renameProperty(String category, String nameOld, String nameNew) {
        LogHelper
            .info("Outdated config contains property %s in category %s! Renaming to %s...", nameOld, category, nameNew);
        config.renameProperty(category, nameOld, nameNew);
    }

    private static void renameCategory(String categoryOld, String categoryNew) {
        if (config.hasCategory(categoryOld)) {
            LogHelper.info("Outdated config contains category %s! Renaming to %s...", categoryOld, categoryNew);
            for (Map.Entry<String, Property> entry : config.getCategory(categoryOld)
                .entrySet()) {
                config.getCategory(categoryNew)
                    .put(entry.getKey(), entry.getValue());
            }
            config.removeCategory(config.getCategory(categoryOld));
        }
    }

    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (event.modID.equals(Reference.MOD_ID)) loadConfig();
    }
}
