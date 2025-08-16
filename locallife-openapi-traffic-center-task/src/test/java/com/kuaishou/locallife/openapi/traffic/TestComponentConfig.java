package com.kuaishou.locallife.openapi.traffic;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@ComponentScan(basePackages = {
        "com.kuaishou.locallife.openapi.traffic.center.component"
})
public class TestComponentConfig {
}


