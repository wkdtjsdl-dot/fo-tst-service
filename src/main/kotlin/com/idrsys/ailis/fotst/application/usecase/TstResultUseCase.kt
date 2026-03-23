package com.idrsys.ailis.fotst.application.usecase

import com.idrsys.ailis.fotst.application.dto.request.tstResult.TstResultSearchParam
import com.idrsys.ailis.fotst.application.dto.response.TstResultDetailResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultListResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultMasterResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface TstResultUseCase {
    suspend fun getResultPage(param: TstResultSearchParam, pageable: Pageable): Page<TstResultListResponse>
    suspend fun getDetail(tstReqDt: LocalDate, tstReqNo: Long): TstResultDetailResponse
    suspend fun getMasterItems(tstReqDt: LocalDate, tstReqNo: Long): List<TstResultMasterResponse>
}
