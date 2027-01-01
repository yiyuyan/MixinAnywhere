package cn.ksmcbrigade.ma.mixin.test;

import cn.ksmcbrigade.ma.Constants;
import net.minecraft.server.Bootstrap;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 *  Should disabled boot mixin to test remove mixin(s).
 * Add @Pseudo to avoid crash during mismatch minecraft versions
 */
@Pseudo
@Debug(export = true,print = true)
@Mixin(Bootstrap.class)
public class ShouldDisabledBootMixin {
    @Inject(method = "<clinit>",at = @At("TAIL"))
    private static void clinit(CallbackInfo ci){
        Constants.LOG.warn("ShouldDisabledBootMixin has been initialized.");
    }
}
