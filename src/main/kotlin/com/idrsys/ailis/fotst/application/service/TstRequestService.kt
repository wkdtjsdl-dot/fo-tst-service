package com.idrsys.ailis.fotst.application.service

import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoPatientSearchParam
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.fotst.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.fotst.application.dto.response.external.FoPatientListResponse
import com.idrsys.ailis.fotst.application.required.external.ReqServicePort
import com.idrsys.ailis.fotst.application.required.external.SalesServicePort
import com.idrsys.ailis.fotst.application.required.repository.patient.FoPatientCustomRepository
import com.idrsys.ailis.fotst.application.usecase.TstRequestUseCase
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service

@Service
class TstRequestService(
    private val reqServicePort: ReqServicePort,
    private val foPatientCustomRepository: FoPatientCustomRepository,
    private val salesServicePort: SalesServicePort
) : TstRequestUseCase {

    override suspend fun saveTstRequest(command: TstRequestSaveCommand, creator: String): TstRequestSaveResponse {
        return reqServicePort.saveTstRequest(command, creator)
    }

    override suspend fun getPatientPage(searchParam: FoPatientSearchParam, pageable: Pageable): Page<FoPatientListResponse> {
        val total = foPatientCustomRepository.countPatients(searchParam)
        val patients = foPatientCustomRepository.findPatients(searchParam, pageable)

        val custCds = patients.flatMap { listOf(it.custCd, it.directAcctCd) }.distinct()
        val custMap = if (custCds.isNotEmpty()) {
            salesServicePort.getCustList(custCds = custCds)?.associateBy { it.custCd } ?: emptyMap()
        } else {
            emptyMap()
        }

        val responses = patients.map { info ->
            val custInfo = custMap[info.custCd]
            val directAcctInfo = custMap[info.directAcctCd]
            FoPatientListResponse(
                patientId = info.patientId,
                tstReqDt = info.tstReqDt,
                tstReqNo = info.tstReqNo,
                patBday = info.patBday,
                patNm = info.patNm,
                hospChartNo = info.hospChartNo,
                tstReqStatCd = info.tstReqStatCd,
                directAcctCd = info.directAcctCd,
                directAcctNm = directAcctInfo?.custNm,
                custCd = info.custCd,
                custNm = custInfo?.custNm,
                patAge = info.patAge,
                patGenderCd = info.patGenderCd,
                bzoffiCd = custInfo?.bzoffiCd,
                bzoffiNm = null,
            )
        }

        return PageImpl(responses, pageable, total)
    }
}
