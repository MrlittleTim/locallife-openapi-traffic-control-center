//package com.kuaishou.locallife.openapi.traffic.center.service.impl;
//
//import com.kuaishou.krpc.config.annotation.KrpcService;
//import com.kuaishou.locallife.openapi.traffic.center.protobuf.ExampleMethodRequest;
//import com.kuaishou.locallife.openapi.traffic.center.protobuf.ExampleMethodResponse;
//import com.kuaishou.locallife.openapi.traffic.center.protobuf.KrpcLocallifeOpenapiTrafficExampleServiceGrpc;
//
//import lombok.extern.slf4j.Slf4j;
//
///**
// * @author yinhang <yinhang@kuaishou.com>
// * <p>
// * 更多细节可参考：
// * https://infra.corp.kuaishou.com/02-service-governance/09-service-governance-framework/01-kess-rpc-java/01-fast-usage/03-short-mode-usage.html
// * </p>
// */
//
//@Slf4j
//@KrpcService
//public class OpenapiTrafficServiceImpl extends KrpcLocallifeOpenapiTrafficExampleServiceGrpc.LocallifeOpenapiTrafficExampleServiceImplBaseV2 {
//
//    @Override
//    public ExampleMethodResponse exampleMethod(ExampleMethodRequest request) {
//        log.info("exampleMethod invoke");
//        return ExampleMethodResponse.newBuilder().setSuccess(true).build();
//    }
//}
