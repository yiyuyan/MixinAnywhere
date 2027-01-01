package cn.ksmcbrigade.ma.mixin.test;

import net.minecraft.client.renderer.VirtualScreen;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * The Virtual screen mixin to test access and export.
 * Add @Pseudo to avoid crash during mismatch minecraft versions
 */
@Pseudo
@Debug(export = false,print = false)
@Mixin(VirtualScreen.class)
public class VirtualScreenAccessTestMixin {
}
