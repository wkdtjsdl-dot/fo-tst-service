package com.idrsys.ailis.fotst.application.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

data class StandardChargeResponse(
    val stndChargeId: String,
    val tstCd: String,
    val applyStartDt: LocalDate,
    val applyEndDt: LocalDate,
    val insuCd: String?,
    val insuCateNo: String?,
    val relatValuePoint: Double?,
    val insurePrice: Double,
    val qladCharge: Double,
    val stndPrice: Double,
    val lowestCharge: Double,
    val qladCd: String?,
    val relatValueQladPoint: Double,
    val outputInsuCd: String?,
    val totalQladCharge: Double,
    val supval: Double,
    val addtax: Double,
    val creator: String,
    val createDtime: LocalDateTime
)
