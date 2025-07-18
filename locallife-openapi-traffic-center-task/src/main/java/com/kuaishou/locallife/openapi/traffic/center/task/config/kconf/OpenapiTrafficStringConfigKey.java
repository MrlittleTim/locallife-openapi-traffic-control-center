package com.kuaishou.locallife.openapi.traffic.center.task.config.kconf;

import com.kuaishou.kconf.client.Kconf;
import com.kuaishou.kconf.client.Kconfs;

/**
 * String类型配置枚举
 */
public enum OpenapiTrafficStringConfigKey implements KconfSupplier<String> {


    ;

    private String defaultValue;

    OpenapiTrafficStringConfigKey() {
    }

    OpenapiTrafficStringConfigKey(String defaultValue) {
        this.defaultValue = defaultValue;
    }

    @Override
    public String configKey() {
        return name();
    }

    private static final String DEFAULT_BOOL_VALUE = "";

    @Override
    public String defaultValue() {
        return DEFAULT_BOOL_VALUE;
    }

    @Override
    public Kconf<String> getKConf() {
        return Kconfs.ofString(getConfigKey(), defaultValue).build();
    }
}
