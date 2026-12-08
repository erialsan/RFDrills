package goldenapple.rfdrills.item.soulupgrade;

import java.util.List;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import goldenapple.rfdrills.compat.ModIntegrations;
import goldenapple.rfdrills.init.ModItems;
import goldenapple.rfdrills.init.ModItems.EIOComponent;

public enum SoulUpgrade {

    BEAST_MODE("beast_mode", 2) {

        @Override
        public boolean isAvailableFor(ItemStack stack) {
            int level = getLevel(stack);
            if (level == 0) return EMPOWERED.getLevel(stack) >= 1;
            if (level == 1) return EMPOWERED.getLevel(stack) >= 2;
            return false;
        }

        @Override
        public boolean matchesIngredient(int targetLevel, ItemStack ingredient) {
            if (ingredient == null || ingredient.getItem() != ModItems.componentEIO) return false;
            if (targetLevel == 1) return ingredient.getItemDamage() == EIOComponent.DESTRUCTIVE_CRYSTAL.meta();
            if (targetLevel == 2) return ingredient.getItemDamage() == EIOComponent.EARTHSHAKING_CRYSTAL.meta();
            return false;
        }

        @Override
        public void addDescription(ItemStack stack, List<String> list) {
            String suffix = FORK.getLevel(stack) > 0 ? ".fork" : "";
            list.add(StatCollector.translateToLocal("rfdrills.upgrade.beast_mode.desc" + getLevel(stack) + suffix));
        }
    },

    EMPOWERED("empowered", 3) {

        @Override
        public boolean matchesIngredient(int targetLevel, ItemStack ingredient) {
            if (ingredient == null || targetLevel < 1 || targetLevel > maxLevel) return false;
            Item capacitor = ModIntegrations.findExternalItem("EnderIO", "itemBasicCapacitor");
            return capacitor != null && ingredient.getItem() == capacitor
                && ingredient.getItemDamage() + 1 == targetLevel;
        }

        @Override
        public void addDescription(ItemStack stack, List<String> list) {
            list.add(StatCollector.translateToLocal("rfdrills.upgrade.empowered.desc1"));
            list.add(StatCollector.translateToLocal("rfdrills.upgrade.empowered.desc2"));
        }
    },

    FORK("fork", 1) {

        @Override
        public boolean isAvailableFor(ItemStack stack) {
            return super.isAvailableFor(stack) && EMPOWERED.getLevel(stack) >= 1;
        }

        @Override
        public boolean matchesIngredient(int targetLevel, ItemStack ingredient) {
            return targetLevel == 1 && ingredient != null && ingredient.getItem() == Items.diamond_hoe;
        }
    };

    private static final String NBT_UPGRADES = "Upgrades";
    private static final int[] EMPOWERED_CAPACITIES = { 0, 500000, 1000000, 5000000 };
    private static final int[] EMPOWERED_RECHARGE_RATES = { 0, 750, 1500, 5000 };

    public final String key;
    public final int maxLevel;

    SoulUpgrade(String key, int maxLevel) {
        this.key = key;
        this.maxLevel = maxLevel;
    }

    public int getLevel(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound() || !stack.stackTagCompound.hasKey(NBT_UPGRADES)) return 0;
        return stack.stackTagCompound.getCompoundTag(NBT_UPGRADES)
            .getByte(key);
    }

    public ItemStack apply(ItemStack stack, int level) {
        ItemStack upgraded = stack.copy();
        if (upgraded.stackTagCompound == null) upgraded.stackTagCompound = new NBTTagCompound();
        NBTTagCompound upgrades = upgraded.stackTagCompound.getCompoundTag(NBT_UPGRADES);
        upgrades.setByte(key, (byte) level);
        upgraded.stackTagCompound.setTag(NBT_UPGRADES, upgrades);
        return upgraded;
    }

    public boolean isAvailableFor(ItemStack stack) {
        return getLevel(stack) < maxLevel;
    }

    public abstract boolean matchesIngredient(int targetLevel, ItemStack ingredient);

    public int getXpCost(int targetLevel) {
        return 10;
    }

    public int getItemCost(int targetLevel) {
        return 1;
    }

    public String formatTitle(int level) {
        String name = StatCollector.translateToLocal("rfdrills.upgrade." + key);
        if (level == 1) return name;
        return name + " " + StatCollector.translateToLocal("rfdrills.level." + level);
    }

    public void addDescription(ItemStack stack, List<String> list) {
        int level = getLevel(stack);
        int line = 1;
        while (StatCollector.canTranslate("rfdrills.upgrade." + key + ".desc" + level + "." + line)) {
            list.add(StatCollector.translateToLocal("rfdrills.upgrade." + key + ".desc" + level + "." + line));
            line++;
        }
    }

    public void addRecipeDescription(ItemStack stack, List<String> list) {
        int nextLevel = getLevel(stack) + 1;
        list.add(
            "  " + EnumChatFormatting.DARK_AQUA
                + EnumChatFormatting.ITALIC
                + StatCollector.translateToLocal("rfdrills.upgrade." + key + ".recipe" + nextLevel));
    }

    public static int getSoulCrusherMaxEnergy(ItemStack stack, int baseMax) {
        int level = EMPOWERED.getLevel(stack);
        return level >= 1 && level < EMPOWERED_CAPACITIES.length ? EMPOWERED_CAPACITIES[level] : baseMax;
    }

    public static int getSoulCrusherRechargeRate(ItemStack stack, int baseRate) {
        int level = EMPOWERED.getLevel(stack);
        return level >= 1 && level < EMPOWERED_RECHARGE_RATES.length ? EMPOWERED_RECHARGE_RATES[level] : baseRate;
    }

    public static int getSoulCrusherMaxMode(ItemStack stack) {
        return 1 + BEAST_MODE.getLevel(stack);
    }

    public static boolean canSoulCrusherTill(ItemStack stack) {
        return FORK.getLevel(stack) > 0;
    }
}
