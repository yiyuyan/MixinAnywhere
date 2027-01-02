package cn.ksmcbrigade.ma.platform;

import cn.ksmcbrigade.ma.platform.services.IPlatformHelper;
import net.neoforged.fml.loading.FMLLoader;

/**
 * The type Neo forge platform helper.
 */
public class NeoForgePlatformHelper implements IPlatformHelper {

    @Override
    public String getPlatformName() {
        return "NeoForge";
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        try {
            return !FMLLoader.isProduction();
        } catch (Throwable e) {
            return false;
        }
    }

    @Override
    public boolean isFabric() {
        return false;
    }
}
