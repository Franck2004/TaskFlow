package com.taskflow.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.LocalDateTime

@Composable
internal fun DashboardScreen(
    tasks: List<TaskItem>, name: String, hasUnread: Boolean, padding: PaddingValues,
    onAll: () -> Unit, onAdd: () -> Unit, onTask: (TaskItem) -> Unit, onNotifications: () -> Unit, onToggle: (TaskItem) -> Unit
) {
    val now = LocalDateTime.now()
    val today = now.toLocalDate()
    val total = tasks.size
    val done = tasks.count { it.isDone }
    val active = tasks.count { it.status == "En cours" }
    val urgent = tasks.count { it.priority == "Urgente" && !it.isDone }
    val todayCount = tasks.count { it.dueDate() == today }
    val percent = if (total == 0) 0 else done * 100 / total
    val open = tasks.filter { !it.isDone && it.dueDateTime() != null }
    val upcoming = open.filter { !it.dueDateTime()!!.isBefore(now) }.minByOrNull { it.dueDateTime()!! }
        ?: open.minByOrNull { it.dueDateTime()!! }
    val first = name.trim().substringBefore(' ')

    LazyColumn(
        Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconTile(Icons.Outlined.TaskAlt, Color.White, Royal, size = 48, radius = 15, iconSize = 28)
                Text("TaskFlow", Modifier.weight(1f).padding(start = 14.dp), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Night)
                Box {
                    SquareButton(Icons.Outlined.Notifications, onClick = onNotifications)
                    if (hasUnread) Box(
                        Modifier.align(Alignment.TopEnd).padding(top = 11.dp, end = 12.dp).size(11.dp).clip(CircleShape)
                            .background(Red).border(1.5.dp, Color.White, CircleShape)
                    )
                }
            }
        }
        item {
            Column {
                Text("Bonjour $first 👋", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Night)
                Text("${today.longFr()} · $todayCount tâche${if (todayCount > 1) "s" else ""} aujourd’hui", Modifier.padding(top = 4.dp), color = Muted, fontSize = 16.sp)
            }
        }
        item {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Night).padding(22.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Progression de la semaine", color = Color(0xFFB9C7F5), fontSize = 14.sp)
                        Text(
                            "$done tâche${if (done > 1) "s" else ""} sur $total terminée${if (done > 1) "s" else ""}",
                            Modifier.padding(top = 6.dp), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 30.sp
                        )
                        Box(Modifier.padding(top = 14.dp, bottom = 10.dp).fillMaxWidth().height(8.dp).clip(CircleShape).background(Color(0xFF2C3B73))) {
                            Box(Modifier.fillMaxWidth((percent / 100f).coerceIn(0f, 1f)).fillMaxHeight().clip(CircleShape).background(Color(0xFF6F96FF)))
                        }
                        Text("$percent\u00A0% de l’objectif", color = Color(0xFFB9C7F5), fontSize = 14.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    ProgressIllustration()
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("$done", "Terminées", Icons.Outlined.Check, Green, GreenBg, Modifier.weight(1f))
                StatTile("$active", "En cours", Icons.Outlined.Schedule, Royal, BlueBg, Modifier.weight(1f))
                StatTile("$urgent", "Urgentes", Icons.Outlined.PriorityHigh, Red, RedBg, Modifier.weight(1f))
            }
        }
        if (upcoming != null) item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle("Prochaine échéance")
                WhiteCard(Modifier.fillMaxWidth(), onClick = { onTask(upcoming) }) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        val urgentTask = upcoming.priority == "Urgente"
                        IconTile(Icons.Outlined.Flag, if (urgentTask) Red else Royal, if (urgentTask) RedBg else BlueBg, size = 58, radius = 18, iconSize = 28)
                        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                            Text(upcoming.title, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Night, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Schedule, null, tint = Muted, modifier = Modifier.size(17.dp))
                                Text(" ${dueLabel(upcoming)}", color = Muted, fontSize = 15.sp)
                            }
                        }
                        Pill(remainingLabel(upcoming), if (urgentTask) RedBg else BlueBg, if (urgentTask) RedText else BlueText)
                    }
                }
            }
        }
        item { SectionTitle("Tâches récentes", "Voir tout", onAll) }
        if (tasks.isEmpty()) item { EmptyResults(onAdd, "Aucune tâche", "Créez votre première tâche.") }
        items(tasks.take(3), key = { it.id }) { t ->
            WhiteCard(Modifier.fillMaxWidth(), radius = 20, onClick = { onTask(t) }) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    TaskCheck(t, 34) { onToggle(t) }
                    Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                        Text(t.title, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Night, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(t.category, color = Muted, fontSize = 14.sp)
                    }
                    StatusPill(t.status)
                }
            }
        }
    }
}

@Composable
private fun StatTile(value: String, label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color, bg: Color, modifier: Modifier) {
    WhiteCard(modifier, radius = 20) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(value, Modifier.weight(1f), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Night)
                IconTile(icon, tint, bg, size = 36, radius = 11, iconSize = 18)
            }
            Text(label, Modifier.padding(top = 4.dp), color = Muted, fontSize = 14.sp)
        }
    }
}

@Composable
private fun ProgressIllustration() {
    Box(Modifier.size(width = 122.dp, height = 112.dp)) {
        Column(Modifier.align(Alignment.TopStart).padding(top = 8.dp).size(width = 98.dp, height = 82.dp).clip(RoundedCornerShape(14.dp)).background(Color.White)) {
            Box(Modifier.fillMaxWidth().height(26.dp).background(Royal))
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(listOf(Green, GrayBg, GrayBg, GrayBg), listOf(GrayBg, Royal, GrayBg, GrayBg), listOf(GrayBg, Red, GrayBg, GrayBg)).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        row.forEach { c -> Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(c)) }
                    }
                }
            }
        }
        Box(Modifier.align(Alignment.TopStart).padding(start = 22.dp).size(width = 8.dp, height = 20.dp).clip(CircleShape).background(Color(0xFF9DB6FF)))
        Box(Modifier.align(Alignment.TopStart).padding(start = 68.dp).size(width = 8.dp, height = 20.dp).clip(CircleShape).background(Color(0xFF9DB6FF)))
        Box(
            Modifier.align(Alignment.BottomEnd).size(54.dp).clip(CircleShape).background(Color.White).border(5.dp, Royal, CircleShape),
            Alignment.Center
        ) { ClockGlyph(Modifier.size(24.dp), Night, 2.5f) }
    }
}

@Composable
private fun CountChip(label: String, count: Int, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.clip(CircleShape).background(if (selected) Royal else Color.White)
            .border(1.5.dp, if (selected) Royal else Line, CircleShape).clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = if (selected) Color.White else Night, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(Modifier.width(8.dp))
        Text(
            "$count", Modifier.clip(CircleShape).background(if (selected) Color.White.copy(alpha = 0.25f) else GrayBg).padding(horizontal = 9.dp, vertical = 2.dp),
            color = if (selected) Color.White else Muted, fontSize = 13.sp, fontWeight = FontWeight.Bold
        )
    }
}

@Composable
internal fun TaskListScreen(
    tasks: List<TaskItem>, online: Boolean, padding: PaddingValues,
    onAdd: () -> Unit, onTask: (TaskItem) -> Unit, onToggle: (TaskItem) -> Unit
) {
    var filter by rememberSaveable { mutableStateOf("Toutes") }
    var query by rememberSaveable { mutableStateOf("") }
    var prio by rememberSaveable { mutableStateOf("Toutes") }
    var menu by remember { mutableStateOf(false) }

    val doneCount = tasks.count { it.isDone }
    val activeCount = tasks.count { it.status == "En cours" }
    val visible = tasks.filter { t ->
        (filter == "Toutes" || (filter == "En cours" && t.status == "En cours") || (filter == "Terminées" && t.isDone)) &&
            (prio == "Toutes" || t.priority == prio) &&
            (query.isBlank() || t.title.contains(query.trim(), true) || t.description.contains(query.trim(), true) || t.category.contains(query.trim(), true))
    }
    val today = LocalDate.now()
    val weekStart = today.minusDays(today.dayOfWeek.value - 1L)
    val weekEnd = weekStart.plusDays(6)
    fun groupOf(t: TaskItem): String {
        val d = t.dueDate() ?: return "PLUS TARD"
        return when {
            d == today -> "AUJOURD’HUI"
            d.isBefore(weekStart) -> "PLUS TÔT"
            d.isAfter(weekEnd) -> "PLUS TARD"
            else -> "CETTE SEMAINE"
        }
    }
    val order = listOf("AUJOURD’HUI", "CETTE SEMAINE", "PLUS TARD", "PLUS TÔT")
    val sorted = visible.sortedWith(compareBy({ it.date }, { it.time }))
    val groups = order.map { it to sorted.filter { t -> groupOf(t) == it } }.filter { it.second.isNotEmpty() }

    Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Mes tâches", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Night)
                Text("${tasks.size} tâche${if (tasks.size > 1) "s" else ""} · $doneCount terminée${if (doneCount > 1) "s" else ""}", color = Muted, fontSize = 16.sp)
            }
            Box {
                SquareButton(Icons.Outlined.Tune, tint = if (prio == "Toutes") Night else Royal) { menu = true }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    listOf("Toutes", "Urgente", "Normale", "Faible").forEach { p ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (p == "Toutes") "Toutes les priorités" else "Priorité $p",
                                    fontWeight = if (prio == p) FontWeight.Bold else FontWeight.Normal, color = if (prio == p) Royal else Night
                                )
                            },
                            onClick = { prio = p; menu = false }
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        TfField(query, { query = it }, "Rechercher une tâche…", leading = Icons.Outlined.Search)
        Spacer(Modifier.height(14.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CountChip("Toutes", tasks.size, filter == "Toutes") { filter = "Toutes" }
            CountChip("En cours", activeCount, filter == "En cours") { filter = "En cours" }
            CountChip("Terminées", doneCount, filter == "Terminées") { filter = "Terminées" }
        }
        if (!online) { Spacer(Modifier.height(14.dp)); OfflineBanner() }
        if (visible.isEmpty()) {
            EmptyResults(onAdd)
        } else {
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                groups.forEach { (label, list) ->
                    item(key = "h$label") {
                        Text(label, Modifier.padding(top = 4.dp), color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                    items(list, key = { it.id }) { t -> TaskCard(t, { onTask(t) }, { onToggle(t) }) }
                }
            }
        }
    }
}

@Composable
private fun TaskCard(t: TaskItem, onClick: () -> Unit, onToggle: () -> Unit) {
    WhiteCard(Modifier.fillMaxWidth(), radius = 20, onClick = onClick) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            TaskCheck(t, 36) { onToggle() }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        t.title, Modifier.weight(1f), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp,
                        color = if (t.isDone) Muted else Night, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        textDecoration = if (t.isDone) TextDecoration.LineThrough else TextDecoration.None
                    )
                    if (t.status == "En attente") {
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.size(9.dp).clip(CircleShape).background(Amber))
                        Text(" En attente", color = AmberText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MetaItem(Icons.Outlined.CalendarMonth, t.dueDate()?.shortFr() ?: t.date)
                    Spacer(Modifier.width(14.dp))
                    MetaItem(Icons.Outlined.Schedule, t.time)
                    Spacer(Modifier.weight(1f))
                    if (t.isDone) Pill("Terminée", GreenBg, GreenText) else PriorityPill(t.priority)
                }
            }
        }
    }
}
