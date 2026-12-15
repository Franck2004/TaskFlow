package com.taskflow.app

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class TaskItem(
    val id: Long, val title: String, val description: String, val date: String,
    val time: String, val priority: String, val category: String, val status: String, val reminder: Boolean
)

internal val TaskItem.isDone: Boolean get() = status == "Terminée"

private val MONTHS_SHORT = listOf("janv.", "févr.", "mars", "avr.", "mai", "juin", "juil.", "août", "sept.", "oct.", "nov.", "déc.")
private val MONTHS_LONG = listOf("janvier", "février", "mars", "avril", "mai", "juin", "juillet", "août", "septembre", "octobre", "novembre", "décembre")
private val DAYS_LONG = listOf("lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche")

internal fun LocalDate.shortFr(): String = "$dayOfMonth ${MONTHS_SHORT[monthValue - 1]}"
internal fun LocalDate.longFr(): String =
    "${DAYS_LONG[dayOfWeek.value - 1].replaceFirstChar { it.uppercase() }} $dayOfMonth ${MONTHS_LONG[monthValue - 1]}"
internal fun LocalDate.inputFr(): String = "%02d/%02d/%04d".format(dayOfMonth, monthValue, year)
internal fun LocalTime.hhmm(): String = "%02d:%02d".format(hour, minute)
internal fun monthTitleFr(year: Int, month: Int): String =
    "${MONTHS_LONG[month - 1].replaceFirstChar { it.uppercase() }} $year"

internal fun TaskItem.dueDate(): LocalDate? = runCatching { LocalDate.parse(date) }.getOrNull()
internal fun TaskItem.dueDateTime(): LocalDateTime? =
    runCatching { LocalDateTime.of(LocalDate.parse(date), LocalTime.parse(time)) }.getOrNull()

/** « Aujourd’hui · 18:00 », « Demain · 09:30 » ou « 12 déc. · 15:00 » */
internal fun dueLabel(t: TaskItem): String {
    val d = t.dueDate() ?: return t.time
    val today = LocalDate.now()
    val day = when (d) {
        today -> "Aujourd’hui"
        today.plusDays(1) -> "Demain"
        else -> d.shortFr()
    }
    return "$day · ${t.time}"
}

/** « Dans 4 h », « Dans 25 min », « En retard » */
internal fun remainingLabel(t: TaskItem): String {
    val due = t.dueDateTime() ?: return ""
    val mins = Duration.between(LocalDateTime.now(), due).toMinutes()
    return when {
        mins < 0 -> "En retard"
        mins < 60 -> "Dans $mins min"
        mins < 24 * 60 -> "Dans ${mins / 60} h"
        else -> "Dans ${mins / (24 * 60)} j"
    }
}

internal fun seedTasks(): List<TaskItem> {
    val t = LocalDate.now()
    fun task(
        id: Long, title: String, day: Long, time: String, prio: String, cat: String, status: String,
        desc: String = "", reminder: Boolean = status != "Terminée"
    ) = TaskItem(id, title, desc, t.plusDays(day).toString(), time, prio, cat, status, reminder)
    return listOf(
        task(1, "Lire le chapitre 4 Laravel", -1, "20:00", "Normale", "Études", "Terminée"),
        task(2, "Envoyer le planning au groupe", 1, "14:00", "Normale", "Travail", "En attente"),
        task(3, "Finaliser la maquette TaskFlow", 3, "17:00", "Normale", "Personnel", "En cours"),
        task(4, "Réviser les probabilités", 0, "14:00", "Normale", "Études", "En cours"),
        task(5, "Corriger le diagramme MERISE", 0, "16:30", "Urgente", "Études", "En cours"),
        task(6, "Rendu TPE Génie logiciel", 0, "18:00", "Urgente", "Études", "En cours", "Dépôt sur la plateforme du cours"),
        task(7, "Réunion projet Android", 1, "09:30", "Normale", "Travail", "En attente"),
        task(8, "Préparer l’exposé marketing", 2, "15:00", "Faible", "Études", "En cours", "Plan et diapositives"),
        task(9, "Configurer l’API Ktor", -2, "20:00", "Normale", "Travail", "Terminée"),
        task(10, "Séance de sport", 2, "07:00", "Faible", "Santé", "En cours"),
        task(11, "Rendre le TP de bases de données", -3, "12:00", "Normale", "Études", "Terminée"),
        task(12, "Rendez-vous médical", -4, "10:00", "Normale", "Santé", "Terminée")
    )
}

internal fun loadTasks(prefs: SharedPreferences): List<TaskItem> {
    val raw = prefs.getString("tasks", null) ?: return seedTasks()
    return runCatching {
        val a = JSONArray(raw)
        (0 until a.length()).map { i ->
            val o = a.getJSONObject(i)
            TaskItem(
                o.getLong("id"), o.getString("title"), o.optString("description"), o.optString("date"), o.optString("time"),
                o.optString("priority", "Normale"), o.optString("category", "Études"), o.optString("status", "En cours"),
                o.optBoolean("reminder", true)
            )
        }
    }.getOrDefault(emptyList())
}

internal fun saveTasks(prefs: SharedPreferences, items: List<TaskItem>) {
    val array = JSONArray()
    items.forEach { t ->
        array.put(
            JSONObject().put("id", t.id).put("title", t.title).put("description", t.description).put("date", t.date)
                .put("time", t.time).put("priority", t.priority).put("category", t.category)
                .put("status", t.status).put("reminder", t.reminder)
        )
    }
    prefs.edit().putString("tasks", array.toString()).apply()
}

internal fun String.sha256(): String =
    java.security.MessageDigest.getInstance("SHA-256").digest(toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 0xff) }
