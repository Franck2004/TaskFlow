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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun ProfileScreen(
    name: String, email: String, phone: String, doneCount: Int, notificationsOn: Boolean,
    onNotificationsChange: (Boolean) -> Unit, padding: PaddingValues,
    onEdit: () -> Unit, onPhoto: () -> Unit, onAccount: () -> Unit, onPreferences: () -> Unit, onSignOut: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Mon profil", Modifier.weight(1f), fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Night)
            SquareButton(Icons.Outlined.Edit, onClick = onEdit)
        }
        WhiteCard(Modifier.fillMaxWidth(), radius = 26) {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(92.dp)) {
                    Box(
                        Modifier.align(Alignment.Center).size(84.dp).clip(CircleShape).background(Royal).border(4.dp, Tint, CircleShape),
                        Alignment.Center
                    ) { Text(name.trim().take(1).uppercase(), fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = Color.White) }
                    Box(
                        Modifier.align(Alignment.BottomEnd).size(34.dp).clip(CircleShape).background(Night)
                            .border(3.dp, Color.White, CircleShape).clickable(onClick = onPhoto),
                        Alignment.Center
                    ) { Icon(Icons.Outlined.CameraAlt, "Changer la photo", tint = Color.White, modifier = Modifier.size(17.dp)) }
                }
                Column(Modifier.weight(1f).padding(start = 16.dp)) {
                    Text(name, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = Night)
                    Text(email, color = Muted, fontSize = 15.sp)
                    Pill("Étudiant en informatique", Tint, BlueText, Modifier.padding(top = 8.dp))
                }
            }
        }
        WhiteCard(Modifier.fillMaxWidth(), radius = 24) {
            Row(Modifier.padding(vertical = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Stat("$doneCount", "Tâches\nréalisées", Green, Modifier.weight(1f))
                Box(Modifier.width(1.dp).height(52.dp).background(Line))
                Stat("92\u00A0%", "Délais\nrespectés", Royal, Modifier.weight(1f))
                Box(Modifier.width(1.dp).height(52.dp).background(Line))
                Stat("15 j", "Série\nactive", Night, Modifier.weight(1f))
            }
        }
        SectionCaption("INFORMATIONS PERSONNELLES")
        WhiteCard(Modifier.fillMaxWidth(), radius = 24) {
            Column {
                InfoLine(Icons.Outlined.Call, "Téléphone", phone)
                Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                InfoLine(Icons.Outlined.LocationOn, "Ville", "Douala, Cameroun")
            }
        }
        SectionCaption("PARAMÈTRES")
        WhiteCard(Modifier.fillMaxWidth(), radius = 24) {
            Column {
                SettingLine(Icons.Outlined.Lock, "Paramètres du compte", null, onAccount) {
                    Icon(Icons.Outlined.ChevronRight, null, tint = Muted)
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                SettingLine(Icons.Outlined.Notifications, "Notifications", null, { onNotificationsChange(!notificationsOn) }) {
                    Switch(
                        notificationsOn, onNotificationsChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White, checkedTrackColor = Royal, checkedBorderColor = Color.Transparent,
                            uncheckedThumbColor = Color.White, uncheckedTrackColor = BoxBorder, uncheckedBorderColor = Color.Transparent
                        )
                    )
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
                SettingLine(Icons.Outlined.Tune, "Préférences de l’application", "Français · Thème clair", onPreferences) {
                    Icon(Icons.Outlined.ChevronRight, null, tint = Muted)
                }
            }
        }
        OutlineButton(
            "Déconnexion", onSignOut, color = RedText, borderColor = Color(0xFFF3C3C3), bg = Color(0xFFFDEAEA),
            radius = 20, height = 60, icon = Icons.AutoMirrored.Outlined.Logout
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SectionCaption(text: String) {
    Text(text, color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun Stat(value: String, label: String, color: Color, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(label, color = Muted, fontSize = 14.sp, textAlign = TextAlign.Center, lineHeight = 18.sp)
    }
}

@Composable
private fun InfoLine(icon: ImageVector, label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        IconTile(icon, Royal, Tint, size = 50, radius = 15, iconSize = 24)
        Column(Modifier.padding(start = 14.dp)) {
            Text(label, color = Muted, fontSize = 14.sp)
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Night)
        }
    }
}

@Composable
private fun SettingLine(icon: ImageVector, title: String, subtitle: String?, onClick: () -> Unit, trailing: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        IconTile(icon, Royal, Tint, size = 50, radius = 15, iconSize = 24)
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(title, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Night)
            if (subtitle != null) Text(subtitle, color = Muted, fontSize = 14.sp)
        }
        trailing()
    }
}

@Composable
internal fun AccountEditor(name: String, email: String, phone: String, onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var n by remember { mutableStateOf(name) }
    var e by remember { mutableStateOf(email) }
    var p by remember { mutableStateOf(phone) }
    TfDialog(onDismiss) {
        Text("Paramètres du compte", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Night)
        Column(Modifier.fillMaxWidth()) {
            FieldLabel("Nom complet")
            TfField(n, { n = it }, "Votre nom complet", leading = Icons.Outlined.Person)
            FieldLabel("Adresse e-mail")
            TfField(e, { e = it }, "exemple@email.com", leading = Icons.Outlined.Email, keyboard = KeyboardType.Email)
            FieldLabel("Téléphone")
            TfField(p, { p = it }, "+237 6XX XX XX XX", leading = Icons.Outlined.Phone, keyboard = KeyboardType.Phone)
        }
        Spacer(Modifier.height(20.dp))
        GradientButton("Enregistrer", { onSave(n.trim(), e.trim(), p.trim()) }, height = 54, radius = 27, solid = true)
        Spacer(Modifier.height(10.dp))
        OutlineButton("Annuler", onDismiss, height = 54, radius = 27)
    }
}

@Composable
internal fun PreferencesDialog(onDismiss: () -> Unit) {
    TfDialog(onDismiss) {
        Text("Préférences de l’application", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Night, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        InfoLine(Icons.Outlined.Language, "Langue", "Français")
        InfoLine(Icons.Outlined.Tune, "Thème", "Clair")
        Spacer(Modifier.height(8.dp))
        OutlineButton("Fermer", onDismiss, height = 54, radius = 27)
    }
}
