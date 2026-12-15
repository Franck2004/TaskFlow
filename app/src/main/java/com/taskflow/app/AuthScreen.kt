package com.taskflow.app

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun AuthScreen(
    mode: String, onMode: (String) -> Unit,
    onSubmit: (String, String, String, String, String, Boolean) -> Unit, onMessage: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var mail by remember { mutableStateOf("") }
    var tel by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var accepted by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }
    var showPass by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }

    fun submit() {
        when {
            mode == "Mot de passe oublié" ->
                if (mail.isBlank()) onMessage("Saisissez l’adresse e-mail associée à votre compte.")
                else onMessage("La récupération par e-mail nécessite un serveur. Vos données restent stockées localement sur cet appareil.")
            mode == "Inscription" && name.isBlank() -> onMessage("Saisissez votre nom complet.")
            mode == "Inscription" && password.length < 8 -> onMessage("Le mot de passe doit contenir au moins 8 caractères.")
            mode == "Inscription" && password != confirm -> onMessage("Les mots de passe ne correspondent pas.")
            mode == "Inscription" && !accepted -> onMessage("Veuillez accepter les conditions pour continuer.")
            mode == "Connexion" && password.isEmpty() -> onMessage("Saisissez votre mot de passe.")
            else -> onSubmit(mode, name, mail, tel, password, rememberMe)
        }
    }

    val google = { onMessage("La connexion Google sera disponible quand un service d’authentification sera configuré.") }

    Column(Modifier.fillMaxSize().background(Canvas).imePadding()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            AuthHeader(mode, onMode)
            Column(Modifier.padding(horizontal = 24.dp)) {
                Spacer(Modifier.height(10.dp))
                if (mode == "Mot de passe oublié") {
                    Text("Nous vous enverrons un lien par e-mail.", color = Muted, fontSize = 16.sp, modifier = Modifier.padding(top = 10.dp))
                }
                if (mode == "Inscription") {
                    FieldLabel("Nom complet")
                    TfField(name, { name = it }, "Votre nom complet", leading = Icons.Outlined.Person)
                }
                FieldLabel("Adresse e-mail")
                TfField(mail, { mail = it }, "exemple@email.com", leading = Icons.Outlined.Email, keyboard = KeyboardType.Email)
                if (mode == "Inscription") {
                    FieldLabel("Numéro de téléphone")
                    TfField(tel, { tel = it }, "+237 6XX XX XX XX", leading = Icons.Outlined.Phone, keyboard = KeyboardType.Phone)
                }
                if (mode != "Mot de passe oublié") {
                    FieldLabel("Mot de passe")
                    TfField(
                        password, { password = it }, if (mode == "Inscription") "8 caractères minimum" else "Votre mot de passe",
                        leading = Icons.Outlined.Lock, hidden = !showPass, keyboard = KeyboardType.Password,
                        trailing = { EyeButton(showPass) { showPass = !showPass } }
                    )
                }
                if (mode == "Inscription") {
                    FieldLabel("Confirmer le mot de passe")
                    TfField(
                        confirm, { confirm = it }, "Retapez le mot de passe", leading = Icons.Outlined.Lock,
                        hidden = !showConfirm, keyboard = KeyboardType.Password,
                        trailing = { EyeButton(showConfirm) { showConfirm = !showConfirm } }
                    )
                    Row(Modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        TfCheckbox(accepted) { accepted = it }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            buildAnnotatedString {
                                append("J’accepte les ")
                                withStyle(SpanStyle(color = Royal, fontWeight = FontWeight.Bold)) { append("conditions d’utilisation") }
                                append(" et la ")
                                withStyle(SpanStyle(color = Royal, fontWeight = FontWeight.Bold)) { append("politique de confidentialité") }
                                append(".")
                            },
                            color = Muted, fontSize = 14.sp, lineHeight = 20.sp
                        )
                    }
                }
                if (mode == "Connexion") {
                    Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        TfCheckbox(rememberMe) { rememberMe = it }
                        Spacer(Modifier.width(10.dp))
                        Text("Se souvenir de moi", color = Muted, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        Text("Mot de passe oublié ?", Modifier.clickable { onMode("Mot de passe oublié") }, color = Royal, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
                Spacer(Modifier.height(24.dp))
                GradientButton(
                    when (mode) { "Inscription" -> "Créer mon compte"; "Connexion" -> "Se connecter"; else -> "Envoyer le lien" },
                    onClick = { submit() }, height = 58
                )
                if (mode == "Mot de passe oublié") {
                    TextButton(onClick = { onMode("Connexion") }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        Text("Retour à la connexion", color = Royal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                } else {
                    Row(Modifier.fillMaxWidth().padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f).height(1.dp).background(Line))
                        Text("OU", Modifier.padding(horizontal = 18.dp), color = Muted, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Box(Modifier.weight(1f).height(1.dp).background(Line))
                    }
                    GoogleButton(if (mode == "Inscription") "S’inscrire avec Google" else "Se connecter avec Google", google)
                    if (mode == "Inscription") {
                        SwitchLink("Vous avez déjà un compte ?", "Se connecter") { onMode("Connexion") }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
        if (mode == "Connexion") {
            SwitchLink("Vous n’avez pas encore de compte ?", "S’inscrire", Modifier.navigationBarsPadding().padding(horizontal = 24.dp)) { onMode("Inscription") }
        }
    }
}

@Composable
private fun EyeButton(visible: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, "Afficher le mot de passe", tint = Muted)
    }
}

@Composable
private fun SwitchLink(prefix: String, action: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Text(
        buildAnnotatedString {
            append("$prefix ")
            withStyle(SpanStyle(color = Royal, fontWeight = FontWeight.Bold)) { append(action) }
        },
        modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 16.dp),
        color = Muted, fontSize = 15.sp, textAlign = TextAlign.Center
    )
}

@Composable
private fun GoogleButton(text: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(58.dp).clip(CircleShape).background(Color.White).border(1.5.dp, Line, CircleShape).clickable(onClick = onClick),
        Arrangement.Center, Alignment.CenterVertically
    ) {
        Box(Modifier.size(34.dp).clip(CircleShape).background(BlueBg), Alignment.Center) {
            Text("G", color = Royal, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        }
        Spacer(Modifier.width(14.dp))
        Text(text, color = Night, fontWeight = FontWeight.Bold, fontSize = 17.sp)
    }
}

@Composable
private fun AuthHeader(mode: String, onMode: (String) -> Unit) {
    val showTabs = mode != "Mot de passe oublié"
    val heading = when (mode) {
        "Inscription" -> "Bienvenue sur TaskFlow !"
        "Connexion" -> "Content de vous revoir !"
        else -> "Mot de passe oublié"
    }
    val sub = when (mode) {
        "Inscription" -> "Organisez vos journées et atteignez vos objectifs."
        "Connexion" -> "Connectez-vous pour retrouver vos tâches."
        else -> "Réinitialisez votre accès"
    }
    Box(Modifier.fillMaxWidth()) {
        Box(
            Modifier.fillMaxWidth().padding(bottom = if (showTabs) 28.dp else 0.dp)
                .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp)).background(BrandGradient)
        ) {
            Canvas(Modifier.matchParentSize()) {
                drawCircle(Color.White.copy(alpha = 0.08f), radius = size.width * 0.32f, center = Offset(size.width * 0.95f, size.height * 0.05f))
                drawCircle(Color.White.copy(alpha = 0.06f), radius = size.width * 0.2f, center = Offset(size.width * 0.05f, size.height * 0.8f))
            }
            Column(Modifier.statusBarsPadding().padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = if (showTabs) 52.dp else 34.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(58.dp).clip(RoundedCornerShape(18.dp)).background(Color.White), Alignment.Center) {
                        Icon(Icons.Outlined.EventAvailable, null, tint = Royal, modifier = Modifier.size(32.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Text("TaskFlow", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text(heading, Modifier.padding(top = 24.dp), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 36.sp)
                Text(sub, Modifier.padding(top = 4.dp), color = Color.White.copy(alpha = 0.85f), fontSize = 16.sp)
                if (mode == "Connexion") {
                    Row(Modifier.padding(top = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = 0.16f))
                                .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(20.dp)).padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            listOf(0.8f, 0.55f).forEach { w ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(22.dp).clip(CircleShape).background(Color.White), Alignment.Center) {
                                        Icon(Icons.Outlined.Check, null, tint = RoyalLight, modifier = Modifier.size(14.dp))
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Box(Modifier.fillMaxWidth(w).height(7.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.8f)))
                                }
                            }
                        }
                        Spacer(Modifier.width(26.dp))
                        Box(Modifier.size(78.dp).border(3.dp, Color.White, CircleShape), Alignment.Center) {
                            ClockGlyph(Modifier.size(40.dp), Color.White, 3f)
                        }
                    }
                }
            }
        }
        if (showTabs) {
            Row(
                Modifier.align(Alignment.BottomCenter).padding(horizontal = 24.dp).fillMaxWidth()
                    .shadow(12.dp, CircleShape, clip = false, ambientColor = Color(0x332D5BE8), spotColor = Color(0x332D5BE8))
                    .clip(CircleShape).background(Color.White).padding(6.dp)
            ) {
                listOf("Inscription", "Connexion").forEach { tab ->
                    val selected = tab == mode
                    Box(
                        Modifier.weight(1f).height(48.dp).clip(CircleShape)
                            .then(if (selected) Modifier.background(BrandGradient) else Modifier)
                            .clickable { onMode(tab) },
                        Alignment.Center
                    ) { Text(tab, color = if (selected) Color.White else Night, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
                }
            }
        }
    }
}
