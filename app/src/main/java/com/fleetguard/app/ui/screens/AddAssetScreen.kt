@file:OptIn(ExperimentalMaterial3Api::class)

package com.fleetguard.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fleetguard.app.data.AssetEntity
import com.fleetguard.app.ui.ChoiceChips
import com.fleetguard.app.ui.FgField
import com.fleetguard.app.ui.PrimaryButton
import com.fleetguard.app.ui.Screen
import com.fleetguard.app.ui.SectionLabel
import com.fleetguard.app.ui.theme.TextTertiary
import com.fleetguard.app.util.Kinds
import com.fleetguard.app.util.parseDate
import com.fleetguard.app.util.toNum
import com.fleetguard.app.vm.AppViewModel

val FuelTypes = listOf("Gasolina", "Diésel", "Gas (GNV/GLP)", "Eléctrico", "Híbrido")
val Transmissions = listOf("Manual", "Automática")

@Composable
fun AddAssetScreen(vm: AppViewModel, onBack: () -> Unit) {
    var kind by remember { mutableStateOf("CARRO") }
    var brand by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var plate by remember { mutableStateOf("") }
    var vin by remember { mutableStateOf("") }
    var color by remember { mutableStateOf("") }
    var fuelType by remember { mutableStateOf("") }
    var tank by remember { mutableStateOf("") }
    var engine by remember { mutableStateOf("") }
    var transmission by remember { mutableStateOf("") }
    var oil by remember { mutableStateOf("") }
    var tires by remember { mutableStateOf("") }
    var fleet by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("") }
    var driver by remember { mutableStateOf("") }
    var insurance by remember { mutableStateOf("") }
    var registration by remember { mutableStateOf("") }
    var inspection by remember { mutableStateOf("") }
    var mileage by remember { mutableStateOf("") }
    var suggested by remember { mutableStateOf(true) }
    var plcUrl by remember { mutableStateOf("") }
    var plcToken by remember { mutableStateOf("") }
    val isMachine = kind == Kinds.MACHINE

    Screen(title = "Nuevo activo", onBack = onBack) { pad ->
        Column(
            Modifier
                .padding(pad)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionLabel("TIPO")
            ChoiceChips(
                options = Kinds.all.map { it to Kinds.label(it) },
                selected = kind,
                onSelect = { kind = it }
            )

            SectionLabel("IDENTIFICACIÓN")
            FgField(brand, { brand = it }, "Marca")
            FgField(model, { model = it }, "Modelo")
            FgField(year, { year = it }, "Año", keyboard = KeyboardType.Number)
            FgField(plate, { plate = it }, if (isMachine) "Serial / código interno" else "Placa")
            if (!isMachine) {
                FgField(vin, { vin = it }, "VIN / serial de carrocería (opcional)")
                FgField(color, { color = it }, "Color (opcional)")
            }

            if (!isMachine) {
                SectionLabel("DATOS TÉCNICOS (ayudan a la IA)")
                ChoiceChips(FuelTypes.map { it to it }, fuelType, { fuelType = it })
                FgField(tank, { tank = it }, "Capacidad del tanque (litros)", keyboard = KeyboardType.Decimal)
                FgField(engine, { engine = it }, "Motor (ej. 2.0L 4 cilindros, 150 cc)")
                ChoiceChips(Transmissions.map { it to it }, transmission, { transmission = it })
                FgField(oil, { oil = it }, "Aceite recomendado (ej. 5W-30 sintético)")
                FgField(tires, { tires = it }, "Medida de neumáticos (ej. 205/55 R16)")
            }

            SectionLabel("FLOTA / EMPRESA (opcional)")
            FgField(fleet, { fleet = it }, "Nombre de la flota o planta")
            FgField(unit, { unit = it }, "Número de unidad / código interno")
            if (!isMachine) FgField(driver, { driver = it }, "Conductor asignado")

            if (!isMachine) {
                SectionLabel("DOCUMENTOS (formato dd/mm/aaaa)")
                FgField(insurance, { insurance = it }, "Vencimiento del seguro")
                FgField(registration, { registration = it }, "Vencimiento de documentos de circulación")
                FgField(inspection, { inspection = it }, "Vencimiento de inspección técnica")
            }

            SectionLabel("MANTENIMIENTO")
            FgField(
                mileage, { mileage = it },
                if (isMachine) "Horas de uso actuales" else "Kilometraje actual",
                keyboard = KeyboardType.Decimal
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = suggested, onCheckedChange = { suggested = it })
                Text("Crear plan de mantenimiento sugerido (editable)", fontSize = 14.sp)
            }
            Text(
                "El plan sugerido es orientativo. Ajusta intervalos según el manual del fabricante.",
                color = TextTertiary,
                fontSize = 12.sp
            )

            if (isMachine) {
                SectionLabel("INTEGRACIÓN PLC (opcional)")
                FgField(plcUrl, { plcUrl = it }, "Endpoint HTTP del PLC (ej. http://192.168.1.50/api/data)", keyboard = KeyboardType.Uri)
                FgField(plcToken, { plcToken = it }, "Token Bearer (opcional)", password = true)
            }

            Spacer(Modifier.height(4.dp))
            PrimaryButton(
                text = "Guardar",
                enabled = brand.isNotBlank() && model.isNotBlank()
            ) {
                val km = mileage.toNum()
                vm.addAsset(
                    AssetEntity(
                        kind = kind,
                        brand = brand.trim(),
                        model = model.trim(),
                        year = year.trim().toIntOrNull(),
                        plate = plate.trim(),
                        vin = vin.trim(),
                        mileageKm = km,
                        serviceIntervalKm = 0.0,
                        lastServiceKm = km,
                        plcUrl = plcUrl.trim(),
                        plcToken = plcToken.trim(),
                        createdAt = System.currentTimeMillis(),
                        fuelType = fuelType,
                        tankLiters = tank.toNum(),
                        engine = engine.trim(),
                        transmission = transmission,
                        color = color.trim(),
                        oilType = oil.trim(),
                        tireSize = tires.trim(),
                        fleetName = fleet.trim(),
                        unitNumber = unit.trim(),
                        driver = driver.trim(),
                        insuranceExpiry = parseDate(insurance),
                        registrationExpiry = parseDate(registration),
                        inspectionExpiry = parseDate(inspection)
                    ),
                    withSuggestedPlans = suggested,
                    onDone = onBack
                )
            }
        }
    }
}
