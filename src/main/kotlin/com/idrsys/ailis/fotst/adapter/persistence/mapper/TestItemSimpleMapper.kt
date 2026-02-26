package com.idrsys.ailis.fotst.adapter.persistence.mapper

import com.idrsys.ailis.fotst.application.dto.response.TestItemSimpleResponse
import io.r2dbc.spi.Row

internal fun Row.toTestItemSimpleResponse(tstNmColumnName: String): TestItemSimpleResponse {
    return TestItemSimpleResponse(
        tstCd = this.get("tst_cd", String::class.java)!!,
        tstNm = this.get(tstNmColumnName, String::class.java)!!,
        insuCd = this.get("insu_cd", String::class.java)
    )
}
