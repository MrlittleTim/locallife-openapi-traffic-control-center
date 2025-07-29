package com.kuaishou.locallife.openapi.traffic.center.component.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 定时任务配置类
 * 启用Spring的定时任务功能，为CPU监控等组件提供定时执行能力
 * 
 * @author system
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
    // 这个配置类主要用于启用@Scheduled注解的定时任务功能
    // 无需额外的Bean配置，Spring会自动处理@Scheduled注解的方法
}
