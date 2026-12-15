package com.taskflow.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth

private fun dotColor(list: List<TaskItem>): Color? = when {
    list.isEmpty() -> null
    list.any { it.priority == "Urgente" && !it.isDone } -> Red
    list.any { it.status == "En attente" } -> Amber
    list.any { !it.isDone } -> Royal
    else -> Green
}

@Composable
internal fun CalendarScreen(tasks: List<TaskItem>, padding: PaddingValues, onAdd: () -> Unit, onTask: (TaskItem) -> Unit) {
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selected by remember { mutableStateOf(LocalDate.now()) }
    val today = LocalDate.now()
    val byDate = remember(tasks) { tasks.groupBy { it.date } }
    val first = month.atDay(1)
    val offset = first.dayOfWeek.value - 1 // semaine commençant le lundi (L M M J V S D)
    val rows = (offset + month.lengthOfMonth() + 6) / 7

    Column(
        Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(0.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Mon calendrier", Modifier.weight(1f), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Night)
            Text(
                "Aujourd’hui",
                Modifier.clip(CircleShape).background(Color.White).border(1.5.dp, Line, CircleShape)
                    .clickable { month = YearMonth.now(); selected = LocalDate.now() }.padding(horizontal = 18.dp, vertical = 12.dp),
                color = Royal, fontWeight = FontWeight.Bold, fontSize = 16.sp
            )
        }
        WhiteCard(Modifier.fillMaxWidth(), radius = 28) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NavTile(Icons.Outlined.ChevronLeft) { month = month.minusMonths(1) }
                    Text(monthTitleFr(month.year, month.monthValue), Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Night)
                    NavTile(Icons.Outlined.ChevronRight) { month = month.plusMonths(1) }
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth()) {
                    listOf("L", "M", "M", "J", "V", "S", "D").forEach {
                        Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, color = Muted, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
                Spacer(Modifier.height(6.dp))
                repeat(rows) { r ->
                    Row(Modifier.fillMaxWidth()) {
                        repeat(7) { c ->
                            val date = first.plusDays((r * 7 + c - offset).toLong())
                            val inMonth = YearMonth.from(date) == month
                            val dot = if (inMonth) dotColor(byDate[date.toString()].orEmpty()) else null
                            DayCell(date, inMonth, date == selected, date == today, dot, Modifier.weight(1f)) {
                                selected = date
                                if (!inMonth) month = YearMonth.from(date)
                            }
                        }
                    }
                }
            }
        }

        val todays = (byDate[selected.toString()] ?: emptyList()).sortedBy { it.time }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(selected.longFr(), Modifier.weight(1f), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Night)
            Pill("${todays.size} activité${if (todays.size > 1) "s" else ""}", BlueBg, BlueText)
        }
        if (todays.isEmpty()) EmptyResults(onAdd, "Aucune activité", "Rien de prévu ce jour-là.")
        todays.forEach { t -> ActivityRow(t) { onTask(t) } }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun NavTile(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(Color(0xFFF0F4FF)).clickable(onClick = onClick), Alignment.Center) {
        Icon(icon, null, tint = Night)
    }
}

@Composable
private fun DayCell(date: LocalDate, inMonth: Boolean, isSelected: Boolean, isToday: Boolean, dot: Color?, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.height(56.dp).clickable(onClick = onClick), Arrangement.Center, Alignment.CenterHorizontally) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(if (isSelected) Royal else Color.Transparent),
            Alignment.Center
        ) {
            Text(
                "${date.dayOfMonth}", fontSize = 17.sp,
                fontWeight = if (isSelected || isToday) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = when { isSelected -> Color.White; !inMonth -> Muted.copy(alpha = 0.5f); isToday -> Royal; else -> Night }
            )
        }
        Box(Modifier.padding(top = 2.dp).size(5.dp).clip(CircleShape).background(if (dot != null && !isSelected) dot else Color.Transparent))
    }
}

@Composable
private fun ActivityRow(t: TaskItem, onClick: () -> Unit) {
    val (icon, tint, bg) = when {
        t.priority == "Urgente" && !t.isDone -> Triple(Icons.Outlined.Flag, Red, RedBg)
        t.category == "Travail" -> Triple(Icons.Outlined.Group, Color(0xFFD97706), AmberBg)
        t.category == "Santé" -> Triple(Icons.Outlined.Favorite, Green, GreenBg)
        t.category == "Personnel" -> Triple(Icons.Outlined.Person, Color(0xFF7C3AED), Color(0xFFEFE7FF))
        else -> Triple(Icons.Outlined.Book, Royal, BlueBg)
    }
    val (tag, tagBg, tagFg) = when {
        t.isDone -> Triple("Fait", GreenBg, GreenText)
        t.priority == "Urgente" -> Triple("Urgente", RedBg, RedText)
        t.status == "En attente" -> Triple("En attente", AmberBg, AmberText)
        else -> Triple("En cours", BlueBg, BlueText)
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.width(66.dp)) {
            Text(t.time, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Night)
            Text("Limite", color = Muted, fontSize = 14.sp)
        }
        WhiteCard(Modifier.weight(1f), radius = 20, onClick = onClick) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                IconTile(icon, tint, bg, size = 52, radius = 16, iconSize = 26)
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(t.title, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Night, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        if (t.description.isBlank()) t.category else "${t.category} · ${t.description}",
                        color = Muted, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
                Pill(tag, tagBg, tagFg)
            }
        }
    }
}
