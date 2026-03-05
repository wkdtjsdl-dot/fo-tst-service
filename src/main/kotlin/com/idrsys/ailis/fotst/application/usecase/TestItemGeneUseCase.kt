package com.idrsys.ailis.fotst.application.usecase

import com.idrsys.ailis.fotst.application.dto.response.TestItemGeneSimpleResponse
import kotlinx.coroutines.flow.Flow

interface TestItemGeneUseCase {
    fun getSimpleGenesByTest(tstCd: String): Flow<TestItemGeneSimpleResponse>
}
