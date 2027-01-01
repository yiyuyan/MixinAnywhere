package cn.ksmcbrigade.ma.mixin;

import cn.ksmcbrigade.ma.Constants;
import net.minecraft.server.Bootstrap;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The type Should disabled boot mixin.
 */
@Debug(export = true,print = true)
@Mixin(Bootstrap.class)
public class ShouldDisabledBootMixin {
    @Inject(method = "<clinit>",at = @At("TAIL"))
    private static void clinit(CallbackInfo ci){
        Constants.LOG.warn("ShouldDisabledBootMixin has been initialized.");
    }
}
