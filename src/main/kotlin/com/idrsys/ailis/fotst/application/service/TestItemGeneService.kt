package com.idrsys.ailis.fotst.application.service

import com.idrsys.ailis.fotst.application.dto.response.TestItemGeneSimpleResponse
import com.idrsys.ailis.fotst.application.required.repository.testItemGene.TestItemGeneCustomRepository
import com.idrsys.ailis.fotst.application.usecase.TestItemGeneUseCase
import com.idrsys.ailis.fotst.shared.mapper.TestItemGeneMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class TestItemGeneService(
    private val testItemGeneCustomRepository: TestItemGeneCustomRepository,
    private val testItemGeneMapper: TestItemGeneMapper
) : TestItemGeneUseCase {

    override fun getSimpleGenesByTest(tstCd: String): Flow<TestItemGeneSimpleResponse> {
        return testItemGeneCustomRepository.findSimpleGenesByTestCd(tstCd)
            .map { testItemGeneMapper.toSimpleResponse(it) }
    }
}
