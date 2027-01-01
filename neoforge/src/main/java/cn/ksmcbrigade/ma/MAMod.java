package cn.ksmcbrigade.ma;


import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * The type Ma mod.
 */
@Mod(Constants.MOD_ID)
public class MAMod {

    /**
     * Instantiates a new Ma mod.
     *
     * @param eventBus the event bus
     */
    public MAMod(IEventBus eventBus) {
        CommonClass.init();
    }
}
