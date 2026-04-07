package com.idrsys.ailis.fotst.application.dto.request.excelReqInfo

import java.time.LocalDate

data class ExcelReqInfoBatchCommand(
    val excelInfoId: String,
    val rows: List<ExcelReqInfoBatchRowCommand>
)

data class ExcelReqInfoBatchRowCommand(
    val rowNo: Int,
    val tstReqDt: LocalDate?,
    val payload: String
)
