package goldenapple.rfdrills.item;

import java.util.List;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.google.common.collect.ImmutableSet;

import cofh.api.item.IEmpowerableItem;
import cofh.core.item.IEqualityOverrideItem;
import goldenapple.rfdrills.RFDrills;
import goldenapple.rfdrills.config.ConfigHandler;
import goldenapple.rfdrills.reference.Reference;
import goldenapple.rfdrills.util.StringHelper;
import goldenapple.rfdrills.util.ToolHelper;

public abstract class ItemEnergyTool extends ItemTool implements IEnergyTool, IEqualityOverrideItem, IEmpowerableItem {

    protected final String name;
    protected final ToolTier tier;
    protected final EnumModType modType;
    protected final Set<Material> effectiveMaterials;
    private final Set<String> toolClasses;

    protected ItemEnergyTool(String name, ToolTier tier, EnumModType modType, float attackDamage,
        Set<Material> effectiveMaterials, String... toolClasses) {
        super(attackDamage, tier.material, null);
        this.name = name;
        this.tier = tier;
        this.modType = modType;
        this.effectiveMaterials = effectiveMaterials;
        this.toolClasses = ImmutableSet.copyOf(toolClasses);
        this.setCreativeTab(RFDrills.RFDrillsTab);
        for (String toolClass : toolClasses) {
            this.setHarvestLevel(toolClass, tier.material.getHarvestLevel());
        }
    }

    public static boolean isSilent(ItemStack stack) {
        return stack != null && stack.hasTagCompound() && stack.stackTagCompound.getBoolean("isSilent");
    }

    public static void setSilent(ItemStack stack, boolean silent) {
        ensureTag(stack).setBoolean("isSilent", silent);
    }

    protected static NBTTagCompound ensureTag(ItemStack stack) {
        if (stack.stackTagCompound == null) stack.stackTagCompound = new NBTTagCompound();
        return stack.stackTagCompound;
    }

    protected boolean shouldModeShiftClick() {
        return (modType == EnumModType.TE && ConfigHandler.modeShiftClickTE)
            || (modType == EnumModType.EIO && ConfigHandler.modeShiftClickEIO);
    }

    protected int getBaseEnergyPerUse(ItemStack stack) {
        int unbreaking = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, stack);
        return Math.round((float) tier.energyPerBlock / (unbreaking + 1));
    }

    protected int getEnergyPerUseWithMode(ItemStack stack) {
        return getBaseEnergyPerUse(stack);
    }

    protected int getRechargeRate(ItemStack stack) {
        return tier.rechargeRate;
    }

    protected float getDigSpeedDivisor(ItemStack stack) {
        return 1.0F;
    }

    protected int getMaxMode(ItemStack stack) {
        return tier.hasModes ? 1 : 0;
    }

    protected boolean requiresEnergyToSwitchMode() {
        return false;
    }

    public int getMode(ItemStack stack) {
        if (!tier.hasModes) return 0;
        if (requiresEnergyToSwitchMode() && getEnergyStored(stack) == 0) return 0;
        if (!stack.hasTagCompound() || !stack.stackTagCompound.hasKey("Mode")) return 0;
        return stack.stackTagCompound.getByte("Mode");
    }

    public boolean setMode(ItemStack stack, int mode) {
        if (!tier.hasModes) return false;
        if (requiresEnergyToSwitchMode() && getEnergyStored(stack) == 0) return false;
        ensureTag(stack).setByte("Mode", (byte) mode);
        return true;
    }

    protected boolean isModeActiveForSound(ItemStack stack) {
        return getMode(stack) != 0;
    }

    protected abstract String getDescriptionTooltipKey();

    protected String getModeSwitchTooltipKey(boolean sneak) {
        return sneak ? "rfdrills.drill_has_modes.sneak.tooltip" : "rfdrills.drill_has_modes.tooltip";
    }

    @Override
    public Set<String> getToolClasses(ItemStack stack) {
        return toolClasses;
    }

    @Override
    public boolean canHarvestBlock(Block block, ItemStack stack) {
        return getEnergyStored(stack) >= getEnergyPerUseWithMode(stack)
            && effectiveMaterials.contains(block.getMaterial());
    }

    @Override
    public float func_150893_a(ItemStack stack, Block block) {
        return getEnergyStored(stack) >= getEnergyPerUseWithMode(stack)
            && effectiveMaterials.contains(block.getMaterial()) ? efficiencyOnProperMaterial : 1.0F;
    }

    @Override
    public float getDigSpeed(ItemStack stack, Block block, int meta) {
        if (getEnergyStored(stack) >= getEnergyPerUse(stack, block, meta)
            && ToolHelper.isToolEffective(stack, block, meta)) {
            return efficiencyOnProperMaterial / getDigSpeedDivisor(stack);
        }
        return 1.0F;
    }

    @Override
    public int getHarvestLevel(ItemStack stack, String toolClass) {
        if (toolClasses.contains(toolClass) && getEnergyStored(stack) >= getEnergyPerUseWithMode(stack)) {
            return super.getHarvestLevel(stack, toolClass);
        }
        return -1;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void getSubItems(Item item, CreativeTabs creativeTab, List list) {
        list.add(setEnergy(new ItemStack(item, 1, 0), 0));
        list.add(setEnergy(new ItemStack(item, 1, 0), tier.maxEnergy));
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return tier.rarity;
    }

    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        return !stack.hasTagCompound() || !stack.stackTagCompound.getBoolean("isCreativeTabIcon");
    }

    @Override
    public double getDurabilityForDisplay(ItemStack stack) {
        int max = getMaxEnergyStored(stack);
        if (max <= 0) return 1.0;
        return Math.max(1.0 - (double) getEnergyStored(stack) / (double) max, 0.0);
    }

    @Override
    public boolean isDamaged(ItemStack stack) {
        return getEnergyStored(stack) < getMaxEnergyStored(stack);
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {
        super.setDamage(stack, 0);
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase entityAttacked, EntityLivingBase entityAttacker) {
        if (entityAttacker instanceof EntityPlayer) {
            ToolHelper.drainEnergy(stack, (EntityPlayer) entityAttacker, getBaseEnergyPerUse(stack) * 2);
        }
        return true;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote && player.isSneaking() && tier.hasModes && shouldModeShiftClick()) {
            if (setEmpoweredState(stack, !isEmpowered(stack))) {
                onStateChange(player, stack);
            }
        }
        return stack;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add(StringHelper.writeEnergyInfo(getEnergyStored(stack), getMaxEnergyStored(stack)));

        if (RFDrills.proxy.isShiftKeyDown()) {
            list.add(StringHelper.writeEnergyPerBlockInfo(getEnergyPerUseWithMode(stack)));
            if (tier.hasModes) list.add(writeModeInfo(stack));
            list.add(StatCollector.translateToLocal(getDescriptionTooltipKey()));
            if (tier.canBreak) list.add(StatCollector.translateToLocal("rfdrills.can_break.tooltip"));
            if (toolMaterial.getEnchantability() > 0) {
                list.add(StatCollector.translateToLocal("rfdrills.enchantable.tooltip"));
            }
            addModeAndSilentTooltips(stack, list);
        } else {
            list.add(cofh.lib.util.helpers.StringHelper.shiftForDetails());
        }
    }

    protected void addModeAndSilentTooltips(ItemStack stack, List<String> list) {
        if (tier.hasModes) {
            if (shouldModeShiftClick()) {
                list.add(StatCollector.translateToLocal(getModeSwitchTooltipKey(true)));
            } else {
                list.add(StringHelper.writeModeSwitchInfo(getModeSwitchTooltipKey(false)));
            }
        }
        if (isSilent(stack)) list.add(StatCollector.translateToLocal("rfdrills.silent.tooltip"));
    }

    @Override
    public void registerIcons(IIconRegister register) {
        itemIcon = register.registerIcon(Reference.MOD_ID + ":" + name);
    }

    @Override
    public String getUnlocalizedName() {
        return "item." + Reference.MOD_ID + ":" + name;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return getUnlocalizedName();
    }

    /* IEnergyTool */

    @Override
    public ToolTier getTier(ItemStack stack) {
        return tier;
    }

    @Override
    public ItemStack setEnergy(ItemStack stack, int energy) {
        ensureTag(stack).setInteger("Energy", Math.max(0, Math.min(energy, getMaxEnergyStored(stack))));
        return stack;
    }

    @Override
    public ItemStack drainEnergy(ItemStack stack, int energy) {
        return setEnergy(stack, Math.max(getEnergyStored(stack) - energy, 0));
    }

    @Override
    public int getEnergyPerUse(ItemStack stack, Block block, int meta) {
        return getEnergyPerUseWithMode(stack);
    }

    @Override
    public String writeModeInfo(ItemStack stack) {
        return "";
    }

    @Override
    public EnumModType getModType() {
        return modType;
    }

    /* IEnergyContainerItem */

    @Override
    public int receiveEnergy(ItemStack stack, int maxReceive, boolean simulate) {
        int energy = getEnergyStored(stack);
        int energyReceived = Math.min(getMaxEnergyStored(stack) - energy, Math.min(getRechargeRate(stack), maxReceive));
        if (energyReceived <= 0) return 0;

        if (!simulate) {
            ensureTag(stack).setInteger("Energy", energy + energyReceived);
        }
        return energyReceived;
    }

    @Override
    public int extractEnergy(ItemStack stack, int maxExtract, boolean simulate) {
        return 0;
    }

    @Override
    public int getEnergyStored(ItemStack stack) {
        return stack.hasTagCompound() ? stack.stackTagCompound.getInteger("Energy") : 0;
    }

    @Override
    public int getMaxEnergyStored(ItemStack stack) {
        return tier.maxEnergy;
    }

    /* IEqualityOverrideItem */

    @Override
    public boolean isLastHeldItemEqual(ItemStack current, ItemStack previous) {
        // Prevent mining progress reset every tick while recharging updates NBT.
        return current.getItem() == previous.getItem();
    }

    /* IEmpowerableItem */

    @Override
    public boolean isEmpowered(ItemStack stack) {
        int maxMode = getMaxMode(stack);
        return maxMode > 0 && getMode(stack) == maxMode;
    }

    @Override
    public boolean setEmpoweredState(ItemStack stack, boolean empowered) {
        int maxMode = getMaxMode(stack);
        if (maxMode <= 0) return false;
        if (maxMode == 1) return setMode(stack, empowered ? 1 : 0);

        int nextMode = getMode(stack) >= maxMode ? 0 : getMode(stack) + 1;
        return setMode(stack, nextMode);
    }

    @Override
    public void onStateChange(EntityPlayer player, ItemStack stack) {
        if (!isSilent(stack)) {
            if (isModeActiveForSound(stack)) {
                player.worldObj.playSoundAtEntity(player, "ambient.weather.thunder", 0.4F, 1.0F);
            } else {
                player.worldObj.playSoundAtEntity(player, "random.orb", 0.2F, 0.6F);
            }
        }
        player.addChatComponentMessage(new ChatComponentText(writeModeInfo(stack)));
    }
}
