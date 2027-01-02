package cn.ksmcbrigade.ma;

import cn.ksmcbrigade.ma.mixin.test.MixinAccessTestMixin;
import cn.ksmcbrigade.ma.platform.Services;

/**
 * The type Common class.
 */
public final class CommonClass {

    /**
     * Init.
     */
    @SuppressWarnings("ReferenceToMixin")
    public static void init() {
        Constants.LOG.info("Welcome to the {}! - Platform: {}",Constants.MOD_NAME,Services.PLATFORM.getPlatformName());

        if(checkTest()){
            Constants.LOG.warn("Hey there is a mixin class: {}", MixinAccessTestMixin.class.getName());
        }
    }

    /**
     *  in dev env -> true
     *  the ma.test=true -> true
     *
     * @return the boolean
     */
    public static boolean checkTest(){
        return Services.PLATFORM.isDevelopmentEnvironment() || Boolean.parseBoolean(System.getProperty("ma.test"));
    }
}
