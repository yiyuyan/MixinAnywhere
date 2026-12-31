package cn.ksmcbrigade.ma.mixin;

import net.minecraft.client.renderer.VirtualScreen;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;

@Debug(export = false,print = false)
@Mixin(VirtualScreen.class)
public class VirtualScreenAccessTestMixin {
}
