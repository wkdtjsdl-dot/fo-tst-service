package com.idrsys.ailis.fotst.adapter.persistence.mapper

import com.idrsys.ailis.fotst.application.dto.query.TestItemSimpleInfo
import io.r2dbc.spi.Row

internal fun Row.toTestItemSimpleInfo(tstNmColumnName: String): TestItemSimpleInfo {
    return TestItemSimpleInfo(
        tstCd = this.get("tst_cd", String::class.java)!!,
        tstNm = this.get(tstNmColumnName, String::class.java)!!,
        insuCd = this.get("insu_cd", String::class.java)
    )
}
