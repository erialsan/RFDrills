package goldenapple.rfdrills.item;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import cofh.lib.util.helpers.StringHelper;
import goldenapple.rfdrills.RFDrills;

public class ItemReplacement extends ItemMultiMetadata {

    private final String modName;

    public ItemReplacement(String defaultName, String modName, SubItemSpec... specs) {
        super(defaultName, specs);
        this.modName = modName;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void addInformation(ItemStack itemStack, EntityPlayer player, List list, boolean advanced) {
        if (RFDrills.proxy.isShiftKeyDown()) {
            list.add(StatCollector.translateToLocalFormatted("rfdrills.replacement.tooltip1", modName));
            list.add(StatCollector.translateToLocal("rfdrills.replacement.tooltip2"));
            list.add(StatCollector.translateToLocal("rfdrills.replacement.tooltip3"));
        } else {
            list.add(StringHelper.shiftForDetails());
        }
    }
}
