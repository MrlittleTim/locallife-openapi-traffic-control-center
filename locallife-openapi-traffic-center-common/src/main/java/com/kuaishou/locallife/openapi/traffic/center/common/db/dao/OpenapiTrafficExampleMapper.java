package com.kuaishou.locallife.openapi.traffic.center.dao;

import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import com.kuaishou.infra.boot.jdbc.datasource.DataSourceRouting;

/**
 * @author yinhang <yinhang@kuaishou.com>
 *
 * MyBatis on KsBoot:https://infra.corp.kuaishou.com/01-framework/10-ksboot/03-ksboot-plan/08-ksboot-mybatis.html
 */

@Mapper
@DataSourceRouting("locallifeOpenapiTraffic")
public interface OpenapiTrafficExampleMapper {

    @Select("select * from xxx")
    Map<String, Object> selectAll();

}