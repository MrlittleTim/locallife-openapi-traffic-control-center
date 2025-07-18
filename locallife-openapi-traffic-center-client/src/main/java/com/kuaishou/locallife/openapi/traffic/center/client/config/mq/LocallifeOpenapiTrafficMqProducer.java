package com.kuaishou.locallife.openapi.traffic.center.client.config.mq;

import kotlin.Suppress;

/**
 * @author yinhang <yinhang@kuaishou.com>
 *
 * RocketMQ生产group示例，也可以放在service工程内
 */

@Suppress(names = "EnumEntryName")
public enum LocallifeOpenapiTrafficMqProducer {

    // 使用LOCALLIFE_OPENAPI_TRAFFIC前缀
    p_locallife_openapi_traffic_example_mq, // 示例rocketMQ 生产group
    p_locallife_openapi_traffic_txexample_mq, // 示例rocketMQ 生产group

    ;

}
