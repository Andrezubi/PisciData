package ucb.piscidata.farm.data.mapper

import ucb.piscidata.farm.data.dto.FarmDto
import ucb.piscidata.farm.domain.model.Farm

fun FarmDto.toModel(): Farm = Farm(
    id = id,
    name = name,
    description = description,
    address = address,
    latitude = latitude,
    longitude = longitude
)
