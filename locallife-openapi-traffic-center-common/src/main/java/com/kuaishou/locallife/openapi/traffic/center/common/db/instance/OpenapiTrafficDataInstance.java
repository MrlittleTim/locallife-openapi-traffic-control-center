package com.kuaishou.locallife.openapi.traffic.center.common.db.instance;

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import com.kuaishou.locallife.openapi.traffic.center.common.db.OpenapiTrafficDataSource;
import com.kuaishou.merchant.db.base.DAOBaseGet;
import com.kuaishou.merchant.db.base.DAOBaseGetFromMaster;
import com.kuaishou.merchant.db.base.DAOBaseInsert;

/**
 * @author yinhang <yinhang@kuaishou.com>
 */

public interface OpenapiTrafficDataInstance<T> extends DAOBaseInsert<T>, DAOBaseGet<T>, DAOBaseGetFromMaster<T> {

    default NamedParameterJdbcTemplate getWriter() {
        return OpenapiTrafficDataSource.locallifeOpenapiTraffic.write();
    }

    default NamedParameterJdbcTemplate getReader() {
        return OpenapiTrafficDataSource.locallifeOpenapiTraffic.read();
    }

    default NamedParameterJdbcTemplate getReaderFromMaster() {
        return OpenapiTrafficDataSource.locallifeOpenapiTraffic.write();
    }

}