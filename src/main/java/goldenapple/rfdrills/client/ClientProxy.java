package goldenapple.rfdrills.client;

import net.minecraftforge.common.MinecraftForge;

import org.lwjgl.input.Keyboard;

import cofh.core.util.KeyBindingEmpower;
import cofh.lib.util.helpers.StringHelper;
import cpw.mods.fml.common.FMLCommonHandler;
import goldenapple.rfdrills.CommonProxy;
import goldenapple.rfdrills.config.ConfigHandler;

public class ClientProxy extends CommonProxy {

    @Override
    public void init() {
        if (ConfigHandler.animationType == 1) {
            MinecraftForge.EVENT_BUS.register(new PlayerRenderHandler.ThirdPerson());
        } else if (ConfigHandler.animationType == 2) {
            FMLCommonHandler.instance()
                .bus()
                .register(new PlayerRenderHandler.FirstAndThirdPerson());
        }
    }

    @Override
    public boolean isShiftKeyDown() {
        return Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
    }

    @Override
    public String getEmpowerKeyName() {
        return StringHelper.getKeyName(KeyBindingEmpower.instance.getKey());
    }
}
