package goldenapple.rfdrills.item;

import java.util.Set;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.google.common.collect.Sets;

import goldenapple.rfdrills.util.ToolHelper;
import goldenapple.rfdrills.util.ToolHelper.AreaShape;

public class ItemDrill extends ItemEnergyTool {

    private static final Set<Material> EFFECTIVE_MATERIALS = Sets.newHashSet(
        Material.anvil,
        Material.clay,
        Material.craftedSnow,
        Material.glass,
        Material.dragonEgg,
        Material.grass,
        Material.ground,
        Material.ice,
        Material.snow,
        Material.iron,
        Material.rock,
        Material.sand,
        Material.coral);

    public ItemDrill(String name, ToolTier tier, EnumModType modType) {
        super(name, tier, modType, 1.0F, EFFECTIVE_MATERIALS, "pickaxe", "shovel");
    }

    @Override
    protected int getEnergyPerUseWithMode(ItemStack stack) {
        int base = getBaseEnergyPerUse(stack);
        return isEmpowered(stack) ? base * 3 : base;
    }

    @Override
    protected float getDigSpeedDivisor(ItemStack stack) {
        return isEmpowered(stack) ? 3.0F : 1.0F;
    }

    @Override
    protected String getDescriptionTooltipKey() {
        return "rfdrills.drill.tooltip";
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.bow;
    }

    @Override
    public boolean onBlockStartBreak(ItemStack stack, int x, int y, int z, EntityPlayer player) {
        World world = player.worldObj;
        int energyCost = getEnergyPerUse(stack, world.getBlock(x, y, z), world.getBlockMetadata(x, y, z));

        if (isEmpowered(stack) && getEnergyStored(stack) >= energyCost) {
            ToolHelper.harvestArea(world, x, y, z, AreaShape.LINE_1X3X1, player);
        }

        ToolHelper.drainEnergy(stack, player, energyCost);
        return false;
    }

    @Override
    public String writeModeInfo(ItemStack stack) {
        if (!tier.hasModes) return "";
        return StatCollector.translateToLocal(isEmpowered(stack) ? "rfdrills.1x3x1.mode" : "rfdrills.1x1x1.mode");
    }
}
