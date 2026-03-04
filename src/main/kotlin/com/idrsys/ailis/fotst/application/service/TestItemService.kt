package com.idrsys.ailis.fotst.application.service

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
import com.idrsys.ailis.fotst.application.required.repository.testItem.TestItemRepository
import com.idrsys.ailis.fotst.application.usecase.TestItemUseCase
import com.idrsys.ailis.fotst.shared.mapper.TestItemMapper
import com.idrsys.ailis.fotst.domain.model.StandardCharge
import com.idrsys.ailis.fotst.domain.model.TestGene
import com.idrsys.ailis.fotst.domain.model.TestItem
import com.idrsys.web.exception.UserDefinedException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
@Transactional(readOnly = true)
class TestItemService(
    private val testItemRepository: TestItemRepository,
    private val testItemMapper: TestItemMapper
) : TestItemUseCase {

    override suspend fun getItem(tstCd: String): TestItemResponse {
        val item = testItemRepository.findById(tstCd)
            ?: throw UserDefinedException("TST_ITEM_NOT_FOUND", "검사종목을 찾을 수 없습니다: $tstCd")
        return item.toResponse()
    }

    override fun getItems(searchParam: TestItemSearchParam): Flow<TestItemResponse> {
        return testItemRepository.getItems(searchParam).map { it.toResponse() }
    }

    override suspend fun getItemsSimplePage(searchParam: TestItemSearchParam, pageable: Pageable, lang: String): Page<TestItemSimpleResponse> {
        // 전체 건수 조회
        val total = testItemRepository.countSimpleItems(searchParam, lang)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        // 페이징된 데이터 조회
        val items = testItemRepository.findSimpleItems(searchParam, pageable, lang)

        // PageImpl 생성 후 반환
        return PageImpl(items.map(testItemMapper::toSimpleResponse), pageable, total)
    }

    override fun autoCompleteItems(searchParam: TestItemAutoCompleteParam): Flow<TestItemSimpleResponse> {
        return testItemRepository.autoCompleteItems(searchParam)
    }

    override suspend fun getCurrentStandardChargeByTest(tstCd: String): StandardChargeResponse? {
        val charge = testItemRepository.findLatestChargeByTestCdAndDate(tstCd, LocalDate.now())
        return charge?.toResponse()
    }

    override fun getChargesByTest(tstCd: String): Flow<StandardChargeResponse> {
        return testItemRepository.findChargesByTestCd(tstCd).map { it.toResponse() }
    }

    override fun getSpecimensByTest(tstCd: String): Flow<TestItemSpecimenListResponse> {
        return testItemRepository.getSpecimenDetailsByTestCd(tstCd)
    }

    override fun getRefItemsByTstCd(searchParam: TestItemRefRequest): Flow<TestItemRefResponse> {
        return testItemRepository.findRefItemsByTstCd(searchParam)
    }

    override fun getGenes(request: TestGeneRequest): Flow<TestGeneResponse> {
        return testItemRepository.getGenes(request).map { it.toResponse() }
    }

    override fun getGenesByTest(tstCd: String): Flow<TestItemGeneResponse> {
        return testItemRepository.findGenesByTestCd(tstCd)
    }

    override fun getEssentialDocsByTest(tstCd: String): Flow<TestItemEssentialDocListResponse> {
        return testItemRepository.findEssentialDocsByTstCd(tstCd)
    }

    override suspend fun getFoDetail(tstCd: String, lang: String): TestItemFoDetailResponse {
        val info = testItemRepository.findFoDetail(tstCd, lang)
            ?: throw UserDefinedException("TST_ITEM_NOT_FOUND", "검사종목을 찾을 수 없습니다: $tstCd")
        return TestItemFoDetailResponse(
            tstCd = info.tstCd,
            tstNm = info.tstNm,
            tstMethodCd = info.tstMethodCd,
            tstDayweek = info.tstDayweek,
            tstTatday = info.tstTatday,
            insuCd = info.insuCd,
            insuCateNo = info.insuCateNo,
            clncSgnf = info.clncSgnf,
            takeQnty = info.takeQnty,
            strgMethod = info.strgMethod,
            spcmStbl = info.spcmStbl,
            caution = info.caution,
            cntnFileId = info.cntnFileId,
            cntnNm = info.cntnNm
        )
    }

    private fun TestItem.toResponse() = TestItemResponse(
        tstCd = this.tstCd,
        tstLargeCateCd = this.tstLargeCateCd,
        tstMediumCateCd = this.tstMediumCateCd,
        startDt = this.startDt,
        endDt = this.endDt,
        useYn = this.useYn,
        reqPossYn = this.reqPossYn,
        webKorYn = this.webKorYn,
        webEngYn = this.webEngYn,
        tstNm = this.tstNm,
        tstAbbrNm = this.tstAbbrNm,
        tstEngNm = this.tstEngNm,
        tstEngAbbrNm = this.tstEngAbbrNm,
        tstIntNm = this.tstIntNm,
        rstTypeShortYn = this.rstTypeShortYn,
        rstTypeLongYn = this.rstTypeLongYn,
        rstTypeFileYn = this.rstTypeFileYn,
        rstTypeUrlYn = this.rstTypeUrlYn,
        diseaseCd = this.diseaseCd,
        tstMethodCd = this.tstMethodCd,
        refVal = this.refVal,
        engRefVal = this.engRefVal,
        clncSgnf = this.clncSgnf,
        engClncSgnf = this.engClncSgnf,
        tstDesc = this.tstDesc,
        tstEngDesc = this.tstEngDesc,
        tstDayweek = this.tstDayweek,
        tstTatday = this.tstTatday,
        insuApplyCd = this.insuApplyCd,
        insuCd = this.insuCd,
        insuCateNo = this.insuCateNo,
        creator = this.creator,
        createDtime = this.createDtime,
        updater = this.updater,
        updateDtime = this.updateDtime
    )

    private fun StandardCharge.toResponse() = StandardChargeResponse(
        stndChargeId = this.stndChargeId!!,
        tstCd = this.tstCd,
        applyStartDt = this.applyStartDt,
        applyEndDt = this.applyEndDt,
        insuCd = this.insuCd,
        insuCateNo = this.insuCateNo,
        relatValuePoint = this.relatValuePoint,
        insurePrice = this.insurePrice,
        qladCharge = this.qladCharge,
        stndPrice = this.stndPrice,
        lowestCharge = this.lowestCharge,
        qladCd = this.qladCd,
        relatValueQladPoint = this.relatValueQladPoint,
        outputInsuCd = this.outputInsuCd,
        totalQladCharge = this.totalQladCharge,
        supval = this.supval,
        addtax = this.addtax,
        creator = this.creator,
        createDtime = this.createDtime
    )

    private fun TestGene.toResponse() = TestGeneResponse(
        geneCd = this.geneCd,
        geneNm = this.geneNm ?: "",
        sortOrder = this.sortOrder ?: 0,
        creator = this.creator,
        createDtime = this.createDtime,
        updater = this.updater,
        updateDtime = this.updateDtime
    )
}
