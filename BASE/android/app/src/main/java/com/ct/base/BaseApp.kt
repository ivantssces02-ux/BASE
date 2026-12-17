package com.ct.base

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ct.base.ui.theme.*

private val tabs = listOf(
    Triple("home", "Inicio", R.drawable.ic_home),
    Triple("quote", "Cotizar", R.drawable.ic_doc),
    Triple("clients", "Clientes", R.drawable.ic_users),
    Triple("pays", "Pagos", R.drawable.ic_wallet)
)

@Composable
fun BottomBar(sel: String, onSel: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color.White)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(BaseBorder))
        Row(Modifier.fillMaxWidth().navigationBarsPadding()) {
            tabs.forEach { (route, label, icon) ->
                val on = sel == route
                val tint = if (on) BasePurple else BaseMuted
                Column(
                    Modifier
                        .weight(1f)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onSel(route) }
                        .padding(bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier
                            .width(36.dp)
                            .height(3.dp)
                            .background(
                                if (on) BasePurple else Color.Transparent,
                                RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp)
                            )
                    )
                    Spacer(Modifier.height(10.dp))
                    Ic(icon, tint)
                    Spacer(Modifier.height(4.dp))
                    T(label, 11, FontWeight.SemiBold, tint)
                }
            }
        }
    }
}

@Composable
fun BaseApp() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route ?: "home"
    val sel = when (route) {
        "calc" -> "home"
        "client" -> "clients"
        else -> route
    }

    Scaffold(
        containerColor = BaseBg,
        contentWindowInsets = WindowInsets(0.dp),
        bottomBar = {
            BottomBar(sel) { r ->
                nav.navigate(r) {
                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    ) { pad ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(pad)) {
            composable("home") { HomeScreen(go = { nav.navigate(it) }) }
            composable("calc") { CalcScreen(onBack = { nav.popBackStack() }) }
            composable("quote") { QuoteScreen() }
            composable("clients") { ClientsScreen(onOpen = { Store.cur = it; nav.navigate("client") }) }
            composable("client") { ClientScreen(onBack = { nav.popBackStack() }) }
            composable("pays") { PaysScreen(onOpen = { Store.cur = it; nav.navigate("client") }) }
        }
    }
}
