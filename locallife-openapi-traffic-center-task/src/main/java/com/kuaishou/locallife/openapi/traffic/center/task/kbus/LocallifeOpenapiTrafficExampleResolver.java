//package com.kuaishou.locallife.openapi.traffic.center.task.kbus;
//
//import javax.annotation.Nonnull;
//
//import org.springframework.context.annotation.Lazy;
//import org.springframework.stereotype.Service;
//
//import com.github.phantomthief.util.ThrowableSupplier;
//import com.kuaishou.infra.databus.client.resolver.mysql.DatabusMysqlMessageContext;
//import com.kuaishou.infra.databus.client.resolver.mysql.DatabusMysqlResolver;
//import com.kuaishou.infra.databus.common.domain.mysql.ChangeEventData;
//import com.kuaishou.infra.databus.common.domain.mysql.ChangeEventHeader;
//import com.kuaishou.infra.framework.defination.ProductDef;
//import com.kuaishou.locallife.openapi.traffic.center.common.db.OpenapiTrafficDataSource;
//
//import kuaishou.common.BizDef;
//import lombok.extern.slf4j.Slf4j;
//
///**
// * @author yinhang <yinhang@kuaishou.com>
// *
// * Databus:https://wiki.corp.kuaishou.com/pages/viewpage.action?pageId=468127634
// * Start at:{@Link com.kuaishou.locallife.openapi.traffic.application.OpenapiTrafficKbusApplication}
// */
//
//@Slf4j
//@Lazy
//@Service
//public class LocallifeOpenapiTrafficExampleResolver implements DatabusMysqlResolver {
//
//    @Override
//    public void resolve(ChangeEventHeader header, ThrowableSupplier<ChangeEventData, Throwable> data,
//                        DatabusMysqlMessageContext context) throws Throwable {
//        log.info("{}/{} => {}", header.getDatabase(), header.getTableName(), header.getEventType());
//    }
//
//    @Nonnull
//    @Override
//    public String dataSourceName() {
//        return OpenapiTrafficDataSource.locallifeOpenapiTraffic.bizName();
//    }
//
//    @Nonnull
//    @Override
//    public String consumerGroup() {
//        return "locallife-openapi-traffic-example-consume";
//    }
//
//    @Nonnull
//    @Override
//    public ProductDef productDef() {
//        return ProductDef.KUAISHOU;
//    }
//
//    @Nonnull
//    @Override
//    public BizDef bizDef() {
//        return BizDef.LOCALLIFE_OPENAPI;  // 换成对应业务的bizdef
//    }
//
//}