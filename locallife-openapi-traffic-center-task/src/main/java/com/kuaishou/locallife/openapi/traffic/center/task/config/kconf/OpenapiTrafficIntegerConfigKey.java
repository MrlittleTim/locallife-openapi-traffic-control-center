package com.kuaishou.locallife.openapi.traffic.center.task.config.kconf;

import com.kuaishou.kconf.client.Kconf;
import com.kuaishou.kconf.client.Kconfs;

/**
 * Integer类型配置枚举
 */
public enum OpenapiTrafficIntegerConfigKey implements KconfSupplier<Integer> {

    ;

    private Integer defaultValue;

    OpenapiTrafficIntegerConfigKey() {

    }

    OpenapiTrafficIntegerConfigKey(Integer defaultValue) {
        this.defaultValue = defaultValue;
    }

    @Override
    public String configKey() {
        return name();
    }

    private static final Integer DEFAULT_BOOL_VALUE = 0;

    @Override
    public Integer defaultValue() {
        return DEFAULT_BOOL_VALUE;
    }

    @Override
    public Kconf<Integer> getKConf() {
        return Kconfs.ofInteger(getConfigKey(), defaultValue).build();
    }
}
