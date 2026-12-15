package ucb.piscidata.database.data.service

/**
 * Codifica y resuelve IDs compuestos de inventario (alimentos vs suministros) sin magic numbers.
 */
object InventoryIdCodec {
    const val SUPPLY_ID_OFFSET = 10_000
    const val DEFAULT_PROTEIN_PERCENTAGE = 40.0
    const val DEFAULT_PELLET_SIZE_MM = 2.0
    const val FEEDS_ENDPOINT = "/api/feeds"
    const val SUPPLIES_ENDPOINT = "/api/supplies"

    fun isSupply(compositeId: Int): Boolean = compositeId >= SUPPLY_ID_OFFSET

    fun isFeed(compositeId: Int): Boolean = compositeId < SUPPLY_ID_OFFSET

    fun toSupplyBackendId(compositeId: Int): Int = compositeId - SUPPLY_ID_OFFSET

    fun stockEndpoint(compositeId: Int): String =
        if (isSupply(compositeId)) "$SUPPLIES_ENDPOINT/${toSupplyBackendId(compositeId)}/stock"
        else "$FEEDS_ENDPOINT/$compositeId/stock"

    fun feedEndpoint(feedId: Int): String = "$FEEDS_ENDPOINT/$feedId"

    fun supplyEndpoint(supplyBackendId: Int): String = "$SUPPLIES_ENDPOINT/$supplyBackendId"
}

