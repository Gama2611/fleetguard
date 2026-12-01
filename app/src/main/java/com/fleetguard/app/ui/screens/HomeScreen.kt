@file:OptIn(ExperimentalMaterial3Api::class)

package com.fleetguard.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fleetguard.app.data.AssetEntity
import com.fleetguard.app.ui.FgCard
import com.fleetguard.app.ui.LogoImage
import com.fleetguard.app.ui.SectionLabel
import com.fleetguard.app.ui.StatTile
import com.fleetguard.app.ui.levelColor
import com.fleetguard.app.ui.theme.StatusWarn
import com.fleetguard.app.ui.theme.TextSecondary
import com.fleetguard.app.ui.theme.TextTertiary
import com.fleetguard.app.util.Kinds
import com.fleetguard.app.util.alertsFor
import com.fleetguard.app.util.assetLevel
import com.fleetguard.app.util.money
import com.fleetguard.app.util.startOfMonth
import com.fleetguard.app.vm.AppViewModel

private data class HomeAlert(val asset: AssetEntity, val level: Int, val text: String)

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onOpenAsset: (Long) -> Unit,
    onGoto: (String) -> Unit,
    onPlans: () -> Unit,
    onGuide: () -> Unit
) {
    val assets by vm.assets.collectAsStateWithLifecycle()
    val fuel by vm.allFuel.collectAsStateWithLifecycle()
    val allPlans by vm.allPlans.collectAsStateWithLifecycle()

    val monthStart = remember { startOfMonth() }
    val plansByAsset = allPlans.groupBy { it.assetId }
    val monthFuel = fuel.filter { it.createdAt >= monthStart }
    val spend = monthFuel.sumOf { it.liters * it.pricePerLiter }
    val withAlerts = assets.count { assetLevel(it, plansByAsset[it.id].orEmpty()) >= 1 }

    val alerts = assets
        .flatMap { a -> alertsFor(a, plansByAsset[a.id].orEmpty()).map { HomeAlert(a, it.level, it.text) } }
        .sortedByDescending { it.level }
        .take(8)

    val fleets = assets.filter { it.fleetName.isNotBlank() }.groupBy { it.fleetName }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                LogoImage(Modifier.fillMaxWidth(0.62f), alignment = Alignment.CenterStart)
                Text("GAMA Flota", fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                Text("Mantenimiento, consumo y diagnóstico de tus activos", color = TextSecondary, fontSize = 14.sp)
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile("VEHÍCULOS", "${assets.count { it.kind != Kinds.MACHINE }}", Modifier.weight(1f))
                StatTile("MÁQUINAS", "${assets.count { it.kind == Kinds.MACHINE }}", Modifier.weight(1f))
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(
                    "CON ALERTAS", "$withAlerts", Modifier.weight(1f),
                    accent = if (withAlerts > 0) StatusWarn else null
                )
                StatTile("COMBUSTIBLE (MES)", money(spend), Modifier.weight(1f))
            }
        }

        if (assets.isEmpty()) {
            item {
                FgCard(Modifier.fillMaxWidth(), onClick = { onGoto("assets") }) {
                    Text("Empieza aquí", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Registra tu primer vehículo o máquina en Activos. Mientras más datos tenga la ficha, mejores serán las alertas y las recomendaciones de la IA.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }

        if (fleets.isNotEmpty()) {
            item { SectionLabel("FLOTAS") }
            items(fleets.entries.toList(), key = { "fleet${it.key}" }) { entry ->
                val ids = entry.value.map { it.id }.toSet()
                val alertCount = entry.value.count { assetLevel(it, plansByAsset[it.id].orEmpty()) >= 1 }
                val fleetSpend = monthFuel.filter { it.assetId in ids }.sumOf { it.liters * it.pricePerLiter }
                FgCard(Modifier.fillMaxWidth(), onClick = { onGoto("assets") }) {
                    Text(entry.key, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${entry.value.size} unidades · $alertCount con alertas · combustible mes ${money(fleetSpend)}",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }

        if (alerts.isNotEmpty()) {
            item { SectionLabel("ALERTAS DE MANTENIMIENTO") }
            items(alerts, key = { "al${it.asset.id}${it.text}" }) { al ->
                FgCard(Modifier.fillMaxWidth(), onClick = { onOpenAsset(al.asset.id) }) {
                    Text("${al.asset.brand} ${al.asset.model}${if (al.asset.unitNumber.isNotBlank()) " · ${al.asset.unitNumber}" else ""}", fontWeight = FontWeight.SemiBold)
                    Text(al.text, color = levelColor(al.level), fontSize = 13.sp)
                }
            }
        }

        item { SectionLabel("ACCESOS RÁPIDOS") }
        item { QuickAction("Mis activos", "Vehículos, flotas y máquinas") { onGoto("assets") } }
        item { QuickAction("Escanear OBD-II", "Códigos de falla y datos en vivo") { onGoto("obd") } }
        item { QuickAction("Mecánico virtual", "Consulta con IA usando los datos de tu activo") { onGoto("ai") } }
        item { QuickAction("Guía de usuario", "Aprende a sacarle el máximo provecho") { onGuide() } }
        item { QuickAction("Planes y suscripción", "Individual o empresarial") { onPlans() } }
    }
}

@Composable
private fun QuickAction(title: String, subtitle: String, onClick: () -> Unit) {
    FgCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Text(title, fontWeight = FontWeight.SemiBold, color = Color.White)
        Text(subtitle, fontSize = 13.sp, color = TextTertiary)
    }
}
