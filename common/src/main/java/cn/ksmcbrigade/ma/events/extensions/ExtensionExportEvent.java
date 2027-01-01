package cn.ksmcbrigade.ma.events.extensions;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.MixinEnvironment;

/**
 * The type Extension export event.
 */
public record ExtensionExportEvent(MixinEnvironment env, String className, boolean forceExport,
                                   ClassNode classNode) {
}
