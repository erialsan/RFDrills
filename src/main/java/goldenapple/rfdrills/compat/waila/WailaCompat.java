package goldenapple.rfdrills.compat.waila;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import goldenapple.rfdrills.item.IEnergyTool;
import goldenapple.rfdrills.reference.Reference;
import goldenapple.rfdrills.util.StringHelper;
import goldenapple.rfdrills.util.ToolHelper;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.IWailaRegistrar;

public class WailaCompat implements IWailaDataProvider {

    private static final WailaCompat INSTANCE = new WailaCompat();

    private WailaCompat() {}

    @Override
    public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
        return null;
    }

    @Override
    public List<String> getWailaHead(ItemStack itemStack, List<String> tooltip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return null;
    }

    @Override
    public List<String> getWailaBody(ItemStack stack, List<String> tooltip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        ItemStack equipStack = accessor.getPlayer()
            .getCurrentEquippedItem();
        if (equipStack == null || !(equipStack.getItem() instanceof IEnergyTool)) return tooltip;

        IEnergyTool energyTool = (IEnergyTool) equipStack.getItem();
        Block block = accessor.getBlock();
        MovingObjectPosition pos = accessor.getPosition();
        int meta = accessor.getMetadata();

        // For disguised blocks
        boolean disguised = stack != null && stack.getItem() instanceof ItemBlock;
        if (disguised) {
            block = Block.getBlockFromItem(stack.getItem());
            meta = stack.getItemDamage();
        }

        if (config.getConfig("rfdrills.waila_rf")) {
            float hardness = accessor.getBlock()
                .getBlockHardness(accessor.getWorld(), pos.blockX, pos.blockY, pos.blockZ);
            boolean harvest = hardness >= 0 && (ToolHelper.isToolEffective(equipStack, block, meta) || hardness == 0);
            tooltip.add(
                StringHelper.writeEnergyPerBlockInfo(energyTool.getEnergyPerUse(equipStack, block, meta), harvest));
        }

        if (config.getConfig("rfdrills.waila_mode") && (accessor.getPlayer()
            .isSneaking() || !config.getConfig("rfdrills.waila_mode.sneakingonly"))) {
            String modeInfo = energyTool.writeModeInfo(equipStack);
            if (!modeInfo.isEmpty()) tooltip.add(modeInfo);
        }

        return tooltip;
    }

    @Override
    public List<String> getWailaTail(ItemStack itemStack, List<String> tooltip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return tooltip;
    }

    @Override
    public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity te, NBTTagCompound tag, World world, int x,
        int y, int z) {
        return tag;
    }

    public static void init(IWailaRegistrar registrar) {
        registrar.addConfig(Reference.MOD_NAME, "rfdrills.waila_rf", "option.rfdrills.waila_rf");
        registrar.addConfig(Reference.MOD_NAME, "rfdrills.waila_mode", "option.rfdrills.waila_mode");
        registrar.addConfig(
            Reference.MOD_NAME,
            "rfdrills.waila_mode.sneakingonly",
            "option.rfdrills.waila_mode.sneakingonly");

        registrar.registerBodyProvider(INSTANCE, Block.class);
    }
}
