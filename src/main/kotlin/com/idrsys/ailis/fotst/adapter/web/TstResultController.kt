package com.idrsys.ailis.fotst.adapter.web

import com.idrsys.ailis.fotst.application.dto.request.tstResult.TstResultSearchParam
import com.idrsys.ailis.fotst.application.dto.response.TstResultDetailResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultListResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultMasterResponse
import com.idrsys.ailis.fotst.application.usecase.TstResultUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate

@RestController
@RequestMapping("/api/result")
@Tag(name = "TstResultController", description = "결과조회 Controller")
class TstResultController(
    private val tstResultUseCase: TstResultUseCase,
) {

    @GetMapping
    @Operation(summary = "getResultPage", description = "결과조회 페이징 목록")
    suspend fun getResultPage(
        @ParameterObject @Parameter(hidden = true) searchParam: TstResultSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable,
        @RequestHeader("X-Auth-CustCd") @Parameter(hidden = true) custCd: String,
    ): Page<TstResultListResponse> {
        return tstResultUseCase.getResultPage(
            searchParam.copy(directAcctCd = custCd),
            pageable,
        )
    }

    @GetMapping("/{tstReqDt}/{tstReqNo}/detail")
    @Operation(summary = "getDetail", description = "결과조회 환자정보 상세")
    suspend fun getDetail(
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long,
    ): TstResultDetailResponse {
        return tstResultUseCase.getDetail(tstReqDt, tstReqNo)
    }

    @GetMapping("/{tstReqDt}/{tstReqNo}/items")
    @Operation(summary = "getMasterItems", description = "결과조회 Master 그리드 항목")
    suspend fun getMasterItems(
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) tstReqDt: LocalDate,
        @PathVariable tstReqNo: Long,
    ): List<TstResultMasterResponse> {
        return tstResultUseCase.getMasterItems(tstReqDt, tstReqNo)
    }
}
