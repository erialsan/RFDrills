package goldenapple.rfdrills.init;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapedOreRecipe;

import cofh.api.modhelpers.ThermalExpansionHelper;
import cofh.lib.util.helpers.ItemHelper;
import cpw.mods.fml.common.registry.GameRegistry;
import goldenapple.rfdrills.compat.ModIntegrations;
import goldenapple.rfdrills.compat.enderio.EnderIOCompat;
import goldenapple.rfdrills.crafting.ShapedUpgradeRecipe;
import goldenapple.rfdrills.crafting.ToolMuffleRecipe;
import goldenapple.rfdrills.init.ModItems.EIOComponent;
import goldenapple.rfdrills.init.ModItems.RArsReplacement;
import goldenapple.rfdrills.init.ModItems.TEComponent;
import goldenapple.rfdrills.reference.Reference;
import goldenapple.rfdrills.util.LogHelper;

public class ModRecipes {

    public static void init() {
        RecipeSorter.register(
            Reference.MOD_ID + ":upgrading",
            ShapedUpgradeRecipe.class,
            RecipeSorter.Category.SHAPED,
            "after:minecraft:shaped before:minecraft:shapeless");
        RecipeSorter.register(
            Reference.MOD_ID + ":muffle",
            ToolMuffleRecipe.class,
            RecipeSorter.Category.SHAPELESS,
            "after:minecraft:shapeless");

        if (ModIntegrations.isAnyCoreModActive()) {
            GameRegistry.addRecipe(ToolMuffleRecipe.muffle());
            GameRegistry.addRecipe(ToolMuffleRecipe.unmuffle());
        }

        if (ModIntegrations.isTEActive()) initTE();
        if (ModIntegrations.isEIOActive()) initEIO();
        if (ModIntegrations.isRArsActive()) initRArs();
    }

    private static void initTE() {
        ItemStack motorLeadstone = TEComponent.MOTOR_LEADSTONE.stack();
        ItemStack motorHardened = TEComponent.MOTOR_HARDENED.stack();
        ItemStack motorRedstoneFrame = TEComponent.MOTOR_REDSTONE_FRAME.stack();
        ItemStack motorRedstone = TEComponent.MOTOR_REDSTONE.stack();
        ItemStack motorResonantFrame = TEComponent.MOTOR_RESONANT_FRAME.stack();
        ItemStack motorResonant = TEComponent.MOTOR_RESONANT.stack();

        ItemStack receptionCoil = ModIntegrations.findExternalStack("ThermalExpansion", "material", 1);
        ItemStack capacitorLeadstone = ModIntegrations.findExternalStack("ThermalExpansion", "capacitor", 2);
        ItemStack capacitorHardened = ModIntegrations.findExternalStack("ThermalExpansion", "capacitor", 3);
        ItemStack capacitorRedstone = ModIntegrations.findExternalStack("ThermalExpansion", "capacitor", 4);
        ItemStack capacitorResonant = ModIntegrations.findExternalStack("ThermalExpansion", "capacitor", 5);

        // Leadstone motor
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                motorLeadstone,
                "DGD",
                "iPi",
                "DCD",
                'i',
                "ingotLead",
                'D',
                "dustRedstone",
                'G',
                "gearTin",
                'P',
                new ItemStack(Blocks.piston),
                'C',
                receptionCoil));

        // Hardened motor
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                motorHardened,
                "DGD",
                "iPi",
                "DCD",
                'i',
                "ingotInvar",
                'D',
                "dustRedstone",
                'G',
                "gearElectrum",
                'P',
                new ItemStack(Blocks.piston),
                'C',
                receptionCoil));

        // Redstone motor frame & fill
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                motorRedstoneFrame,
                "HGH",
                "iPi",
                "HCH",
                'i',
                "ingotElectrum",
                'H',
                "blockGlassHardened",
                'G',
                "gearSignalum",
                'P',
                new ItemStack(Blocks.piston),
                'C',
                receptionCoil));
        ThermalExpansionHelper.addTransposerFill(
            16000,
            motorRedstoneFrame,
            motorRedstone,
            FluidRegistry.getFluidStack("redstone", 4000),
            false);

        // Resonant motor frame & fill
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                motorResonantFrame,
                "HGH",
                "iPi",
                "HCH",
                'i',
                "ingotSilver",
                'H',
                "blockGlassHardened",
                'G',
                "gearEnderium",
                'P',
                new ItemStack(Blocks.piston),
                'C',
                receptionCoil));
        ThermalExpansionHelper.addTransposerFill(
            16000,
            motorResonantFrame,
            motorResonant,
            FluidRegistry.getFluidStack("cryotheum", 4000),
            false);

        // Leadstone drill & chainsaw
        GameRegistry.addRecipe(
            new ShapedUpgradeRecipe(
                ModItems.leadstoneDrill,
                " i ",
                "iMi",
                "ICI",
                'I',
                "ingotLead",
                'i',
                "ingotTin",
                'C',
                capacitorLeadstone,
                'M',
                motorLeadstone));
        GameRegistry.addRecipe(
            new ShapedUpgradeRecipe(
                ModItems.leadstoneChainsaw,
                " ii",
                "IMi",
                "CI ",
                'I',
                "ingotLead",
                'i',
                "ingotTin",
                'C',
                capacitorLeadstone,
                'M',
                motorLeadstone).setMirrored(true));

        // Hardened drill & chainsaw
        GameRegistry.addRecipe(
            new ShapedUpgradeRecipe(
                ModItems.hardenedDrill,
                " D ",
                "iMi",
                "ICI",
                'I',
                "ingotInvar",
                'i',
                "ingotElectrum",
                'C',
                capacitorHardened,
                'M',
                motorHardened,
                'D',
                new ItemStack(ModItems.leadstoneDrill)));
        GameRegistry.addRecipe(
            new ShapedUpgradeRecipe(
                ModItems.hardenedChainsaw,
                " iS",
                "IMi",
                "CI ",
                'I',
                "ingotInvar",
                'i',
                "ingotElectrum",
                'C',
                capacitorHardened,
                'M',
                motorHardened,
                'S',
                new ItemStack(ModItems.leadstoneChainsaw)).setMirrored(true));

        // Redstone drill & chainsaw
        GameRegistry.addRecipe(
            new ShapedUpgradeRecipe(
                ModItems.redstoneDrill,
                " D ",
                "iMi",
                "ICI",
                'I',
                "ingotElectrum",
                'i',
                "ingotSignalum",
                'C',
                capacitorRedstone,
                'M',
                motorRedstone,
                'D',
                new ItemStack(ModItems.hardenedDrill)));
        GameRegistry.addRecipe(
            new ShapedUpgradeRecipe(
                ModItems.redstoneChainsaw,
                " iS",
                "IMi",
                "CI ",
                'I',
                "ingotElectrum",
                'i',
                "ingotSignalum",
                'C',
                capacitorRedstone,
                'M',
                motorRedstone,
                'S',
                new ItemStack(ModItems.hardenedChainsaw)).setMirrored(true));

        // Resonant drill & chainsaw
        GameRegistry.addRecipe(
            new ShapedUpgradeRecipe(
                ModItems.resonantDrill,
                " D ",
                "iMi",
                "ICI",
                'I',
                "ingotEnderium",
                'i',
                "ingotSilver",
                'C',
                capacitorResonant,
                'M',
                motorResonant,
                'D',
                new ItemStack(ModItems.redstoneDrill)));
        GameRegistry.addRecipe(
            new ShapedUpgradeRecipe(
                ModItems.resonantChainsaw,
                " iS",
                "IMi",
                "CI ",
                'I',
                "ingotEnderium",
                'i',
                "ingotSilver",
                'C',
                capacitorResonant,
                'M',
                motorResonant,
                'S',
                new ItemStack(ModItems.redstoneChainsaw)).setMirrored(true));

        // Flux hoe
        GameRegistry.addRecipe(
            new ShapedUpgradeRecipe(
                ModItems.fluxHoe,
                "iC",
                " I",
                " I",
                'I',
                "ingotIron",
                'C',
                capacitorLeadstone,
                'i',
                "ingotInvar").setMirrored(true));
    }

    private static void initEIO() {
        ItemStack motorBasic = EIOComponent.MOTOR_BASIC.stack();
        ItemStack motorAdvanced = EIOComponent.MOTOR_ADVANCED.stack();
        ItemStack machineChassis = ModIntegrations.findExternalStack("EnderIO", "itemMachinePart", 0);
        ItemStack pulsatingCrystal = ModIntegrations.findExternalStack("EnderIO", "itemMaterial", 5);
        ItemStack capacitorBasic = ModIntegrations.findExternalStack("EnderIO", "itemBasicCapacitor", 0);
        ItemStack capacitorAdvanced = ModIntegrations.findExternalStack("EnderIO", "itemBasicCapacitor", 1);

        ItemStack resonatingCrystal = EIOComponent.RESONATING_CRYSTAL.stack();
        ItemStack destructiveCrystal = EIOComponent.DESTRUCTIVE_CRYSTAL.stack();
        ItemStack earthshakingCrystal = EIOComponent.EARTHSHAKING_CRYSTAL.stack();
        ItemStack ingotDarkSoularium = ModIntegrations.findFirstOre("ingotDarkSoularium");
        ItemStack nuggetDarkSoularium = ModIntegrations.findFirstOre("nuggetDarkSoularium");
        ItemStack ingotDarkSteel = ModIntegrations.findFirstOre("ingotDarkSteel");
        ItemStack ingotSoularium = ModIntegrations.findFirstOre("ingotSoularium");
        ItemStack nuggetSoularium = ModIntegrations.findFirstOre("nuggetSoularium");

        // Basic & Advanced motors
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                motorBasic,
                "RGR",
                "iFi",
                "RCR",
                'i',
                "itemSilicon",
                'F',
                machineChassis,
                'G',
                "gearStone",
                'R',
                "dustRedstone",
                'C',
                capacitorBasic));
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                motorAdvanced,
                "RPR",
                "iFi",
                "RCR",
                'i',
                "ingotEnergeticAlloy",
                'F',
                machineChassis,
                'P',
                pulsatingCrystal,
                'R',
                "ingotRedstoneAlloy",
                'C',
                capacitorAdvanced));

        // Basic drill & chainsaw
        GameRegistry.addRecipe(
            new ShapedUpgradeRecipe(
                ModItems.basicDrill,
                " i ",
                "iMi",
                "ICI",
                'I',
                "itemSilicon",
                'i',
                "ingotConductiveIron",
                'C',
                capacitorBasic,
                'M',
                motorBasic));
        GameRegistry.addRecipe(
            new ShapedUpgradeRecipe(
                ModItems.basicChainsaw,
                " ii",
                "IMi",
                "CI ",
                'I',
                "itemSilicon",
                'i',
                "ingotConductiveIron",
                'C',
                capacitorBasic,
                'M',
                motorBasic).setMirrored(true));

        // Advanced drill & chainsaw
        GameRegistry.addRecipe(
            new ShapedUpgradeRecipe(
                ModItems.advancedDrill,
                " D ",
                "iMi",
                "ICI",
                'I',
                "ingotEnergeticAlloy",
                'i',
                "ingotElectricalSteel",
                'C',
                capacitorAdvanced,
                'M',
                motorAdvanced,
                'D',
                ModItems.basicDrill));
        GameRegistry.addRecipe(
            new ShapedUpgradeRecipe(
                ModItems.advancedChainsaw,
                " iS",
                "IMi",
                "CI ",
                'I',
                "ingotEnergeticAlloy",
                'i',
                "ingotElectricalSteel",
                'C',
                capacitorAdvanced,
                'M',
                motorAdvanced,
                'S',
                ModItems.basicChainsaw).setMirrored(true));

        // Soularium & Dark Soularium ingot <-> nuggets
        if (ingotSoularium != null && nuggetSoularium != null) {
            ItemHelper.addTwoWayStorageRecipe(ingotSoularium, "ingotSoularium", nuggetSoularium, "nuggetSoularium");
        }
        if (ingotDarkSoularium != null && nuggetDarkSoularium != null) {
            ItemHelper.addTwoWayStorageRecipe(
                ingotDarkSoularium,
                "ingotDarkSoularium",
                nuggetDarkSoularium,
                "nuggetDarkSoularium");
        }

        if (ModIntegrations.needsSJReplacementEIO() && ingotDarkSteel != null
            && ingotSoularium != null
            && ingotDarkSoularium != null) {
            LogHelper.info("Simply Jetpacks' EIO integration not found! Using replacement recipes for EnderIO...");
            EnderIOCompat.addAlloySmelterRecipe(
                "Dark Soularium",
                50000,
                ingotDarkSteel,
                ingotSoularium,
                pulsatingCrystal,
                ingotDarkSoularium);
        }

        // Soul Crusher
        GameRegistry.addRecipe(
            new ShapedUpgradeRecipe(
                ModItems.soulCrusher,
                "iGi",
                "DSC",
                " S ",
                'i',
                "ingotDarkSoularium",
                'G',
                resonatingCrystal,
                'S',
                "ingotDarkSteel",
                'D',
                ModItems.advancedDrill,
                'C',
                ModItems.advancedChainsaw).setMirrored(true));

        // Crystals
        GameRegistry.addRecipe(
            new ShapedOreRecipe(resonatingCrystal, "nnn", "nGn", "nnn", 'n', "nuggetDarkSoularium", 'G', "gemDiamond"));
        EnderIOCompat
            .addSoulBinderRecipe("Destructive Crystal", 100000, 10, "Creeper", resonatingCrystal, destructiveCrystal);
        EnderIOCompat
            .addSoulBinderRecipe("Earthshaking Crystal", 200000, 15, "Ghast", destructiveCrystal, earthshakingCrystal);

        // Flux Hoe
        GameRegistry.addRecipe(
            new ShapedUpgradeRecipe(
                ModItems.fluxHoe,
                "iC",
                " s",
                " s",
                'i',
                "ingotElectricalSteel",
                'C',
                capacitorBasic,
                's',
                "itemSilicon").setMirrored(true));
    }

    private static void initRArs() {
        boolean useSJReplacement = ModIntegrations.needsRArsReplacement();
        if (useSJReplacement) {
            LogHelper.info(
                "Redstone Arsenal not found but Simply Jetpacks and TE are installed! Adding alternative items...");
        }

        ItemStack obsidianRod = useSJReplacement ? RArsReplacement.OBSIDIAN_ROD.stack()
            : ModIntegrations.findExternalStack("RedstoneArsenal", "material", 192);
        ItemStack fluxRod = useSJReplacement ? RArsReplacement.FLUX_OBSIDIAN_ROD.stack()
            : ModIntegrations.findExternalStack("RedstoneArsenal", "material", 193);
        ItemStack fluxArmorPlate = useSJReplacement
            ? ModIntegrations.findExternalStack("simplyjetpacks", "components", 68)
            : ModIntegrations.findExternalStack("RedstoneArsenal", "material", 128);

        ItemStack superConductanceCoil = TEComponent.SUPERCONDUCTANCE_COIL.stack();
        ItemStack fluctuatingCoreFrame = TEComponent.FLUCTUATING_CORE_FRAME.stack();
        ItemStack fluctuatingCore = TEComponent.FLUCTUATING_CORE.stack();

        // Superconductance Coil
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                superConductanceCoil,
                "sc ",
                "cFc",
                " cs",
                's',
                "ingotSignalum",
                'F',
                "ingotElectrumFlux",
                'c',
                "dustCryotheum").setMirrored(true));

        // Fluctuating Core Frame & fill
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                fluctuatingCoreFrame,
                "eFe",
                "FGF",
                "eCe",
                'e',
                "ingotEnderium",
                'F',
                fluxArmorPlate,
                'G',
                "gemCrystalFlux",
                'C',
                superConductanceCoil));
        ThermalExpansionHelper.addTransposerFill(
            16000,
            fluctuatingCoreFrame,
            fluctuatingCore,
            FluidRegistry.getFluidStack("cryotheum", 8000),
            false);

        if (ModIntegrations.isSJLoaded()) {
            ItemStack coolantUnit = ModIntegrations.findExternalStack("simplyjetpacks", "components", 63);
            if (coolantUnit != null) {
                GameRegistry.addRecipe(
                    new ShapedOreRecipe(
                        fluctuatingCore,
                        "ece",
                        "FGF",
                        "eCe",
                        'e',
                        "ingotEnderium",
                        'F',
                        fluxArmorPlate,
                        'G',
                        "gemCrystalFlux",
                        'C',
                        superConductanceCoil,
                        'c',
                        coolantUnit));
            }
        }
        if (ModIntegrations.isRArmLoaded()) {
            GameRegistry.addRecipe(
                new ShapedOreRecipe(
                    fluctuatingCore,
                    "eFe",
                    "FGF",
                    "eCe",
                    'e',
                    "ingotGelidEnderium",
                    'F',
                    fluxArmorPlate,
                    'G',
                    "gemCrystalFlux",
                    'C',
                    superConductanceCoil));
        }

        if (useSJReplacement) {
            GameRegistry.addRecipe(
                new ShapedOreRecipe(obsidianRod, "  o", " b ", "o  ", 'o', "dustObsidian", 'b', Items.blaze_powder)
                    .setMirrored(true));
            GameRegistry.addRecipe(
                new ShapedOreRecipe(fluxRod, "  G", " R ", "G  ", 'R', obsidianRod, 'G', "gemCrystalFlux")
                    .setMirrored(true));
        }

        // Flux Crusher
        GameRegistry.addRecipe(
            new ShapedUpgradeRecipe(
                ModItems.fluxCrusher,
                "iFi",
                "DRC",
                " R ",
                'i',
                "ingotElectrumFlux",
                'R',
                fluxRod,
                'D',
                ModItems.resonantDrill,
                'C',
                ModItems.resonantChainsaw,
                'F',
                fluctuatingCore).setMirrored(true));
    }
}
