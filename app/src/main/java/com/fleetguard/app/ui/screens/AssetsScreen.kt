@file:OptIn(ExperimentalMaterial3Api::class)

package com.fleetguard.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fleetguard.app.data.AssetEntity
import com.fleetguard.app.ui.ChoiceChips
import com.fleetguard.app.ui.EmptyState
import com.fleetguard.app.ui.FgCard
import com.fleetguard.app.ui.Screen
import com.fleetguard.app.ui.levelColor
import com.fleetguard.app.ui.theme.TextSecondary
import com.fleetguard.app.util.Kinds
import com.fleetguard.app.util.assetLevel
import com.fleetguard.app.util.km
import com.fleetguard.app.util.levelLabel
import com.fleetguard.app.vm.AppViewModel

@Composable
fun AssetsScreen(vm: AppViewModel, onOpen: (Long) -> Unit, onAdd: () -> Unit) {
    val assets by vm.assets.collectAsStateWithLifecycle()
    val allPlans by vm.allPlans.collectAsStateWithLifecycle()
    val plansByAsset = allPlans.groupBy { it.assetId }
    var filter by remember { mutableStateOf("ALL") }

    val fleets = assets.map { it.fleetName }.filter { it.isNotBlank() }.distinct()
    val options = listOf("ALL" to "Todos", "VEH" to "Vehículos", "MAQ" to "Máquinas") + fleets.map { "F:$it" to it }
    val shown = assets.filter {
        when {
            filter == "VEH" -> it.kind != Kinds.MACHINE
            filter == "MAQ" -> it.kind == Kinds.MACHINE
            filter.startsWith("F:") -> it.fleetName == filter.removePrefix("F:")
            else -> true
        }
    }

    Screen(
        title = "Mis activos",
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd, containerColor = Color.White, contentColor = Color.Black) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar activo")
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad)) {
            ChoiceChips(
                options = options,
                selected = filter,
                onSelect = { filter = it },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
            if (shown.isEmpty()) {
                EmptyState("Aún no hay activos", "Toca + para registrar tu primer vehículo o máquina.")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(shown, key = { it.id }) { a ->
                        AssetRow(a, assetLevel(a, plansByAsset[a.id].orEmpty())) { onOpen(a.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AssetRow(a: AssetEntity, level: Int, onClick: () -> Unit) {
    FgCard(Modifier.fillMaxWidth(), onClick = onClick) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text("${a.brand} ${a.model}${a.year?.let { " · $it" } ?: ""}", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text(
                    "${Kinds.label(a.kind)} · ${a.plate.ifBlank { "Sin placa" }}" +
                        (if (a.fleetName.isNotBlank()) " · ${a.fleetName}" else "") +
                        (if (a.unitNumber.isNotBlank()) " #${a.unitNumber}" else ""),
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(a.mileageKm.km(), fontWeight = FontWeight.SemiBold)
                Text(levelLabel(level), color = levelColor(level), fontSize = 12.sp)
            }
        }
    }
}
