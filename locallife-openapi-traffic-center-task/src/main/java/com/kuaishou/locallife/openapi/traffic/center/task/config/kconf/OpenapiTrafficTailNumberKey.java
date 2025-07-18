package com.kuaishou.locallife.openapi.traffic.center.task.config.kconf;

import org.apache.commons.lang3.StringUtils;

import com.kuaishou.framework.config.util.CityHashTailNumberConfig;
import com.kuaishou.kconf.client.Kconf;
import com.kuaishou.kconf.client.MoreKconfs;

/**
 * TailNumberp配置
 *
 * Created on 2019-06-04
 */
public enum OpenapiTrafficTailNumberKey implements KconfSupplier<CityHashTailNumberConfig> {

    ;

    private boolean defaultOn;

    OpenapiTrafficTailNumberKey() {
    }

    OpenapiTrafficTailNumberKey(boolean defaultOn) {
        this.defaultOn = defaultOn;
    }

    @Override
    public String configKey() {
        return name();
    }

    @Override
    public CityHashTailNumberConfig defaultValue() {
        return CityHashTailNumberConfig.from(StringUtils.EMPTY);
    }

    @Override
    public Kconf<CityHashTailNumberConfig> getKConf() {
        return MoreKconfs.newTailNumberConfig(getConfigKey(), defaultOn);
    }

    public boolean isOnFor(long id) {
        return this.getKConf().get().isOnFor(id);
    }
}
