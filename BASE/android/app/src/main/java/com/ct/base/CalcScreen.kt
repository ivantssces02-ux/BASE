package com.ct.base

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ct.base.ui.theme.*

@Composable
fun CalcScreen(onBack: () -> Unit) {
    Page {
        TopBar(onBack)
        T("Calculadora de costo por hora", 26, FontWeight.Bold)
        T(
            "Cuánto te cuesta trabajar una hora, con números reales de tu día a día.",
            15, color = BaseMuted, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )
        Tip("Si no sabes un dato, pon un aproximado. Lo ajustas después con el recibo o la factura.")

        Sec("1", "Tu equipo")
        Store.equips.forEach { e ->
            Column(Modifier.card().padding(14.dp)) {
                Field("Equipo", e.name, { e.name = it }, ph = "Ej. Laptop, monitor")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.weight(1f)) { Field("Precio (MXN)", e.price, { e.price = it }, number = true) }
                    Box(Modifier.weight(1f)) { Field("Vida útil (años)", e.years, { e.years = it }, number = true) }
                }
                T("Usarlo una hora te cuesta " + money(Store.equipPerHour(e)), 13, FontWeight.SemiBold, BasePurple)
                if (Store.equips.size > 1) {
                    T(
                        "Quitar equipo", 13, color = BaseMuted,
                        modifier = Modifier.padding(top = 10.dp).clickable { Store.equips.remove(e) }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        PButton("Agregar otro equipo", outlined = true, plus = true) { Store.equips.add(Equip("", "", "3")) }

        Sec("2", "Tu espacio y servicios, por mes")
        Field("Luz aproximada", Store.light, { Store.light = it }, number = true, hint = "Mira tu último recibo y pon la parte que usas para trabajar.")
        Field("Internet", Store.internet, { Store.internet = it }, number = true)
        Field("Renta de oficina o espacio", Store.rent, { Store.rent = it }, number = true, hint = "Pon 0 si trabajas en tu casa.")
        Field("Software y suscripciones", Store.soft, { Store.soft = it }, number = true, hint = "Licencias, hosting, herramientas de diseño.")
        Field("Otros gastos", Store.other, { Store.other = it }, number = true, hint = "Transporte, café, impresiones…")

        Sec("3", "Tu tiempo y tu trabajo")
        Field("Horas que sí puedes cobrar al mes", Store.hours, { Store.hours = it }, number = true, hint = "No uses todo el mes: entre juntas, correos y buscar clientes, solo 60 % a 70 % son cobrables.")
        Field("Sueldo mensual de un empleo parecido", Store.salary, { Store.salary = it }, number = true, hint = "Lo que ganarías en una empresa haciendo lo mismo.")
        Field("Ganancia sobre tus costos (%)", Store.margin, { Store.margin = it }, number = true, hint = "Tu margen para crecer. 20 % es un buen inicio.")

        Spacer(Modifier.height(6.dp))
        Column(Modifier.fillMaxWidth().background(BasePurpleLight, RoundedCornerShape(12.dp)).padding(18.dp)) {
            T("Tu hora cuesta", 13, color = BaseMuted)
            T(money(Store.costHour) + " / hora", 28, FontWeight.Bold, BasePurple)
            Spacer(Modifier.height(8.dp))
            Ln("Equipo", money(Store.equipHour))
            Ln("Luz, internet, espacio y software", money(Store.spaceHour))
            Ln("Tu trabajo", money(Store.workHour))
            Spacer(Modifier.height(12.dp))
            T("Cobra por hora para ganar tu margen", 13, color = BaseMuted)
            T(money(Store.rate) + " / hora", 28, FontWeight.Bold, BasePurple)
        }
    }
}
