package goldenapple.rfdrills.crafting;

import net.minecraft.init.Blocks;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import goldenapple.rfdrills.compat.ModIntegrations;
import goldenapple.rfdrills.item.IEnergyTool;
import goldenapple.rfdrills.item.ItemEnergyTool;

public class ToolMuffleRecipe implements IRecipe {

    private final boolean targetSilent;

    private ToolMuffleRecipe(boolean targetSilent) {
        this.targetSilent = targetSilent;
    }

    public static ToolMuffleRecipe muffle() {
        return new ToolMuffleRecipe(true);
    }

    public static ToolMuffleRecipe unmuffle() {
        return new ToolMuffleRecipe(false);
    }

    private boolean isModifier(ItemStack stack) {
        if (!targetSilent) {
            return stack.getItem() == Item.getItemFromBlock(Blocks.noteblock);
        }
        if (ModIntegrations.isXULoaded()) {
            Item muffler = ModIntegrations.findExternalItem("ExtraUtilities", "sound_muffler");
            if (muffler != null) return stack.getItem() == muffler;
        }
        int clothId = OreDictionary.getOreID("blockCloth");
        for (int oreId : OreDictionary.getOreIDs(stack)) {
            if (oreId == clothId) return true;
        }
        return false;
    }

    private boolean isMatchingTool(ItemStack stack) {
        if (!(stack.getItem() instanceof IEnergyTool)) return false;
        IEnergyTool tool = (IEnergyTool) stack.getItem();
        return tool.getTier(stack).hasModes && ItemEnergyTool.isSilent(stack) != targetSilent;
    }

    @Override
    public boolean matches(InventoryCrafting inventory, World world) {
        boolean foundTool = false;
        boolean foundModifier = false;

        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack == null) continue;

            if (!foundTool && isMatchingTool(stack)) {
                foundTool = true;
            } else if (!foundModifier && isModifier(stack)) {
                foundModifier = true;
            } else {
                return false;
            }
        }
        return foundTool && foundModifier;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventory) {
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack != null && isMatchingTool(stack)) {
                ItemStack result = stack.copy();
                result.stackSize = 1;
                ItemEnergyTool.setSilent(result, targetSilent);
                return result;
            }
        }
        return null;
    }

    @Override
    public int getRecipeSize() {
        return 2;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return null;
    }
}
