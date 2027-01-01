package cn.ksmcbrigade.ma.events.test;

import cn.ksmcbrigade.ma.events.extensions.ExtensionApplyEvent;
import cn.ksmcbrigade.ma.utils.MixinInfoUtils;
import com.google.common.eventbus.Subscribe;
import org.apache.commons.io.output.WriterOutputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.StringWriter;
import java.util.Arrays;

/**
 * Simple Tests for the ExtensionApplyEvent
 */
public class ExtensionsEventTest {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExtensionsEventTest.class);

    /**
     * To log and debug the ExtensionApplyEvent features.
     *
     * Runtime remove the mixin: ShouldDisabledBootMixin
     * Runtime export and print the mixins: MinecraftMixin, VirtualScreenAccessTestMixin
     * Runtime expand the access of the VirtualScreen.
     * Runtime set the mixin priority through MixinInfoUtils to 1: MinecraftMixin
     *
     * @param event the event
     */
    @SuppressWarnings("deprecation")
    @Subscribe
    public void onApply(ExtensionApplyEvent event) {
        if(!event.hasMixinsFromMixinConfig("mixin_anywhere.mixins.json")){
            return;
        }
        LOGGER.info("[{}] ClassName: {},isMixin: {}, hasMixins: {}, isApplied: {},isExported: {},isExportForced: {}, hasMixinTargetInHierarchy: {}, AppliedMixins: {} AllMixinsAvailable: {}",
                event.phase(),
                event.getClassName(),
                event.isMixin(),
                event.hasMixins(),
                event.isApplied(),
                event.isExported(),
                event.isExportForced(),
                event.hasMixinTargetInHierarchy(),
                Arrays.toString(event.getAppliedMixins().toArray()),
                Arrays.toString(event.getMixins().toArray()));
        LOGGER.info("RemovedDisabled: {},ForcedExported: {},MadePublic: {},SetPriority: {},isMixin: {}, hasMixins: {}, isApplied: {},isExported: {},isExportForced: {}, hasMixinTargetInHierarchy: {}, AppliedMixins: {} AllMixinsAvailable: {}",
                event.phase() == ExtensionApplyEvent.Phase.PRE_APPLY && event.removeMixinBinName("test.ShouldDisabledBootMixin"),
                event.phase() == ExtensionApplyEvent.Phase.POST_APPLY && (event.getClassSimpleName().equals("Minecraft") || event.getClassSimpleName().equals("VirtualScreen")) && event.setForceExport(true),
                event.phase() == ExtensionApplyEvent.Phase.PRE_APPLY && event.getClassSimpleName().equals("VirtualScreen") && event.makeAllPublicNonFinal(),
                event.getClassSimpleName().equals("Minecraft") && MixinInfoUtils.setPriority(event.getMixinInfoBinName("test.MinecraftMixin"),1)==1,
                event.isMixin(),
                event.hasMixins(),
                event.isApplied(),
                event.isExported(),
                event.isExportForced(),
                event.hasMixinTargetInHierarchy(),
                Arrays.toString(event.getAppliedMixins().toArray()),
                Arrays.toString(event.getMixins().toArray())
        );
        StringWriter sw0 = new StringWriter();
        WriterOutputStream outputStream0 = new WriterOutputStream(sw0);
        event.print(outputStream0);
        LOGGER.info("---print {} ---", !sw0.toString().isEmpty());
        StringWriter sw = new StringWriter();
        WriterOutputStream outputStream = new WriterOutputStream(sw);
        event.printMethodsOnly(outputStream);
        LOGGER.info("---print-methods-only {} ---",!sw.toString().isEmpty());

        LOGGER.info(" "); //debug break point
    }
}
