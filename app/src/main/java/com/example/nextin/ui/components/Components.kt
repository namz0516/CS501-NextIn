package com.example.nextin.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nextin.ui.theme.Body
import com.example.nextin.ui.theme.Label
import com.example.nextin.ui.theme.NextIn
import com.example.nextin.ui.theme.NextInIcons
import com.example.nextin.ui.theme.Overline
import com.example.nextin.ui.theme.TitleText
import com.example.nextin.ui.theme.ColourBlindOff
import com.example.nextin.ui.theme.ColourBlindOffDark
import com.example.nextin.ui.theme.ColourBlindOn
import com.example.nextin.ui.theme.ColourBlindOnDark
import androidx.compose.foundation.text.KeyboardOptions

@Composable
fun NIcon(icon: ImageVector, tint: Color, size: Dp = 22.dp, description: String? = null) {
    Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(size))
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val c = NextIn.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .then(if (enabled) Modifier.shadow(12.dp, RoundedCornerShape(18.dp), ambientColor = c.primary, spotColor = c.primary) else Modifier)
            .clip(RoundedCornerShape(18.dp))
            .background(if (enabled) c.primary else c.track)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            NIcon(icon, if (enabled) c.onPrimary else c.muted, 20.dp)
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = TitleText, color = if (enabled) c.onPrimary else c.muted)
    }
}

@Composable
fun TonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = NextIn.colors.primarySoft,
    content: Color = NextIn.colors.primaryText,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    height: Dp = 50.dp
) {
    Row(
        modifier = modifier
            .heightIn(min = height)
            .clip(RoundedCornerShape(16.dp))
            .background(if (enabled) container else NextIn.colors.track)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            NIcon(icon, if (enabled) content else NextIn.colors.muted, 18.dp)
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = TitleText.copy(fontSize = 15.sp), color = if (enabled) content else NextIn.colors.muted)
    }
}

@Composable
fun OutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val c = NextIn.colors
    Row(
        modifier = modifier
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            NIcon(icon, c.ink, 20.dp)
            Spacer(Modifier.width(10.dp))
        }
        Text(text, style = TitleText, color = if (enabled) c.ink else c.muted)
    }
}

@Composable
fun QuietButton(text: String, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = TitleText.copy(fontSize = 15.sp), color = if (enabled) color else NextIn.colors.muted)
    }
}

@Composable
fun CircleButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    container: Color = NextIn.colors.surface,
    content: Color = NextIn.colors.ink,
    bordered: Boolean = true,
    size: Dp = 44.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(container)
            .then(if (bordered) Modifier.border(1.dp, NextIn.colors.border, CircleShape) else Modifier)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        NIcon(icon, content, 20.dp)
    }
}

@Composable
fun Panel(
    modifier: Modifier = Modifier,
    padding: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = NextIn.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (!c.dark) Modifier.shadow(6.dp, RoundedCornerShape(24.dp), ambientColor = Color(0x14000000), spotColor = Color(0x14000000)) else Modifier)
            .clip(RoundedCornerShape(24.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(24.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding),
        content = content
    )
}

@Composable
fun Hairline() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(NextIn.colors.hairline))
}

@Composable
fun Pill(text: String, container: Color, content: Color, modifier: Modifier = Modifier, dot: Color? = null) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(container)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (dot != null) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(dot))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, style = Label.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), color = content)
    }
}

@Composable
fun OverlineText(text: String, color: Color = NextIn.colors.muted, dot: Color? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (dot != null) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(dot))
            Spacer(Modifier.width(6.dp))
        }
        Text(text.uppercase(), style = Overline, color = color)
    }
}

@Composable
fun ProgressRing(
    progress: Float,
    color: Color,
    track: Color,
    size: Dp,
    stroke: Dp,
    modifier: Modifier = Modifier,
    fill: Color = Color.Transparent,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(700), label = "ring")
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val width = stroke.toPx()
            val inset = width / 2
            val arcSize = androidx.compose.ui.geometry.Size(this.size.width - width, this.size.height - width)
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            if (fill != Color.Transparent) drawCircle(fill, radius = this.size.minDimension / 2 - width / 2)
            drawArc(track, 0f, 360f, false, topLeft, arcSize, style = Stroke(width))
            drawArc(color, -90f, 360f * animated, false, topLeft, arcSize, style = Stroke(width, cap = StrokeCap.Round))
        }
        content()
    }
}

@Composable
fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val c = NextIn.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(c.track)
            .padding(4.dp)
    ) {
        options.forEachIndexed { index, label ->
            val active = index == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) c.surface else Color.Transparent)
                    .clickable(role = Role.Tab) { onSelect(index) }
                    .semantics { this.selected = active },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    style = Label.copy(fontSize = 14.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold),
                    color = if (active) c.ink else c.muted
                )
            }
        }
    }
}

@Composable
fun Chip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = NextIn.colors
    Box(
        modifier = modifier
            .heightIn(min = 36.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) c.inverse else c.surface)
            .then(if (selected) Modifier else Modifier.border(1.dp, c.border, RoundedCornerShape(999.dp)))
            .clickable(role = Role.Checkbox, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            style = Label.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold),
            color = if (selected) c.onInverse else c.ink
        )
    }
}

@Composable
fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit, icon: ImageVector? = null) {
    val c = NextIn.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (icon != null) NIcon(icon, c.primaryText)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = TitleText.copy(fontSize = 15.sp), color = c.ink)
            Text(subtitle, style = Label.copy(fontSize = 12.sp), color = c.muted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = c.primary,
                checkedThumbColor = Color.White,
                uncheckedTrackColor = c.track,
                uncheckedBorderColor = c.inputBorder,
                uncheckedThumbColor = c.muted
            )
        )
    }
}

@Composable
fun Field(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    supporting: String? = null,
    enabled: Boolean = true,
    keyboard: KeyboardOptions = KeyboardOptions.Default,
    actions: androidx.compose.foundation.text.KeyboardActions = androidx.compose.foundation.text.KeyboardActions.Default,
    transformation: VisualTransformation = VisualTransformation.None,
    trailing: @Composable (() -> Unit)? = null
) {
    val c = NextIn.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = Label.copy(fontWeight = FontWeight.Bold), color = c.muted)
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = enabled,
            placeholder = placeholder?.let { { Text(it, style = BodyStyle, color = c.muted) } },
            textStyle = BodyStyle.copy(color = c.ink),
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = keyboard,
            keyboardActions = actions,
            visualTransformation = transformation,
            trailingIcon = trailing,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = c.primary,
                unfocusedBorderColor = c.inputBorder,
                disabledBorderColor = c.border,
                focusedContainerColor = c.surface,
                unfocusedContainerColor = c.surface,
                disabledContainerColor = c.surface,
                cursorColor = c.primary
            )
        )
        if (supporting != null) Text(supporting, style = Label.copy(fontSize = 12.sp), color = c.muted)
    }
}

private val BodyStyle = TextStyle(fontFamily = com.example.nextin.ui.theme.Sans, fontSize = 16.sp, lineHeight = 22.sp)

@Composable
fun Banner(text: String, container: Color, content: Color, icon: ImageVector? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(container)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (icon != null) NIcon(icon, content, 20.dp)
        Text(text, style = Label, color = content)
    }
}

@Composable
fun Monogram(name: String, container: Color, content: Color, size: Dp = 48.dp, corner: Dp = 14.dp) {
    Box(
        modifier = Modifier.size(size).clip(RoundedCornerShape(corner)).background(container),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name.trim().take(1).uppercase(),
            style = TextStyle(fontFamily = com.example.nextin.ui.theme.Display, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.4f).sp),
            color = content
        )
    }
}

@Composable
fun Skeleton(modifier: Modifier, corner: Dp = 8.dp) {
    Box(modifier.clip(RoundedCornerShape(corner)).background(NextIn.colors.photo))
}

@Composable
fun EmptyState(icon: ImageVector, title: String, body: String, modifier: Modifier = Modifier, actions: @Composable RowScope.() -> Unit = {}) {
    val c = NextIn.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.size(88.dp).clip(RoundedCornerShape(30.dp)).background(c.track),
            contentAlignment = Alignment.Center
        ) { NIcon(icon, c.muted, 40.dp) }
        Text(title, style = com.example.nextin.ui.theme.TitleL, color = c.ink, textAlign = TextAlign.Center)
        Text(body, style = Body, color = c.muted, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp), content = actions)
    }
}

enum class Tab { DISCOVER, NEARBY, QUEUE, PROFILE }

@Composable
fun BottomBar(selected: Tab?, inQueue: Boolean, onSelect: (Tab) -> Unit, modifier: Modifier = Modifier) {
    val c = NextIn.colors
    Surface(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .fillMaxWidth()
            .height(68.dp),
        shape = RoundedCornerShape(999.dp),
        color = c.glass,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, c.hairline)
    ) {
        Row(Modifier.padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            TabItem("Discover", NextInIcons.Compass, selected == Tab.DISCOVER, false) { onSelect(Tab.DISCOVER) }
            TabItem("Nearby", NextInIcons.Pin, selected == Tab.NEARBY, false) { onSelect(Tab.NEARBY) }
            TabItem("My queue", NextInIcons.Ticket, selected == Tab.QUEUE, inQueue && selected != Tab.QUEUE) { onSelect(Tab.QUEUE) }
            TabItem("Profile", NextInIcons.User, selected == Tab.PROFILE, false) { onSelect(Tab.PROFILE) }
        }
    }
}

@Composable
private fun RowScope.TabItem(label: String, icon: ImageVector, active: Boolean, badge: Boolean, onClick: () -> Unit) {
    val c = NextIn.colors
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { selected = active }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .width(52.dp)
                .height(30.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (active) c.primarySoft else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            NIcon(icon, if (active) c.primaryText else c.muted)
            if (badge) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 1.dp, end = 10.dp)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(c.primary)
                )
            }
        }
        Text(
            label,
            style = Label.copy(fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold),
            color = if (active) c.primaryText else c.muted
        )
    }
}

@Composable
fun TypeTile(type: com.example.nextin.data.model.BusinessType, container: Color, content: Color, size: Dp = 48.dp, corner: Dp = 14.dp) {
    Box(
        modifier = Modifier.size(size).clip(RoundedCornerShape(corner)).background(container),
        contentAlignment = Alignment.Center
    ) {
        NIcon(typeIcon(type), content, size * 0.46f)
    }
}

@Composable
fun ColourBlindIcon(size: Dp = 20.dp) {
    val c = NextIn.colors
    val on = if (c.dark) ColourBlindOnDark else ColourBlindOn
    val off = if (c.dark) ColourBlindOffDark else ColourBlindOff
    Canvas(Modifier.size(size)) {
        drawArc(on, 90f, 180f, true)
        drawArc(off, 270f, 180f, true)
    }
}

@Composable
fun ColourBlindRow(
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
    showTile: Boolean = true
) {
    val c = NextIn.colors
    val on = if (c.dark) ColourBlindOnDark else ColourBlindOn
    val off = if (c.dark) ColourBlindOffDark else ColourBlindOff
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(value = checked, onValueChange = onChange, role = Role.Switch)
            .padding(horizontal = if (showTile) 16.dp else 4.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showTile) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(c.track), contentAlignment = Alignment.Center) {
                ColourBlindIcon()
            }
        } else {
            ColourBlindIcon(18.dp)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Colour-blind mode", style = TitleText.copy(fontSize = 15.sp), color = c.ink)
            if (hint != null) Text(hint, style = Label.copy(fontSize = 12.sp), color = c.muted)
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedTrackColor = on,
                checkedThumbColor = Color.White,
                checkedBorderColor = Color.Transparent,
                uncheckedTrackColor = off,
                uncheckedThumbColor = Color.White,
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}
