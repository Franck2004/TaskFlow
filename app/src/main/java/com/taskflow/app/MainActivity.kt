package com.taskflow.app

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val transparent = android.graphics.Color.TRANSPARENT
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(transparent, transparent),
            navigationBarStyle = SystemBarStyle.light(transparent, transparent)
        )
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Royal, onPrimary = Color.White, secondary = Royal, background = Canvas,
                    surface = Color.White, onSurface = Night, onBackground = Night
                )
            ) {
                Surface(color = Canvas, contentColor = Night) { TaskFlowApp(applicationContext) }
            }
        }
    }
}

@Composable
private fun rememberOnline(context: Context): State<Boolean> {
    val state = remember { mutableStateOf(true) }
    DisposableEffect(context) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        fun current(): Boolean = runCatching {
            cm?.getNetworkCapabilities(cm.activeNetwork)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        }.getOrDefault(true)
        state.value = current()
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { state.value = true }
            override fun onLost(network: Network) { state.value = current() }
        }
        runCatching { cm?.registerDefaultNetworkCallback(callback) }
        onDispose { runCatching { cm?.unregisterNetworkCallback(callback) } }
    }
    return state
}

@Composable
private fun TaskFlowApp(context: Context) {
    val prefs = remember { context.getSharedPreferences("taskflow", Context.MODE_PRIVATE) }
    val tasks = remember { mutableStateListOf<TaskItem>().apply { addAll(loadTasks(prefs)) } }
    var signedIn by remember { mutableStateOf(prefs.getBoolean("signedIn", false)) }
    var userName by remember { mutableStateOf(prefs.getString("name", "Ange") ?: "Ange") }
    var email by remember { mutableStateOf(prefs.getString("email", "ange.etudiant@taskflow.app") ?: "") }
    var phone by remember { mutableStateOf(prefs.getString("phone", "+237 6 90 00 00 00") ?: "") }
    var page by remember { mutableStateOf("Accueil") }
    var authMode by remember { mutableStateOf(if (prefs.contains("accountEmail")) "Connexion" else "Inscription") }
    var editing by remember { mutableStateOf<TaskItem?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<TaskItem?>(null) }
    var confirmSignOut by remember { mutableStateOf(false) }
    var editAccount by remember { mutableStateOf(false) }
    var showPrefs by remember { mutableStateOf(false) }
    var readDay by remember { mutableStateOf(prefs.getString("readDay", "") ?: "") }
    var notificationsOn by remember { mutableStateOf(prefs.getBoolean("notificationsOn", true)) }
    var notice by remember { mutableStateOf("") }
    val online by rememberOnline(context)

    val view = LocalView.current
    SideEffect {
        (view.context as? Activity)?.window?.let { w ->
            WindowCompat.getInsetsController(w, view).isAppearanceLightStatusBars = signedIn
        }
    }

    fun persist() = saveTasks(prefs, tasks)
    fun openNew() { editing = null; showEditor = true }
    fun openTask(t: TaskItem) { editing = t; showEditor = true }
    fun toggle(t: TaskItem) {
        val i = tasks.indexOfFirst { it.id == t.id }
        if (i >= 0) { tasks[i] = t.copy(status = if (t.isDone) "En cours" else "Terminée"); persist() }
    }

    BackHandler(enabled = signedIn && !showEditor && page != "Accueil") { page = "Accueil" }

    if (!signedIn) {
        AuthScreen(mode = authMode, onMode = { authMode = it }, onSubmit = { submittedMode, name, mail, tel, password, rememberSession ->
            val savedEmail = prefs.getString("accountEmail", null)
            val hash = password.sha256()
            if (mail.isBlank() || !mail.contains("@")) notice = "Saisissez une adresse e-mail valide."
            else if (submittedMode == "Inscription" && savedEmail != null && savedEmail.equals(mail, true)) notice = "Un compte local existe déjà avec cette adresse. Connectez-vous."
            else if (submittedMode == "Connexion" && savedEmail == null) notice = "Aucun compte local n’existe encore. Choisissez Inscription pour créer votre compte."
            else if (submittedMode == "Connexion" && (!savedEmail.equals(mail, true) || prefs.getString("passwordHash", "") != hash)) notice = "Adresse e-mail ou mot de passe incorrect."
            else {
                userName = name.ifBlank { prefs.getString("accountName", null) ?: mail.substringBefore('@').replaceFirstChar { it.uppercase() } }
                email = mail
                phone = if (submittedMode == "Inscription") tel else prefs.getString("accountPhone", tel) ?: tel
                if (submittedMode == "Inscription") {
                    prefs.edit().putString("accountEmail", mail).putString("passwordHash", hash).putString("accountName", userName).putString("accountPhone", tel).apply()
                }
                prefs.edit().putString("name", userName).putString("email", email).putString("phone", phone).putBoolean("signedIn", rememberSession).apply()
                signedIn = true
            }
        }, onMessage = { notice = it })
    } else if (showEditor) {
        BackHandler { showEditor = false }
        TaskEditorScreen(
            item = editing, onClose = { showEditor = false },
            onSave = { item ->
                val i = tasks.indexOfFirst { it.id == item.id }
                if (i >= 0) tasks[i] = item else tasks.add(0, item)
                persist(); showEditor = false
            },
            onDelete = { confirmDelete = it }
        )
    } else {
        val unread = notificationsOn && readDay != LocalDate.now().toString() && todayNotificationCount(tasks) > 0
        Scaffold(
            containerColor = Canvas,
            bottomBar = { if (page != "Notifications") BottomBar(page, ::openNew) { page = it } }
        ) { padding: PaddingValues ->
            when (page) {
                "Tâches" -> TaskListScreen(tasks, online, padding, ::openNew, ::openTask, ::toggle)
                "Calendrier" -> CalendarScreen(tasks, padding, ::openNew, ::openTask)
                "Profil" -> ProfileScreen(
                    userName, email, phone, tasks.count { it.isDone }, notificationsOn,
                    { notificationsOn = it; prefs.edit().putBoolean("notificationsOn", it).apply() }, padding,
                    onEdit = { editAccount = true }, onPhoto = { notice = "Le changement de photo sera disponible prochainement." },
                    onAccount = { editAccount = true }, onPreferences = { showPrefs = true }, onSignOut = { confirmSignOut = true }
                )
                "Notifications" -> NotificationsScreen(
                    tasks, read = readDay == LocalDate.now().toString(), padding = padding, onBack = { page = "Accueil" },
                    onMarkRead = { readDay = LocalDate.now().toString(); prefs.edit().putString("readDay", readDay).apply() }
                )
                else -> DashboardScreen(
                    tasks, userName, unread, padding, onAll = { page = "Tâches" }, onAdd = ::openNew, onTask = ::openTask,
                    onNotifications = { page = "Notifications" }, onToggle = ::toggle
                )
            }
        }
    }

    confirmDelete?.let { item ->
        ConfirmDialog(
            Icons.Outlined.Delete, Red, RedBg, "Supprimer la tâche ?", "« ${item.title} » sera supprimée définitivement.",
            "Supprimer", Red,
            onConfirm = { tasks.removeAll { it.id == item.id }; persist(); confirmDelete = null; showEditor = false },
            onDismiss = { confirmDelete = null }
        )
    }
    if (confirmSignOut) {
        ConfirmDialog(
            Icons.AutoMirrored.Outlined.Logout, Red, RedBg, "Se déconnecter ?", "Vous devrez saisir à nouveau vos identifiants.",
            "Déconnexion", Red,
            onConfirm = { prefs.edit().putBoolean("signedIn", false).apply(); signedIn = false; authMode = "Connexion"; confirmSignOut = false; page = "Accueil" },
            onDismiss = { confirmSignOut = false }
        )
    }
    if (editAccount) {
        AccountEditor(userName, email, phone, onDismiss = { editAccount = false }, onSave = { n, e, p ->
            if (n.isBlank() || !e.contains("@")) notice = "Renseignez un nom et une adresse e-mail valide."
            else {
                userName = n; email = e; phone = p
                prefs.edit().putString("name", n).putString("email", e).putString("phone", p)
                    .putString("accountName", n).putString("accountEmail", e).putString("accountPhone", p).apply()
                editAccount = false
            }
        })
    }
    if (showPrefs) PreferencesDialog { showPrefs = false }
    if (notice.isNotBlank()) {
        ConfirmDialog(Icons.Outlined.Info, Royal, BlueBg, "TaskFlow", notice, "Compris", Royal, onConfirm = { notice = "" }, onDismiss = { notice = "" }, cancelLabel = null)
    }
}
