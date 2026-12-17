package com.ct.base

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ct.base.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

fun money(v: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    return "\$" + nf.format(v)
}

@Composable
fun T(
    text: String,
    size: Int = 15,
    w: FontWeight = FontWeight.Normal,
    color: Color = BaseText,
    modifier: Modifier = Modifier,
    strike: Boolean = false,
    align: TextAlign? = null
) {
    Text(
        text,
        modifier = modifier,
        color = color,
        fontSize = size.sp,
        fontWeight = w,
        fontFamily = Sora,
        lineHeight = (size * 1.4f).sp,
        textDecoration = if (strike) TextDecoration.LineThrough else null,
        textAlign = align
    )
}

@Composable
fun Ic(id: Int, tint: Color = BaseText, size: Int = 22) {
    Icon(painterResource(id), null, Modifier.size(size.dp), tint = tint)
}

fun Modifier.card(): Modifier = this
    .fillMaxWidth()
    .background(Color.White, RoundedCornerShape(12.dp))
    .border(1.dp, BaseBorder, RoundedCornerShape(12.dp))

@Composable
fun Page(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 24.dp),
        content = content
    )
}

@Composable
fun IconBtn(id: Int, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        Modifier
            .size(40.dp)
            .background(Color.White, shape)
            .border(1.5.dp, BaseBorder, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Ic(id, BaseText, 20) }
}

@Composable
fun TopBar(onBack: (() -> Unit)? = null, bell: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(bottom = 22.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            IconBtn(R.drawable.ic_back, onBack)
            Spacer(Modifier.width(12.dp))
        }
        Image(
            painterResource(R.drawable.logo_full),
            contentDescription = "BASE",
            modifier = Modifier.height(32.dp).aspectRatio(2.747f)
        )
        Spacer(Modifier.weight(1f))
        if (bell) IconBtn(R.drawable.ic_bell) {}
    }
}

@Composable
fun PButton(text: String, outlined: Boolean = false, plus: Boolean = false, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val shape = RoundedCornerShape(10.dp)
    val fg = if (outlined) BasePurple else Color.White
    Box(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .offset(y = if (pressed) 2.dp else 0.dp)
                .drawBehind {
                    if (!outlined) {
                        drawRoundRect(
                            color = BaseShadow,
                            topLeft = Offset(0f, (if (pressed) 1.dp else 3.dp).toPx()),
                            size = size,
                            cornerRadius = CornerRadius(10.dp.toPx())
                        )
                    }
                }
                .background(if (outlined) Color.Transparent else BasePurple, shape)
                .then(if (outlined) Modifier.border(1.5.dp, BasePurple, shape) else Modifier)
                .clickable(interactionSource = src, indication = null, onClick = onClick)
                .padding(horizontal = 18.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            T(text, 15, FontWeight.Bold, fg, Modifier.weight(1f))
            Ic(if (plus) R.drawable.ic_plus else R.drawable.ic_arrow, fg, 18)
        }
    }
}

@Composable
fun Input(
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    number: Boolean = false,
    ph: String = ""
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        textStyle = TextStyle(fontFamily = Sora, fontSize = 15.sp, color = BaseText),
        placeholder = { T(ph, 15, color = BaseMuted) },
        keyboardOptions = KeyboardOptions(keyboardType = if (number) KeyboardType.Decimal else KeyboardType.Text),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BasePurple,
            unfocusedBorderColor = BaseBorder,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        )
    )
}

@Composable
fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    number: Boolean = false,
    hint: String = "",
    ph: String = ""
) {
    Column(Modifier.padding(bottom = 14.dp)) {
        T(label, 13, FontWeight.SemiBold, modifier = Modifier.padding(bottom = 6.dp))
        Input(value, onChange, number = number, ph = ph)
        if (hint.isNotEmpty()) T(hint, 12, color = BaseMuted, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
fun Sec(num: String, title: String) {
    Row(Modifier.padding(top = 18.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(26.dp).background(BasePurple, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) { T(num, 13, FontWeight.Bold, Color.White) }
        Spacer(Modifier.width(10.dp))
        T(title, 16, FontWeight.Bold)
    }
}

@Composable
fun Tip(text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .background(BaseTip, RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Ic(R.drawable.ic_info, BasePurple, 18)
        Spacer(Modifier.width(10.dp))
        T(text, 13, modifier = Modifier.weight(1f))
    }
}

@Composable
fun Ln(label: String, value: String, strong: Boolean = false, ok: Boolean = false) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val w = if (strong) FontWeight.Bold else FontWeight.Normal
            val c = if (strong) BasePurple else BaseText
            T(label, 15, w, c, Modifier.weight(1f))
            T(value, 15, w, c)
            if (ok) {
                Spacer(Modifier.width(6.dp))
                Ic(R.drawable.ic_check, BaseGreen, 18)
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(BaseTrack))
    }
}

@Composable
fun Bar(p: Int) {
    Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(BaseTrack)) {
        Box(Modifier.fillMaxWidth(p / 100f).fillMaxHeight().background(BasePurple))
    }
}

@Composable
fun Chip(text: String, ok: Boolean = false) {
    Box(
        Modifier
            .background(if (ok) BaseGreenLight else BasePurpleLight, RoundedCornerShape(6.dp))
            .padding(horizontal = 9.dp, vertical = 6.dp)
    ) { T(text, 14, FontWeight.Bold, if (ok) BaseGreen else BasePurple) }
}

@Composable
fun CheckBox(on: Boolean) {
    val s = RoundedCornerShape(6.dp)
    Box(
        Modifier
            .size(22.dp)
            .background(if (on) BasePurple else Color.White, s)
            .border(1.5.dp, if (on) BasePurple else BaseBorder, s),
        contentAlignment = Alignment.Center
    ) { if (on) Ic(R.drawable.ic_check, Color.White, 14) }
}

@Composable
fun FormDialog(
    title: String,
    fields: List<Pair<String, Boolean>>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> String?
) {
    val vals = remember { mutableStateListOf<String>().apply { fields.forEach { add("") } } }
    var err by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(14.dp),
        title = { T(title, 18, FontWeight.Bold) },
        text = {
            Column {
                fields.forEachIndexed { i, f -> Field(f.first, vals[i], { vals[i] = it }, number = f.second) }
                err?.let { T(it, 13, color = Color(0xFFDC2626)) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val e = onSave(vals.toList())
                if (e == null) onDismiss() else err = e
            }) { T("Guardar", 15, FontWeight.Bold, BasePurple) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { T("Cancelar", 15, color = BaseMuted) } }
    )
}
