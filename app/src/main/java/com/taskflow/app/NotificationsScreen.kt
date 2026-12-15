package com.taskflow.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.LocalTime

private data class Notif(
    val id: Long, val title: String, val subtitle: String, val tag: String,
    val tagBg: Color, val tagFg: Color, val icon: ImageVector, val tint: Color, val iconBg: Color
)

private fun buildNotifs(tasks: List<TaskItem>): Pair<List<Notif>, List<Notif>> {
    val today = LocalDate.now()
    val now = tasks.filter { it.dueDate() == today && !it.isDone }.sortedBy { it.time }.mapNotNull { t ->
        when {
            t.priority == "Urgente" -> Notif(t.id, t.title, "Échéance à ${t.time}", "Urgente", RedBg, RedText, Icons.Outlined.Flag, Red, RedBg)
            t.reminder -> {
                val at = runCatching { LocalTime.parse(t.time).minusMinutes(30).hhmm() }.getOrDefault(t.time)
                Notif(t.id, t.title, "Rappel · $at", "Rappel", BlueBg, BlueText, Icons.Outlined.Notifications, Royal, BlueBg)
            }
            else -> null
        }
    }
    val earlier = tasks.filter { it.isDone }.sortedByDescending { "${it.date} ${it.time}" }.take(5).map { t ->
        Notif(t.id, t.title, "${t.dueDate()?.shortFr() ?: t.date} · ${t.time}", "Terminée", GreenBg, GreenText, Icons.Outlined.Check, Green, GreenBg)
    }
    return now to earlier
}

internal fun todayNotificationCount(tasks: List<TaskItem>): Int = buildNotifs(tasks).first.size

@Composable
internal fun NotificationsScreen(tasks: List<TaskItem>, read: Boolean, padding: PaddingValues, onBack: () -> Unit, onMarkRead: () -> Unit) {
    val (today, earlier) = buildNotifs(tasks)
    Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
        Row(Modifier.padding(top = 12.dp, bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            SquareButton(Icons.AutoMirrored.Outlined.ArrowBack, onClick = onBack)
            Text("Notifications", Modifier.padding(start = 16.dp), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Night)
        }
        if (today.isEmpty() && earlier.isEmpty()) {
            Text("Aucune notification pour le moment.", Modifier.weight(1f).padding(20.dp), color = Muted, fontSize = 16.sp)
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                if (today.isNotEmpty()) {
                    item { Caption("AUJOURD’HUI") }
                    items(today, key = { "t${it.id}" }) { NotifCard(it, unread = !read) }
                }
                if (earlier.isNotEmpty()) {
                    item { Caption("PLUS TÔT") }
                    items(earlier, key = { "e${it.id}" }) { NotifCard(it, unread = false) }
                }
            }
        }
        OutlineButton("Tout marquer comme lu", onMarkRead, Modifier.padding(bottom = 16.dp), color = Royal, radius = 20, height = 54)
    }
}

@Composable
private fun Caption(text: String) {
    Text(text, color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun NotifCard(n: Notif, unread: Boolean) {
    Box {
        WhiteCard(Modifier.fillMaxWidth(), radius = 20) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                IconTile(n.icon, n.tint, n.iconBg, size = 52, radius = 16, iconSize = 26)
                Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                    Text(n.title, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Night, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(n.subtitle, color = Muted, fontSize = 14.sp)
                }
                Pill(n.tag, n.tagBg, n.tagFg)
            }
        }
        if (unread) Box(Modifier.align(Alignment.TopEnd).padding(10.dp).size(9.dp).clip(CircleShape).background(Royal))
    }
}
