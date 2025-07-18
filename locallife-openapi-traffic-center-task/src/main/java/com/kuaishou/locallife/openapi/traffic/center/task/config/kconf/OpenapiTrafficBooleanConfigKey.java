package com.kuaishou.locallife.openapi.traffic.center.task.config.kconf;

import com.kuaishou.kconf.client.Kconf;
import com.kuaishou.kconf.client.Kconfs;

/**
 * Boolean类型配置枚举
 */
public enum OpenapiTrafficBooleanConfigKey implements KconfSupplier<Boolean> {

    ;

    private boolean defaultValue;

    OpenapiTrafficBooleanConfigKey() {
    }

    OpenapiTrafficBooleanConfigKey(boolean defaultValue) {
        this.defaultValue = defaultValue;
    }

    private static final boolean DEFAULT_BOOL_VALUE = false;

    @Override
    public String configKey() {
        return name();
    }

    @Override
    public Boolean defaultValue() {
        return DEFAULT_BOOL_VALUE;
    }

    @Override
    public Kconf<Boolean> getKConf() {
        return Kconfs.ofBoolean(getConfigKey(), defaultValue).build();
    }

}
