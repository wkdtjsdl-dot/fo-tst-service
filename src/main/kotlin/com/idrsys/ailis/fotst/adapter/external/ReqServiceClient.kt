package com.idrsys.ailis.fotst.adapter.external

import com.idrsys.ailis.fotst.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.fotst.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.fotst.application.required.external.ReqServicePort
import com.idrsys.ailis.fotst.infrastructure.config.AppConfig
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody

@Component
class ReqServiceClient(
    webClientBuilder: WebClient.Builder,
    appConfig: AppConfig
) : ReqServicePort {

    private val client: WebClient

    init {
        val serviceEndpoint = appConfig.services.find { it.name == "req-service" }?.endPoint
            ?: throw IllegalStateException("req-service endpoint not found in configuration")
        client = webClientBuilder.baseUrl(serviceEndpoint).build()
    }

    override suspend fun saveTstRequest(command: TstRequestSaveCommand, creator: String): TstRequestSaveResponse {
        return client.put()
            .uri("/api/inner/rbs/requests")
            .header("X-Creator", creator)
            .bodyValue(command)
            .retrieve()
            .awaitBody<TstRequestSaveResponse>()
    }
}