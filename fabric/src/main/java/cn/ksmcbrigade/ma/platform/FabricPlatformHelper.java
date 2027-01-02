package cn.ksmcbrigade.ma.platform;

import cn.ksmcbrigade.ma.platform.services.IPlatformHelper;
import net.fabricmc.loader.api.FabricLoader;

/**
 * The type Fabric platform helper.
 */
public class FabricPlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        try {
            return FabricLoader.getInstance().isDevelopmentEnvironment();
        } catch (Throwable e) {
            return false;
        }
    }

    @Override
    public boolean isFabric() {
        return true;
    }
}
