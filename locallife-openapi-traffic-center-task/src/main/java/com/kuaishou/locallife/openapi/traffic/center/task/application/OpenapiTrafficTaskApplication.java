package com.kuaishou.locallife.openapi.traffic.center.task.application;

import com.kuaishou.infra.boot.KsSpringApplicationBuilder;
import com.kuaishou.infra.boot.autoconfigure.KsBootApplication;

/**
 * Created by wRonG<wangyanfeng@kuaishou.com> on 2020-10-29.
 */

@KsBootApplication(scanBasePackages = "com.kuaishou.locallife.openapi.traffic")
public class OpenapiTrafficTaskApplication {

    public static void main(String[] args) {
        KsSpringApplicationBuilder.just().run(args);
    }

}