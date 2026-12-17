package com.ct.base

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ct.base.ui.theme.*

@Composable
fun ClientsScreen(onOpen: (Int) -> Unit) {
    var dlg by remember { mutableStateOf(false) }
    Page {
        TopBar()
        T("Clientes", 26, FontWeight.Bold)
        T("Toca uno para ver su proyecto", 15, color = BaseMuted, modifier = Modifier.padding(top = 4.dp, bottom = 18.dp))
        Store.clients.forEachIndexed { i, c ->
            Row(
                Modifier.card().clickable { onOpen(i) }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(40.dp).background(BasePurple, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) { T(c.name.take(1).uppercase(), 16, FontWeight.Bold, Color.White) }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    T(c.name, 15, FontWeight.SemiBold)
                    T(c.project + ", avance " + c.progress + " %", 12, color = BaseMuted)
                }
                Ic(R.drawable.ic_chev, BaseMuted, 20)
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(4.dp))
        PButton("Nuevo cliente", plus = true) { dlg = true }
    }
    if (dlg) {
        FormDialog(
            "Nuevo cliente",
            listOf("Nombre del cliente" to false, "Proyecto" to false, "Total acordado (MXN)" to true),
            onDismiss = { dlg = false }
        ) { v ->
            val a = n(v[2])
            if (v[0].isBlank() || v[1].isBlank() || a <= 0) {
                "Completa el nombre, el proyecto y un total válido."
            } else {
                Store.clients.add(Client(v[0].trim(), v[1].trim(), a))
                null
            }
        }
    }
}

@Composable
fun ClientScreen(onBack: () -> Unit) {
    val c = Store.clients.getOrNull(Store.cur) ?: return
    var dlg by remember { mutableStateOf(0) }
    Page {
        TopBar(onBack)
        T(c.project, 24, FontWeight.Bold)
        T("Cliente: " + c.name, 15, color = BaseMuted, modifier = Modifier.padding(top = 2.dp, bottom = 14.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.background(BaseGreenLight, RoundedCornerShape(6.dp)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                T(if (c.progress == 100) "Terminado" else "En desarrollo", 12, FontWeight.SemiBold, BaseGreen)
            }
            Spacer(Modifier.weight(1f))
            T(c.progress.toString() + " %", 20, FontWeight.Bold, BasePurple)
        }
        Spacer(Modifier.height(8.dp))
        Bar(c.progress)

        T("Actividades", 16, FontWeight.Bold, modifier = Modifier.padding(top = 20.dp, bottom = 10.dp))
        Column(Modifier.card().padding(horizontal = 14.dp)) {
            c.tasks.forEach { t ->
                Row(
                    Modifier.fillMaxWidth().clickable { t.done = !t.done }.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CheckBox(t.done)
                    Spacer(Modifier.width(12.dp))
                    T(t.name, 15, color = if (t.done) BaseMuted else BaseText, strike = t.done)
                }
            }
        }

        T("Pagos", 16, FontWeight.Bold, modifier = Modifier.padding(top = 20.dp, bottom = 10.dp))
        Column(Modifier.card().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Ln("Acordado", money(c.total))
            c.pays.forEach { Ln(it.first, money(it.second), ok = true) }
            if (c.mods.isNotEmpty()) Ln("Modificaciones", money(c.mods.sumOf { it.second }))
            Ln("Saldo pendiente", money(c.owed), strong = true)
        }
        Spacer(Modifier.height(12.dp))
        PButton("Registrar pago", outlined = true, plus = true) { dlg = 1 }

        T("Modificaciones", 16, FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 10.dp))
        if (c.mods.isEmpty()) T("Sin cambios extra todavía.", 14, color = BaseMuted, modifier = Modifier.padding(bottom = 12.dp))
        c.mods.forEach { m ->
            Row(
                Modifier.card().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f).padding(end = 10.dp)) {
                    T("Solicitud adicional", 15, FontWeight.SemiBold)
                    T(m.first, 12, color = BaseMuted)
                }
                Chip(money(m.second))
            }
            Spacer(Modifier.height(10.dp))
        }
        PButton("Nueva modificación", plus = true) { dlg = 2 }
    }
    if (dlg == 1) {
        FormDialog("Registrar pago", listOf("Concepto" to false, "Monto (MXN)" to true), onDismiss = { dlg = 0 }) { v ->
            val a = n(v[1])
            if (v[0].isBlank() || a <= 0) {
                "Escribe el concepto y un monto válido."
            } else {
                c.pays.add(v[0].trim() to a)
                null
            }
        }
    }
    if (dlg == 2) {
        FormDialog("Nueva modificación", listOf("Descripción" to false, "Costo (MXN)" to true), onDismiss = { dlg = 0 }) { v ->
            val a = n(v[1])
            if (v[0].isBlank() || a <= 0) {
                "Escribe la descripción y un costo válido."
            } else {
                c.mods.add(v[0].trim() to a)
                null
            }
        }
    }
}

@Composable
fun PaysScreen(onOpen: (Int) -> Unit) {
    Page {
        TopBar()
        T("Pagos", 26, FontWeight.Bold)
        T("Lo que te deben, por cliente", 15, color = BaseMuted, modifier = Modifier.padding(top = 4.dp, bottom = 18.dp))
        Column(Modifier.fillMaxWidth().background(BasePurpleLight, RoundedCornerShape(12.dp)).padding(18.dp)) {
            T("Total por cobrar", 13, color = BaseMuted)
            T(money(Store.owedTotal) + " MXN", 28, FontWeight.Bold, BasePurple)
        }
        Spacer(Modifier.height(16.dp))
        Store.clients.forEachIndexed { i, c ->
            Row(
                Modifier.card().clickable { onOpen(i) }.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    T(c.name, 15, FontWeight.SemiBold)
                    T(c.project, 12, color = BaseMuted)
                }
                if (c.owed > 0) Chip(money(c.owed)) else Chip("Pagado", ok = true)
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
