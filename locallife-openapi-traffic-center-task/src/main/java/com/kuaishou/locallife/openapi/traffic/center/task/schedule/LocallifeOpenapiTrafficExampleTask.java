//package com.kuaishou.locallife.openapi.traffic.center.task.schedule;
//
//import javax.annotation.Nonnull;
//
//import org.springframework.context.annotation.Lazy;
//import org.springframework.stereotype.Service;
//
//import com.kuaishou.infra.scheduler.client.ShortFixDelayTask;
//import com.kuaishou.infra.scheduler.client.TaskContext;
//
//import kuaishou.common.BizDef;
//import lombok.extern.slf4j.Slf4j;
//
///**
// * @author yinhang <yinhang@kuaishou.com>
// * <p>
// * 请使用任务调度平台实现, 触发类任务实现Task接口即可
// * https://wiki.corp.kuaishou.com/pages/viewpage.action?pageId=363994378
// */
//
//@Slf4j
//@Lazy
//@Service
//public class LocallifeOpenapiTrafficExampleTask implements ShortFixDelayTask {
//
//    @Nonnull
//    @Override
//    public String name() {
//        //填入在任务平台创建任务时写的任务名
//        return "LocallifeOpenapiTrafficExampleTask";
//    }
//
//    @Override
//    public long run(@Nonnull TaskContext context) {
//        log.info("LocallifeOpenapiTrafficExampleTask execute, args: {}", context.args());
//        return DEFAULT_DELAY;
//    }
//
//    @Nonnull
//    @Override
//    public BizDef bizDef() {
//        return BizDef.LOCALLIFE_OPENAPI;  // 换成对应业务的bizdef
//    }
//
//}