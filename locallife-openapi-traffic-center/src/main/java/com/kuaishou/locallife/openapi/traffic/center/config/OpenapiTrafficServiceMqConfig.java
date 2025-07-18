package com.kuaishou.locallife.openapi.traffic.center.config;

import static com.kuaishou.locallife.openapi.traffic.center.client.config.mq.LocallifeOpenapiTrafficMqProducer.p_locallife_openapi_traffic_example_mq;
import static com.kuaishou.locallife.openapi.traffic.center.client.config.mq.LocallifeOpenapiTrafficMqProducer.p_locallife_openapi_traffic_txexample_mq;
import static com.kuaishou.locallife.openapi.traffic.center.client.config.mq.LocallifeOpenapiTrafficMqTopic.locallife_openapi_traffic_example_mq;
import static com.kuaishou.locallife.openapi.traffic.center.client.config.mq.LocallifeOpenapiTrafficMqTopic.locallife_openapi_traffic_txexample_mq;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

import com.kuaishou.infra.framework.mq.MsgProducer;
import com.kuaishou.infra.framework.mq.TxMsgProducer;
import com.kuaishou.infra.framework.mq.provider.MqFactoryProvider;
import com.kuaishou.locallife.openapi.traffic.center.rocketmq.TxExampleTopicTxChecker;

import kuaishou.common.BizDef;

/**
 * @author yinhang <yinhang@kuaishou.com>
 *
 * RocketMQ生产配置示例
 * rocketMQ申请：https://mqadmin.corp.kuaishou.com/
 */

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
@Configuration
public class OpenapiTrafficServiceMqConfig {

    @Bean
    @Lazy
    public MsgProducer exampleMqProducer() {
        MsgProducer producer = MqFactoryProvider.getInstance(BizDef.LOCALLIFE_OPENAPI)
                .producerFactory().createProducer(p_locallife_openapi_traffic_example_mq.name(),
                        locallife_openapi_traffic_example_mq.name());
        producer.tryWarmup();
        return producer;
    }

    /**
     * 注意，同一个Topic，如果创建了TxMsgProducer，就不能再创建MsgProducer。
     * 如果需要发生事务消息才创建TxMsgProducer，TxMsgProducer也可以用于发送普通消息。
     */
    @Bean
    @Lazy
    public TxMsgProducer exampleMqTxProducer(@Autowired TxExampleTopicTxChecker checker) {
        TxMsgProducer producer = MqFactoryProvider.getInstance(BizDef.LOCALLIFE_OPENAPI)
                .producerFactory().createTxProducer(p_locallife_openapi_traffic_txexample_mq.name(),
                        locallife_openapi_traffic_txexample_mq.name(), checker);
        producer.tryWarmup();
        return producer;
    }

}
