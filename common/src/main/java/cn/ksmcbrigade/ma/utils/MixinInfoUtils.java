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

@SuppressWarnings({"unused"})
public final class MixinInfoUtils {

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

    public static IMixinService getMixinService(){
        return MixinService.getService();
    }

    public static IMixinConfig getMixinConfig(String configFileName){
        return Mixins.getConfigs().stream().filter(c -> c.getConfig().getName().equals(configFileName)).findAny().orElseThrow().getConfig();
    }

    public static Config createMixinConfig(String configFileName){
        return Config.create(configFileName);
    }

    public static IMixinConfig createMixinConfigForInfo(String configFileName){
        return createMixinConfig(configFileName).getConfig();
    }

    public static void selectAndPrepareMixinConfig(IMixinConfig config) throws InvocationTargetException, IllegalAccessException {
        onSelectM.invoke(config);
        prepareM.invoke(config,getExtensions());
    }

    public static Object getPluginHandle(IMixinConfig selectedMixinConfig){
        return ReflectionUtils.getFieldValue(selectedMixinConfig,"plugin",Object.class);
    }

    public static Extensions getExtensions(){
        Object transformerObj = MixinEnvironment.getDefaultEnvironment().getActiveTransformer();
        if(transformerObj instanceof IMixinTransformer transformer){
            return (Extensions) transformer.getExtensions();
        }
        else{
            throw new RuntimeException("Mixin transformer is not an instance of IMixinTransformer.");
        }
    }

    public static IMixinInfo createMixinInfo(IMixinConfig mixinConfig,String mixinClassSimpleName,boolean ignoredPlugin) throws InvocationTargetException, InstantiationException, IllegalAccessException {
        return (IMixinInfo) mixinInfoC.newInstance(getMixinService(),mixinConfig,mixinClassSimpleName,getPluginHandle(mixinConfig),ignoredPlugin,getExtensions());
    }

    public static int getPriority(IMixinInfo info){
        return info.getPriority();
    }

    public static int setPriority(IMixinInfo info,int priority){
        ReflectionUtils.setFieldValue(info,"priority",priority);
        return info.getPriority();
    }

    public static int getConfigPriority(IMixinConfig config){
        return config.getPriority();
    }

    public static int setConfigPriority(IMixinConfig info,int priority){
        ReflectionUtils.setFieldValue(info,"priority",priority);
        return info.getPriority();
    }
}
