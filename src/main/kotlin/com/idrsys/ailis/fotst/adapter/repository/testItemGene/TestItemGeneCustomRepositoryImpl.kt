package com.idrsys.ailis.fotst.adapter.repository.testItemGene

import com.idrsys.ailis.fotst.adapter.persistence.mapper.toTestItemGeneSimpleInfo
import com.idrsys.ailis.fotst.application.dto.query.TestItemGeneSimpleInfo
import com.idrsys.ailis.fotst.application.required.repository.testItemGene.TestItemGeneCustomRepository
import com.idrsys.ailis.fotst.generated.jooq.tables.BbsGene.BBS_GENE
import com.idrsys.ailis.fotst.generated.jooq.tables.BtsItemGene.BTS_ITEM_GENE
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class TestItemGeneCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : TestItemGeneCustomRepository {

    override fun findSimpleGenesByTestCd(tstCd: String): Flow<TestItemGeneSimpleInfo> {
        val query = dslContext
            .select(
                BTS_ITEM_GENE.TST_CD,
                BTS_ITEM_GENE.GENE_CD,
                BBS_GENE.GENE_NM,
            )
            .from(BTS_ITEM_GENE)
            .join(BBS_GENE).on(BTS_ITEM_GENE.GENE_CD.eq(BBS_GENE.GENE_CD))
            .where(BTS_ITEM_GENE.TST_CD.eq(tstCd))
            .orderBy(BBS_GENE.SORT_ORDER.asc().nullsLast(), BTS_ITEM_GENE.GENE_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTestItemGeneSimpleInfo() }
            .all()
            .asFlow()
    }
}
