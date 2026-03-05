package com.idrsys.ailis.fotst.shared.mapper

import com.idrsys.ailis.fotst.application.dto.query.TestItemGeneSimpleInfo
import com.idrsys.ailis.fotst.application.dto.response.TestItemGeneSimpleResponse
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
abstract class TestItemGeneMapper {
    abstract fun toSimpleResponse(info: TestItemGeneSimpleInfo): TestItemGeneSimpleResponse
}
