package io.github.jvspier.dabplay.data

import android.content.Context
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

enum class DisplayMode { DAY, AUTO, NIGHT }
/** The tint behind everything (Settings → Background); each has a day and a night version (owner, 2026-10-19). */
enum class BackgroundStyle { DUSK, OCEAN, EMBER, AURORA }
enum class DriverSide { LEFT, RIGHT }

data class Settings(
    val display: DisplayMode = DisplayMode.AUTO,
    val driverSide: DriverSide = defaultDriverSide(),
    val resumeOnStart: Boolean = true,
    val downloadLogos: Boolean = true,
    val followStation: Boolean = true,
    /** Switch to traffic announcements on the same multiplex (off by default: owner, 2026-09-28). Alarms always. */
    val trafficAnnouncements: Boolean = false,
    /**
     * Open DABplay+ when the car starts (the dongle appearing, or the boot). Off by default (owner, 2026-10-01): many
     * drivers start with CarPlay / Android Auto, and the radio shouldn't take over the screen.
     */
    val startWithCar: Boolean = false,
    /** The tint behind everything, one choice for day and night (owner, 2026-10-19). Dusk: the design as it was. */
    val background: BackgroundStyle = BackgroundStyle.DUSK,
    /** Black behind everything while the night theme is on, whatever [background]; off by default (not for everyone). */
    val pureBlackAtNight: Boolean = false,
    /** The head unit's own bars hidden or kept, with the app fitted next to them (owner, issue #2). */
    val fullScreen: Boolean = false,
)

/** Countries that drive on the left, so the driver sits on the right and the controls belong on the right. */
private val RIGHT_HAND_DRIVE = setOf("GB", "IE", "MT", "CY", "AU", "NZ", "JP", "IN", "ZA", "HK", "SG", "MY", "TH", "ID")

fun defaultDriverSide(country: String = Locale.getDefault().country) =
    if (country.uppercase() in RIGHT_HAND_DRIVE) DriverSide.RIGHT else DriverSide.LEFT

/** App settings in SharedPreferences, exposed as a StateFlow. */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(load())
    val state: StateFlow<Settings> = _state

    fun update(f: (Settings) -> Settings) {
        _state.update(f)
        val s = _state.value
        prefs.edit().putString("display", s.display.name)
            .putString("driverSide", s.driverSide.name).putBoolean("resumeOnStart", s.resumeOnStart)
            .putBoolean("downloadLogos", s.downloadLogos).putBoolean("followStation", s.followStation)
            .putBoolean("trafficAnnouncements", s.trafficAnnouncements)
            .putBoolean("startWithCar", s.startWithCar).putString("background", s.background.name)
            .putBoolean("pureBlackAtNight", s.pureBlackAtNight).putBoolean("fullScreen", s.fullScreen)
            .putBoolean("fullScreenPreferenceInitialized", true).apply()
    }

    private fun load(): Settings {
        val d = Settings()
        fun <E : Enum<E>> e(key: String, def: E, parse: (String) -> E) = prefs.getString(key, null)?.let { runCatching { parse(it) }.getOrNull() } ?: def
        return Settings(
            display = e("display", d.display, DisplayMode::valueOf),
            driverSide = e("driverSide", d.driverSide, DriverSide::valueOf),
            resumeOnStart = prefs.getBoolean("resumeOnStart", d.resumeOnStart),
            downloadLogos = prefs.getBoolean("downloadLogos", d.downloadLogos),
            followStation = prefs.getBoolean("followStation", d.followStation),
            trafficAnnouncements = prefs.getBoolean("trafficAnnouncements", d.trafficAnnouncements),
            startWithCar = prefs.getBoolean("startWithCar", d.startWithCar),
            background = e("background", d.background, BackgroundStyle::valueOf),
            pureBlackAtNight = prefs.getBoolean("pureBlackAtNight", d.pureBlackAtNight),
            // Older builds saved the default along with any unrelated setting; migrate those installs to the new default.
            fullScreen = if (prefs.getBoolean("fullScreenPreferenceInitialized", false)) {
                prefs.getBoolean("fullScreen", d.fullScreen)
            } else {
                d.fullScreen
            },
        )
    }
}
