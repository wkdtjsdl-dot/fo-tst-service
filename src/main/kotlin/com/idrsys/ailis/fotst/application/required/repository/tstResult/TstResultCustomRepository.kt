package com.idrsys.ailis.fotst.application.required.repository.tstResult

import com.idrsys.ailis.fotst.application.dto.query.TstResultListInfo
import com.idrsys.ailis.fotst.application.dto.query.TstResultMasterItem
import com.idrsys.ailis.fotst.application.dto.query.TstResultPatientDetail
import com.idrsys.ailis.fotst.application.dto.request.tstResult.TstResultSearchParam
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface TstResultCustomRepository {
    suspend fun count(param: TstResultSearchParam): Long
    suspend fun findList(param: TstResultSearchParam, pageable: Pageable): List<TstResultListInfo>
    suspend fun findPatientDetail(tstReqDt: LocalDate, tstReqNo: Long): TstResultPatientDetail?
    suspend fun findMasterItems(tstReqDt: LocalDate, tstReqNo: Long): List<TstResultMasterItem>
}
