package cn.ksmcbrigade.ma.platform.services;

import org.spongepowered.asm.service.IClassTracker;
import org.spongepowered.asm.service.IMixinAuditTrail;

/**
 * The interface Platform helper.
 */
public interface IPlatformHelper {

    /**
     * Gets the name of the current platform
     *
     * @return The name of the current platform.
     */
    String getPlatformName();

    /**
     * Check if the game is currently in a development environment.
     *
     * @return True if in a development environment, false otherwise.
     */
    boolean isDevelopmentEnvironment();

    /**
     * Is fabric mod loader boolean.
     *
     * @return the boolean
     */
    boolean isFabric();

    /**
     * Gets the name of the environment type as a string.
     *
     * @return The name of the environment type.
     */
    default String getEnvironmentName() {
        return isDevelopmentEnvironment() ? "development" : "production";
    }

    default IClassTracker getClassTracker(IClassTracker tracker) {
        return tracker;
    }

    default IMixinAuditTrail getAuditTrail(IMixinAuditTrail auditTrail) {
        return auditTrail;
    }
}
