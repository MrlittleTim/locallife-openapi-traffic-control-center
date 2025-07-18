package com.kuaishou.locallife.openapi.traffic.center.service.impl;

import org.junit.Test;

import com.kuaishou.krpc.config.annotation.KrpcReference;
import com.kuaishou.locallife.openapi.traffic.center.SpringBaseTest;
import com.kuaishou.locallife.openapi.traffic.center.protobuf.ExampleMethodRequest;
import com.kuaishou.locallife.openapi.traffic.center.protobuf.ExampleMethodResponse;
import com.kuaishou.locallife.openapi.traffic.center.protobuf.KrpcLocallifeOpenapiTrafficExampleServiceGrpc.ILocallifeOpenapiTrafficExampleService;
import com.kuaishou.locallife.openapi.traffic.center.protobuf.TrafficExampleObject;

import lombok.extern.slf4j.Slf4j;

/**
 * @author yinhang <yinhang@kuaishou.com>
 */
@Slf4j
public class LocallifeOpenapiTrafficExampleServiceImplTest extends SpringBaseTest {

    /**
     * 调用示例
     */
    @KrpcReference(serviceName = "locallife-openapi-traffic-center")
    private ILocallifeOpenapiTrafficExampleService locallifeOpenapiTrafficExampleService;

    @Test
    public void testExampleMethod() {
        TrafficExampleObject obj = TrafficExampleObject.newBuilder().setBody("OK").build();
        ExampleMethodRequest request = ExampleMethodRequest.newBuilder().setExampleObject(obj).build();
        ExampleMethodResponse response = locallifeOpenapiTrafficExampleService.exampleMethod(request);
        log.info("testExampleMethod result:{}", response.getSuccess());
    }


}
