//package com.kuaishou.locallife.openapi.traffic.center.rocketmq;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.context.annotation.Lazy;
//import org.springframework.stereotype.Service;
//
//import com.kuaishou.infra.framework.mq.LocalTxState;
//import com.kuaishou.infra.framework.mq.MqMessage;
//import com.kuaishou.infra.framework.mq.MqSyncSendResult;
//import com.kuaishou.infra.framework.mq.MsgProducer;
//import com.kuaishou.infra.framework.mq.TxMsgProducer;
//import com.kuaishou.locallife.openapi.traffic.center.protobuf.OpenapiTrafficMqExampleDTO;
//
//import lombok.extern.slf4j.Slf4j;
//
//
///**
// * @author yinhang <yinhang@kuaishou.com>
// * <p>
// * 该类仅仅作为RocketMq发送代码的示例，业务不需要遵循该类的命名和功能进行开发。
// * consumer 示例：LocallifeOpenapiTrafficExampleMqConsumer
// */
//
//@Slf4j
//@Lazy
//@Service
//public class SendRocketMqExampleService {
//
//    private static final long TEST_EXAMPLE_MSG_ID = 100L;
//
//    @Autowired
//    @Qualifier("exampleMqProducer")
//    private MsgProducer exampleMqProducer;
//
//    @Autowired
//    @Qualifier("exampleMqTxProducer")
//    private TxMsgProducer exampleMqTxProducer;
//
//
//    public void sendExampleMsg() {
//        // 构造消息体，目前我们限定了消息体必须是proto格式
//        OpenapiTrafficMqExampleDTO testMsg = OpenapiTrafficMqExampleDTO.newBuilder().build();
//        // 构造消息，哪个Producer创建的消息，由哪个Producer来发
//        MqMessage mqMessage = exampleMqProducer.createMsgBuilder(testMsg)
//                // Tag是可选的，关于Tag的用途请阅读FAQ。如果不知道有什么用，请不要设置
//                //.withTag("myTag")
//                // Key是可选的，最好唯一（一个Key对应唯一的一个消息），比如你可以用订单ID做Key
//                .withKey(Long.toString(TEST_EXAMPLE_MSG_ID))
//                // 延迟消息设置，可选，设置延迟1分钟投递，使用RocketMQ自身的延迟能力
//                // .withDelayTimeLevel(MsgDelayTimeLevel.D_1_MINUTE)
//                // 延迟消息设置，可选，设置延迟45秒，使用我们自己的Delay Server
//                // .withDelay(Duration.ofSeconds(45))
//                .build();
//        // 同步发送消息，线上通常在2ms内返回（avg），你也可以选择异步发送
//        MqSyncSendResult sendResult = exampleMqProducer.sendSync(mqMessage);
//
//        // 获取发送结果，sendResult.toString()会包含MessageId。可以用MessageId或Key去Web界面查询消息。
//        if (sendResult.isSuccess()) {
//            log.info("[send success], [sendResult = {}", sendResult.toString());
//        } else {
//            log.info("[send failed], [sendResult = {}", sendResult.toString());
//        }
//    }
//
//    public void sendTxMsg() {
//        OpenapiTrafficMqExampleDTO testMsg = OpenapiTrafficMqExampleDTO.newBuilder().build();
//        MqMessage mqMessage = exampleMqTxProducer.createMsgBuilder(testMsg)
//                .withKey(Long.toString(TEST_EXAMPLE_MSG_ID)).build();
//        MqSyncSendResult result = exampleMqTxProducer.sendInTransaction(mqMessage, () -> {
//            try {
//                // 执行业务DB事务操作，我们这里假设执行成功，然后返回COMMITTED
//                return LocalTxState.COMMITTED;
//            } catch (Exception ex) {
//                boolean dbOperationSuccess = true;
//                // 注意，严格的说，发生了异常数据库业务操作也可能是成功的，所以这里应该查一下，事务消息就是会麻烦一些
//                // boolean dbOperationSuccess = lookupOperationResultInDb();
//                if (dbOperationSuccess) {
//                    return LocalTxState.COMMITTED;
//                } else {
//                    return LocalTxState.ROLLBACKED;
//                }
//
//                // 如果不去数据库查，这里应该返回LocalTxState.UNKNOWN
//            }
//        });
//        log.info("send result : {}", result);
//    }
//}
//
