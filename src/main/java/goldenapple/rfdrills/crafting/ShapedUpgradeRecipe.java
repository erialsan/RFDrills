package goldenapple.rfdrills.crafting;

import net.minecraft.block.Block;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;

import cofh.api.energy.IEnergyContainerItem;
import goldenapple.rfdrills.item.IEnergyTool;
import goldenapple.rfdrills.item.ItemEnergyTool;

public class ShapedUpgradeRecipe extends ShapedOreRecipe {

    public ShapedUpgradeRecipe(ItemStack result, Object... recipe) {
        super(result, recipe);
    }

    public ShapedUpgradeRecipe(Item result, Object... recipe) {
        super(result, recipe);
    }

    public ShapedUpgradeRecipe(Block result, Object... recipe) {
        super(result, recipe);
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventory) {
        if (!(getRecipeOutput().getItem() instanceof IEnergyTool)) return super.getCraftingResult(inventory);
        IEnergyTool energyTool = (IEnergyTool) getRecipeOutput().getItem();

        int energy = 0;
        boolean silent = false;

        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack == null) continue;

            if (stack.getItem() instanceof IEnergyContainerItem) {
                energy += ((IEnergyContainerItem) stack.getItem()).getEnergyStored(stack);
            }
            if (stack.getItem() instanceof IEnergyTool && ItemEnergyTool.isSilent(stack)) {
                silent = true;
            }
        }

        ItemStack result = energyTool.setEnergy(getRecipeOutput().copy(), energy);
        if (silent) ItemEnergyTool.setSilent(result, true);
        return result;
    }
}
