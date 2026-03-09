package com.idrsys.ailis.fotst.adapter.repository.patient

import com.idrsys.ailis.fotst.adapter.persistence.mapper.toFoPatientListInfo
import com.idrsys.ailis.fotst.application.dto.query.FoPatientListInfo
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoPatientSearchParam
import com.idrsys.ailis.fotst.application.required.repository.patient.FoPatientCustomRepository
import com.idrsys.ailis.fotst.generated.jooq.tables.RbsPatient.RBS_PATIENT
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.Condition
import org.jooq.DSLContext
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class FoPatientCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : FoPatientCustomRepository {

    override suspend fun countPatients(searchParam: FoPatientSearchParam): Long {
        val query = dslContext.selectCount()
            .from(RBS_PATIENT)
            .where(buildConditions(searchParam))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.get(0, Long::class.java) ?: 0L }
            .one()
            .awaitSingle()
    }

    override suspend fun findPatients(searchParam: FoPatientSearchParam, pageable: Pageable): List<FoPatientListInfo> {
        val query = dslContext.select()
            .from(RBS_PATIENT)
            .where(buildConditions(searchParam))
            .orderBy(RBS_PATIENT.TST_REQ_DT.desc(), RBS_PATIENT.TST_REQ_NO.desc())
            .limit(pageable.pageSize)
            .offset(pageable.offset)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.toFoPatientListInfo() }
            .all()
            .asFlow()
            .toList()
    }

    private fun buildConditions(searchParam: FoPatientSearchParam): List<Condition> {
        val conditions = mutableListOf<Condition>()
        searchParam.directAcctCd?.let { conditions.add(RBS_PATIENT.DIRECT_ACCT_CD.eq(it)) }
        searchParam.startTstReqNo?.let { conditions.add(RBS_PATIENT.TST_REQ_NO.ge(it)) }
        searchParam.endTstReqNo?.let { conditions.add(RBS_PATIENT.TST_REQ_NO.le(it)) }
        searchParam.startTstReqDt?.let { conditions.add(RBS_PATIENT.TST_REQ_DT.ge(LocalDate.parse(it))) }
        searchParam.endTstReqDt?.let { conditions.add(RBS_PATIENT.TST_REQ_DT.le(LocalDate.parse(it))) }
        searchParam.patNm?.let { conditions.add(RBS_PATIENT.PAT_NM.containsIgnoreCase(it)) }
        searchParam.tstReqStatCd?.let { conditions.add(RBS_PATIENT.TST_REQ_STAT_CD.eq(it)) }
        return conditions
    }
}
