package com.idrsys.ailis.fotst.adapter.web

import com.idrsys.ailis.fotst.application.dto.response.TestItemGeneSimpleResponse
import com.idrsys.ailis.fotst.application.usecase.TestItemGeneUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/bts/item-gene")
@Tag(name = "TestItemGeneController", description = "검사종목 유전자 Controller")
class TestItemGeneController(
    private val testItemGeneUseCase: TestItemGeneUseCase
) {

    @GetMapping("/simple")
    @Operation(summary = "getSimpleGenesByTest", description = "검사종목 유전자 simple 목록 조회 (fo-ui)")
    fun getSimpleGenesByTest(
        @RequestParam tstCd: String
    ): Flow<TestItemGeneSimpleResponse> = testItemGeneUseCase.getSimpleGenesByTest(tstCd)
}
