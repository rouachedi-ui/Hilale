package com.rouachedi.hilal

import android.Manifest
import android.app.AlarmManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Notifier.ensureChannels(this)
        Scheduler.scheduleAll(this)
        HijriWidget.updateAll(this)
        if (Weather.stale(Prefs(this))) Weather.refreshAsync(this)
        setContent {
            HilalTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HilalApp()
                }
            }
        }
    }
}

private val hm: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun T(
    text: String, size: Int = 14, color: Color = Ink, weight: FontWeight = FontWeight.Normal,
    align: TextAlign = TextAlign.Start, modifier: Modifier = Modifier
) = Text(
    text, modifier, color = color, fontSize = size.sp, fontWeight = weight,
    fontFamily = FontFamily.Serif, textAlign = align, lineHeight = (size * 1.3f).sp
)

@Composable
fun Gap(h: Int) = Spacer(Modifier.height(h.dp))

@Composable
fun Panel(
    title: String,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)).background(Gold).padding(2.dp)
            .clip(RoundedCornerShape(14.dp)).background(PaperLight)
            .padding(3.dp).border(1.dp, Terracotta, RoundedCornerShape(11.dp)).padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StarIcon(18.dp, Terracotta)
            Spacer(Modifier.width(8.dp))
            T(title, 18, Green, FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            trailing?.invoke()
        }
        Gap(8)
        Box(Modifier.fillMaxWidth().height(1.dp).background(Gold.copy(alpha = 0.6f)))
        Gap(10)
        content()
    }
}

@Composable
fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        Modifier.clip(shape)
            .background(if (selected) Green else Color.Transparent)
            .border(1.dp, if (selected) Green else Gold, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) { T(label, 14, if (selected) Paper else Ink) }
}

@Composable
fun Header(h: HDate, today: LocalDate) {
    val outer = RoundedCornerShape(topStart = 120.dp, topEnd = 120.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
    val mid = RoundedCornerShape(topStart = 117.dp, topEnd = 117.dp, bottomStart = 19.dp, bottomEnd = 19.dp)
    val inner = RoundedCornerShape(topStart = 112.dp, topEnd = 112.dp, bottomStart = 15.dp, bottomEnd = 15.dp)
    Box(
        Modifier.fillMaxWidth()
            .clip(outer).background(Gold).padding(3.dp)
            .clip(mid).background(Green).zellige(Gold.copy(alpha = 0.22f), 70f).padding(5.dp)
            .border(1.dp, Paper.copy(alpha = 0.7f), inner)
            .padding(top = 44.dp, bottom = 22.dp, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            T("التقويم الهجري", 15, Gold)
            Gap(4)
            T("${h.day}", 84, Paper, FontWeight.Bold)
            T("${h.monthName} ${h.year} هـ", 26, Paper, FontWeight.Bold)
            Gap(10)
            StarIcon(14.dp, Gold)
            Gap(8)
            T("${Hijri.weekday(today)} • ${Hijri.greg(today)}", 15, Paper.copy(alpha = 0.88f))
        }
    }
}

@Composable
fun HilalApp() {
    val ctx = LocalContext.current
    val prefs = remember { Prefs(ctx) }
    var offset by remember { mutableIntStateOf(prefs.offset) }
    var city by remember { mutableIntStateOf(prefs.city) }
    var lead by remember { mutableIntStateOf(prefs.lead) }
    var hilalOn by remember { mutableStateOf(prefs.hilalOn) }
    var daysOn by remember { mutableStateOf(prefs.daysOn) }
    var tick by remember { mutableIntStateOf(0) }
    var gpsMsg by remember { mutableStateOf("") }

    fun apply() {
        Scheduler.scheduleAll(ctx)
        HijriWidget.updateAll(ctx)
        tick++
    }

    val runDetect = {
        gpsMsg = "جارٍ التحديد…"
        LocationHelper.detect(ctx) { idx ->
            if (idx != null) {
                city = idx
                gpsMsg = "أقرب مدينة: ${Cities.list[idx].name}"
                apply()
            } else gpsMsg = "تعذّر التحديد، اختر المدينة يدويًا"
        }
    }
    val locLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) runDetect() else gpsMsg = "الإذن مرفوض"
    }
    LaunchedEffect(Unit) {
        if (prefs.autoLoc &&
            ctx.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        ) runDetect()
    }

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    val today = LocalDate.now()
    val h = Hijri.of(today, offset)
    val hilal = remember(tick, offset, city, lead, hilalOn) { Scheduler.nextHilal(ctx) }
    val upcoming = remember(tick, offset) { Occasions.upcoming(today, offset, 200).take(7) }
    val white = remember(tick, offset) {
        Occasions.upcoming(today, offset, 40, true).firstOrNull { it.occ.kind == Kind.WHITE }
    }
    val am = ctx.getSystemService(AlarmManager::class.java)
    val needExact = Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()

    Box(Modifier.fillMaxSize().background(Paper).zellige(Gold.copy(alpha = 0.16f), 56f)) {
        LazyColumn(
            modifier = Modifier.statusBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Header(h, today) }

            item {
                Button(
                    onClick = {
                        val widgetManager = AppWidgetManager.getInstance(ctx)
                        val accepted = widgetManager.requestPinAppWidget(
                            ComponentName(ctx, HijriWidget::class.java),
                            null,
                            null
                        )
                        if (!accepted) {
                            Toast.makeText(
                                ctx,
                                "This launcher doesn't support adding widgets automatically.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    T("Add Widget to Home Screen", 14, Paper)
                }
            }

            // ---------- ترقّب الهلال ----------
            item {
                Panel("ترقّب الهلال", trailing = {
                    Switch(checked = hilalOn, onCheckedChange = { on ->
                        hilalOn = on; prefs.hilalOn = on; apply()
                    })
                }) {
                    if (hilalOn && hilal != null) {
                        val d = hilal.civilDay
                        T("هلال شهر ${Hijri.nextMonthName(hilal.h)}", 22, Terracotta, FontWeight.Bold)
                        Gap(4)
                        T("مساء ${Hijri.weekday(d)} ${Hijri.greg(d)}  (${hilal.h.day} ${hilal.h.monthName})", 15)
                        Gap(4)
                        T(
                            "المغرب: ${hm.format(hilal.sunset)}  •  التنبيه: ${hm.format(hilal.alarmAt)}",
                            15, Green, FontWeight.Bold
                        )
                        Gap(10)
                        T("التنبيه قبل المغرب بـ:", 13)
                        Gap(6)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 30, 45, 60).forEach { m ->
                                Chip("$m د", lead == m) { lead = m; prefs.lead = m; apply() }
                            }
                        }
                        Gap(10)
                        OutlinedButton(onClick = { Notifier.hilal(ctx, test = true) }) {
                            T("جرّب التنبيه الآن", 14, Green)
                        }
                    } else if (!hilalOn) {
                        T("التنبيه متوقف.", 15)
                    } else {
                        T("تعذّر حساب وقت الغروب.", 15)
                    }
                    if (needExact) {
                        Gap(10)
                        T("لضبط التنبيه في الدقيقة المطلوبة، اسمح للتطبيق بـ«المنبهات والتذكيرات».", 13, Terracotta)
                        Gap(6)
                        Button(onClick = {
                            ctx.startActivity(
                                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${ctx.packageName}"))
                            )
                        }) { T("فتح الإعدادات", 14, Paper) }
                    }
                }
            }

            // ---------- الأيام والمناسبات ----------
            item {
                Panel("الأيام والمناسبات", trailing = {
                    Switch(checked = daysOn, onCheckedChange = { on ->
                        daysOn = on; prefs.daysOn = on; apply()
                    })
                }) {
                    T("إشعار كل صباح (7:30) بمناسبات اليوم الهجري.", 13)
                    if (white != null) {
                        Gap(8)
                        T(
                            "الأيام البيض القادمة: ${Hijri.greg(white.date)}  (${white.h.day} ${white.h.monthName})",
                            14, Green, FontWeight.Bold
                        )
                    }
                    Gap(6)
                    upcoming.forEach { u ->
                        val n = ChronoUnit.DAYS.between(today, u.date)
                        Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.Top) {
                            Column(Modifier.width(62.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                if (n == 0L) T("اليوم", 18, Terracotta, FontWeight.Bold)
                                else {
                                    T("$n", 22, Terracotta, FontWeight.Bold)
                                    T("يوم", 12)
                                }
                            }
                            Column(Modifier.weight(1f)) {
                                T(u.occ.title, 16, Ink, FontWeight.Bold)
                                T("${u.h.day} ${u.h.monthName} • ${Hijri.greg(u.date)}", 12, Green)
                                T(u.occ.note, 13)
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Gold.copy(alpha = 0.35f)))
                    }
                }
            }

            // ---------- الإعدادات ----------
            item {
                Panel("الإعدادات") {
                    var open by remember { mutableStateOf(false) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        T("المدينة (لحساب المواقيت)", 14, modifier = Modifier.weight(1f))
                        Box {
                            OutlinedButton(onClick = { open = true }) { T(Cities.list[city].name, 14, Green) }
                            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                                Cities.list.forEachIndexed { i, c ->
                                    DropdownMenuItem(
                                        text = { T(c.name, 15) },
                                        onClick = { city = i; prefs.city = i; open = false; apply(); Weather.refreshAsync(ctx) }
                                    )
                                }
                            }
                        }
                    }
                    Gap(8)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = {
                            if (ctx.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED)
                                runDetect()
                            else locLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }) { T("📍 حدّد موقعي تلقائيًا", 14, Green) }
                        Spacer(Modifier.width(8.dp))
                        T(gpsMsg, 12, modifier = Modifier.weight(1f))
                    }
                    Gap(12)
                    T("ضبط يوم التاريخ الهجري", 14, Ink, FontWeight.Bold)
                    Gap(6)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Chip("يوم أقل", offset == -1) { offset = -1; prefs.offset = -1; apply() }
                        Chip("حسب أم القرى", offset == 0) { offset = 0; prefs.offset = 0; apply() }
                        Chip("يوم أكثر", offset == 1) { offset = 1; prefs.offset = 1; apply() }
                    }
                    Gap(6)
                    T(
                        "التطبيق يعتمد تقويم أم القرى، وقد يختلف عن إعلان الجزائر بيوم واحد حسب رؤية الهلال. عدّل هنا ليوافق إعلانكم.",
                        12
                    )
                }
            }

            item {
                T(
                    "يَسْأَلُونَكَ عَنِ الْأَهِلَّةِ ۖ قُلْ هِيَ مَوَاقِيتُ لِلنَّاسِ وَالْحَجِّ",
                    15, Green, FontWeight.Bold, TextAlign.Center, Modifier.fillMaxWidth().padding(vertical = 8.dp)
                )
            }
        }
    }
}
