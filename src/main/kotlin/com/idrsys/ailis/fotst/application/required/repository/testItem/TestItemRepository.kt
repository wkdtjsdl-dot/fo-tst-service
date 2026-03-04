package com.idrsys.ailis.fotst.application.required.repository.testItem

import com.idrsys.ailis.fotst.application.dto.request.testItem.TestItemSearchParam
import com.idrsys.ailis.fotst.application.dto.request.testItem.TestItemAutoCompleteParam
import com.idrsys.ailis.fotst.application.dto.request.gene.TestGeneRequest
import com.idrsys.ailis.fotst.application.dto.request.refItem.TestItemRefRequest
import com.idrsys.ailis.fotst.application.dto.response.RefItemSimple
import com.idrsys.ailis.fotst.application.dto.response.SpecimenSimple
import com.idrsys.ailis.fotst.application.dto.response.StandardChargeResponse
import com.idrsys.ailis.fotst.application.dto.response.TestGeneResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemEssentialDocListResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemGeneResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemRefItemsResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemRefResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemResponse
import com.idrsys.ailis.fotst.application.dto.query.TestItemFoDetailInfo
import com.idrsys.ailis.fotst.application.dto.query.TestItemSimpleInfo
import com.idrsys.ailis.fotst.application.dto.response.TestItemSimpleResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemSpecimenListResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemSpecimensResponse
import com.idrsys.ailis.fotst.domain.model.StandardCharge
import com.idrsys.ailis.fotst.domain.model.TestGene
import com.idrsys.ailis.fotst.domain.model.TestItem
import com.idrsys.ailis.fotst.domain.model.TestItemSpecimen
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface TestItemRepository {
    suspend fun findById(tstCd: String): TestItem?
    fun getItems(searchParam: TestItemSearchParam): Flow<TestItem>
    suspend fun countSimpleItems(searchParam: TestItemSearchParam, lang: String): Long
    suspend fun findSimpleItems(searchParam: TestItemSearchParam, pageable: Pageable = Pageable.unpaged(), lang: String): List<TestItemSimpleInfo>
    fun autoCompleteItems(searchParam: TestItemAutoCompleteParam): Flow<TestItemSimpleResponse>
    fun findSimpleItemByTstCd(tstCds: List<String>): Flow<TestItemSimpleResponse>
    fun findChargesByTestCd(tstCd: String): Flow<StandardCharge>
    suspend fun findLatestChargeByTestCdAndDate(tstCd: String, currentDate: LocalDate): StandardCharge?
    fun findSpecimensByTestCd(tstCd: String): Flow<TestItemSpecimen>
    fun getSpecimenDetailsByTestCd(tstCd: String): Flow<TestItemSpecimenListResponse>
    suspend fun findSpecimensByTstCds(tstCds: List<String>): Flow<TestItemSpecimensResponse>
    fun findRefItemsByTstCd(searchParam: TestItemRefRequest): Flow<TestItemRefResponse>
    suspend fun findRefItemsByTstCds(tstCds: List<String>): Flow<TestItemRefItemsResponse>
    fun getGenes(request: TestGeneRequest): Flow<TestGene>
    fun findGenesByTestCd(tstCd: String): Flow<TestItemGeneResponse>
    fun findEssentialDocsByTstCd(tstCd: String): Flow<TestItemEssentialDocListResponse>
    suspend fun findFoDetail(tstCd: String, lang: String): TestItemFoDetailInfo?
}
