package com.kuaishou.locallife.openapi.traffic.center.common.db

import com.kuaishou.framework.datasource.n.util.DataSourceConfig
import com.kuaishou.framework.util.HostInfo
import kuaishou.common.BizDef

/**
 * @author yinhang <yinhang@kuaishou.com>
 */

@Suppress("EnumEntryName")
enum class OpenapiTrafficDataSource(
    private val forTest: OpenapiTrafficDataSource? = null,
    private val usingNewZk: Boolean = false,
    private val bizDef: BizDef = BizDef.LOCALLIFE_OPENAPI
) : DataSourceConfig {

    locallifeOpenapiTrafficTest(usingNewZk = true), // 测试集群。不同线上集群，可以都使用同一测试集群。
    locallifeOpenapiTraffic(forTest = locallifeOpenapiTrafficTest, usingNewZk = true), // DB集群
    ;

    override fun bizName(): String {
        if (forTest != null && HostInfo.debugHost()) {
            return forTest.name
        } else {
            return name
        }
    }

    override fun usingNewZk(): Boolean {
        return usingNewZk
    }

    override fun bizDef(): BizDef {
        return bizDef
    }

    companion object {

        private val map = values()
            .groupBy { it.name }
            .mapValues { it.value[0] }

        fun fromBizName(bizName: String): OpenapiTrafficDataSource? {
            return map[bizName]
        }
    }
}