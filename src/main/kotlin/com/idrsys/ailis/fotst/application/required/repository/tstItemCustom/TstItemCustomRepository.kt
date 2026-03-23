package com.idrsys.ailis.fotst.application.required.repository.tstItemCustom

import com.idrsys.ailis.fotst.domain.model.RbsTstItem
import java.time.LocalDate

interface TstItemCustomRepository {
    suspend fun fetchAndApplyCharges(tstItems: List<RbsTstItem>, custCd: String, tstReqDt: LocalDate)
}
