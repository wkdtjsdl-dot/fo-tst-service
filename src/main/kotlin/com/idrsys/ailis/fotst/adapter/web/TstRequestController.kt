package com.idrsys.ailis.fotst.adapter.web

import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoPatientSearchParam
import com.idrsys.ailis.fotst.application.dto.response.external.FoPatientListResponse
import com.idrsys.ailis.fotst.application.usecase.TstRequestUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/req/rbs")
@Tag(name = "TstRequestController", description = "검사의뢰 Controller")
class TstRequestController(
    private val tstRequestUseCase: TstRequestUseCase
) {
    @GetMapping("/patients")
    @Operation(summary = "getPatientPage", description = "수진자 페이징 목록 조회")
    suspend fun getPatientPage(
        @ParameterObject @Parameter(hidden = true) searchParam: FoPatientSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable,
        @RequestHeader("X-Auth-CustCd") @Parameter(hidden = true) custCd: String
    ): Page<FoPatientListResponse> {
        return tstRequestUseCase.getPatientPage(
            searchParam.copy(directAcctCd = custCd),
            pageable
        )
    }
}
