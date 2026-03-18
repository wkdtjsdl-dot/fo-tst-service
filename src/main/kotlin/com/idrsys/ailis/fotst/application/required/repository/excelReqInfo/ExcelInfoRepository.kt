package com.idrsys.ailis.fotst.application.required.repository.excelReqInfo

import com.idrsys.ailis.fotst.domain.model.ExcelInfo

interface ExcelInfoRepository {
    suspend fun save(excelInfo: ExcelInfo): ExcelInfo
    suspend fun findById(id: String): ExcelInfo?
    suspend fun deleteById(id: String)
}
