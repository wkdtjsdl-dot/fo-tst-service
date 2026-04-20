package com.idrsys.ailis.fotst.application.dto.query

data class TatInfo(
    val tstTatday: Int,
    val tstDayweek: String,   // 7-char, index 0=Mon...6=Sun
)

data class TestItemSimpleInfo(
    val tstCd: String,
    val tstNm: String,
    val insuCd: String? = null
)
