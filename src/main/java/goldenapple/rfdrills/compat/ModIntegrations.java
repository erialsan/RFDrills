package goldenapple.rfdrills.compat;

import java.lang.reflect.Field;
import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import goldenapple.rfdrills.config.ConfigHandler;
import goldenapple.rfdrills.util.LogHelper;

public final class ModIntegrations {

    private static boolean teLoaded;
    private static boolean eioLoaded;
    private static boolean rArsLoaded;
    private static boolean rArmLoaded;
    private static boolean sjLoaded;
    private static boolean xuLoaded;
    private static boolean wailaLoaded;

    private static boolean sjIntegratesTE;
    private static boolean sjIntegratesEIO;

    private ModIntegrations() {}

    public static void init() {
        teLoaded = Loader.isModLoaded("ThermalExpansion");
        eioLoaded = Loader.isModLoaded("EnderIO");
        rArsLoaded = Loader.isModLoaded("RedstoneArsenal");
        rArmLoaded = Loader.isModLoaded("RArm");
        sjLoaded = Loader.isModLoaded("simplyjetpacks");
        xuLoaded = Loader.isModLoaded("ExtraUtilities");
        wailaLoaded = Loader.isModLoaded("Waila");

        sjIntegratesTE = false;
        sjIntegratesEIO = false;
        if (sjLoaded) {
            try {
                Class<?> configClass = Class.forName("tonius.simplyjetpacks.config.Config");
                sjIntegratesTE = readBooleanField(configClass, "enableIntegrationTE");
                sjIntegratesEIO = readBooleanField(configClass, "enableIntegrationEIO");
            } catch (Exception e) {
                LogHelper.error("Failed to inspect tonius.simplyjetpacks.config.Config: %s", e.getMessage());
            }
        }
    }

    private static boolean readBooleanField(Class<?> clazz, String fieldName) {
        try {
            Field field = clazz.getDeclaredField(fieldName);
            return field.getBoolean(null);
        } catch (Exception e) {
            LogHelper.error("Failed to reflect %s in %s: %s", fieldName, clazz.getName(), e.getMessage());
            return false;
        }
    }

    public static boolean isTEActive() {
        return teLoaded && ConfigHandler.integrateTE;
    }

    public static boolean isEIOActive() {
        return eioLoaded && ConfigHandler.integrateEIO;
    }

    public static boolean isAnyCoreModActive() {
        return isTEActive() || isEIOActive();
    }

    public static boolean isRArsActive() {
        return isTEActive() && ConfigHandler.integrateRArs && (rArsLoaded || sjIntegratesTE);
    }

    public static boolean needsRArsReplacement() {
        return isRArsActive() && !rArsLoaded && sjIntegratesTE;
    }

    public static boolean needsSJReplacementEIO() {
        return isEIOActive() && !sjIntegratesEIO;
    }

    public static boolean isRArmLoaded() {
        return rArmLoaded;
    }

    public static boolean isSJLoaded() {
        return sjLoaded;
    }

    public static boolean isXULoaded() {
        return xuLoaded;
    }

    public static boolean isWailaLoaded() {
        return wailaLoaded;
    }

    public static ItemStack findExternalStack(String modId, String itemName, int meta) {
        Item item = GameRegistry.findItem(modId, itemName);
        if (item == null) {
            LogHelper.warn("External item %s:%s (meta %d) not found.", modId, itemName, meta);
            return null;
        }
        return new ItemStack(item, 1, meta);
    }

    public static Item findExternalItem(String modId, String itemName) {
        return GameRegistry.findItem(modId, itemName);
    }

    public static ItemStack findFirstOre(String ore) {
        List<ItemStack> ores = OreDictionary.getOres(ore);
        return ores.isEmpty() ? null : ores.get(0);
    }
}
