package goldenapple.rfdrills.item;

import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.google.common.collect.Sets;

import goldenapple.rfdrills.reference.Names;
import goldenapple.rfdrills.util.ToolHelper;
import goldenapple.rfdrills.util.ToolHelper.AreaShape;

public class ItemFluxHoe extends ItemEnergyTool {

    private static final Set<Material> EFFECTIVE_MATERIALS = Sets
        .newHashSet(Material.leaves, Material.plants, Material.vine, Material.web);

    public ItemFluxHoe() {
        super(Names.FLUX_HOE, ToolTier.HOE, EnumModType.OTHER, 2.0F, EFFECTIVE_MATERIALS, "sickle");
    }

    @Override
    protected String getDescriptionTooltipKey() {
        return "rfdrills.hoe.tooltip";
    }

    @Override
    public boolean canHarvestBlock(Block block, ItemStack stack) {
        return getEnergyStored(stack) >= getBaseEnergyPerUse(stack) && (block == Blocks.web || block == Blocks.vine);
    }

    @Override
    public boolean isItemTool(ItemStack stack) {
        return true;
    }

    @Override
    public boolean onBlockStartBreak(ItemStack stack, int x, int y, int z, EntityPlayer player) {
        World world = player.worldObj;
        int energyCost = getBaseEnergyPerUse(stack);

        if (getEnergyStored(stack) >= energyCost) {
            AreaShape shape = world.getBlock(x, y, z)
                .getMaterial() == Material.leaves ? AreaShape.CUBE_3X3X3 : AreaShape.PLANE_3X1X3;
            ToolHelper.harvestArea(world, x, y, z, shape, player);
        }

        ToolHelper.drainEnergy(stack, player, energyCost);
        return false;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int sideHit,
        float hitX, float hitY, float hitZ) {
        int energyCost = getBaseEnergyPerUse(stack);
        if (getEnergyStored(stack) < energyCost) return false;

        AreaShape shape = player.isSneaking() ? AreaShape.SINGLE : AreaShape.PLANE_3X1X3;
        if (!ToolHelper.tillArea(stack, world, x, y, z, sideHit, shape, player)) return false;

        ToolHelper.drainEnergy(stack, player, energyCost);
        return true;
    }
}
