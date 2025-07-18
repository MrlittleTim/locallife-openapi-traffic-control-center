package com.kuaishou.locallife.openapi.traffic.center.client.config.kafka;

import static com.kuaishou.framework.util.EnumUtils.checkDuplicate;

import kotlin.Suppress;

/**
 * @author yinhang <yinhang@kuaishou.com>
 */

@Suppress(names = "EnumEntryName")
public enum LocallifeOpenapiTrafficLogTopic {
    // 使用LOCALLIFE_OPENAPI_TRAFFIC前缀
    locallife_openapi_traffic_example_topic("示例"), //测试

    ;

    static {
        checkDuplicate(values(), LocallifeOpenapiTrafficLogTopic::getTopicName);
    }

    private String desc;


    LocallifeOpenapiTrafficLogTopic(String desc) {
        this.desc = desc;
    }

    public String getTopicName() {
        return name();
    }

    public String getDesc() {
        return desc;
    }
}
