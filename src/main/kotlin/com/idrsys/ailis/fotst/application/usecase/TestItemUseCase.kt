package com.idrsys.ailis.fotst.application.usecase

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
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface TestItemUseCase {
    suspend fun getItem(tstCd: String): TestItemResponse
    fun getItems(searchParam: TestItemSearchParam): Flow<TestItemResponse>
    suspend fun getItemsSimplePage(searchParam: TestItemSearchParam, pageable: Pageable, lang: String): Page<TestItemSimpleResponse>
    fun autoCompleteItems(searchParam: TestItemAutoCompleteParam): Flow<TestItemSimpleResponse>
    suspend fun getCurrentStandardChargeByTest(tstCd: String): StandardChargeResponse?
    fun getChargesByTest(tstCd: String): Flow<StandardChargeResponse>
    fun getSpecimensByTest(tstCd: String): Flow<TestItemSpecimenListResponse>
    fun getRefItemsByTstCd(searchParam: TestItemRefRequest): Flow<TestItemRefResponse>
    fun getGenes(request: TestGeneRequest): Flow<TestGeneResponse>
    fun getGenesByTest(tstCd: String): Flow<TestItemGeneResponse>
    fun getEssentialDocsByTest(tstCd: String): Flow<TestItemEssentialDocListResponse>
    suspend fun getFoDetail(tstCd: String, lang: String): TestItemFoDetailResponse
}
