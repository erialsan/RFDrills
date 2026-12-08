package goldenapple.rfdrills.item;

import java.util.Set;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.google.common.collect.Sets;

import goldenapple.rfdrills.reference.Names;
import goldenapple.rfdrills.reference.Reference;
import goldenapple.rfdrills.util.LogHelper;
import goldenapple.rfdrills.util.ToolHelper;
import goldenapple.rfdrills.util.ToolHelper.AreaShape;

public class ItemFluxCrusher extends ItemEnergyTool {

    static final Set<Material> CRUSHER_MATERIALS = Sets.newHashSet(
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
        Material.coral,
        Material.wood,
        Material.cloth,
        Material.gourd);

    private IIcon iconEmpty;
    private IIcon iconActive;

    public ItemFluxCrusher() {
        super(
            Names.FLUX_CRUSHER,
            ToolTier.FLUX_CRUSHER,
            EnumModType.TE,
            1.0F,
            CRUSHER_MATERIALS,
            "pickaxe",
            "shovel",
            "axe");
    }

    @Override
    protected int getMaxMode(ItemStack stack) {
        return tier.hasModes ? 2 : 0;
    }

    @Override
    protected boolean requiresEnergyToSwitchMode() {
        return true;
    }

    @Override
    protected float getDigSpeedDivisor(ItemStack stack) {
        switch (getMode(stack)) {
            case 0:
                return 1.0F;
            case 1:
                return 3.0F;
            case 2:
                return 6.0F;
            default:
                LogHelper.warn("Illegal drill mode!");
                return 1.0F;
        }
    }

    @Override
    protected int getEnergyPerUseWithMode(ItemStack stack) {
        int base = getBaseEnergyPerUse(stack);
        switch (getMode(stack)) {
            case 0:
                return base;
            case 1:
                return base * 5;
            case 2:
                return base * 10;
            default:
                LogHelper.warn("Illegal drill mode!");
                return base;
        }
    }

    @Override
    protected String getDescriptionTooltipKey() {
        return "rfdrills.crusher.tooltip";
    }

    @Override
    public boolean onBlockStartBreak(ItemStack stack, int x, int y, int z, EntityPlayer player) {
        World world = player.worldObj;
        int energyCost = getEnergyPerUseWithMode(stack);

        if (getEnergyStored(stack) >= energyCost) {
            AreaShape shape = getMode(stack) == 2 ? AreaShape.CUBE_5X5X5
                : getMode(stack) == 1 ? AreaShape.CUBE_3X3X3 : AreaShape.SINGLE;
            ToolHelper.harvestArea(world, x, y, z, shape, player);
        }

        ToolHelper.drainEnergy(stack, player, energyCost);
        return false;
    }

    @Override
    public IIcon getIcon(ItemStack stack, int renderPass) {
        if (getEnergyStored(stack) == 0) return iconEmpty;
        if (getMode(stack) > 0) return iconActive;
        return itemIcon;
    }

    @Override
    public void registerIcons(IIconRegister register) {
        super.registerIcons(register);
        iconEmpty = register.registerIcon(Reference.MOD_ID + ":" + Names.FLUX_CRUSHER + "_empty");
        iconActive = register.registerIcon(Reference.MOD_ID + ":" + Names.FLUX_CRUSHER + "_active");
    }

    @Override
    public String writeModeInfo(ItemStack stack) {
        if (!tier.hasModes) return "";
        switch (getMode(stack)) {
            case 0:
                return StatCollector.translateToLocal("rfdrills.1x1x1.mode");
            case 1:
                return StatCollector.translateToLocal("rfdrills.3x3x3.mode");
            case 2:
                return StatCollector.translateToLocal("rfdrills.5x5x5.mode");
            default:
                LogHelper.warn("Illegal drill mode!");
                return StatCollector.translateToLocal("rfdrills.1x1x1.mode");
        }
    }
}
