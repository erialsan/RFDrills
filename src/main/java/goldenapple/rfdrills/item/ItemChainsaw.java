package goldenapple.rfdrills.item;

import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;

import com.google.common.collect.Sets;

import goldenapple.rfdrills.config.ConfigHandler;
import goldenapple.rfdrills.util.ToolHelper;

public class ItemChainsaw extends ItemEnergyTool {

    private static final Set<Material> EFFECTIVE_MATERIALS = Sets
        .newHashSet(Material.wood, Material.plants, Material.vine, Material.cloth);

    public ItemChainsaw(String name, ToolTier tier, EnumModType modType) {
        super(name, tier, modType, 3.0F, EFFECTIVE_MATERIALS, "axe");
    }

    @Override
    protected String getDescriptionTooltipKey() {
        return "rfdrills.chainsaw.tooltip";
    }

    @Override
    protected String getModeSwitchTooltipKey(boolean sneak) {
        return sneak ? "rfdrills.chainsaw_has_modes.sneak.tooltip" : "rfdrills.chainsaw_has_modes.tooltip";
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.bow;
    }

    @Override
    public boolean canHarvestBlock(Block block, ItemStack stack) {
        if (getEnergyStored(stack) > 0 && isEmpowered(stack)) {
            return block instanceof IShearable || block == Blocks.web
                || block == Blocks.redstone_wire
                || block == Blocks.tripwire;
        }
        return false;
    }

    @Override
    public float getDigSpeed(ItemStack stack, Block block, int meta) {
        if (getEnergyStored(stack) >= getEnergyPerUse(stack, block, meta)) {
            if (block instanceof IShearable && isEmpowered(stack)) return 100.0F;
            if (block.getMaterial() == Material.cloth) return efficiencyOnProperMaterial * 3.0F;
            if (EFFECTIVE_MATERIALS.contains(block.getMaterial()) || ToolHelper.isToolEffective(stack, block, meta)) {
                return efficiencyOnProperMaterial;
            }
        }
        return 1.0F;
    }

    @Override
    public int getEnergyPerUse(ItemStack stack, Block block, int meta) {
        int base = getBaseEnergyPerUse(stack);
        if (isEmpowered(stack) && block instanceof IShearable) return base / 5;
        return base;
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase entity) {
        if (isEmpowered(stack) && getEnergyStored(stack) > 0
            && Items.shears.itemInteractionForEntity(stack, player, entity)) {
            ToolHelper.drainEnergy(stack, player, getBaseEnergyPerUse(stack) * 2);
            return true;
        }
        return false;
    }

    @Override
    public boolean onBlockStartBreak(ItemStack stack, int x, int y, int z, EntityPlayer player) {
        World world = player.worldObj;
        int energyCost = getEnergyPerUse(stack, world.getBlock(x, y, z), world.getBlockMetadata(x, y, z));

        if (isEmpowered(stack) && getEnergyStored(stack) >= energyCost) {
            Items.shears.onBlockStartBreak(stack, x, y, z, player);
        }
        ToolHelper.drainEnergy(stack, player, energyCost);
        return false;
    }

    @Override
    public boolean isEmpowered(ItemStack stack) {
        if (!tier.hasModes || !stack.hasTagCompound() || !stack.stackTagCompound.hasKey("Mode")) {
            return ConfigHandler.shearsDefault;
        }
        return stack.stackTagCompound.getByte("Mode") == 1;
    }

    @Override
    protected boolean isModeActiveForSound(ItemStack stack) {
        return isEmpowered(stack);
    }

    @Override
    public String writeModeInfo(ItemStack stack) {
        if (!tier.hasModes) return "";
        return StatCollector
            .translateToLocal(isEmpowered(stack) ? "rfdrills.shears_on.mode" : "rfdrills.shears_off.mode");
    }
}
