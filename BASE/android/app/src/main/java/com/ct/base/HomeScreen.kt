package com.ct.base

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ct.base.ui.theme.*

@Composable
fun HomeScreen(go: (String) -> Unit) {
    Page {
        TopBar(bell = true)
        T("Hola, César", 26, FontWeight.Bold)
        T("Cotiza bien y cobra lo justo", 15, color = BaseMuted, modifier = Modifier.padding(top = 4.dp, bottom = 20.dp))

        Column(
            Modifier.fillMaxWidth().background(BaseHero, RoundedCornerShape(14.dp)).padding(22.dp)
        ) {
            T("Por cobrar", 13, color = Color(0xFFC9B9F5))
            T(money(Store.owedTotal) + " MXN", 30, FontWeight.Bold, Color.White, Modifier.padding(top = 4.dp, bottom = 16.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x2EFFFFFF)))
            Row(Modifier.padding(top = 14.dp)) {
                Column(Modifier.padding(end = 28.dp)) {
                    T(Store.clients.size.toString(), 20, FontWeight.Bold, Color.White)
                    T("Clientes", 13, color = Color(0xFFC9B9F5))
                }
                Column {
                    T(Store.quotes.size.toString(), 20, FontWeight.Bold, Color.White)
                    T("Cotizaciones", 13, color = Color(0xFFC9B9F5))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Tip("¿Primera vez? Empieza por la calculadora: te dice cuánto te cuesta trabajar una hora, con tu equipo, tu luz y tu espacio.")
        Action(R.drawable.ic_calc, "Calcular mi costo por hora") { go("calc") }
        Action(R.drawable.ic_doc, "Nueva cotización") { go("quote") }
        Action(R.drawable.ic_users, "Ver mis clientes") { go("clients") }
        Action(R.drawable.ic_wallet, "Revisar pagos") { go("pays") }
    }
}

@Composable
private fun Action(icon: Int, label: String, onClick: () -> Unit) {
    Column(Modifier.padding(bottom = 10.dp)) {
        Row(
            Modifier.card().clickable(onClick = onClick).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Ic(icon, BasePurple)
            Spacer(Modifier.width(14.dp))
            T(label, 15, FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Ic(R.drawable.ic_chev, BaseMuted, 20)
        }
    }
}
