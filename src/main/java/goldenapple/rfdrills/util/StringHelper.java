package goldenapple.rfdrills.util;

import java.util.Locale;

import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import goldenapple.rfdrills.RFDrills;

public class StringHelper {

    public static String formatEnergy(int energy) {
        if (energy >= 10000000) {
            return String.format(Locale.US, "%.1fM", (float) energy / 1000000);
        } else if (energy >= 10000) {
            return String.format(Locale.US, "%.1fk", (float) energy / 1000);
        } else {
            return Integer.toString(energy);
        }
    }

    public static String writeEnergyPerBlockInfo(int energy, boolean green) {
        String energyFormatted = (green ? EnumChatFormatting.GREEN : EnumChatFormatting.RED) + formatEnergy(energy)
            + EnumChatFormatting.RESET;
        return StatCollector.translateToLocalFormatted("rfdrills.energy_per_block.tooltip", energyFormatted);
    }

    public static String writeEnergyPerBlockInfo(int energy) {
        return StatCollector.translateToLocalFormatted("rfdrills.energy_per_block.tooltip", formatEnergy(energy));
    }

    public static String writeEnergyInfo(int energyLevel, int maxEnergy) {
        String energy1 = formatEnergy(energyLevel);
        String energy2 = formatEnergy(maxEnergy);
        return StatCollector.translateToLocal("info.cofh.charge") + String.format(": %s / %s RF", energy1, energy2);
    }

    public static String writeModeSwitchInfo(String unlocalizedName) {
        return StatCollector.translateToLocalFormatted(unlocalizedName, RFDrills.proxy.getEmpowerKeyName());
    }
}
