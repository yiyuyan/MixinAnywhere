package cn.ksmcbrigade.ma.platform;

import cn.ksmcbrigade.ma.platform.services.IPlatformHelper;
import net.neoforged.fml.loading.FMLLoader;
import org.spongepowered.asm.service.IClassTracker;
import org.spongepowered.asm.service.IMixinAuditTrail;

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
            return !FMLLoader.getCurrent().isProduction();
        } catch (Throwable e) {
            return false;
        }
    }

    @Override
    public boolean isFabric() {
        return false;
    }

    @Override public IClassTracker getClassTracker(IClassTracker tracker) {
        try {
            Class.forName("net.neoforged.fml.loading.mixin.FMLMixinService");
            return NeoForgeTrackerUtils.processClassTracker(tracker);
        } catch (Throwable e) {
            return tracker; //mc ver <= 1.21.8
        }
    }

    @Override public IMixinAuditTrail getAuditTrail(IMixinAuditTrail auditTrail) {
        try {
            Class.forName("net.neoforged.fml.loading.mixin.FMLMixinService");
            return NeoForgeTrackerUtils.processAuditTrail(auditTrail);
        } catch (Throwable e) {
            return auditTrail;
        }
    }
}
