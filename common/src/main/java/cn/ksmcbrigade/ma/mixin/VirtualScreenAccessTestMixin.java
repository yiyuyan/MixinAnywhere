package cn.ksmcbrigade.ma.mixin;

import net.minecraft.client.renderer.VirtualScreen;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;

/**
 * The type Virtual screen access test mixin.
 */
@Debug(export = false,print = false)
@Mixin(VirtualScreen.class)
public class VirtualScreenAccessTestMixin {
}
