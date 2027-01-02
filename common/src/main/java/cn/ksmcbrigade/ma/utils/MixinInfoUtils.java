package cn.ksmcbrigade.ma.utils;

import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.extensibility.IMixinConfig;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.transformer.Config;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;
import org.spongepowered.asm.mixin.transformer.ext.Extensions;
import org.spongepowered.asm.service.IMixinService;
import org.spongepowered.asm.service.MixinService;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * The type Mixin info utils.
 */
@SuppressWarnings({"unused"})
public final class MixinInfoUtils {

    /**
     * The Mixin info constructor to new instance for MixinInfo.
     */
    public static Constructor<?> mixinInfoC;
    private static final Method onSelectM;
    private static final Method prepareM;

    static {
        try {
            Class<?> configClazz = Class.forName("org.spongepowered.asm.mixin.transformer.MixinConfig");
            Class<?> pluginClazz = Class.forName("org.spongepowered.asm.mixin.transformer.PluginHandle");
            Class<?> infoClazz = Class.forName("org.spongepowered.asm.mixin.transformer.MixinInfo");
            mixinInfoC = infoClazz.getDeclaredConstructor(IMixinService.class,configClazz,String.class, pluginClazz,boolean.class, Extensions.class);
            mixinInfoC.setAccessible(true);

            onSelectM = configClazz.getDeclaredMethod("onSelect");
            onSelectM.setAccessible(true);

            prepareM = configClazz.getDeclaredMethod("prepare", Extensions.class);
            prepareM.setAccessible(true);
        } catch (ClassNotFoundException | NoSuchMethodException e) {
            throw new RuntimeException("Failed to init the MixinInfoUtils.",e);
        }
    }

    private MixinInfoUtils() {}

    /**
     * Get mixin service.
     *
     * @return the mixin service
     */
    public static IMixinService getMixinService(){
        return MixinService.getService();
    }

    /**
     * Get mixin config through Mixins.
     *
     * @param configFileName the config file name
     * @return the mixin config
     */
    public static IMixinConfig getMixinConfig(String configFileName){
        return Mixins.getConfigs().stream().filter(c -> c.getConfig().getName().equals(configFileName)).findAny().orElseThrow().getConfig();
    }

    /**
     * Create a new mixin config without prepared.
     *
     * @param configFileName the config file name
     * @return the config
     */
    public static Config createMixinConfig(String configFileName){
        return Config.create(configFileName,MixinEnvironment.getCurrentEnvironment());
    }

    /**
     * Create mixin config for info mixin config.
     *
     * @param configFileName the config file name
     * @return the mixin config
     */
    public static IMixinConfig createMixinConfigForInfo(String configFileName){
        return createMixinConfig(configFileName).getConfig();
    }

    /**
     * Select and prepare mixin config.
     *
     * @param config the config
     * @throws InvocationTargetException the invocation target exception
     * @throws IllegalAccessException    the illegal access exception
     */
    public static void selectAndPrepareMixinConfig(IMixinConfig config) throws InvocationTargetException, IllegalAccessException {
        onSelectM.invoke(config);
        prepareM.invoke(config,getExtensions());
    }

    /**
     * Get plugin handle object.
     *
     * @param selectedMixinConfig the selected mixin config
     * @return the plugin handle
     */
    public static Object getPluginHandle(IMixinConfig selectedMixinConfig){
        return ReflectionUtils.getFieldValue(selectedMixinConfig,"plugin",Object.class);
    }

    /**
     * Get mixin extensions.
     *
     * @return the extensions
     */
    public static Extensions getExtensions(){
        Object transformerObj = MixinEnvironment.getDefaultEnvironment().getActiveTransformer();
        if(transformerObj instanceof IMixinTransformer transformer){
            return (Extensions) transformer.getExtensions();
        }
        else{
            throw new RuntimeException("Mixin transformer is not an instance of IMixinTransformer.");
        }
    }

    /**
     * Create a new mixin info.
     *
     * @param mixinConfig          the mixin config
     * @param mixinClassSimpleName the mixin class simple name
     * @param ignoredPlugin        the ignored plugin
     * @return the mixin info
     * @throws InvocationTargetException the invocation target exception
     * @throws InstantiationException    the instantiation exception
     * @throws IllegalAccessException    the illegal access exception
     */
    public static IMixinInfo createMixinInfo(IMixinConfig mixinConfig,String mixinClassSimpleName,boolean ignoredPlugin) throws InvocationTargetException, InstantiationException, IllegalAccessException {
        return (IMixinInfo) mixinInfoC.newInstance(getMixinService(),mixinConfig,mixinClassSimpleName,getPluginHandle(mixinConfig),ignoredPlugin,getExtensions());
    }

    /**
     * Get priority int.
     *
     * @param info the info
     * @return the int
     */
    public static int getPriority(IMixinInfo info){
        return info.getPriority();
    }

    /**
     * Set priority int.
     *
     * @param info     the info
     * @param priority the priority
     * @return the int
     */
    public static int setPriority(IMixinInfo info,int priority){
        ReflectionUtils.setFieldValue(info,"priority",priority);
        return info.getPriority();
    }

    /**
     * Get config priority int.
     *
     * @param config the config
     * @return the int
     */
    public static int getConfigPriority(IMixinConfig config){
        return config.getPriority();
    }

    /**
     * Set config priority int.
     *
     * @param info     the info
     * @param priority the priority
     * @return the int
     */
    public static int setConfigPriority(IMixinConfig info,int priority){
        ReflectionUtils.setFieldValue(info,"priority",priority);
        return info.getPriority();
    }
}
