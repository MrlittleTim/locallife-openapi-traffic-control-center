package com.kuaishou.locallife.openapi.traffic.center.application;

import com.kuaishou.infra.boot.KsSpringApplication;
import com.kuaishou.infra.boot.autoconfigure.KsBootApplication;
import com.kuaishou.krpc.config.spring.context.annotation.EnableKrpc;

/**
 * @author yinhang <yinhang@kuaishou.com>
 */

@KsBootApplication(scanBasePackages = "com.kuaishou.locallife.openapi.traffic")
@EnableKrpc(scanBasePackages = "com.kuaishou.locallife.openapi.traffic")
public class OpenapiTrafficCenterApplication {

    public static void main(String[] args) {
        KsSpringApplication.run(OpenapiTrafficCenterApplication.class, args);
    }

}
