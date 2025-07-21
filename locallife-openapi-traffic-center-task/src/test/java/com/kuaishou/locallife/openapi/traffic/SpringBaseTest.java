package com.kuaishou.locallife.openapi.traffic;

import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import com.kuaishou.locallife.openapi.traffic.center.task.application.OpenapiTrafficTaskApplication;

/**
 * @author yinhang <yinhang@kuaishou.com>
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = OpenapiTrafficTaskApplication.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class SpringBaseTest {

}
