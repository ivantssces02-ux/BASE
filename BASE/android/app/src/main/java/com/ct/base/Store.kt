package com.ct.base

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

fun n(s: String): Double = s.trim().replace(",", ".").toDoubleOrNull() ?: 0.0

class Equip(name: String, price: String, years: String) {
    var name by mutableStateOf(name)
    var price by mutableStateOf(price)
    var years by mutableStateOf(years)
}

class Task(val name: String, val w: Int, done: Boolean = false) {
    var done by mutableStateOf(done)
}

class Client(val name: String, val project: String, val total: Double) {
    val pays = mutableStateListOf<Pair<String, Double>>()
    val mods = mutableStateListOf<Pair<String, Double>>()
    val tasks = listOf(
        Task("Levantamiento de requisitos", 30),
        Task("Diseño de interfaces", 35),
        Task("Desarrollo del módulo principal", 25),
        Task("Pruebas y ajustes", 10)
    )
    val progress: Int get() = tasks.filter { it.done }.sumOf { it.w }
    val owed: Double get() = total + mods.sumOf { it.second } - pays.sumOf { it.second }
}

class QuoteItem(val client: String, val project: String, val total: Double)

object Store {
    // Calculadora de costo por hora
    val equips = mutableStateListOf(Equip("Computadora", "25000", "4"))
    var light by mutableStateOf("300")
    var internet by mutableStateOf("400")
    var rent by mutableStateOf("0")
    var soft by mutableStateOf("500")
    var other by mutableStateOf("0")
    var hours by mutableStateOf("100")
    var salary by mutableStateOf("20000")
    var margin by mutableStateOf("20")

    fun equipPerHour(e: Equip): Double {
        val h = n(hours)
        val y = n(e.years)
        return if (h <= 0 || y <= 0) 0.0 else n(e.price) / (y * 12 * h)
    }

    val equipHour: Double get() = equips.sumOf { equipPerHour(it) }
    val spaceHour: Double
        get() {
            val h = n(hours)
            return if (h <= 0) 0.0 else (n(light) + n(internet) + n(rent) + n(soft) + n(other)) / h
        }
    val workHour: Double
        get() {
            val h = n(hours)
            return if (h <= 0) 0.0 else n(salary) / h
        }
    val operHour: Double get() = equipHour + spaceHour
    val costHour: Double get() = operHour + workHour
    val rate: Double get() = costHour * (1 + n(margin) / 100)

    // Clientes, pagos y cotizaciones
    val clients = mutableStateListOf(
        Client("Café Central", "App de pedidos", 18000.0).apply {
            pays.add("Anticipo" to 5000.0)
            pays.add("Segundo pago" to 7000.0)
            mods.add("Agregar módulo de reportes con gráficos." to 1500.0)
            tasks[0].done = true
            tasks[1].done = true
        },
        Client("Dra. Ramírez", "Página web del consultorio", 8000.0).apply {
            pays.add("Anticipo" to 4000.0)
        }
    )
    var cur by mutableStateOf(0)
    val quotes = mutableStateListOf<QuoteItem>()
    val owedTotal: Double get() = clients.sumOf { it.owed }
}
