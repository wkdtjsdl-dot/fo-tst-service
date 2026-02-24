package com.idrsys.ailis.fotst.application.usecase

import com.idrsys.ailis.fotst.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.fotst.application.dto.response.TstRequestSaveResponse

interface TstRequestUseCase {
    suspend fun saveTstRequest(
        command: TstRequestSaveCommand,
        creator: String
    ): TstRequestSaveResponse
}
