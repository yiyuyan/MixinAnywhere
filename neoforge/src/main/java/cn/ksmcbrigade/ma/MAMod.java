package cn.ksmcbrigade.ma;


import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class MAMod {

    public MAMod(IEventBus eventBus) {
        CommonClass.init();
    }
}
