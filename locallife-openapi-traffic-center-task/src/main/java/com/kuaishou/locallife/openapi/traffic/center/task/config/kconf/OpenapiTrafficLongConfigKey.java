package com.kuaishou.locallife.openapi.traffic.center.task.config.kconf;

import com.kuaishou.kconf.client.Kconf;
import com.kuaishou.kconf.client.Kconfs;

/**
 * Long类型配置枚举
 */
public enum OpenapiTrafficLongConfigKey implements KconfSupplier<Long> {

    ;

    private Long defaultValue;

    OpenapiTrafficLongConfigKey() {

    }

    OpenapiTrafficLongConfigKey(Long defaultValue) {
        this.defaultValue = defaultValue;
    }

    @Override
    public String configKey() {
        return name();
    }

    private static final long DEFAULT_BOOL_VALUE = 0;

    @Override
    public Long defaultValue() {
        return DEFAULT_BOOL_VALUE;
    }

    @Override
    public Kconf<Long> getKConf() {
        return Kconfs.ofLong(getConfigKey(), defaultValue).build();
    }
}
