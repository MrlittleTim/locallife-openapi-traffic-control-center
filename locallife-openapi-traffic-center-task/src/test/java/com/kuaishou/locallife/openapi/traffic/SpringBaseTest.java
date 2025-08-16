package com.kuaishou.locallife.openapi.traffic;

import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * 精简版测试上下文：仅扫描 component 模块，避免引入 KsBoot/KESS 相关依赖初始化。
 */
@RunWith(SpringRunner.class)
@ContextConfiguration(classes = TestComponentConfig.class)
public class SpringBaseTest {
}
