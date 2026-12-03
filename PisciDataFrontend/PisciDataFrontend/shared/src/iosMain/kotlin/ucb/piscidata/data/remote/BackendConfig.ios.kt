package ucb.piscidata.data.remote

/**
 * Optional LAN address for a physical iPhone/iPad. The iOS simulator shares
 * the Mac loopback, so 127.0.0.1 works there without extra configuration.
 *
 * Example: "http://192.168.1.50:5007/"
 */
private const val IOS_PHYSICAL_DEVICE_URL: String = ""

actual fun platformLocalBackendUrls(): List<String> = buildList {
    if (IOS_PHYSICAL_DEVICE_URL.isNotBlank()) {
        add(IOS_PHYSICAL_DEVICE_URL)
    }
    add("http://127.0.0.1:5007/")
    add("https://127.0.0.1:7190/")
}
