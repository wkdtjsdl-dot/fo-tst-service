package com.idrsys.ailis.fotst.application.dto.request.tstResult

data class TstResultSearchParam(
    val tstReqNo: Long? = null,
    val startDt: String? = null,
    val endDt: String? = null,
    val directAcctCd: String? = null,
    val dateType: String? = null,  // "REQUEST"(기본) | "RESULT"
    val tstCd: String? = null,
)
