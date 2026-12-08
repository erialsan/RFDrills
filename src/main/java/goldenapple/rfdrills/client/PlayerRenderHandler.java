package goldenapple.rfdrills.client;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderPlayerEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import goldenapple.rfdrills.item.IEnergyTool;

public final class PlayerRenderHandler {

    private PlayerRenderHandler() {}

    private static boolean isSwingingBowTool(EntityPlayer player) {
        if (player == null || !player.isSwingInProgress) return false;
        ItemStack equipped = player.getCurrentEquippedItem();
        return equipped != null && equipped.getItem() instanceof IEnergyTool
            && equipped.getItem()
                .getItemUseAction(equipped) == EnumAction.bow;
    }

    public static class ThirdPerson {

        @SubscribeEvent
        public void onPlayerRender(RenderPlayerEvent.Pre event) {
            if (isSwingingBowTool(event.entityPlayer)) {
                event.renderer.modelArmor.aimedBow = true;
                event.renderer.modelArmorChestplate.aimedBow = true;
                event.renderer.modelBipedMain.aimedBow = true;
            }
        }
    }

    public static class FirstAndThirdPerson {

        @SubscribeEvent
        public void onClientTick(TickEvent.PlayerTickEvent event) {
            if (event.phase != TickEvent.Phase.END || event.side.isServer()) return;
            if (isSwingingBowTool(event.player)) {
                // ticksExisted increases every tick to keep the bow shaking animation active.
                event.player.setItemInUse(event.player.getCurrentEquippedItem(), event.player.ticksExisted);
                event.player.swingProgress = 0;
            }
        }
    }
}
