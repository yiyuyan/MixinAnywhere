package cn.ksmcbrigade.ma.mixin;

import cn.ksmcbrigade.ma.CommonClass;
import cn.ksmcbrigade.ma.events.test.CleanSelfMixins;
import cn.ksmcbrigade.ma.events.test.ExtensionsEventTest;
import cn.ksmcbrigade.ma.events.test.GeneratorEventTest;
import cn.ksmcbrigade.ma.events.test.trackers.AuditTrailEventTest;
import cn.ksmcbrigade.ma.events.test.trackers.ClassTrackEventTest;
import cn.ksmcbrigade.ma.extensions.MAExtension;
import cn.ksmcbrigade.ma.extensions.MAGenerator;
import cn.ksmcbrigade.ma.extensions.ext.MixinAccessEventSub;
import cn.ksmcbrigade.ma.locks.MAReEntranceLock;
import cn.ksmcbrigade.ma.trackers.MATransformerAuditTrail;
import cn.ksmcbrigade.ma.trackers.MixinAccessClassTracker;
import cn.ksmcbrigade.ma.utils.EventBusUtils;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;
import org.spongepowered.asm.mixin.transformer.ext.Extensions;

import java.util.List;
import java.util.Set;

/**
 * The type MA plugin.
 */
public class MAPlugin implements IMixinConfigPlugin {

    private final Logger LOGGER = EventBusUtils.createLogger();

    @Override
    public void onLoad(String mixinPackage) {
        Object transformerObj = MixinEnvironment.getDefaultEnvironment().getActiveTransformer();
        if(transformerObj instanceof IMixinTransformer transformer){
            if(transformer.getExtensions() instanceof Extensions extensions){
                MAExtension.EVENT_BUS.register(new MixinAccessEventSub());

                if(CommonClass.checkTest()){
                    MAExtension.EVENT_BUS.register(new ExtensionsEventTest());
                    MAGenerator.EVENT_BUS.register(new GeneratorEventTest());

                    MixinAccessClassTracker.EVENT_BUS.register(new ClassTrackEventTest());
                    MATransformerAuditTrail.EVENT_BUS.register(new AuditTrailEventTest());
                }
                else {
                    MAExtension.EVENT_BUS.register(new CleanSelfMixins());
                }

                extensions.add(new MAExtension());
                extensions.add(new MAGenerator());

                MixinAccessClassTracker.install();
                MATransformerAuditTrail.install();

                MAReEntranceLock.install();

                LOGGER.info("MAPlugin Loaded!");
            }
            else{
                throw new RuntimeException("The IExtensionRegistry cannot cast to the Extensions.");
            }
        }
        else{
            throw new RuntimeException("Mixin transformer is not an instance of IMixinTransformer.");
        }
    }

    @Override
    public String getRefMapperConfig() {
        return "";
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return List.of();
    }

    @Override
    public void preApply(String targetClassName, org.objectweb.asm.tree.ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }

    @Override
    public void postApply(String targetClassName, org.objectweb.asm.tree.ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }
}