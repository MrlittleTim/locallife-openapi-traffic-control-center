package com.kuaishou.locallife.openapi.traffic.center.task.config.kconf;

import java.util.List;

import com.google.common.collect.Lists;
import com.kuaishou.kconf.client.Kconf;
import com.kuaishou.kconf.client.Kconfs;

/**
 * List<Long> 类型枚举
 */
public enum OpenapiTrafficLongListConfigKey implements KconfSupplier<List<Long>> {

    ;

    private List<Long> defaultValue;

    OpenapiTrafficLongListConfigKey() {
    }

    OpenapiTrafficLongListConfigKey(List<Long> defaultValue) {
        this.defaultValue = defaultValue;
    }

    @Override
    public String configKey() {
        return name();
    }

    private static final List<Long> DEFAULT_LONG_LIST_VALUE = Lists.newArrayList();

    @Override
    public List<Long> defaultValue() {
        return DEFAULT_LONG_LIST_VALUE;
    }

    @Override
    public Kconf<List<Long>> getKConf() {
        return Kconfs.ofLongList(getConfigKey(), defaultValue).build();
    }
}
