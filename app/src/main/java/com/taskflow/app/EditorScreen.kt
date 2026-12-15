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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun TaskEditorScreen(item: TaskItem?, onClose: () -> Unit, onSave: (TaskItem) -> Unit, onDelete: (TaskItem) -> Unit) {
    var title by remember(item) { mutableStateOf(item?.title ?: "") }
    var description by remember(item) { mutableStateOf(item?.description ?: "") }
    var date by remember(item) { mutableStateOf(item?.dueDate() ?: LocalDate.now().plusDays(1)) }
    var time by remember(item) {
        mutableStateOf(runCatching { LocalTime.parse(item?.time ?: "15:00") }.getOrDefault(LocalTime.of(15, 0)))
    }
    var priority by remember(item) { mutableStateOf(item?.priority ?: "Normale") }
    var category by remember(item) { mutableStateOf(item?.category ?: "Études") }
    var status by remember(item) { mutableStateOf(item?.status ?: "En cours") }
    var reminder by remember(item) { mutableStateOf(item?.reminder ?: true) }
    var titleError by remember { mutableStateOf(false) }
    var dueError by remember { mutableStateOf(false) }
    var pickDate by remember { mutableStateOf(false) }
    var pickTime by remember { mutableStateOf(false) }

    fun save() {
        val timeStr = time.hhmm()
        val changed = item == null || item.date != date.toString() || item.time != timeStr
        val tErr = title.isBlank()
        val dErr = changed && status != "Terminée" && LocalDateTime.of(date, time).isBefore(LocalDateTime.now())
        titleError = tErr
        dueError = dErr
        if (!tErr && !dErr) {
            onSave(TaskItem(item?.id ?: System.currentTimeMillis(), title.trim(), description.trim(), date.toString(), timeStr, priority, category, status, reminder))
        }
    }

    Column(Modifier.fillMaxSize().background(Color.White).statusBarsPadding().imePadding()) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
            Box(
                Modifier.align(Alignment.CenterStart).size(52.dp).clip(RoundedCornerShape(16.dp)).background(Tint).clickable(onClick = onClose),
                Alignment.Center
            ) { Icon(Icons.Outlined.Close, "Fermer", tint = Night) }
            Text(
                if (item == null) "Nouvelle tâche" else "Détail de la tâche", Modifier.align(Alignment.Center),
                fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Night
            )
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            FieldLabel("Nom de la tâche")
            TfField(title, { title = it; titleError = false }, "Ex. : Préparer l’exposé MERISE", isError = titleError)
            if (titleError) ErrorText("Le nom de la tâche est obligatoire.")

            FieldLabel("Description")
            TfField(description, { description = it }, "Ajoutez des détails, des liens ou des notes…", singleLine = false, minLines = 4)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    FieldLabel("Date")
                    PickerBox(Icons.Outlined.CalendarMonth, date.inputFr(), dueError) { pickDate = true }
                }
                Column(Modifier.weight(1f)) {
                    FieldLabel("Heure")
                    PickerBox(Icons.Outlined.Schedule, time.hhmm(), dueError) { pickTime = true }
                }
            }
            if (dueError) ErrorText("L’échéance est déjà passée.")

            FieldLabel("Priorité")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Faible" to Color(0xFF9AA5B8), "Normale" to Royal, "Urgente" to Red).forEach { (p, dot) ->
                    val selected = priority == p
                    val shape = RoundedCornerShape(16.dp)
                    Row(
                        Modifier.weight(1f).height(52.dp).clip(shape).background(if (selected) Tint else Color.White)
                            .border(1.5.dp, if (selected) Royal else Line, shape).clickable { priority = p },
                        Arrangement.Center, Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(dot))
                        Spacer(Modifier.width(8.dp))
                        Text(p, color = if (selected) Royal else Night, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    }
                }
            }

            if (item == null) {
                FieldLabel("Catégorie")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("Études" to Icons.Outlined.Book, "Travail" to Icons.Outlined.Work, "Personnel" to Icons.Outlined.Person, "Santé" to Icons.Outlined.Favorite).forEach { (c, icon) ->
                        OptionChip(c, category == c, if (category == c) icon else null) { category = c }
                    }
                }
            } else {
                FieldLabel("Statut")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("En cours", "En attente", "Terminée").forEach { s -> OptionChip(s, status == s, null) { status = s } }
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xFFF1F5FF)).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconTile(Icons.Outlined.Notifications, Royal, Color.White, size = 48, radius = 14, iconSize = 22)
                Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                    Text("Rappel", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Night)
                    Text("30 min avant l’échéance", color = Muted, fontSize = 14.sp)
                }
                Switch(
                    reminder, { reminder = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White, checkedTrackColor = Royal, checkedBorderColor = Color.Transparent,
                        uncheckedThumbColor = Color.White, uncheckedTrackColor = BoxBorder, uncheckedBorderColor = Color.Transparent
                    )
                )
            }

            Spacer(Modifier.height(24.dp))
            GradientButton(
                if (item == null) "Enregistrer la tâche" else "Enregistrer les modifications", onClick = { save() },
                icon = if (item == null) Icons.Outlined.Check else null, solid = true, radius = 20
            )
            Spacer(Modifier.height(12.dp))
            if (item == null) {
                OutlineButton("Annuler", onClose, radius = 20)
            } else {
                OutlineButton(
                    "Supprimer la tâche", { onDelete(item) }, color = RedText, borderColor = Color(0xFFF3C3C3),
                    bg = Color(0xFFFEF2F2), radius = 20
                )
            }
            Spacer(Modifier.navigationBarsPadding().height(20.dp))
        }
    }

    if (pickDate) {
        val state = rememberDatePickerState(initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate(); dueError = false }
                    pickDate = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { pickDate = false }) { Text("Annuler") } }
        ) { DatePicker(state = state) }
    }
    if (pickTime) {
        val state = rememberTimePickerState(initialHour = time.hour, initialMinute = time.minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { pickTime = false },
            confirmButton = { TextButton(onClick = { time = LocalTime.of(state.hour, state.minute); dueError = false; pickTime = false }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { pickTime = false }) { Text("Annuler") } },
            text = { TimePicker(state = state) }
        )
    }
}

@Composable
private fun PickerBox(icon: ImageVector, value: String, error: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier.fillMaxWidth().height(56.dp).clip(shape).background(Color.White)
            .border(1.dp, if (error) Red else Line, shape).clickable(onClick = onClick).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Royal, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Text(value, color = Night, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun OptionChip(label: String, selected: Boolean, icon: ImageVector?, onClick: () -> Unit) {
    Row(
        Modifier.clip(CircleShape).background(if (selected) Royal else Color.White)
            .border(1.5.dp, if (selected) Royal else Line, CircleShape).clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)) }
        Text(label, color = if (selected) Color.White else Night, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}
