package cn.ksmcbrigade.ma.mixin.test;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(com.mojang.logging.LogUtils.class)
public class MixinAccessTestMixin { }
