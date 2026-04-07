package com.idrsys.ailis.fotst.application.dto.request.standardCharge

import java.time.LocalDate

data class StandardChargeRegisterRequest(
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
    val addtax: Double
)

data class StandardChargeUpdateRequest(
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
    val addtax: Double
)
