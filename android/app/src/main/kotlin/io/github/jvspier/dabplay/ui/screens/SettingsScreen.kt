package io.github.jvspier.dabplay.ui.screens

import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.adamglin.phosphoricons.fill.Trash
import com.adamglin.phosphoricons.fill.CornersOut
import com.adamglin.phosphoricons.fill.Lifebuoy
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import io.github.jvspier.dabplay.ui.theme.dabColors
import io.github.jvspier.dabplay.ui.theme.LocalNight
import io.github.jvspier.dabplay.data.BackgroundStyle
import com.adamglin.phosphoricons.fill.Palette
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.activity.compose.BackHandler
import io.github.jvspier.dabplay.data.StationStore
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adamglin.PhosphorIcons
import com.adamglin.phosphoricons.Fill
import com.adamglin.phosphoricons.fill.ArrowLeft
import com.adamglin.phosphoricons.fill.ArrowsClockwise
import com.adamglin.phosphoricons.fill.CaretDown
import com.adamglin.phosphoricons.fill.Car
import com.adamglin.phosphoricons.fill.CaretRight
import com.adamglin.phosphoricons.fill.CaretUp
import com.adamglin.phosphoricons.fill.Clock
import com.adamglin.phosphoricons.fill.CircleHalf
import com.adamglin.phosphoricons.fill.DownloadSimple
import com.adamglin.phosphoricons.fill.ImageSquare
import com.adamglin.phosphoricons.fill.Heart
import com.adamglin.phosphoricons.fill.Layout
import com.adamglin.phosphoricons.fill.Moon
import com.adamglin.phosphoricons.fill.Rows
import com.adamglin.phosphoricons.fill.Sidebar
import com.adamglin.phosphoricons.fill.SignIn
import com.adamglin.phosphoricons.fill.SteeringWheel
import com.adamglin.phosphoricons.fill.Sun
import com.adamglin.phosphoricons.fill.TrafficCone
import com.adamglin.phosphoricons.fill.X
import io.github.jvspier.dabplay.data.ClockFormat
import io.github.jvspier.dabplay.data.DisplayMode
import io.github.jvspier.dabplay.data.DriverSide
import io.github.jvspier.dabplay.data.LayoutVariant
import io.github.jvspier.dabplay.data.Settings
import io.github.jvspier.dabplay.data.Snapshot
import io.github.jvspier.dabplay.logos.LogoStatus
import io.github.jvspier.dabplay.ui.EmptyHint
import io.github.jvspier.dabplay.ui.RadioActions
import io.github.jvspier.dabplay.ui.ScreenTitle
import io.github.jvspier.dabplay.ui.components.DabSwitch
import io.github.jvspier.dabplay.ui.components.IconTile
import io.github.jvspier.dabplay.ui.components.LocalLogos
import io.github.jvspier.dabplay.ui.components.Segmented
import io.github.jvspier.dabplay.ui.components.SquareButton
import io.github.jvspier.dabplay.ui.components.StationLogo
import io.github.jvspier.dabplay.ui.components.pressable
import io.github.jvspier.dabplay.ui.theme.Accent
import io.github.jvspier.dabplay.ui.theme.LocalDabColors

private val ON_AMBER = Color(0xFF2A1A00)

@Composable
fun SettingsScreen(s: Settings, db: Snapshot, a: RadioActions, compactTitle: Boolean, logoStatus: LogoStatus = LogoStatus(),
                   panelFits: Boolean = true) {
    var editing by rememberSaveable { mutableStateOf(false) }
    AnimatedContent(editing, transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) }, label = "settings") { edit ->
        if (edit) EditFavourites(db, a, compactTitle) { editing = false }
        else SettingsList(s, db, a, compactTitle, logoStatus, panelFits) { editing = true }
    }
}

@Composable
private fun SettingsList(s: Settings, db: Snapshot, a: RadioActions, compact: Boolean, logoStatus: LogoStatus, panelFits: Boolean,
                         onEditFavourites: () -> Unit) {
    val tile = if (compact) 44.dp else 64.dp
    val segW = if (compact) 104.dp else 120.dp
    Column(Modifier.fillMaxSize()) {
        ScreenTitle("Settings", compact)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Section("Look", first = true)
            SettingRow(PhosphorIcons.Fill.CircleHalf, Accent.amber, tile, "Display", "Day, night, or follow the system") {
                Segmented(listOf(DisplayMode.DAY to "Day", DisplayMode.AUTO to "Auto", DisplayMode.NIGHT to "Night"), s.display, Accent.amber, ON_AMBER,
                    { v -> a.updateSettings { it.copy(display = v) } }, optionWidth = segW,
                    icons = mapOf(DisplayMode.DAY to PhosphorIcons.Fill.Sun, DisplayMode.AUTO to PhosphorIcons.Fill.CircleHalf, DisplayMode.NIGHT to PhosphorIcons.Fill.Moon))
            }
            val pureBlackNow = s.pureBlackAtNight && LocalNight.current
            SettingRow(PhosphorIcons.Fill.Palette, Accent.lavender, tile, "Background",
                if (pureBlackNow) "Used by day; at night Pure black is on" else "The tint behind everything, by day and by night") {
                BackgroundSwatches(s.background, compact) { v -> a.updateSettings { it.copy(background = v) } }
            }
            SettingRow(PhosphorIcons.Fill.Moon, Accent.blue, tile, "Pure black at night",
                if (s.pureBlackAtNight) "On · black behind everything when it's dark" else "Off · each background has its own night colours") {
                DabSwitch(s.pureBlackAtNight) { v -> a.updateSettings { it.copy(pureBlackAtNight = v) } }
            }
            val panelWontFit = s.layout == LayoutVariant.PANEL && !panelFits
            SettingRow(PhosphorIcons.Fill.Layout, Accent.orange, tile, "Layout",
                if (panelWontFit) "Panel needs a wider screen: this one shows the bar" else "Player bar at the bottom, or a panel at the side",
                subtitleLines = if (panelWontFit) 2 else 1) {
                Segmented(listOf(LayoutVariant.BAR to "Bar", LayoutVariant.PANEL to "Panel"), s.layout, Accent.amber, ON_AMBER,
                    { v -> a.updateSettings { it.copy(layout = v) } }, optionWidth = segW,
                    icons = mapOf(LayoutVariant.BAR to PhosphorIcons.Fill.Rows, LayoutVariant.PANEL to PhosphorIcons.Fill.Sidebar))
            }
            SettingRow(PhosphorIcons.Fill.CornersOut, Accent.orange, tile, "Full screen",
                if (s.fullScreen) "On · the head unit's bars are hidden; swipe from an edge to show them"
                else "Off · the head unit's bars stay, the app fits next to them") {
                DabSwitch(s.fullScreen) { v -> a.updateSettings { it.copy(fullScreen = v) } }
            }
            SettingRow(PhosphorIcons.Fill.SteeringWheel, Accent.lavender, tile, "Driver side", "Puts the controls nearest to you") {
                Segmented(listOf(DriverSide.LEFT to "Left", DriverSide.RIGHT to "Right"), s.driverSide, Accent.amber, ON_AMBER,
                    { v -> a.updateSettings { it.copy(driverSide = v) } }, optionWidth = segW)
            }
            SettingRow(PhosphorIcons.Fill.Clock, Accent.blue, tile, "Clock", "System follows the Android setting") {
                Segmented(listOf(ClockFormat.SYSTEM to "System", ClockFormat.H12 to "12h", ClockFormat.H24 to "24h"), s.clock, Accent.amber, ON_AMBER,
                    { v -> a.updateSettings { it.copy(clock = v) } }, optionWidth = segW)
            }
            Section("Favorites & radio")
            SettingRow(PhosphorIcons.Fill.Heart, Accent.pink, tile, "Edit favorites", "${db.favourites.size} of ${StationStore.MAX_FAVOURITES} · or long-press a tile on Home and drag it", onClick = onEditFavourites) {
                Icon(PhosphorIcons.Fill.CaretRight, null, tint = LocalDabColors.current.neutral400, modifier = Modifier.size(30.dp))
            }
            SettingRow(PhosphorIcons.Fill.Heart, Accent.pink, tile, "Manage favorites on Home", if (s.allowHomeFavouriteRemoval) "On · remove stations right from the Home screen" else "Off · use Settings to remove favorites") { DabSwitch(s.allowHomeFavouriteRemoval) { v -> a.updateSettings { it.copy(allowHomeFavouriteRemoval = v) } } }
            SettingRow(PhosphorIcons.Fill.ArrowsClockwise, Accent.orange, tile, "Follow station", "Switch to a stronger signal of the same station") {
                DabSwitch(s.followStation) { v -> a.updateSettings { it.copy(followStation = v) } }
            }
            SettingRow(PhosphorIcons.Fill.TrafficCone, Accent.amber, tile, "Traffic announcements",
                if (s.trafficAnnouncements) "On · switches to traffic news on the same multiplex" else "Off · alarm announcements still come through") {
                DabSwitch(s.trafficAnnouncements) { v -> a.updateSettings { it.copy(trafficAnnouncements = v) } }
            }
            // stations from a trip elsewhere pile up (a scan keeps a missed multiplex for three scans): start clean
            var confirmClear by remember { mutableStateOf(false) }
            val n = db.stations.size
            SettingRow(PhosphorIcons.Fill.Trash, Accent.pink, tile, "Clear station list",
                if (n == 0) "No stations stored" else "$n stations · for a fresh scan") {
                ActionButton("Clear…", n > 0) { confirmClear = true }
            }
            if (confirmClear) ClearStationsDialog(n, db.favourites.isNotEmpty(), onDismiss = { confirmClear = false }) { keep ->
                confirmClear = false; a.clearStations(keep)
            }
            Section("Starting")
            // Android 10+ only lets an app open itself at start-up with "Display over other apps" allowed
            val ctx = LocalContext.current
            var canOpenItself by remember { mutableStateOf(canDrawOverlays(ctx)) }
            LifecycleResumeEffect(Unit) { canOpenItself = canDrawOverlays(ctx); onPauseOrDispose { } }
            val needsOverlay = s.startWithCar && !canOpenItself
            SettingRow(PhosphorIcons.Fill.Car, Accent.green, tile, "Start with the car",
                when {
                    needsOverlay -> "On · tap to allow \"Display over other apps\": Android needs it for this"
                    s.startWithCar -> "On · opens DABplay+ when the car starts"
                    else -> "Off · open DABplay+ yourself, e.g. when you use CarPlay"
                },
                onClick = if (needsOverlay) ({ openOverlaySettings(ctx) }) else null) {
                DabSwitch(s.startWithCar) { v -> a.updateSettings { it.copy(startWithCar = v) } }
            }
            SettingRow(PhosphorIcons.Fill.SignIn, Accent.blue, tile, "Resume last station", "Start playing when DABplay+ opens") {
                DabSwitch(s.resumeOnStart) { v -> a.updateSettings { it.copy(resumeOnStart = v) } }
            }
            Section("Station logos")
            SettingRow(PhosphorIcons.Fill.DownloadSimple, Accent.green, tile, "Download station logos",
                when {
                    !s.downloadLogos -> "Off · stations show their initials"
                    db.stations.isEmpty() -> "Automatic when online · scan for stations first"
                    else -> "Automatic when online"
                }) {
                DabSwitch(s.downloadLogos) { v -> a.updateSettings { it.copy(downloadLogos = v) } }
            }
            if (s.downloadLogos && db.stations.isNotEmpty()) {
                // the downloads are automatic; these are for when it should try now (owner, 2026-10-18)
                val canAct = logoStatus.online && !logoStatus.running
                SettingRow(PhosphorIcons.Fill.ImageSquare, Accent.green, tile, "Station logos", logoLine(logoStatus, db), subtitleLines = 2) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ActionButton("Retry missing", canAct, a.retryLogos)
                        ActionButton("Refresh all", canAct, a.refreshLogos)
                    }
                }
            }
            Section("Help")
            val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri -> uri?.let(a.saveDiagnostics) }
            SettingRow(PhosphorIcons.Fill.Lifebuoy, Accent.blue, tile, "Diagnostics log", "For a problem report: app and dongle events, no song titles",
                subtitleLines = 2) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionButton("Save", true) { save.launch(a.diagnosticsFileName()) }
                    ActionButton("Share", true, a.shareDiagnostics)
                }
            }
            VersionLine()
        }
    }
}

/**
 * Clear station list?, with the choice to keep the favourites (the default: they come back as soon as a scan finds
 * them) or to start from nothing. Big buttons, nothing happens by a tap next to the box.
 */
@Composable
private fun ClearStationsDialog(count: Int, hasFavourites: Boolean, onDismiss: () -> Unit, onClear: (keepFavourites: Boolean) -> Unit) {
    val c = LocalDabColors.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.padding(horizontal = 24.dp).widthIn(max = 720.dp).clip(RoundedCornerShape(20.dp)).background(c.surface).padding(28.dp)) {
            Text("Clear the station list?", color = c.text, fontSize = 28.sp, fontWeight = FontWeight.Medium)
            Text("All $count stations are removed, then DABplay+ scans again, so only the stations you can receive here come back.",
                color = c.neutral400, fontSize = 19.sp, modifier = Modifier.padding(top = 12.dp))
            Row(Modifier.fillMaxWidth().padding(top = 28.dp), horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)) {
                ActionButton("Cancel", true, onDismiss)
                if (hasFavourites) ActionButton("Clear favorites too", true) { onClear(false) }
                Box(Modifier.height(64.dp).clip(RoundedCornerShape(12.dp)).background(Accent.amber).pressable({ onClear(true) })
                    .padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
                    Text(if (hasFavourites) "Clear, keep favorites" else "Clear", color = ON_AMBER, fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
                        maxLines = 1)
                }
            }
        }
    }
}

/** What the logo download did: how many have a logo, how many have none online, and progress while it looks them up. */
@Composable
private fun logoLine(st: LogoStatus, db: Snapshot): String {
    val logos = LocalLogos.current
    val total = db.stations.size
    val have = db.stations.count { it.key in logos }
    val notFound = db.stations.count { it.key !in logos && it.key in st.missed }
    val unchecked = total - have - notFound                    // no answer last time: tried again by itself
    return when {
        !st.online -> "No internet now · $have of $total have a logo"
        st.running -> "Looking up logos… ${st.checked} of ${st.todo}"
        have == total -> "All $total have a logo"
        else -> "$have of $total have a logo" + (if (notFound > 0) " · $notFound not found online" else "") +
            (if (unchecked > 0) " · $unchecked couldn't be checked" else "")
    }
}

/**
 * Settings → Background: one tile per background, drawn like the page behind everything (base and its two glows), in
 * the theme that's on now. The chosen one has an amber border and name.
 */
@Composable
private fun BackgroundSwatches(selected: BackgroundStyle, compact: Boolean, onSelect: (BackgroundStyle) -> Unit) {
    val c = LocalDabColors.current
    val night = LocalNight.current
    val side = if (compact) 52.dp else 64.dp
    val shape = RoundedCornerShape(14.dp)
    Row(horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp)) {
        for (style in BackgroundStyle.entries) {
            val on = style == selected
            val look = remember(night, style) { dabColors(night, style, pureBlackAtNight = false) }
            Column(Modifier.pressable({ onSelect(style) }), horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(Modifier.size(side).clip(shape).border(if (on) 3.dp else 2.dp, if (on) Accent.amber else c.neutral800, shape)) {
                    drawRect(look.bg)
                    drawRect(Brush.radialGradient(listOf(look.glow2, Color.Transparent), center = Offset(size.width * 0.2f, -size.height * 0.1f), radius = size.width * 0.9f))
                    drawRect(Brush.radialGradient(listOf(look.glow1, Color.Transparent), center = Offset(size.width * 0.9f, size.height * 1.15f), radius = size.width * 0.75f))
                }
                Text(style.label, color = if (on) c.az else c.neutral400, fontSize = 15.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

private val BackgroundStyle.label get() = name.lowercase().replaceFirstChar { it.uppercase() }

/** A secondary action in a settings row: a quiet button on the page colour, faded while it can't be used. */
@Composable
private fun ActionButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    val c = LocalDabColors.current
    Box(Modifier.height(64.dp).clip(RoundedCornerShape(12.dp)).background(c.bg).pressable(onClick, enabled = enabled)
        .graphicsLayer { alpha = if (enabled) 1f else 0.4f }.padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
        Text(label, color = c.text, fontSize = 20.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

/**
 * Icon, title and subtitle, the control on the right. In a narrow column (the side-panel layout on a narrow screen)
 * the control goes under the text, right-aligned, instead of squeezing the text away.
 */
@Composable
private fun SettingRow(icon: ImageVector, color: Color, tile: Dp, title: String, subtitle: String, onClick: (() -> Unit)? = null,
                       subtitleLines: Int = 1, control: @Composable () -> Unit) {
    val c = LocalDabColors.current
    BoxWithConstraints(Modifier.fillMaxWidth().heightIn(min = 96.dp).clip(RoundedCornerShape(14.dp)).background(c.surface)
        .then(if (onClick != null) Modifier.pressable(onClick) else Modifier).padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart) {
        val stacked = maxWidth < 560.dp
        val text = @Composable { m: Modifier ->
            Column(m.padding(horizontal = 18.dp)) {
                Text(title, color = c.text, fontSize = 24.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, color = c.neutral400, fontSize = 17.sp, maxLines = if (stacked) subtitleLines + 1 else subtitleLines,
                    overflow = TextOverflow.Ellipsis)
            }
        }
        if (stacked) Column(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) { IconTile(icon, color, tile); text(Modifier.weight(1f)) }
            Box(Modifier.fillMaxWidth().padding(top = 10.dp), contentAlignment = Alignment.CenterEnd) { control() }
        } else Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconTile(icon, color, tile)
            text(Modifier.weight(1f))
            control()
        }
    }
}

/** A group heading in the settings list (owner, 2026-10-26: Look first, Help last). */
@Composable
private fun Section(title: String, first: Boolean = false) {
    Text(title.uppercase(), color = LocalDabColors.current.neutral400, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.5.sp, modifier = Modifier.padding(start = 18.dp, top = if (first) 0.dp else 16.dp))
}

/** The bottom of the list: which version this is, for a problem report. */
@Composable
private fun VersionLine() {
    val ctx = LocalContext.current
    val version = remember { runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() }
    val c = LocalDabColors.current
    Column(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("DABplay+ ${version.orEmpty()}".trim(), color = c.neutral400, fontSize = 17.sp, fontWeight = FontWeight.Medium)
        Text("github.com/jvspier/dabplayplus", color = c.neutral500, fontSize = 15.sp)
    }
}

/**
 * Reorder with up/down, remove with ×. Big buttons instead of drag handles: easier with one hand in a moving car.
 * Lists every favourite, also those whose station wasn't found in the last scans (Home can't show them, but they
 * still take a place of the 24; here they can be removed).
 */
@Composable
private fun EditFavourites(db: Snapshot, a: RadioActions, compact: Boolean, onBack: () -> Unit) {
    val c = LocalDabColors.current
    val favs = db.favourites
    BackHandler(onBack = onBack)
    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SquareButton(PhosphorIcons.Fill.ArrowLeft, "Back", 64.dp, onBack)
            Spacer(Modifier.width(18.dp))
            Box(Modifier.weight(1f)) { ScreenTitle("Edit favorites", compact, extra = "${favs.size} of ${StationStore.MAX_FAVOURITES}") }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (favs.isEmpty()) EmptyHint("No favorites yet: tap a heart on the Stations tab")
            LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
                itemsIndexed(favs, key = { _, k -> k.toString() }) { i, key ->
                    val st = db.station(key)
                    Row(Modifier.animateItem().fillMaxWidth().height(88.dp).clip(RoundedCornerShape(14.dp)).background(c.surface).padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text("${i + 1}", color = c.neutral500, fontSize = 20.sp, modifier = Modifier.width(36.dp).padding(start = 6.dp))
                        StationLogo(st?.label ?: "?", key, 60.dp)
                        Column(Modifier.weight(1f).padding(horizontal = 18.dp)) {
                            Text(st?.label ?: "Unknown station", color = if (st != null) c.text else c.neutral400, fontSize = 24.sp,
                                fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (st == null) Text("Not found in the last scans", color = c.neutral500, fontSize = 17.sp, maxLines = 1)
                        }
                        val dim = c.neutral700
                        SquareButton(PhosphorIcons.Fill.CaretUp, "Move up", 64.dp, { if (i > 0) a.moveFavourite(key, favs[i - 1]) },
                            background = c.bg, tint = if (i > 0) c.neutral200 else dim)
                        Spacer(Modifier.width(10.dp))
                        SquareButton(PhosphorIcons.Fill.CaretDown, "Move down", 64.dp, { if (i < favs.lastIndex) a.moveFavourite(key, favs[i + 1]) },
                            background = c.bg, tint = if (i < favs.lastIndex) c.neutral200 else dim)
                        Spacer(Modifier.width(10.dp))
                        SquareButton(PhosphorIcons.Fill.X, "Remove", 64.dp, { a.toggleFavourite(key) },
                            background = Accent.pink.copy(alpha = 0.14f), tint = c.pinkInk)
                    }
                }
            }
        }
    }
}

private fun canDrawOverlays(ctx: Context) = Build.VERSION.SDK_INT < 23 || android.provider.Settings.canDrawOverlays(ctx)

/** The system screen for "Display over other apps", for this app (falls back to the full list). */
private fun openOverlaySettings(ctx: Context) {
    val pkg = Uri.parse("package:${ctx.packageName}")
    runCatching { ctx.startActivity(Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        .recoverCatching { ctx.startActivity(Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}
