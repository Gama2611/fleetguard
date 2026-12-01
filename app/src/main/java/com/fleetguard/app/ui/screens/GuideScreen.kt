@file:OptIn(ExperimentalMaterial3Api::class)

package com.fleetguard.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fleetguard.app.ui.FgCard
import com.fleetguard.app.ui.GhostButton
import com.fleetguard.app.ui.LogoImage
import com.fleetguard.app.ui.PrimaryButton
import com.fleetguard.app.ui.Screen
import com.fleetguard.app.ui.theme.StatusWarn
import com.fleetguard.app.ui.theme.TextSecondary
import com.fleetguard.app.ui.theme.TextTertiary

private data class GuideItem(val title: String, val body: String)

private val guide = listOf(
    GuideItem(
        "1. Primeros pasos",
        "Ve a Activos y toca + para registrar un vehículo (carro, camioneta, moto, camión, gandola) o una máquina. " +
            "Completa la ficha lo mejor posible: combustible, motor, aceite, neumáticos, flota, unidad y fechas de seguro y documentos. " +
            "Mientras más datos tenga, más precisas serán las alertas y las respuestas del Mecánico virtual."
    ),
    GuideItem(
        "2. Plan de mantenimiento",
        "Cada activo tiene tareas con intervalo por kilometraje (u horas) y/o por días. Al crear el activo puedes cargar un plan sugerido y " +
            "luego ajustarlo al manual del fabricante. Cuando hagas un servicio, abre la tarea y toca \"Marcar como realizado\": " +
            "se reinician los contadores y se guarda el registro en el Historial. Las tareas próximas o vencidas aparecen en Inicio."
    ),
    GuideItem(
        "3. Mantén actualizado el kilometraje",
        "El estado del plan depende del kilometraje u horas actuales. Se actualiza solo al registrar tanqueadas o servicios, " +
            "y también puedes cambiarlo con \"Actualizar valor\" en el detalle del activo."
    ),
    GuideItem(
        "4. Combustible y consumo",
        "En la pestaña Consumo registra cada tanqueada con litros, precio y kilometraje. Con dos o más tanqueadas la app calcula el rendimiento (km/L) " +
            "y el costo por km. Para mayor precisión llena el tanque en cada carga. Una caída sostenida del rendimiento puede indicar un problema mecánico."
    ),
    GuideItem(
        "5. Historial de fallas y partes",
        "En la pestaña Historial registra fallas y cambios de partes con severidad, costo y kilometraje. Marca como resuelto cuando se repare. " +
            "Si es un servicio preventivo, activa la casilla para reiniciar el contador."
    ),
    GuideItem(
        "6. Escaneo OBD-II",
        "Conecta un adaptador ELM327 Bluetooth al puerto OBD-II del vehículo, pon la llave en ON y empareja el adaptador en los ajustes de Bluetooth " +
            "del teléfono (PIN 1234 o 0000). Luego abre la pestaña OBD-II, elígelo, lee los códigos de falla y observa los datos en vivo. " +
            "Guarda el diagnóstico en el historial del vehículo y consúltalo con la IA. Borrar códigos no repara la falla: si persiste, el código volverá."
    ),
    GuideItem(
        "7. Máquinas y PLC",
        "Registra la máquina como activo tipo Máquina y configura el endpoint HTTP del PLC o gateway (debe responder JSON por GET). " +
            "En la pestaña PLC puedes leer los valores manualmente o cada 5 segundos y guardar lecturas en el historial. " +
            "Para máquinas, el contador se maneja en horas de uso."
    ),
    GuideItem(
        "8. Flotas de empresa",
        "Escribe el mismo nombre de flota o planta en varios activos. En Inicio verás un resumen por flota (unidades, alertas y combustible del mes) " +
            "y en Activos podrás filtrar por flota. Usa los campos Unidad y Conductor asignado para identificar cada equipo."
    ),
    GuideItem(
        "9. Mecánico virtual (IA)",
        "En Ajustes pega tu propia clave de API de Gemini, ChatGPT, Claude o DeepSeek y toca Probar. Luego, en la pestaña Mecánico IA, elige el proveedor " +
            "y el activo. La IA recibe la ficha, el plan de mantenimiento, documentos, consumos y el último diagnóstico para verificar tiempos de servicio " +
            "y detectar consumos anormales. Sus respuestas son orientativas."
    ),
    GuideItem(
        "10. Privacidad y seguridad",
        "Tus datos se guardan en este teléfono. Las claves de API se guardan cifradas. Solo cuando consultas a la IA se envía el contexto del activo seleccionado " +
            "al proveedor que elegiste. No compartas tus claves con nadie."
    ),
    GuideItem(
        "Aviso importante",
        "GAMA Flota es una herramienta de apoyo. No reemplaza el manual del fabricante ni la revisión de un técnico calificado. " +
            "Ante fallas críticas (frenos, dirección, sobrecalentamiento) detén el vehículo y acude a un taller."
    )
)

@Composable
fun GuideScreen(onBack: () -> Unit) {
    Screen(title = "Guía de usuario", onBack = onBack) { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            guide.forEach { g ->
                FgCard(Modifier.fillMaxWidth()) {
                    Text(g.title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(g.body, color = TextSecondary, fontSize = 14.sp)
                }
            }
        }
    }
}

private val onboardingPages = listOf(
    GuideItem("Todo tu mantenimiento en un solo lugar", "Registra vehículos, flotas y máquinas con su ficha técnica, documentos y plan de mantenimiento."),
    GuideItem("Alertas a tiempo", "Controla servicios por kilometraje y por días, vencimiento de seguro y documentos, y el rendimiento de combustible."),
    GuideItem("Diagnóstico OBD-II y PLC", "Lee códigos de falla y datos en vivo con un adaptador ELM327, y monitorea máquinas con un endpoint JSON."),
    GuideItem("Mecánico virtual con IA", "Usa Gemini, ChatGPT, Claude o DeepSeek con tu propia clave. La IA conoce el historial de tu activo para ayudarte mejor.")
)

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val last = page == onboardingPages.size - 1
    val item = onboardingPages[page]
    Screen(title = "") { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                LogoImage(Modifier.fillMaxWidth(0.8f))
                Spacer(Modifier.height(28.dp))
                Text("GAMA Flota", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(20.dp))
                Text(item.title, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(item.body, color = TextSecondary, fontSize = 15.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(20.dp))
                Text("${page + 1} / ${onboardingPages.size}", color = TextTertiary, fontSize = 12.sp)
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryButton(if (last) "Comenzar" else "Siguiente") {
                    if (last) onFinish() else page += 1
                }
                if (!last) GhostButton("Omitir") { onFinish() }
            }
        }
    }
}
