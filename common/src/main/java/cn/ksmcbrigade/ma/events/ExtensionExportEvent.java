package cn.ksmcbrigade.ma.events;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.MixinEnvironment;

public record ExtensionExportEvent(MixinEnvironment env, String className, boolean forceExport,
                                   ClassNode classNode) {
}
