package com.example.weatherdemom3eui.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint as AndroidPaint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weatherdemom3eui.data.model.HourlyPoint
import com.example.weatherdemom3eui.data.model.WeatherResponse
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject

@Composable
fun BentoGridScreen(
    weather: WeatherResponse,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val pageBg = Color(0xFFEEF3FA)
    val heroGradient = pickHeroGradient(weather.current.condition, weather.current.isDaytime)
    val peakPopNext12h = weather.hourlyMeteogram.take(12).maxOfOrNull { it.popPercent }
        ?: weather.current.precipChancePercent

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(pageBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Clickable Active NWS Advisory Banner -> Opens Direct NWS showsigwx.php Bulletin
        weather.activeAlertHeadline?.let { headline ->
            val advisoryUrl = weather.activeAlertUrl
                ?: "https://forecast.weather.gov/MapClick.php?lat=${weather.latitude}&lon=${weather.longitude}"

            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFDAD6)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable { uriHandler.openUri(advisoryUrl) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFBA1A1A)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "!",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "ACTIVE NWS ADVISORY • TAP TO READ",
                                    color = Color(0xFF93000A),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                )
                                Text(
                                    text = headline,
                                    color = Color(0xFF410002),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = Color(0xFFBA1A1A),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Bulletin ↗",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Google Weather-Style Sky Hero Card
        item {
            Card(
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(heroGradient)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val w = size.width
                        val h = size.height
                        drawCircle(
                            color = Color.White.copy(alpha = 0.10f),
                            radius = w * 0.34f,
                            center = Offset(w * 0.86f, h * 0.18f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = w * 0.24f,
                            center = Offset(w * 0.18f, h * 0.92f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.09f),
                            radius = w * 0.28f,
                            center = Offset(w * 0.46f, h * 0.98f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.07f),
                            radius = w * 0.22f,
                            center = Offset(w * 0.78f, h * 0.94f)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = weather.locationName,
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "NWS ${weather.cwa} (${weather.gridX}, ${weather.gridY})",
                                    color = Color.White.copy(alpha = 0.82f),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = weather.current.condition,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${weather.current.temperatureF.roundToInt()}°",
                                color = Color.White,
                                fontSize = 74.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            GoogleWeatherIcon(
                                condition = weather.current.condition,
                                isDaytime = weather.current.isDaytime,
                                size = 86.dp
                            )
                        }
                    }
                }
            }
        }

        // 3. Dedicated Precipitation Chance Tile
        item {
            val currentPop = weather.current.precipChancePercent
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFD6E8FF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GoogleWeatherIcon(
                                condition = if (currentPop >= 30) "Rain" else "Partly Cloudy",
                                isDaytime = true,
                                size = 32.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Precipitation Chance",
                                    color = Color(0xFF0A3966),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Next 12h peak: $peakPopNext12h%",
                                    color = Color(0xFF2D5C8A),
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Text(
                            text = "$currentPop%",
                            color = Color(0xFF062C52),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFB3D2FA))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = (currentPop / 100f).coerceIn(0.04f, 1f))
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1A6DF2))
                        )
                    }
                }
            }
        }

        // 4. Distinctly Colored 2x2 Bento Metric Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ColoredBentoTile(
                    label = "Dew Point",
                    value = "${weather.current.dewPointF}°F",
                    subtitle = dewPointComfortLabel(weather.current.dewPointF),
                    bgColor = Color(0xFFD4F5E9),
                    titleColor = Color(0xFF0B523E),
                    valueColor = Color(0xFF05382A),
                    modifier = Modifier.weight(1f)
                )
                ColoredBentoTile(
                    label = "Humidity",
                    value = "${weather.current.relativeHumidity}%",
                    subtitle = if (weather.current.relativeHumidity >= 80) "High moisture" else "Relative air",
                    bgColor = Color(0xFFD8F2FF),
                    titleColor = Color(0xFF0D4A6B),
                    valueColor = Color(0xFF063047),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ColoredBentoTile(
                    label = "Surface Wind",
                    value = "${weather.current.windSpeedMph} mph",
                    subtitle = windStrengthLabel(weather.current.windSpeedMph),
                    bgColor = Color(0xFFE6E0FF),
                    titleColor = Color(0xFF382A7C),
                    valueColor = Color(0xFF201657),
                    modifier = Modifier.weight(1f)
                )
                ColoredBentoTile(
                    label = "Wind Direction",
                    value = weather.current.windDirection,
                    subtitle = "Compass bearing",
                    bgColor = Color(0xFFFFE8CC),
                    titleColor = Color(0xFF6B4106),
                    valueColor = Color(0xFF422700),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 5. 48-Hour Forecast
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 18.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "48-Hour Forecast",
                            color = Color(0xFF1A2130),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Sky • Temp • PoP%",
                            color = Color(0xFF637085),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(weather.hourlyMeteogram) { pt ->
                            HourlyForecastCapsule(pt)
                        }
                    }
                }
            }
        }

        // 6. Native Compose RainViewer Radar Loop (Zero WebView!)
        item {
            val fullRadarUrl =
                "https://www.rainviewer.com/map.html?loc=${weather.latitude},${weather.longitude},7"

            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101929)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Live Weather Radar",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "RainViewer API • Native 4-frame loop",
                                color = Color(0xFF9DB2CE),
                                fontSize = 12.sp
                            )
                        }

                        Surface(
                            color = Color(0xFF2B7FFF),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { uriHandler.openUri(fullRadarUrl) }
                        ) {
                            Text(
                                text = "Open Radar ↗",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    NativeRainViewerRadarBox(
                        lat = weather.latitude,
                        lon = weather.longitude,
                        host = weather.rainViewerHost,
                        frames = weather.rainViewerFrames,
                        onTapOpen = { uriHandler.openUri(fullRadarUrl) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(235.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun ColoredBentoTile(
    label: String,
    value: String,
    subtitle: String,
    bgColor: Color,
    titleColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = label,
                color = titleColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                color = valueColor,
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = titleColor.copy(alpha = 0.78f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun HourlyForecastCapsule(pt: HourlyPoint) {
    val pillBg = if (pt.popPercent >= 30) Color(0xFFEAF3FF) else Color(0xFFF4F6FA)

    Column(
        modifier = Modifier
            .width(78.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(pillBg)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = pt.hourLabel,
            color = Color(0xFF4C586E),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        GoogleWeatherIcon(
            condition = if (pt.hasThunder) "Thunderstorm" else pt.shortForecast,
            isDaytime = pt.isDaytime,
            size = 32.dp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${pt.tempF.roundToInt()}°",
            color = Color(0xFF141B29),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Surface(
            color = if (pt.popPercent >= 50) Color(0xFF1A6DF2) else Color(0xFFD6E6FF),
            shape = RoundedCornerShape(50)
        ) {
            Text(
                text = "💧${pt.popPercent}%",
                color = if (pt.popPercent >= 50) Color.White else Color(0xFF0D47A1),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${pt.windSpeedMph.roundToInt()} mph",
            color = Color(0xFF647187),
            fontSize = 11.sp
        )
    }
}

/**
 * Pure Native Jetpack Compose Radar Renderer (no WebView!).
 * Stitches dark CartoDB map tiles + RainViewer API PNG radar overlays on Dispatchers.IO
 * and animates the resulting ImageBitmaps smoothly inside LazyColumn.
 */
@Composable
private fun NativeRainViewerRadarBox(
    lat: Double,
    lon: Double,
    host: String,
    frames: List<String>,
    onTapOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    var radarBitmaps by remember(lat, lon, frames) { mutableStateOf<List<ImageBitmap>>(emptyList()) }
    var currentFrameIdx by remember { mutableIntStateOf(0) }

    LaunchedEffect(lat, lon, frames) {
        radarBitmaps = buildRadarFrameBitmaps(lat, lon, host, frames)
        currentFrameIdx = 0
    }

    LaunchedEffect(radarBitmaps.size) {
        if (radarBitmaps.size > 1) {
            while (true) {
                delay(800L)
                currentFrameIdx = (currentFrameIdx + 1) % radarBitmaps.size
            }
        }
    }

    Box(
        modifier = modifier
            .background(Color(0xFF0D1526))
            .clickable(onClick = onTapOpen),
        contentAlignment = Alignment.Center
    ) {
        if (radarBitmaps.isEmpty()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(
                    color = Color(0xFF5CA4FF),
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Loading RainViewer radar tiles...",
                    color = Color(0xFF9DB2CE),
                    fontSize = 12.sp
                )
            }
        } else {
            val safeIdx = currentFrameIdx % radarBitmaps.size
            Image(
                bitmap = radarBitmaps[safeIdx],
                contentDescription = "RainViewer Animated Radar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Center GPS dot overlay
            Canvas(modifier = Modifier.size(18.dp)) {
                drawCircle(color = Color(0x552B7FFF), radius = size.minDimension / 2f)
                drawCircle(color = Color.White, radius = size.minDimension * 0.30f)
                drawCircle(color = Color(0xFF2B7FFF), radius = size.minDimension * 0.21f)
            }

            // Frame counter badge
            Surface(
                color = Color(0xD90D1526),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = "RainViewer • Frame ${safeIdx + 1}/${radarBitmaps.size} (Tap for full map)",
                    color = Color(0xFF9EC5FF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                )
            }
        }
    }
}

private suspend fun buildRadarFrameBitmaps(
    lat: Double,
    lon: Double,
    initialHost: String,
    initialFrames: List<String>
): List<ImageBitmap> = withContext(Dispatchers.IO) {
    var activeHost = initialHost
    var activeFrames = initialFrames.takeLast(4)

    // Fallback direct fetch if backend wasn't reloaded yet
    if (activeFrames.isEmpty()) {
        try {
            val conn = (URL("https://api.rainviewer.com/public/weather-maps.json")
                .openConnection() as HttpURLConnection).apply {
                setRequestProperty("User-Agent", "AtmosphereAndroid/1.0")
                connectTimeout = 5000
                readTimeout = 5000
            }
            if (conn.responseCode == 200) {
                val raw = conn.inputStream.bufferedReader().use { it.readText() }
                val root = JSONObject(raw)
                activeHost = root.optString("host", activeHost)
                val past = root.optJSONObject("radar")?.optJSONArray("past")
                if (past != null) {
                    val list = mutableListOf<String>()
                    val start = (past.length() - 4).coerceAtLeast(0)
                    for (i in start until past.length()) {
                        val p = past.optJSONObject(i)?.optString("path")
                        if (!p.isNullOrBlank()) list.add(p)
                    }
                    activeFrames = list
                }
            }
        } catch (_: Exception) {
        }
    }

    val zoom = 6
    val n = 1 shl zoom
    val safeLat = lat.coerceIn(-85.0, 85.0)
    val exactX = ((lon + 180.0) / 360.0) * n
    val latRad = Math.toRadians(safeLat)
    val exactY = (1.0 - ln(tan(latRad) + 1.0 / cos(latRad)) / PI) / 2.0 * n

    val centerTileX = floor(exactX).toInt()
    val centerTileY = floor(exactY).toInt()
    val pinX = ((1.0 + (exactX - centerTileX)) * 256.0).roundToInt()
    val pinY = ((1.0 + (exactY - centerTileY)) * 256.0).roundToInt()

    val baseCanvasBmp = Bitmap.createBitmap(768, 768, Bitmap.Config.ARGB_8888)
    val baseCanvas = AndroidCanvas(baseCanvasBmp)
    baseCanvas.drawColor(android.graphics.Color.parseColor("#0D1526"))

    val offsets = listOf(-1, 0, 1)
    coroutineScope {
        val baseJobs = offsets.flatMap { dy ->
            offsets.map { dx ->
                async {
                    val tx = ((centerTileX + dx) % n + n) % n
                    val ty = (centerTileY + dy).coerceIn(0, n - 1)
                    val bmp = fetchTileBitmap(
                        "https://services.arcgisonline.com/ArcGIS/rest/services/Canvas/World_Dark_Gray_Base/MapServer/tile/$zoom/$ty/$tx"
                    )?.copy(Bitmap.Config.ARGB_8888, true)?.also { base ->
                        fetchTileBitmap(
                            "https://services.arcgisonline.com/ArcGIS/rest/services/Canvas/World_Dark_Gray_Reference/MapServer/tile/$zoom/$ty/$tx"
                        )?.let { labels -> AndroidCanvas(base).drawBitmap(labels, 0f, 0f, null) }
                    }

                    Triple(dx, dy, bmp)
                }
            }
        }
        baseJobs.awaitAll().forEach { (dx, dy, bmp) ->
            if (bmp != null) {
                baseCanvas.drawBitmap(bmp, ((dx + 1) * 256).toFloat(), ((dy + 1) * 256).toFloat(), null)
            }
        }
    }

    val cropW = 480
    val cropH = 270
    val cropLeft = (pinX - cropW / 2).coerceIn(0, 768 - cropW)
    val cropTop = (pinY - cropH / 2).coerceIn(0, 768 - cropH)

    if (activeFrames.isEmpty()) {
        val cropped = Bitmap.createBitmap(baseCanvasBmp, cropLeft, cropTop, cropW, cropH)
        return@withContext listOf(cropped.asImageBitmap())
    }

    val overlayPaint = AndroidPaint().apply { alpha = 215 }
    val resultFrames = mutableListOf<ImageBitmap>()

    for (framePath in activeFrames) {
        val frameBmp = baseCanvasBmp.copy(Bitmap.Config.ARGB_8888, true)
        val frameCanvas = AndroidCanvas(frameBmp)

        coroutineScope {
            val radarJobs = offsets.flatMap { dy ->
                offsets.map { dx ->
                    async {
                        val tx = ((centerTileX + dx) % n + n) % n
                        val ty = (centerTileY + dy).coerceIn(0, n - 1)
                        val url = "$activeHost$framePath/256/$zoom/$tx/$ty/2/1_1.png"
                        Triple(dx, dy, fetchTileBitmap(url))
                    }
                }
            }
            radarJobs.awaitAll().forEach { (dx, dy, rBmp) ->
                if (rBmp != null) {
                    frameCanvas.drawBitmap(
                        rBmp,
                        ((dx + 1) * 256).toFloat(),
                        ((dy + 1) * 256).toFloat(),
                        overlayPaint
                    )
                }
            }
        }

        val cropped = Bitmap.createBitmap(frameBmp, cropLeft, cropTop, cropW, cropH)
        resultFrames.add(cropped.asImageBitmap())
    }

    resultFrames
}

private fun fetchTileBitmap(urlStr: String): Bitmap? {
    return try {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            setRequestProperty("User-Agent", "AtmosphereAndroid/1.0")
            connectTimeout = 5000
            readTimeout = 5000
            doInput = true
        }
        if (conn.responseCode == 200) {
            conn.inputStream.use { BitmapFactory.decodeStream(it) }
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
fun GoogleWeatherIcon(
    condition: String,
    isDaytime: Boolean,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val cond = condition.lowercase()
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        fun drawSun(cx: Float, cy: Float, r: Float) {
            val sunGold = Color(0xFFFFB300)
            val sunCore = Color(0xFFFFCA28)
            for (i in 0 until 8) {
                val angle = Math.toRadians((i * 45).toDouble())
                val start = Offset(
                    cx + (r * 1.22f) * cos(angle).toFloat(),
                    cy + (r * 1.22f) * sin(angle).toFloat()
                )
                val end = Offset(
                    cx + (r * 1.52f) * cos(angle).toFloat(),
                    cy + (r * 1.52f) * sin(angle).toFloat()
                )
                drawLine(sunGold, start, end, strokeWidth = w * 0.065f, cap = StrokeCap.Round)
            }
            drawCircle(color = sunCore, radius = r, center = Offset(cx, cy))
        }

        fun drawMoon(cx: Float, cy: Float, r: Float) {
            drawCircle(color = Color(0xFFFFE082), radius = r, center = Offset(cx, cy))
            drawCircle(
                color = Color(0xFF283593).copy(alpha = 0.35f),
                radius = r * 0.78f,
                center = Offset(cx + r * 0.38f, cy - r * 0.28f)
            )
        }

        fun drawCloud(baseY: Float, cloudColor: Color) {
            drawCircle(cloudColor, radius = w * 0.20f, center = Offset(w * 0.33f, baseY - h * 0.11f))
            drawCircle(cloudColor, radius = w * 0.25f, center = Offset(w * 0.54f, baseY - h * 0.18f))
            drawCircle(cloudColor, radius = w * 0.17f, center = Offset(w * 0.72f, baseY - h * 0.09f))
            drawRoundRect(
                color = cloudColor,
                topLeft = Offset(w * 0.16f, baseY - h * 0.15f),
                size = Size(w * 0.72f, h * 0.22f),
                cornerRadius = CornerRadius(h * 0.11f, h * 0.11f)
            )
        }

        when {
            "thunder" in cond || "t-storm" in cond -> {
                drawCloud(h * 0.56f, Color(0xFF90A4AE))
                val bolt = Path().apply {
                    moveTo(w * 0.54f, h * 0.56f)
                    lineTo(w * 0.40f, h * 0.77f)
                    lineTo(w * 0.51f, h * 0.77f)
                    lineTo(w * 0.45f, h * 0.96f)
                    lineTo(w * 0.65f, h * 0.71f)
                    lineTo(w * 0.53f, h * 0.71f)
                    close()
                }
                drawPath(bolt, Color(0xFFFFC107))
            }
            "snow" in cond || "flurr" in cond -> {
                drawCloud(h * 0.58f, Color(0xFFE1F5FE))
                listOf(0.32f, 0.50f, 0.68f).forEach { x ->
                    drawCircle(Color(0xFF81D4FA), radius = w * 0.055f, center = Offset(w * x, h * 0.82f))
                }
            }
            "rain" in cond || "shower" in cond || "drizzle" in cond -> {
                drawCloud(h * 0.56f, Color(0xFFCFD8DC))
                val dropColor = Color(0xFF29B6F6)
                listOf(0.33f, 0.51f, 0.69f).forEach { x ->
                    drawLine(
                        color = dropColor,
                        start = Offset(w * x, h * 0.68f),
                        end = Offset(w * (x - 0.05f), h * 0.87f),
                        strokeWidth = w * 0.075f,
                        cap = StrokeCap.Round
                    )
                }
            }
            "fog" in cond || "mist" in cond || "haze" in cond -> {
                drawCloud(h * 0.52f, Color(0xFFCFD8DC))
                drawLine(Color(0xFFB0BEC5), Offset(w * 0.20f, h * 0.73f), Offset(w * 0.80f, h * 0.73f), w * 0.065f, StrokeCap.Round)
                drawLine(Color(0xFFB0BEC5), Offset(w * 0.28f, h * 0.86f), Offset(w * 0.72f, h * 0.86f), w * 0.065f, StrokeCap.Round)
            }
            "partly" in cond || "mostly clear" in cond || "mostly sunny" in cond -> {
                if (isDaytime) drawSun(w * 0.34f, h * 0.36f, w * 0.18f) else drawMoon(w * 0.34f, h * 0.34f, w * 0.18f)
                drawCloud(h * 0.70f, Color(0xFFF5F9FF))
            }
            "cloud" in cond || "overcast" in cond -> {
                drawCloud(h * 0.66f, Color(0xFFE3ECF7))
            }
            else -> {
                if (isDaytime) drawSun(w * 0.50f, h * 0.50f, w * 0.26f) else drawMoon(w * 0.50f, h * 0.50f, w * 0.26f)
            }
        }
    }
}

private fun pickHeroGradient(condition: String, isDaytime: Boolean): Brush {
    val c = condition.lowercase()
    return when {
        "thunder" in c -> Brush.linearGradient(listOf(Color(0xFF283048), Color(0xFF4B6CB7)))
        "rain" in c || "shower" in c || "drizzle" in c -> Brush.linearGradient(listOf(Color(0xFF1F4E79), Color(0xFF3A7BD5)))
        !isDaytime -> Brush.linearGradient(listOf(Color(0xFF141E30), Color(0xFF243B55)))
        "cloud" in c || "overcast" in c -> Brush.linearGradient(listOf(Color(0xFF396AFC), Color(0xFF2948FF)))
        else -> Brush.linearGradient(listOf(Color(0xFF1A73E8), Color(0xFF4FC3F7)))
    }
}

private fun dewPointComfortLabel(dewF: Double): String = when {
    dewF < 50 -> "Crisp & dry"
    dewF < 60 -> "Comfortable"
    dewF < 65 -> "Slightly humid"
    else -> "Muggy"
}

private fun windStrengthLabel(mph: Double): String = when {
    mph < 1.0 -> "Calm air"
    mph < 8.0 -> "Light breeze"
    mph < 18.0 -> "Moderate breeze"
    else -> "Breezy / windy"
}
