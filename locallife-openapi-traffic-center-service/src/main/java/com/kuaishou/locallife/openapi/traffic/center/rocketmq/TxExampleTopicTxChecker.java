package com.kuaishou.locallife.openapi.traffic.center.rocketmq;

import org.springframework.stereotype.Component;

import com.kuaishou.infra.framework.mq.LocalTxChecker;
import com.kuaishou.infra.framework.mq.LocalTxState;
import com.kuaishou.infra.framework.mq.MqMessage;

/**
 * @author yinhang <yinhang@kuaishou.com>
 *
 * RocketMQ 事务消息Checker示例
 */

@Component
public class TxExampleTopicTxChecker implements LocalTxChecker {

    @Override
    public LocalTxState checkLocalTx(MqMessage message) throws Exception {
        // TODO 根据业务实现回查函数
        return null;
    }

}
