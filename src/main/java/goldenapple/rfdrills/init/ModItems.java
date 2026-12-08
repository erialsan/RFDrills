package goldenapple.rfdrills.init;

import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import cpw.mods.fml.common.registry.GameRegistry;
import goldenapple.rfdrills.compat.ModIntegrations;
import goldenapple.rfdrills.item.EnumModType;
import goldenapple.rfdrills.item.ItemChainsaw;
import goldenapple.rfdrills.item.ItemDrill;
import goldenapple.rfdrills.item.ItemFluxCrusher;
import goldenapple.rfdrills.item.ItemFluxHoe;
import goldenapple.rfdrills.item.ItemMultiMetadata;
import goldenapple.rfdrills.item.ItemMultiMetadata.SubItemSpec;
import goldenapple.rfdrills.item.ItemReplacement;
import goldenapple.rfdrills.item.ItemSoulCrusher;
import goldenapple.rfdrills.item.ToolTier;
import goldenapple.rfdrills.reference.Names;
import goldenapple.rfdrills.util.LogHelper;

public class ModItems {

    // Metadata ordinals are persisted in world saves; append-only to preserve compatibility.
    public enum TEComponent {

        MOTOR_LEADSTONE("leadstone_motor", EnumRarity.common),
        MOTOR_HARDENED("hardened_motor", EnumRarity.common),
        MOTOR_REDSTONE("redstone_motor", EnumRarity.uncommon),
        MOTOR_REDSTONE_FRAME("redstone_motor_frame", EnumRarity.common),
        MOTOR_RESONANT("resonant_motor", EnumRarity.rare),
        MOTOR_RESONANT_FRAME("resonant_motor_frame", EnumRarity.common),
        FLUCTUATING_CORE("fluctuating_core", EnumRarity.rare),
        FLUCTUATING_CORE_FRAME("fluctuating_core_frame", EnumRarity.rare),
        SUPERCONDUCTANCE_COIL("superconductance_coil", EnumRarity.uncommon);

        final SubItemSpec spec;

        TEComponent(String name, EnumRarity rarity) {
            this.spec = new SubItemSpec(name, rarity, false);
        }

        public ItemStack stack() {
            return new ItemStack(componentTE, 1, ordinal());
        }

        static SubItemSpec[] specs() {
            TEComponent[] values = values();
            SubItemSpec[] result = new SubItemSpec[values.length];
            for (int i = 0; i < values.length; i++) result[i] = values[i].spec;
            return result;
        }
    }

    public enum EIOComponent {

        MOTOR_BASIC("basic_motor", EnumRarity.common, false),
        MOTOR_ADVANCED("advanced_motor", EnumRarity.uncommon, false),
        RESONATING_CRYSTAL("resonating_crystal", EnumRarity.uncommon, true),
        SOULARIUM_NUGGET("soularium_nugget", EnumRarity.common, false),
        DARK_SOULARIUM_NUGGET("dark_soularium_nugget", EnumRarity.uncommon, true),
        DESTRUCTIVE_CRYSTAL("destructive_crystal", EnumRarity.uncommon, true, "rfdrills.soul_upgrade.tooltip"),
        EARTHSHAKING_CRYSTAL("earthshaking_crystal", EnumRarity.rare, true, "rfdrills.soul_upgrade.tooltip");

        final SubItemSpec spec;

        EIOComponent(String name, EnumRarity rarity, boolean hasEffect, String... tooltips) {
            this.spec = new SubItemSpec(name, rarity, hasEffect, tooltips);
        }

        public int meta() {
            return ordinal();
        }

        public ItemStack stack() {
            return new ItemStack(componentEIO, 1, ordinal());
        }

        static SubItemSpec[] specs() {
            EIOComponent[] values = values();
            SubItemSpec[] result = new SubItemSpec[values.length];
            for (int i = 0; i < values.length; i++) result[i] = values[i].spec;
            return result;
        }
    }

    public enum SJReplacement {

        DARK_SOULARIUM("dark_soularium", EnumRarity.uncommon, true);

        final SubItemSpec spec;

        SJReplacement(String name, EnumRarity rarity, boolean hasEffect) {
            this.spec = new SubItemSpec(name, rarity, hasEffect);
        }

        public ItemStack stack() {
            return new ItemStack(replacementSJ, 1, ordinal());
        }

        static SubItemSpec[] specs() {
            SJReplacement[] values = values();
            SubItemSpec[] result = new SubItemSpec[values.length];
            for (int i = 0; i < values.length; i++) result[i] = values[i].spec;
            return result;
        }
    }

    public enum RArsReplacement {

        OBSIDIAN_ROD("obsidian_rod", EnumRarity.uncommon),
        FLUX_OBSIDIAN_ROD("flux_obsidian_rod", EnumRarity.uncommon);

        final SubItemSpec spec;

        RArsReplacement(String name, EnumRarity rarity) {
            this.spec = new SubItemSpec(name, rarity, false);
        }

        public ItemStack stack() {
            return new ItemStack(replacementRA1, 1, ordinal());
        }

        static SubItemSpec[] specs() {
            RArsReplacement[] values = values();
            SubItemSpec[] result = new SubItemSpec[values.length];
            for (int i = 0; i < values.length; i++) result[i] = values[i].spec;
            return result;
        }
    }

    // Thermal Expansion
    public static ItemMultiMetadata componentTE;
    public static ItemReplacement replacementRA1;
    public static Item leadstoneDrill;
    public static Item hardenedDrill;
    public static Item redstoneDrill;
    public static Item resonantDrill;
    public static Item fluxCrusher;
    public static Item leadstoneChainsaw;
    public static Item hardenedChainsaw;
    public static Item redstoneChainsaw;
    public static Item resonantChainsaw;

    // Shared
    public static Item fluxHoe;

    // EnderIO
    public static ItemMultiMetadata componentEIO;
    public static ItemReplacement replacementSJ;
    public static Item basicDrill;
    public static Item advancedDrill;
    public static Item soulCrusher;
    public static Item basicChainsaw;
    public static Item advancedChainsaw;

    public static void init() {
        if (ModIntegrations.isTEActive()) initTE();
        if (ModIntegrations.isEIOActive()) initEIO();
        if (ModIntegrations.isAnyCoreModActive()) {
            fluxHoe = register(new ItemFluxHoe(), Names.FLUX_HOE);
        }
    }

    private static <T extends Item> T register(T item, String name) {
        GameRegistry.registerItem(item, name);
        return item;
    }

    private static void initTE() {
        componentTE = register(new ItemMultiMetadata(Names.COMPONENT_TE, TEComponent.specs()), Names.COMPONENT_TE);

        if (ModIntegrations.needsRArsReplacement()) {
            replacementRA1 = register(
                new ItemReplacement(Names.REPLACEMENT_RA1, "Redstone Arsenal", RArsReplacement.specs()),
                Names.REPLACEMENT_RA1);
        }

        leadstoneDrill = register(
            new ItemDrill(Names.LEADSTONE_DRILL, ToolTier.DRILL1, EnumModType.TE),
            Names.LEADSTONE_DRILL);
        hardenedDrill = register(
            new ItemDrill(Names.HARDENED_DRILL, ToolTier.DRILL2, EnumModType.TE),
            Names.HARDENED_DRILL);
        redstoneDrill = register(
            new ItemDrill(Names.REDSTONE_DRILL, ToolTier.DRILL3, EnumModType.TE),
            Names.REDSTONE_DRILL);
        resonantDrill = register(
            new ItemDrill(Names.RESONANT_DRILL, ToolTier.DRILL4, EnumModType.TE),
            Names.RESONANT_DRILL);

        leadstoneChainsaw = register(
            new ItemChainsaw(Names.LEADSTONE_CHAINSAW, ToolTier.CHAINSAW1, EnumModType.TE),
            Names.LEADSTONE_CHAINSAW);
        hardenedChainsaw = register(
            new ItemChainsaw(Names.HARDENED_CHAINSAW, ToolTier.CHAINSAW2, EnumModType.TE),
            Names.HARDENED_CHAINSAW);
        redstoneChainsaw = register(
            new ItemChainsaw(Names.REDSTONE_CHAINSAW, ToolTier.CHAINSAW3, EnumModType.TE),
            Names.REDSTONE_CHAINSAW);
        resonantChainsaw = register(
            new ItemChainsaw(Names.RESONANT_CHAINSAW, ToolTier.CHAINSAW4, EnumModType.TE),
            Names.RESONANT_CHAINSAW);

        if (ModIntegrations.isRArsActive()) {
            fluxCrusher = register(new ItemFluxCrusher(), Names.FLUX_CRUSHER);
        }
    }

    private static void initEIO() {
        componentEIO = register(new ItemMultiMetadata(Names.COMPONENT_EIO, EIOComponent.specs()), Names.COMPONENT_EIO);
        OreDictionary.registerOre("nuggetSoularium", EIOComponent.SOULARIUM_NUGGET.stack());
        OreDictionary.registerOre("nuggetDarkSoularium", EIOComponent.DARK_SOULARIUM_NUGGET.stack());

        if (ModIntegrations.needsSJReplacementEIO()) {
            LogHelper.info("Simply Jetpacks' EIO items not found! Adding replacement items...");
            replacementSJ = register(
                new ItemReplacement(Names.REPLACEMENT_SJ, "Simply Jetpacks", SJReplacement.specs()),
                Names.REPLACEMENT_SJ);
            OreDictionary.registerOre("ingotDarkSoularium", SJReplacement.DARK_SOULARIUM.stack());
        }

        basicDrill = register(new ItemDrill(Names.BASIC_DRILL, ToolTier.DRILL1, EnumModType.EIO), Names.BASIC_DRILL);
        advancedDrill = register(
            new ItemDrill(Names.ADVANCED_DRILL, ToolTier.DRILL3, EnumModType.EIO),
            Names.ADVANCED_DRILL);

        basicChainsaw = register(
            new ItemChainsaw(Names.BASIC_CHAINSAW, ToolTier.CHAINSAW1, EnumModType.EIO),
            Names.BASIC_CHAINSAW);
        advancedChainsaw = register(
            new ItemChainsaw(Names.ADVANCED_CHAINSAW, ToolTier.CHAINSAW3, EnumModType.EIO),
            Names.ADVANCED_CHAINSAW);

        soulCrusher = register(new ItemSoulCrusher(), Names.SOUL_CRUSHER);
    }
}
