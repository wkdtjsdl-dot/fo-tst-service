package com.idrsys.ailis.fotst.application.usecase

import com.idrsys.ailis.fotst.application.dto.query.ExcelReqInfoRowInfo
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoBatchCommand
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoRegisterCommand
import com.idrsys.ailis.fotst.application.dto.request.excelReqInfo.ExcelReqInfoSearchParam
import com.idrsys.ailis.fotst.application.dto.response.ExcelInfoResponse
import com.idrsys.ailis.fotst.application.dto.response.ExcelReqInfoListResponse
import com.idrsys.ailis.fotst.application.dto.response.TstRequestSaveResponse
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface ExcelReqInfoUseCase {
    suspend fun getExcelReqInfoPage(searchParam: ExcelReqInfoSearchParam, pageable: Pageable): Page<ExcelReqInfoListResponse>
    fun getFilesByCustCd(custCd: String, reqCreateYn: Boolean?, fromDt: LocalDate?, toDt: LocalDate?): Flow<ExcelInfoResponse>
    suspend fun getRowsByExcelInfoId(excelInfoId: String): List<ExcelReqInfoRowInfo>
    suspend fun batchSave(command: ExcelReqInfoBatchCommand, userId: String): List<ExcelReqInfoRowInfo>
    suspend fun registerExcelRequest(command: ExcelReqInfoRegisterCommand, creator: String): TstRequestSaveResponse
}
