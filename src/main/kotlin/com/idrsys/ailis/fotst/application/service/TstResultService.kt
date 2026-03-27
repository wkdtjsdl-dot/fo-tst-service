package com.idrsys.ailis.fotst.application.service

import com.idrsys.ailis.fotst.application.dto.request.tstResult.TstResultSearchParam
import com.idrsys.ailis.fotst.application.dto.response.TstResultDetailResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultListResponse
import com.idrsys.ailis.fotst.application.dto.response.TstResultMasterResponse
import com.idrsys.ailis.fotst.application.required.external.SalesServicePort
import com.idrsys.ailis.fotst.application.required.repository.tstResult.TstResultCustomRepository
import com.idrsys.ailis.fotst.application.usecase.TstResultUseCase
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
@Transactional(readOnly = true)
class TstResultService(
    private val tstResultCustomRepository: TstResultCustomRepository,
    private val salesServicePort: SalesServicePort,
) : TstResultUseCase {

    override suspend fun getResultPage(param: TstResultSearchParam, pageable: Pageable): Page<TstResultListResponse> {
        val total = tstResultCustomRepository.count(param)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        val items = tstResultCustomRepository.findList(param, pageable)
        val responses = items.map {
            TstResultListResponse(
                tstReqDt = it.tstReqDt,
                tstReqNo = it.tstReqNo,
                patNm = it.patNm,
                patBday = it.patBday,
                patGenderCd = it.patGenderCd,
                hospChartNo = it.hospChartNo,
                mediSbjtNm = it.mediSbjtNm,
                tstReqStatCd = it.tstReqStatCd,
                deliveryYn = it.deliveryYn,
            )
        }
        return PageImpl(responses, pageable, total)
    }

    override suspend fun getDetail(tstReqDt: LocalDate, tstReqNo: Long): TstResultDetailResponse {
        val detail = tstResultCustomRepository.findPatientDetail(tstReqDt, tstReqNo)
            ?: throw IllegalArgumentException("TstResult not found: tstReqDt=$tstReqDt, tstReqNo=$tstReqNo")

        val custNm = salesServicePort.getCustList(custCds = listOf(detail.custCd))
            ?.firstOrNull { it.custCd == detail.custCd }
            ?.custNm

        return TstResultDetailResponse(
            tstReqDt = detail.tstReqDt,
            tstReqNo = detail.tstReqNo,
            patNm = detail.patNm,
            patBday = detail.patBday,
            hospChartNo = detail.hospChartNo,
            mediSbjtNm = detail.mediSbjtNm,
            drNm = detail.drNm,
            custCd = detail.custCd,
            custNm = custNm,
            midReportDtime = detail.midReportDtime,
            finalReportDtime = detail.finalReportDtime,
        )
    }

    override suspend fun getMasterItems(tstReqDt: LocalDate, tstReqNo: Long): List<TstResultMasterResponse> {
        val items = tstResultCustomRepository.findMasterItems(tstReqDt, tstReqNo)
        if (items.isEmpty()) return emptyList()

        val patientDetail = tstResultCustomRepository.findPatientDetail(tstReqDt, tstReqNo)
        val custCd = patientDetail?.custCd

        val custTstCdMap: Map<String, String> = if (!custCd.isNullOrBlank()) {
            val tstCds = items.map { it.tstCd }
            salesServicePort.getCustTstCdsByInternalCodes(custCd, tstCds)
                ?.mapNotNull { r -> r.tstCd?.let { it to r.custTstCd } }
                ?.toMap()
                ?: emptyMap()
        } else {
            emptyMap()
        }

        return items.map {
            TstResultMasterResponse(
                tstCd = it.tstCd,
                tstNm = it.tstNm,
                atchGrupId = it.atchGrupId,
                custTstCd = custTstCdMap[it.tstCd],
            )
        }
    }
}
