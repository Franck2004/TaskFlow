package com.taskflow.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
internal fun WhiteCard(
    modifier: Modifier = Modifier, radius: Int = 22, onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius.dp)
    Box(
        modifier
            .shadow(3.dp, shape, clip = false, ambientColor = Color(0x1F2D5BE8), spotColor = Color(0x1F2D5BE8))
            .clip(shape)
            .background(Color.White)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        content = content
    )
}

@Composable
internal fun Pill(text: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Text(
        text, modifier.clip(CircleShape).background(bg).padding(horizontal = 12.dp, vertical = 5.dp),
        color = fg, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1
    )
}

internal fun priorityColors(p: String): Pair<Color, Color> = when (p) {
    "Urgente" -> RedBg to RedText
    "Faible" -> GrayBg to Muted
    else -> BlueBg to BlueText
}

internal fun statusColors(s: String): Pair<Color, Color> = when (s) {
    "Terminée" -> GreenBg to GreenText
    "En attente" -> AmberBg to AmberText
    else -> BlueBg to BlueText
}

@Composable
internal fun PriorityPill(p: String, modifier: Modifier = Modifier) {
    val (bg, fg) = priorityColors(p); Pill(p, bg, fg, modifier)
}

@Composable
internal fun StatusPill(s: String, modifier: Modifier = Modifier) {
    val (bg, fg) = statusColors(s); Pill(s, bg, fg, modifier)
}

@Composable
internal fun TaskCheck(item: TaskItem, size: Int = 34, onClick: () -> Unit) {
    val done = item.isDone
    val border = when {
        item.priority == "Urgente" -> Red
        item.status == "En attente" -> Amber
        else -> BoxBorder
    }
    val shape = RoundedCornerShape(10.dp)
    Box(
        Modifier.size(size.dp).clip(shape).background(if (done) Green else Color.Transparent)
            .border(2.5.dp, if (done) Green else border, shape).clickable(onClick = onClick),
        Alignment.Center
    ) {
        if (done) Icon(Icons.Outlined.Check, null, tint = Color.White, modifier = Modifier.size((size * 0.62).dp))
    }
}

@Composable
internal fun IconTile(
    icon: ImageVector, tint: Color, bg: Color, modifier: Modifier = Modifier,
    size: Int = 44, radius: Int = 14, iconSize: Int = 22
) {
    Box(modifier.size(size.dp).clip(RoundedCornerShape(radius.dp)).background(bg), Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(iconSize.dp))
    }
}

@Composable
internal fun SquareButton(icon: ImageVector, modifier: Modifier = Modifier, tint: Color = Night, onClick: () -> Unit) {
    WhiteCard(modifier.size(52.dp), radius = 16, onClick = onClick) {
        Icon(icon, null, tint = tint, modifier = Modifier.align(Alignment.Center).size(24.dp))
    }
}

@Composable
internal fun GradientButton(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null,
    height: Int = 56, radius: Int = 28, solid: Boolean = false
) {
    val shape = RoundedCornerShape(radius.dp)
    Row(
        modifier.fillMaxWidth().height(height.dp)
            .shadow(10.dp, shape, clip = false, ambientColor = Color(0x552D5BE8), spotColor = Color(0x552D5BE8))
            .clip(shape).background(if (solid) SolidColor(Royal) else BrandGradient)
            .clickable(onClick = onClick).padding(horizontal = 16.dp),
        Arrangement.Center, Alignment.CenterVertically
    ) {
        if (icon != null) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp)); Spacer(Modifier.width(10.dp)) }
        Text(text, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun OutlineButton(
    text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = Night, borderColor: Color = Line,
    bg: Color = Color.White, radius: Int = 28, height: Int = 56, icon: ImageVector? = null
) {
    val shape = RoundedCornerShape(radius.dp)
    Row(
        modifier.fillMaxWidth().height(height.dp).clip(shape).background(bg).border(1.5.dp, borderColor, shape)
            .clickable(onClick = onClick).padding(horizontal = 16.dp),
        Arrangement.Center, Alignment.CenterVertically
    ) {
        if (icon != null) { Icon(icon, null, tint = color, modifier = Modifier.size(22.dp)); Spacer(Modifier.width(10.dp)) }
        Text(text, color = color, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun FieldLabel(text: String) {
    Text(text, Modifier.padding(top = 14.dp, bottom = 7.dp), color = Night, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
internal fun ErrorText(text: String) {
    Text(text, Modifier.padding(top = 6.dp, start = 4.dp), color = Red, fontSize = 14.sp, fontWeight = FontWeight.Medium)
}

@Composable
internal fun TfField(
    value: String, onChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier,
    leading: ImageVector? = null, trailing: (@Composable () -> Unit)? = null, hidden: Boolean = false,
    keyboard: KeyboardType = KeyboardType.Text, singleLine: Boolean = true, minLines: Int = 1, isError: Boolean = false
) {
    val leadingContent: (@Composable () -> Unit)? =
        if (leading != null) ({ Icon(leading, null, tint = Royal) }) else null
    OutlinedTextField(
        value = value, onValueChange = onChange, modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = Muted.copy(alpha = 0.85f)) },
        leadingIcon = leadingContent, trailingIcon = trailing, singleLine = singleLine, minLines = minLines, isError = isError,
        visualTransformation = if (hidden) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White, unfocusedContainerColor = Color.White, errorContainerColor = Color.White,
            focusedBorderColor = Royal, unfocusedBorderColor = Line, errorBorderColor = Red,
            focusedTextColor = Night, unfocusedTextColor = Night, errorTextColor = Night, cursorColor = Royal
        )
    )
}

@Composable
internal fun TfCheckbox(checked: Boolean, onChange: (Boolean) -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        Modifier.size(26.dp).clip(shape).background(if (checked) Royal else Color.White)
            .border(1.5.dp, if (checked) Royal else Muted.copy(alpha = 0.6f), shape).clickable { onChange(!checked) },
        Alignment.Center
    ) {
        if (checked) Icon(Icons.Outlined.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
    }
}

@Composable
internal fun SectionTitle(title: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = Night)
        if (action != null) Text(action, Modifier.clickable(onClick = onAction), color = Royal, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
internal fun MetaItem(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Muted, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(5.dp))
        Text(text, color = Muted, fontSize = 14.sp)
    }
}

@Composable
internal fun ClockGlyph(modifier: Modifier, color: Color, strokeDp: Float = 3f) {
    Canvas(modifier) {
        val sw = strokeDp.dp.toPx()
        val r = size.minDimension / 2f
        drawCircle(color, radius = r - sw / 2f, style = Stroke(sw))
        drawLine(color, center, Offset(center.x, center.y - r * 0.5f), sw, StrokeCap.Round)
        drawLine(color, center, Offset(center.x + r * 0.38f, center.y + r * 0.22f), sw, StrokeCap.Round)
    }
}

@Composable
internal fun OfflineBanner() {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(AmberBg).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.CloudOff, null, tint = AmberText, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text("Hors connexion · synchronisation en attente", color = AmberText, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
internal fun EmptyResults(onAdd: () -> Unit, title: String = "Aucun résultat", sub: String = "Essayez un autre mot-clé.") {
    Column(Modifier.fillMaxWidth().padding(top = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(96.dp).clip(CircleShape).background(BlueBg), Alignment.Center) {
            Icon(Icons.Outlined.Search, null, tint = Royal, modifier = Modifier.size(44.dp))
        }
        Text(title, Modifier.padding(top = 20.dp), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Night)
        Text(sub, Modifier.padding(top = 6.dp, bottom = 24.dp), color = Muted, fontSize = 16.sp)
        GradientButton("Créer une tâche", onAdd, Modifier.width(230.dp), icon = Icons.Outlined.Add, height = 52, solid = true)
    }
}

@Composable
internal fun TfDialog(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.padding(horizontal = 28.dp).fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Color.White).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally, content = content
        )
    }
}

@Composable
internal fun ConfirmDialog(
    icon: ImageVector, iconTint: Color, iconBg: Color, title: String, text: String, confirmLabel: String,
    confirmColor: Color, onConfirm: () -> Unit, onDismiss: () -> Unit, cancelLabel: String? = "Annuler"
) {
    TfDialog(onDismiss) {
        Box(Modifier.size(60.dp).clip(CircleShape).background(iconBg), Alignment.Center) {
            Icon(icon, null, tint = iconTint, modifier = Modifier.size(30.dp))
        }
        Text(title, Modifier.padding(top = 16.dp), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Night, textAlign = TextAlign.Center)
        Text(text, Modifier.padding(top = 8.dp, bottom = 22.dp), color = Muted, fontSize = 16.sp, textAlign = TextAlign.Center)
        Row(
            Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(27.dp)).background(confirmColor).clickable(onClick = onConfirm),
            Arrangement.Center, Alignment.CenterVertically
        ) { Text(confirmLabel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
        if (cancelLabel != null) {
            Spacer(Modifier.height(10.dp))
            OutlineButton(cancelLabel, onDismiss, height = 54, radius = 27)
        }
    }
}

@Composable
private fun NavItem(label: String, icon: ImageVector, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = if (selected) Royal else Muted
    Column(modifier.fillMaxHeight().clickable(onClick = onClick), Arrangement.Center, Alignment.CenterHorizontally) {
        Icon(icon, label, tint = c, modifier = Modifier.size(26.dp))
        Text(label, color = c, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
internal fun BottomBar(page: String, onAdd: () -> Unit, onPage: (String) -> Unit) {
    Box(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(top = 30.dp).background(Color.White)) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
            Row(Modifier.fillMaxWidth().navigationBarsPadding().height(66.dp)) {
                NavItem("Accueil", Icons.Outlined.Home, page == "Accueil", Modifier.weight(1f)) { onPage("Accueil") }
                NavItem("Tâches", Icons.Outlined.Checklist, page == "Tâches", Modifier.weight(1f)) { onPage("Tâches") }
                Spacer(Modifier.weight(1f))
                NavItem("Calendrier", Icons.Outlined.CalendarMonth, page == "Calendrier", Modifier.weight(1f)) { onPage("Calendrier") }
                NavItem("Profil", Icons.Outlined.Person, page == "Profil", Modifier.weight(1f)) { onPage("Profil") }
            }
        }
        val fab = RoundedCornerShape(22.dp)
        Box(
            Modifier.align(Alignment.TopCenter).size(64.dp)
                .shadow(14.dp, fab, clip = false, ambientColor = Color(0x552D5BE8), spotColor = Color(0x552D5BE8))
                .clip(fab).background(Royal).clickable(onClick = onAdd),
            Alignment.Center
        ) { Icon(Icons.Outlined.Add, "Nouvelle tâche", tint = Color.White, modifier = Modifier.size(34.dp)) }
    }
}
