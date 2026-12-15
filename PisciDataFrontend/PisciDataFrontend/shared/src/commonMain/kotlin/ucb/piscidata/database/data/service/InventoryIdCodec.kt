package ucb.piscidata.database.data.service

object InventoryIdCodec {
    const val SUPPLY_ID_OFFSET = 10_000
    const val FEEDS_ENDPOINT = "/api/feeds"
    const val SUPPLIES_ENDPOINT = "/api/supplies"

    fun isSupply(compositeId: Int): Boolean = compositeId >= SUPPLY_ID_OFFSET

    fun toSupplyBackendId(compositeId: Int): Int = compositeId - SUPPLY_ID_OFFSET

    fun itemEndpoint(compositeId: Int): String =
        if (isSupply(compositeId)) "$SUPPLIES_ENDPOINT/${toSupplyBackendId(compositeId)}"
        else "$FEEDS_ENDPOINT/$compositeId"
}

