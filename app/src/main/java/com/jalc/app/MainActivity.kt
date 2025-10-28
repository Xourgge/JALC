package com.jalc.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jalc.app.data.HolidayDatabase
import com.jalc.app.util.DateUtils
import java.time.LocalDate
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = HolidayDatabase.getInstance(applicationContext)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppContent(db)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppContent(db: HolidayDatabase) {
    val holidayDao = db.holidayDao()
    val scope = rememberCoroutineScope()

    val holidaysFlow = remember { holidayDao.getAll() }
    var holidays by remember { mutableStateOf<List<com.jalc.app.data.Holiday>>(emptyList()) }
    LaunchedEffect(Unit) {
        holidaysFlow.collectLatest { list -> holidays = list }
    }

    val holidaysSet = remember(holidays) { holidays.map { Pair(it.day, it.month) }.toSet() }

    var selectedTab by remember { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Sumar días hábiles") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Entre dos fechas") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Feriados") })
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (selectedTab) {
            0 -> {
                var startText by remember { mutableStateOf(LocalDate.now().toString()) }
                var daysText by remember { mutableStateOf("1") }
                var result by remember { mutableStateOf("") }

                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = startText, onValueChange = { startText = it }, label = { Text("Fecha inicio (YYYY-MM-DD)") })
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = daysText, onValueChange = { daysText = it }, label = { Text("Días hábiles a sumar") })
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = {
                        try {
                            val start = LocalDate.parse(startText)
                            val days = daysText.toInt()
                            val res = DateUtils.addBusinessDays(start, days, holidaysSet)
                            result = DateUtils.formatToSpanish(res)
                        } catch (e: Exception) { result = "Entrada inválida" }
                    }) { Text("Calcular") }

                    Spacer(Modifier.height(12.dp))
                    Text(text = if (result.isEmpty()) "Resultado aquí" else result, style = MaterialTheme.typography.titleMedium)
                }
            }

            1 -> {
                var startText by remember { mutableStateOf(LocalDate.now().minusDays(7).toString()) }
                var endText by remember { mutableStateOf(LocalDate.now().toString()) }
                var businessResult by remember { mutableStateOf("") }
                var totalResult by remember { mutableStateOf("") }

                Column {
                    OutlinedTextField(value = startText, onValueChange = { startText = it }, label = { Text("Fecha inicio (YYYY-MM-DD)") })
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = endText, onValueChange = { endText = it }, label = { Text("Fecha fin (YYYY-MM-DD)") })
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = {
                        try {
                            val start = LocalDate.parse(startText)
                            val end = LocalDate.parse(endText)
                            val business = DateUtils.businessDaysBetween(start, end, holidaysSet)
                            val total = java.time.temporal.ChronoUnit.DAYS.between(start, end) + 1
                            businessResult = "$business días hábiles"
                            totalResult = "$total días totales"
                        } catch (e: Exception) {
                            businessResult = "Entrada inválida"; totalResult = ""
                        }
                    }) { Text("Calcular") }

                    Spacer(Modifier.height(12.dp))
                    if (businessResult.isNotEmpty()) Text(businessResult)
                    if (totalResult.isNotEmpty()) Text(totalResult)
                }
            }

            2 -> {
                var dayText by remember { mutableStateOf(1) }
                var monthText by remember { mutableStateOf(1) }
                var labelText by remember { mutableStateOf("") }

                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = dayText.toString(), onValueChange = { dayText = it.toIntOrNull() ?: dayText }, label = { Text("Día") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = monthText.toString(), onValueChange = { monthText = it.toIntOrNull() ?: monthText }, label = { Text("Mes") }, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = labelText, onValueChange = { labelText = it }, label = { Text("Etiqueta (opcional)") })
                    Spacer(Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val holidayDao = db.holidayDao()
                        Button(onClick = {
                            scope.launch {
                                val h = com.jalc.app.data.Holiday(day = dayText, month = monthText, label = labelText.takeIf { it.isNotBlank() })
                                holidayDao.insert(h)
                            }
                        }) { Text("Agregar") }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Lista de feriados (día/mes)")
                    Spacer(Modifier.height(8.dp))

                    holidays.forEach {
                        Text("${it.day}/${it.month} ${it.label ?: ""}")
                    }
                }
            }
        }
    }
}
