package com.ct.base

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ct.base.ui.theme.*

class QRow(d: String, h: String) {
    var d by mutableStateOf(d)
    var h by mutableStateOf(h)
}

@Composable
fun QuoteScreen() {
    val rows = remember {
        mutableStateListOf(
            QRow("Diseño de interfaces", "20"),
            QRow("Desarrollo del módulo principal", "80"),
            QRow("Pruebas y ajustes", "20")
        )
    }
    var client by remember { mutableStateOf("") }
    var proj by remember { mutableStateOf("") }
    var ind by remember { mutableStateOf("500") }
    var imp by remember { mutableStateOf("10") }
    var gan by remember { mutableStateOf(Store.margin) }
    var desc by remember { mutableStateOf("0") }
    var clientView by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }

    val hrs = rows.sumOf { n(it.h) }
    val work = hrs * Store.workHour
    val oper = hrs * Store.operHour
    val base = work + oper + n(ind)
    val im = base * n(imp) / 100
    val sub = base + im
    val g = sub * n(gan) / 100
    val pre = sub + g
    val des = pre * n(desc) / 100
    val tot = pre - des

    Page {
        TopBar()
        T("Nueva cotización", 26, FontWeight.Bold)
        T("Tu hora cuesta " + money(Store.costHour), 15, color = BaseMuted, modifier = Modifier.padding(top = 4.dp, bottom = 18.dp))

        Field("Cliente", client, { client = it }, ph = "Nombre del cliente")
        Row(Modifier.horizontalScroll(rememberScrollState()).padding(bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Store.clients.forEach { c ->
                Box(
                    Modifier
                        .background(Color.White, RoundedCornerShape(6.dp))
                        .border(1.dp, BaseBorder, RoundedCornerShape(6.dp))
                        .clickable { client = c.name }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) { T(c.name, 13, FontWeight.SemiBold, BasePurple) }
            }
        }
        Field("Proyecto", proj, { proj = it }, ph = "Ej. App de pedidos")

        Sec("1", "Qué vas a hacer")
        rows.forEach { r ->
            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Input(r.d, { r.d = it }, Modifier.weight(1f), ph = "Detalle del trabajo")
                Spacer(Modifier.width(8.dp))
                Input(r.h, { r.h = it }, Modifier.width(78.dp), number = true, ph = "Horas")
                Spacer(Modifier.width(8.dp))
                IconBtn(R.drawable.ic_x) { rows.remove(r) }
            }
        }
        Spacer(Modifier.height(6.dp))
        PButton("Agregar concepto", outlined = true, plus = true) { rows.add(QRow("", "")) }

        Sec("2", "Costos extra y ganancia")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) { Field("Indirectos (MXN)", ind, { ind = it }, number = true) }
            Box(Modifier.weight(1f)) { Field("Imprevistos (%)", imp, { imp = it }, number = true) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f)) { Field("Ganancia (%)", gan, { gan = it }, number = true) }
            Box(Modifier.weight(1f)) { Field("Descuento (%)", desc, { desc = it }, number = true) }
        }

        val seg = RoundedCornerShape(10.dp)
        Row(
            Modifier.fillMaxWidth().padding(bottom = 14.dp).background(Color.White, seg).border(1.5.dp, BaseBorder, seg).padding(3.dp)
        ) {
            listOf("Vista interna", "Vista cliente").forEachIndexed { i, t ->
                val on = (i == 1) == clientView
                Box(
                    Modifier
                        .weight(1f)
                        .background(if (on) BasePurple else Color.Transparent, RoundedCornerShape(7.dp))
                        .clickable { clientView = (i == 1) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) { T(t, 14, FontWeight.SemiBold, if (on) Color.White else BaseMuted) }
            }
        }

        Column(Modifier.card().padding(18.dp)) {
            if (hrs <= 0) {
                T("Agrega al menos un concepto con horas.", 14, color = BaseMuted)
            } else if (!clientView) {
                Ln("Tu trabajo", money(work))
                Ln("Equipo, luz, internet y espacio", money(oper))
                Ln("Indirectos", money(n(ind)))
                Ln("Imprevistos (" + imp + " %)", money(im))
                Ln("Ganancia (" + gan + " %)", money(g))
                if (n(desc) > 0) Ln("Descuento (" + desc + " %)", "-" + money(des))
                Ln("Total", money(tot), strong = true)
                T("Solo tú ves este desglose.", 12, color = BaseMuted, modifier = Modifier.padding(top = 8.dp))
            } else {
                rows.filter { n(it.h) > 0 }.forEach { r ->
                    Ln(r.d.ifBlank { "Concepto" }, money(tot * n(r.h) / hrs))
                }
                Ln("Total", money(tot) + " MXN", strong = true)
                T("IVA no incluido. No incluye costos de terceros.", 12, color = BaseMuted, modifier = Modifier.padding(top = 8.dp))
            }
        }

        err?.let { T(it, 13, color = Color(0xFFDC2626), modifier = Modifier.padding(top = 10.dp)) }
        Spacer(Modifier.height(14.dp))
        PButton("Guardar cotización") {
            if (client.isBlank() || proj.isBlank() || hrs <= 0) {
                err = "Escribe el cliente, el proyecto y al menos un concepto con horas."
            } else {
                err = null
                Store.quotes.add(QuoteItem(client.trim(), proj.trim(), tot))
            }
        }

        T("Mis cotizaciones", 16, FontWeight.Bold, modifier = Modifier.padding(bottom = 10.dp))
        if (Store.quotes.isEmpty()) T("Todavía no guardas ninguna.", 14, color = BaseMuted)
        Store.quotes.forEach { q ->
            Row(
                Modifier.card().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    T(q.project, 15, FontWeight.SemiBold)
                    T(q.client, 12, color = BaseMuted)
                }
                Chip(money(q.total))
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
