package cn.ksmcbrigade.ma.events.test;

import cn.ksmcbrigade.ma.events.extensions.ExtensionApplyEvent;
import cn.ksmcbrigade.ma.extensions.MAExtension;
import com.google.common.eventbus.Subscribe;

/**
 * The type Clean self mixins.
 * Only in non-dev environment.
 */
public class CleanSelfMixins {

    private final String MIXIN_CONFIG_FILE_NAME = "mixin_anywhere.mixins.json";

    /**
     * Remove test mixins.
     *
     * @param event the event
     */
    @Subscribe
    public void onPreApply(ExtensionApplyEvent event){
        if(event.phase()==ExtensionApplyEvent.Phase.PRE_APPLY && event.hasMixinsFromMixinConfig(MIXIN_CONFIG_FILE_NAME)){
            if(!event.getMixins().removeIf(i->i.getConfig().getName().equals(MIXIN_CONFIG_FILE_NAME))){
                MAExtension.LOGGER.info("Failed to remove the mixins in {} from {}.",event.getClassName(),MIXIN_CONFIG_FILE_NAME);
            }
        }
    }
}
