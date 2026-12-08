package goldenapple.rfdrills.item.soulupgrade;

import net.minecraftforge.event.AnvilUpdateEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import goldenapple.rfdrills.init.ModItems;

public class SoulUpgradeRecipeHandler {

    @SubscribeEvent
    public void onAnvilRepair(AnvilUpdateEvent event) {
        if (event.left == null || event.right == null || event.left.getItem() != ModItems.soulCrusher) return;

        for (SoulUpgrade upgrade : SoulUpgrade.values()) {
            int nextLevel = upgrade.getLevel(event.left) + 1;
            if (upgrade.isAvailableFor(event.left) && upgrade.matchesIngredient(nextLevel, event.right)) {
                event.output = upgrade.apply(event.left, nextLevel);
                event.materialCost = upgrade.getItemCost(nextLevel);
                event.cost = upgrade.getXpCost(nextLevel);
                return;
            }
        }
    }
}
