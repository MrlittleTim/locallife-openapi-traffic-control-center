//package com.kuaishou.locallife.openapi.traffic.center.task.kafka;
//
//import javax.annotation.Nonnull;
//
//import org.springframework.context.annotation.Lazy;
//import org.springframework.stereotype.Service;
//
//import com.kuaishou.framework.util.ObjectMapperUtils;
//import com.kuaishou.infra.framework.kafka.KsKafkaConsumer;
//import com.kuaishou.infra.framework.kafka.MessageContext;
//import com.kuaishou.locallife.openapi.traffic.center.client.config.kafka.LocallifeOpenapiTrafficLogTopic;
//import com.kuaishou.locallife.openapi.traffic.center.client.dto.ExampleKafkaDTO;
//import com.kuaishou.locallife.openapi.traffic.center.task.kafka.group.LocallifeOpenapiTrafficConsumerGroup;
//
//import kuaishou.common.BizDef;
//import lombok.extern.slf4j.Slf4j;
//
///**
// * @author yinhang <yinhang@kuaishou.com>
// * <p>
// * Kafka Client使用文档
// * https://wiki.corp.kuaishou.com/pages/viewpage.action?pageId=475473875
// */
//
//@Slf4j
//@Lazy
//@Service
//public class LocallifeOpenapiTrafficExampleConsumer implements KsKafkaConsumer<ExampleKafkaDTO> {
//
//
//    @Override
//    public void consume(ExampleKafkaDTO message, MessageContext context) {
//        log.info("receive message: {}", ObjectMapperUtils.toJSON(message));
//
//        // 发送消息示例
//        // KafkaProducers.sendString(LOCALLIFE_OPENAPI_TRAFFIC_EXAMPLE_TOPIC.getTopicName(), ObjectMapperUtils.toJSON(msg));
//    }
//
//    @Override
//    public String consumerGroup() {
//        return LocallifeOpenapiTrafficConsumerGroup.locallife_openapi_traffic_example_consumer_group.getName();
//    }
//
//    @Nonnull
//    @Override
//    public String topic() {
//        return LocallifeOpenapiTrafficLogTopic.locallife_openapi_traffic_example_topic.getTopicName();
//    }
//
//    @Override
//    public ExampleKafkaDTO decode(byte[] data) throws Exception {
//        // String和ProtoBuf类型可自动解析，不需要实现此方法
//        return ObjectMapperUtils.fromJSON(data, ExampleKafkaDTO.class);
//    }
//
//    @Nonnull
//    @Override
//    public BizDef bizDef() {
//        return BizDef.LOCALLIFE_OPENAPI; // 替换成对应的领域biz-def
//    }
//
//}