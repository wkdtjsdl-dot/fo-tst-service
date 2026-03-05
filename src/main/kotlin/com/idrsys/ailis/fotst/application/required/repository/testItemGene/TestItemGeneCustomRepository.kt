package com.idrsys.ailis.fotst.application.required.repository.testItemGene

import com.idrsys.ailis.fotst.application.dto.query.TestItemGeneSimpleInfo
import kotlinx.coroutines.flow.Flow

interface TestItemGeneCustomRepository {
    fun findSimpleGenesByTestCd(tstCd: String): Flow<TestItemGeneSimpleInfo>
}
