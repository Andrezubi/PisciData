package ucb.piscidata.data.remote

/**
 * Optional LAN address for a physical Android device. Leave it empty to rely
 * on the custom server URL from the login screen or on the emulator loopback.
 *
 * Example: "http://192.168.1.50:5007/"
 */
private const val ANDROID_PHYSICAL_DEVICE_URL: String = ""

/**
 * The Android emulator shares the host loopback when the backend is reachable
 * through `adb reverse` (the workflow used by this project). The HTTPS port is
 * kept as a secondary local fallback for the existing development setup.
 */
actual fun platformLocalBackendUrls(): List<String> = buildList {
    if (ANDROID_PHYSICAL_DEVICE_URL.isNotBlank()) {
        add(ANDROID_PHYSICAL_DEVICE_URL)
    }
    add("http://127.0.0.1:5007/")
    add("https://127.0.0.1:7190/")
}
