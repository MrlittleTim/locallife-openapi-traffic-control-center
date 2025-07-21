//package com.kuaishou.locallife.openapi.traffic.center.task.rocketmq;
//
//import static com.kuaishou.locallife.openapi.traffic.center.client.config.mq.LocallifeOpenapiTrafficMqTopic.locallife_openapi_traffic_example_mq;
//
//import javax.annotation.Nonnull;
//
//import org.springframework.context.annotation.Lazy;
//import org.springframework.stereotype.Service;
//
//import com.kuaishou.infra.framework.mq.ConsumeContext;
//import com.kuaishou.infra.framework.mq.ConsumeResult;
//import com.kuaishou.infra.framework.mq.MqConsumer;
//import com.kuaishou.infra.framework.mq.MqMessage;
//import com.kuaishou.locallife.openapi.traffic.center.protobuf.OpenapiTrafficMqExampleDTO;
//import com.kuaishou.locallife.openapi.traffic.center.task.rocketmq.group.LocallifeOpenapiTrafficMqConsumer;
//
//import kuaishou.common.BizDef;
//import lombok.extern.slf4j.Slf4j;
//
///**
// * @author yinhang <yinhang@kuaishou.com>
// * <p>
// * RocketMQ消费示例，启动方式可以参考其他runner，如kafkaConsumer
// * 同一个进程可以注册多个topic的消费者，但是同一个topic只能注册一次，每个消费者内部线程池大小为2*30个。
// * https://wiki.corp.kuaishou.com/pages/viewpage.action?pageId=483874397
// */
//
//@Slf4j
//@Lazy
//@Service
//public class LocallifeOpenapiTrafficExampleMqConsumer implements MqConsumer {
//
//    @Override
//    public ConsumeResult onMessage(MqMessage message, ConsumeContext context) {
//        try {
//            OpenapiTrafficMqExampleDTO exampleDTO = OpenapiTrafficMqExampleDTO.parseFrom(message.getData());
//            log.info("receive OpenapiTrafficMqExampleDTO");
//            return ConsumeResult.SUCCESS;
//        } catch (Exception e) {
//            return ConsumeResult.LATER; // 希望RocketMQ再次投递
//        }
//    }
//
//    @Nonnull
//    @Override
//    public String consumerGroup() {
//        return LocallifeOpenapiTrafficMqConsumer.c_locallife_openapi_traffic_example_mq.name(); // 请改成你申请的消费者group名称，“c_”开头的那个
//    }
//
//    @Nonnull
//    @Override
//    public String getLogicTopic() {
//        return locallife_openapi_traffic_example_mq.name(); // 请改成你要的订阅Topic
//    }
//
//    @Nonnull
//    @Override
//    public BizDef bizDef() {
//        return BizDef.LOCALLIFE_OPENAPI; // 请改成你的bizName
//    }
//
//}