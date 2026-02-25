package com.idrsys.ailis.fotst.application.service

import com.idrsys.ailis.fotst.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.fotst.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.fotst.application.required.external.ReqServicePort
import com.idrsys.ailis.fotst.application.usecase.TstRequestUseCase
import org.springframework.stereotype.Service

@Service
class TstRequestService(
    private val reqServicePort: ReqServicePort
) : TstRequestUseCase {

    override suspend fun saveTstRequest(command: TstRequestSaveCommand, creator: String): TstRequestSaveResponse {
        return reqServicePort.saveTstRequest(command, creator)
    }
}