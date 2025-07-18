package com.kuaishou.locallife.openapi.traffic.center.config.kconf;

import static com.kuaishou.config.key.feature.NewFeatureConfig.EMPTY_CONFIG;
import static com.kuaishou.kconf.common.util.ConfigKeyMigrateUtils.kconfPath;

import java.util.function.Supplier;

import javax.annotation.Nonnull;

import com.kuaishou.config.key.feature.NewFeatureConfig;
import com.kuaishou.kconf.client.Kconf;
import com.kuaishou.kconf.client.Kconfs;

/**
 * * 新功能的 config key
 * * 请直接在 <a href=http://zkcfg.corp.kuaishou.com/clusters/zk.cluster/nodes?path=/kuaishou/config/api/newFeature></a> 配置
 * *
 * * 示例配置json
 * * 1. 国内国外统一
 * {
 * "commonConfig": {
 * "commonTailNumber": "1#100;0-9;12"
 * }
 * }
 * <p>
 * {
 * "commonConfig": {
 * "iphoneVer": "4.99.0",
 * "androidVer": "5.0.1",
 * "iphoneTailNumber": "1#100;0-9;12",
 * "androidTailNumber": "1#100;0-8;12"
 * }
 * }
 * <p>
 * * 2. 国内国外分别配置
 * {
 * "chinaConfig": {
 * "iphoneVer": "4.99.0",
 * "androidVer": "5.0.1",
 * "iphoneTailNumber": "1#100;0-9;12",
 * "androidTailNumber": "1#100;0-8;12"
 * },
 * "foreignConfig": {
 * "iphoneVer": "4.99.1",
 * "androidVer": "5.0.2",
 * "iphoneTailNumber": "1#100;0-9;12",
 * "androidTailNumber": "1#100;0-8;12"
 * }
 * }
 * <p>
 * * 3. 只支持国内
 * {
 * "chinaConfig": {
 * "iphoneVer": "4.99.0",
 * "androidVer": "5.0.1",
 * "iphoneTailNumber": "1#100;0-9;12",
 * "androidTailNumber": "1#100;0-8;12"
 * }
 * }
 * * @author lijie.
 * *
 * * copy from NewFeatureConfigKey
 * *
 * ！！！ 在rpc使用该放量kconf，需要从api传入版本等数据，setScope，https://wiki.corp.kuaishou.com/pages/viewpage.action?pageId=453448148
 */
public enum OpenapiTrafficNewFeatureConfigKey implements Supplier<NewFeatureConfig> {

    ;

    private final Kconf<NewFeatureConfig> config = Kconfs
            .ofJson(kconfPath(KconfSupplier.K_CONF_BIZ + KconfSupplier.K_CONF_KEY_SPLIT
                            + KconfSupplier.K_CONF_NAMESPACE, name()),
                    EMPTY_CONFIG, NewFeatureConfig.class).build();

    public boolean isSupport() {
        return get().isAppVerSupport();
    }

    public boolean isOnFor(long hashKey) {
        return get().isOnFor(hashKey);
    }

    @Nonnull
    @Override
    public NewFeatureConfig get() {
        return config.get();
    }
}
