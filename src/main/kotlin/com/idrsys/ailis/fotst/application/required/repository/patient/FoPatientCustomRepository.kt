package com.idrsys.ailis.fotst.application.required.repository.patient

import com.idrsys.ailis.fotst.application.dto.query.FoPatientListInfo
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoPatientSearchParam
import org.springframework.data.domain.Pageable

interface FoPatientCustomRepository {
    suspend fun countPatients(searchParam: FoPatientSearchParam): Long
    suspend fun findPatients(searchParam: FoPatientSearchParam, pageable: Pageable): List<FoPatientListInfo>
}
