package cn.ksmcbrigade.ma.mixin;

import cn.ksmcbrigade.ma.Constants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.main.GameConfig;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The type Minecraft mixin.
 */
@Debug(export = false,print = false)
@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "<init>",at = @At("TAIL"))
    private void init(GameConfig pGameConfig, CallbackInfo ci){
        Constants.LOG.warn("MinecraftMixin has been initialized.");
    }
}
