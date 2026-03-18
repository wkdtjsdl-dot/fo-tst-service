package com.idrsys.ailis.fotst.application.usecase

import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoPatientSearchParam
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.fotst.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.fotst.application.dto.response.external.FoPatientListResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface TstRequestUseCase {
    suspend fun saveTstRequest(
        command: TstRequestSaveCommand,
        creator: String
    ): TstRequestSaveResponse

    suspend fun getPatientPage(
        searchParam: FoPatientSearchParam,
        pageable: Pageable
    ): Page<FoPatientListResponse>
}
