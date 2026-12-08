package goldenapple.rfdrills.item;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import goldenapple.rfdrills.RFDrills;
import goldenapple.rfdrills.item.soulupgrade.SoulUpgrade;
import goldenapple.rfdrills.reference.Names;
import goldenapple.rfdrills.util.LogHelper;
import goldenapple.rfdrills.util.StringHelper;
import goldenapple.rfdrills.util.ToolHelper;
import goldenapple.rfdrills.util.ToolHelper.AreaShape;

public class ItemSoulCrusher extends ItemEnergyTool {

    public ItemSoulCrusher() {
        super(
            Names.SOUL_CRUSHER,
            ToolTier.SOUL_CRUSHER,
            EnumModType.EIO,
            1.0F,
            ItemFluxCrusher.CRUSHER_MATERIALS,
            "pickaxe",
            "shovel",
            "axe");
    }

    @Override
    protected int getMaxMode(ItemStack stack) {
        return tier.hasModes ? SoulUpgrade.getSoulCrusherMaxMode(stack) : 0;
    }

    @Override
    protected boolean requiresEnergyToSwitchMode() {
        return true;
    }

    @Override
    protected int getRechargeRate(ItemStack stack) {
        return SoulUpgrade.getSoulCrusherRechargeRate(stack, tier.rechargeRate);
    }

    @Override
    public int getMaxEnergyStored(ItemStack stack) {
        return SoulUpgrade.getSoulCrusherMaxEnergy(stack, tier.maxEnergy);
    }

    @Override
    protected float getDigSpeedDivisor(ItemStack stack) {
        switch (getMode(stack)) {
            case 0:
                return 1.0F;
            case 1:
            case 2:
                return 3.0F;
            case 3:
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
                return base * 3;
            case 2:
                return base * 5;
            case 3:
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
    @SuppressWarnings("unchecked")
    public void getSubItems(Item item, CreativeTabs creativeTab, List list) {
        list.add(setEnergy(new ItemStack(item), 0));

        ItemStack upgraded = new ItemStack(item);
        upgraded = SoulUpgrade.EMPOWERED.apply(upgraded, SoulUpgrade.EMPOWERED.maxLevel);
        upgraded = SoulUpgrade.BEAST_MODE.apply(upgraded, SoulUpgrade.BEAST_MODE.maxLevel);
        upgraded = SoulUpgrade.FORK.apply(upgraded, SoulUpgrade.FORK.maxLevel);
        list.add(setEnergy(upgraded, getMaxEnergyStored(upgraded)));
    }

    @Override
    public boolean onBlockStartBreak(ItemStack stack, int x, int y, int z, EntityPlayer player) {
        World world = player.worldObj;
        int energyCost = getEnergyPerUse(stack, world.getBlock(x, y, z), world.getBlockMetadata(x, y, z));

        if (getEnergyStored(stack) >= energyCost) {
            ToolHelper.harvestArea(world, x, y, z, miningShapeForMode(getMode(stack)), player);
        }

        ToolHelper.drainEnergy(stack, player, energyCost);
        return false;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int sideHit,
        float hitX, float hitY, float hitZ) {
        int energyCost = getEnergyPerUseWithMode(stack);
        if (getEnergyStored(stack) < energyCost || !SoulUpgrade.canSoulCrusherTill(stack)) return false;

        if (!ToolHelper.tillArea(stack, world, x, y, z, sideHit, tillingShapeForMode(getMode(stack)), player)) {
            return false;
        }

        ToolHelper.drainEnergy(stack, player, energyCost);
        return true;
    }

    private static AreaShape miningShapeForMode(int mode) {
        switch (mode) {
            case 1:
                return AreaShape.LINE_1X3X1;
            case 2:
                return AreaShape.CUBE_3X3X3;
            case 3:
                return AreaShape.CUBE_5X5X5;
            default:
                return AreaShape.SINGLE;
        }
    }

    private static AreaShape tillingShapeForMode(int mode) {
        switch (mode) {
            case 1:
                return AreaShape.HORIZONTAL_1X3;
            case 2:
                return AreaShape.CUBE_3X3X3;
            case 3:
                return AreaShape.CUBE_5X5X5;
            default:
                return AreaShape.SINGLE;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add(StringHelper.writeEnergyInfo(getEnergyStored(stack), getMaxEnergyStored(stack)));

        if (RFDrills.proxy.isShiftKeyDown()) {
            for (SoulUpgrade upgrade : SoulUpgrade.values()) {
                int level = upgrade.getLevel(stack);
                if (level > 0) {
                    list.add(EnumChatFormatting.DARK_AQUA + upgrade.formatTitle(level));
                    upgrade.addDescription(stack, list);
                }
            }

            boolean printedRecipeHeader = false;
            for (SoulUpgrade upgrade : SoulUpgrade.values()) {
                if (upgrade.isAvailableFor(stack)) {
                    if (!printedRecipeHeader) {
                        list.add(
                            EnumChatFormatting.YELLOW + StatCollector.translateToLocal("rfdrills.soul_upgrade.recipe"));
                        printedRecipeHeader = true;
                    }
                    list.add(EnumChatFormatting.DARK_AQUA + upgrade.formatTitle(upgrade.getLevel(stack) + 1));
                    upgrade.addRecipeDescription(stack, list);
                }
            }

            addModeAndSilentTooltips(stack, list);
        } else {
            for (SoulUpgrade upgrade : SoulUpgrade.values()) {
                int level = upgrade.getLevel(stack);
                if (level > 0) list.add(EnumChatFormatting.DARK_AQUA + upgrade.formatTitle(level));
            }
            list.add(cofh.lib.util.helpers.StringHelper.shiftForDetails());
        }
    }

    @Override
    public String writeModeInfo(ItemStack stack) {
        if (!tier.hasModes) return "";
        switch (getMode(stack)) {
            case 0:
                return StatCollector.translateToLocal("rfdrills.1x1x1.mode");
            case 1:
                return StatCollector.translateToLocal("rfdrills.1x3x1.mode");
            case 2:
                return StatCollector.translateToLocal("rfdrills.3x3x3.mode");
            case 3:
                return StatCollector.translateToLocal("rfdrills.5x5x5.mode");
            default:
                LogHelper.warn("Illegal drill mode!");
                return StatCollector.translateToLocal("rfdrills.1x1x1.mode");
        }
    }
}
