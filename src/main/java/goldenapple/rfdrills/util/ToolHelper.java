package goldenapple.rfdrills.util;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.UseHoeEvent;
import net.minecraftforge.event.world.BlockEvent;

import cofh.lib.util.helpers.BlockHelper;
import cofh.repack.codechicken.lib.math.MathHelper;
import cpw.mods.fml.common.eventhandler.Event;
import goldenapple.rfdrills.item.IEnergyTool;

public class ToolHelper {

    public enum AreaShape {
        SINGLE,
        LINE_1X3X1,
        HORIZONTAL_1X3,
        CUBE_3X3X3,
        CUBE_5X5X5,
        PLANE_3X1X3
    }

    public static boolean isToolEffective(ItemStack stack, World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        float hardness = block.getBlockHardness(world, x, y, z);
        if (hardness < 0) return false;
        return isToolEffective(stack, block, world.getBlockMetadata(x, y, z)) || hardness == 0;
    }

    public static boolean isToolEffective(ItemStack stack, Block block, int meta) {
        if (block == null || stack == null) return false;

        Item item = stack.getItem();
        for (String toolClass : item.getToolClasses(stack)) {
            if (toolClass.equals(block.getHarvestTool(meta))) {
                return item.getHarvestLevel(stack, toolClass) >= block.getHarvestLevel(meta);
            }
        }
        return item.canHarvestBlock(block, stack);
    }

    public static void drainEnergy(ItemStack stack, EntityPlayer player, int energy) {
        if (player.capabilities.isCreativeMode) return;

        IEnergyTool tool = (IEnergyTool) stack.getItem();
        tool.drainEnergy(stack, energy);
        player.setCurrentItemOrArmor(0, stack);

        if (tool.getEnergyStored(stack) <= 0 && tool.getTier(stack).canBreak) {
            player.renderBrokenItemStack(stack);
            player.destroyCurrentEquippedItem();
            player.addStat(StatList.objectBreakStats[Item.getIdFromItem(stack.getItem())], 1);
        }
    }

    private static boolean isFacingNorthOrSouth(float rotationYaw) {
        return (MathHelper.floor_double((rotationYaw * 4F) / 360F + 0.5D) & 1) == 0;
    }

    public static void harvestArea(World world, int x, int y, int z, AreaShape shape, EntityPlayer player) {
        if (world.isRemote || shape == AreaShape.SINGLE) return;

        int xRadius = 0;
        int yRadius = 0;
        int zRadius = 0;

        switch (shape) {
            case LINE_1X3X1:
                int side = BlockHelper.getCurrentMousedOverSide(player);
                if (side == 0 || side == 1) {
                    if (isFacingNorthOrSouth(player.rotationYaw)) zRadius = 1;
                    else xRadius = 1;
                } else {
                    yRadius = 1;
                }
                break;
            case CUBE_3X3X3:
                xRadius = 1;
                yRadius = 1;
                zRadius = 1;
                break;
            case CUBE_5X5X5:
                xRadius = 2;
                yRadius = 2;
                zRadius = 2;
                break;
            case PLANE_3X1X3:
                xRadius = 1;
                zRadius = 1;
                break;
            default:
                return;
        }

        for (int a = x - xRadius; a <= x + xRadius; a++) {
            for (int b = y - yRadius; b <= y + yRadius; b++) {
                for (int c = z - zRadius; c <= z + zRadius; c++) {
                    if (a == x && b == y && c == z) continue;
                    if (world.blockExists(a, b, c) && !world.isAirBlock(a, b, c)) {
                        harvestBlock(world, a, b, c, player);
                    }
                }
            }
        }
    }

    public static boolean tillArea(ItemStack stack, World world, int x, int y, int z, int sideHit, AreaShape shape,
        EntityPlayer player) {
        // Require the clicked block itself to be tillable so clicking stone next to dirt does not till dirt.
        if (!hoeBlock(stack, world, x, y, z, sideHit, player)) return false;

        int xRadius = 0;
        int zRadius = 0;
        switch (shape) {
            case HORIZONTAL_1X3:
                if (isFacingNorthOrSouth(player.rotationYaw)) zRadius = 1;
                else xRadius = 1;
                break;
            case CUBE_3X3X3:
            case PLANE_3X1X3:
                xRadius = 1;
                zRadius = 1;
                break;
            case CUBE_5X5X5:
                xRadius = 2;
                zRadius = 2;
                break;
            default:
                break;
        }

        for (int a = x - xRadius; a <= x + xRadius; a++) {
            for (int c = z - zRadius; c <= z + zRadius; c++) {
                if (a == x && c == z) continue;
                hoeBlock(stack, world, a, y, c, sideHit, player);
            }
        }

        world.playSoundEffect(
            x + 0.5F,
            y + 0.5F,
            z + 0.5F,
            Blocks.farmland.stepSound.getStepResourcePath(),
            (Blocks.farmland.stepSound.getVolume() + 1.0F) / 2.0F,
            Blocks.farmland.stepSound.getPitch() * 0.8F);
        return true;
    }

    public static void harvestBlock(World world, int x, int y, int z, EntityPlayer entityPlayer) {
        if (world.isRemote || !(entityPlayer instanceof EntityPlayerMP)) return;

        EntityPlayerMP player = (EntityPlayerMP) entityPlayer;
        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);

        if (!ForgeEventFactory
            .doPlayerHarvestCheck(player, block, isToolEffective(player.getCurrentEquippedItem(), world, x, y, z))
            && !player.capabilities.isCreativeMode) {
            return;
        }

        BlockEvent.BreakEvent event = ForgeHooks
            .onBlockBreakEvent(world, player.theItemInWorldManager.getGameType(), player, x, y, z);
        if (event.isCanceled()) return;

        block.onBlockHarvested(world, x, y, z, meta, player);
        if (block.removedByPlayer(world, player, x, y, z, true)) {
            block.onBlockDestroyedByPlayer(world, x, y, z, meta);
            if (!player.capabilities.isCreativeMode && world.getGameRules()
                .getGameRuleBooleanValue("doTileDrops")) {
                block.harvestBlock(world, player, x, y, z, meta);
                block.dropXpOnBlockBreak(world, x, y, z, event.getExpToDrop());
            }
            world.playAuxSFX(2001, x, y, z, Block.getIdFromBlock(block) + (meta << 12));
        }
    }

    public static boolean hoeBlock(ItemStack stack, World world, int x, int y, int z, int sideHit,
        EntityPlayer player) {
        Block block = world.getBlock(x, y, z);

        UseHoeEvent event = new UseHoeEvent(player, stack, world, x, y, z);
        if (MinecraftForge.EVENT_BUS.post(event)) return false;
        if (event.getResult() == Event.Result.ALLOW) return true;

        if (sideHit != 0 && world.isAirBlock(x, y + 1, z)
            && (block == Blocks.grass || block == Blocks.dirt)
            && player.canPlayerEdit(x, y, z, sideHit, stack)) {
            if (!world.isRemote) world.setBlock(x, y, z, Blocks.farmland);
            return true;
        }
        return false;
    }
}
