package com.idrsys.ailis.fotst.adapter.web

import com.idrsys.ailis.fotst.application.dto.request.testItem.TestItemAutoCompleteParam
import com.idrsys.ailis.fotst.application.dto.request.testItem.TestItemSearchParam
import com.idrsys.ailis.fotst.application.dto.request.gene.TestGeneRequest
import com.idrsys.ailis.fotst.application.dto.request.refItem.TestItemRefRequest
import com.idrsys.ailis.fotst.application.dto.response.StandardChargeResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemFoDetailResponse
import com.idrsys.ailis.fotst.application.dto.response.TestGeneResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemEssentialDocListResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemGeneResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemRefResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemSimpleResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemSpecimenListResponse
import com.idrsys.ailis.fotst.application.usecase.TestItemUseCase
import com.idrsys.ailis.fotst.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/bts/item/base")
@Tag(name = "TestItemController", description = "검사종목 Controller")
class TestItemController(
    private val testItemUseCase: TestItemUseCase
) {

    @GetMapping("/{tstCd}")
    @Operation(summary = "getItem", description = "검사종목 단건 조회")
    suspend fun getItem(
        @PathVariable tstCd: String,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): TestItemResponse {
        return testItemUseCase.getItem(tstCd)
    }

    @GetMapping
    @Operation(summary = "getItems", description = "검사종목 목록 조회")
    fun getItems(
        @ParameterObject @Parameter(hidden = true) searchParam: TestItemSearchParam,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Flow<TestItemResponse> {
        return testItemUseCase.getItems(searchParam)
    }

    @GetMapping("/simple")
    @Operation(summary = "getItemsSimple", description = "검사종목 간략 목록 조회")
    suspend fun getItemsSimple(
        @ParameterObject @Parameter(hidden = true) searchParam: TestItemSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable,
        @RequestHeader("fo-lang", defaultValue = "ko") lang: String,
    ): Page<TestItemSimpleResponse> {
        return testItemUseCase.getItemsSimplePage(searchParam, pageable, lang)
    }

    @GetMapping("/auto-complete")
    @Operation(summary = "autoCompleteItems", description = "검사종목 자동완성 조회")
    fun autoCompleteItems(
        @ParameterObject @Parameter(hidden = true) searchParam: TestItemAutoCompleteParam,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Flow<TestItemSimpleResponse> {
        return testItemUseCase.autoCompleteItems(searchParam)
    }

    @GetMapping("/{tstCd}/stnd-charge")
    @Operation(summary = "getCurrentStandardChargeByTest", description = "검사종목 현재 수가 조회")
    suspend fun getCurrentStandardChargeByTest(
        @PathVariable tstCd: String,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): StandardChargeResponse? {
        return testItemUseCase.getCurrentStandardChargeByTest(tstCd)
    }

    @GetMapping("/{tstCd}/stnd-charges")
    @Operation(summary = "getChargesByTest", description = "검사종목 수가 목록 조회")
    fun getChargesByTest(
        @PathVariable tstCd: String,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Flow<StandardChargeResponse> {
        return testItemUseCase.getChargesByTest(tstCd)
    }

    @GetMapping("/{tstCd}/specimens")
    @Operation(summary = "getSpecimensByTest", description = "검사종목 검체 목록 조회")
    fun getSpecimensByTest(
        @PathVariable tstCd: String,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Flow<TestItemSpecimenListResponse> {
        return testItemUseCase.getSpecimensByTest(tstCd)
    }

    @GetMapping("/{tstCd}/ref-items")
    @Operation(summary = "getRefItemsByTstCd", description = "검사종목 참고치 목록 조회")
    fun getRefItemsByTstCd(
        @PathVariable tstCd: String,
        @ParameterObject @Parameter(hidden = true) searchParam: TestItemRefRequest,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Flow<TestItemRefResponse> {
        return testItemUseCase.getRefItemsByTstCd(searchParam)
    }

    @GetMapping("/{tstCd}/genes")
    @Operation(summary = "getGenesByTest", description = "검사종목 유전자 목록 조회")
    fun getGenesByTest(
        @PathVariable tstCd: String,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Flow<TestItemGeneResponse> {
        return testItemUseCase.getGenesByTest(tstCd)
    }

    @GetMapping("/{tstCd}/essential-docs")
    @Operation(summary = "getEssentialDocsByTest", description = "검사종목 필수서류 목록 조회")
    fun getEssentialDocsByTest(
        @PathVariable tstCd: String,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Flow<TestItemEssentialDocListResponse> {
        return testItemUseCase.getEssentialDocsByTest(tstCd)
    }

    @GetMapping("/{tstCd}/fo-detail")
    @Operation(summary = "getFoDetail", description = "검사종목 상세 조회 (fo-ui)")
    suspend fun getFoDetail(
        @PathVariable tstCd: String,
        @RequestHeader("fo-lang", defaultValue = "ko") lang: String
    ): TestItemFoDetailResponse = testItemUseCase.getFoDetail(tstCd, lang)
}
