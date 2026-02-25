package com.idrsys.ailis.fotst.application.required.external

import com.idrsys.ailis.fotst.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.fotst.application.dto.response.TstRequestSaveResponse

interface ReqServicePort {
    suspend fun saveTstRequest(command: TstRequestSaveCommand, creator: String): TstRequestSaveResponse
}
