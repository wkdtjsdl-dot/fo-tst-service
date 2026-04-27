package com.idrsys.ailis.fotst.application.dto.request.excelReqInfo

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDate

data class ExcelReqInfoRegisterCommand(
    @field:NotBlank
    val excelInfoId: String,
    @field:NotBlank
    val custCd: String,
    @field:NotBlank
    val directAcctCd: String,
    @field:NotBlank
    val patNm: String,
    val hospChartNo: String? = null,
    val patGenderCd: String? = null,
    val patRrn1: String? = null,
    val patAge: Int? = null,
    val patBday: String? = null,
    val mediSbjtNm: String? = null,
    val drNm: String? = null,
    val sikRoom: String? = null,
    val memo: String? = null,
    val spcmTakeDt: LocalDate? = null,
    @field:NotBlank
    val tstReqDivCd: String = "RQDV_NR",
    @field:NotBlank
    val tstReqStatCd: String = "RQST_S",
    @field:NotBlank
    val reportLanCd: String = "LG_KO",
    @field:Valid
    @field:NotNull
    val tstItems: List<TstItemRegisterCommand>,
    @field:Valid
    val refItems: List<RefItemRegisterCommand>? = null
)

data class TstItemRegisterCommand(
    @field:NotBlank
    val tstCd: String,
    val spcmCd: String? = null
)

data class RefItemRegisterCommand(
    @field:NotBlank
    val refCd: String,
    @field:NotBlank
    val refCont: String
)
