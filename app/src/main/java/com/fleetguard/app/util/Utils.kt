package com.fleetguard.app.util

import com.fleetguard.app.data.AssetEntity
import com.fleetguard.app.data.FuelLogEntity
import com.fleetguard.app.data.ServicePlanEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Kinds {
    const val MACHINE = "MAQUINA"
    val vehicleKinds = listOf("CARRO", "MOTO", "CAMION", "GANDOLA")
    val all = vehicleKinds + MACHINE

    fun label(kind: String): String = when (kind) {
        "CARRO" -> "Carro"
        "MOTO" -> "Moto"
        "CAMION" -> "Camión"
        "GANDOLA" -> "Gandola"
        MACHINE -> "Máquina"
        else -> kind
    }
}

object Severity {
    const val INFO = "INFO"
    const val ADVERTENCIA = "ADVERTENCIA"
    const val CRITICO = "CRITICO"
    val all = listOf(INFO, ADVERTENCIA, CRITICO)

    fun label(s: String): String = when (s) {
        INFO -> "Informativo"
        ADVERTENCIA -> "Advertencia"
        CRITICO -> "Crítico"
        else -> s
    }
}

fun AssetEntity.isMachine(): Boolean = kind == Kinds.MACHINE

fun String.toNum(): Double = replace(',', '.').trim().toDoubleOrNull() ?: 0.0

fun formatDate(ts: Long): String = SimpleDateFormat("dd MMM yyyy", Locale("es")).format(Date(ts))

fun formatDateTime(ts: Long): String = SimpleDateFormat("dd MMM yyyy HH:mm", Locale("es")).format(Date(ts))

fun Double.km(): String = String.format(Locale.US, "%,.0f", this)

fun Double.dec(decimals: Int = 1): String = String.format(Locale.US, "%.${decimals}f", this)

fun money(v: Double): String = "$" + String.format(Locale.US, "%,.2f", v)

fun startOfMonth(): Long {
    val c = Calendar.getInstance()
    c.set(Calendar.DAY_OF_MONTH, 1)
    c.set(Calendar.HOUR_OF_DAY, 0)
    c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0)
    c.set(Calendar.MILLISECOND, 0)
    return c.timeInMillis
}

/** Km (u horas) restantes para el próximo servicio; negativo = vencido; null = sin intervalo. */
fun serviceRemainingKm(a: AssetEntity): Double? =
    if (a.serviceIntervalKm > 0) a.serviceIntervalKm - (a.mileageKm - a.lastServiceKm) else null

data class FuelStats(val kmPerLiter: Double?, val totalSpent: Double, val costPerKm: Double?)

fun fuelStats(logs: List<FuelLogEntity>): FuelStats {
    val total = logs.sumOf { it.liters * it.pricePerLiter }
    val asc = logs.filter { it.mileageKm > 0 }.sortedBy { it.mileageKm }
    if (asc.size < 2) return FuelStats(null, total, null)
    val km = asc.last().mileageKm - asc.first().mileageKm
    val liters = asc.drop(1).sumOf { it.liters }
    val cost = asc.drop(1).sumOf { it.liters * it.pricePerLiter }
    val kpl = if (liters > 0 && km > 0) km / liters else null
    val cpk = if (km > 0) cost / km else null
    return FuelStats(kpl, total, cpk)
}

// ------------------------------------------------------------ Plan de mantenimiento

const val DAY_MS = 86_400_000L

/** Plantillas orientativas: ajústalas siempre al manual del fabricante. */
object PlanTemplates {
    data class T(val name: String, val km: Double, val days: Int)

    fun forKind(kind: String): List<T> = when (kind) {
        "MOTO" -> listOf(
            T("Aceite y filtro", 3000.0, 180),
            T("Lubricación de cadena", 1000.0, 0),
            T("Filtro de aire", 6000.0, 365),
            T("Revisión de frenos", 8000.0, 365),
            T("Bujía", 8000.0, 0),
            T("Neumáticos (presión y desgaste)", 0.0, 30)
        )
        "CAMION", "GANDOLA" -> listOf(
            T("Aceite y filtro de motor", 15000.0, 180),
            T("Filtro de combustible / separador", 20000.0, 180),
            T("Filtro de aire", 30000.0, 365),
            T("Frenos (zapatas / tambores)", 20000.0, 90),
            T("Engrase de chasis y quinta rueda", 5000.0, 0),
            T("Neumáticos (rotación y presión)", 10000.0, 30),
            T("Refrigerante", 0.0, 730),
            T("Batería", 0.0, 365)
        )
        Kinds.MACHINE -> listOf(
            T("Lubricación", 500.0, 0),
            T("Cambio de filtros", 1000.0, 0),
            T("Inspección general", 0.0, 90),
            T("Calibración de sensores", 0.0, 180)
        )
        else -> listOf(
            T("Aceite y filtro de aceite", 5000.0, 180),
            T("Filtro de aire", 15000.0, 365),
            T("Filtro de combustible", 20000.0, 0),
            T("Frenos (pastillas y discos)", 20000.0, 365),
            T("Rotación de neumáticos", 10000.0, 0),
            T("Batería", 0.0, 730),
            T("Refrigerante", 40000.0, 730)
        )
    }
}

/** level: 0 = al día, 1 = próximo, 2 = vencido */
data class PlanStatus(val plan: ServicePlanEntity, val remainingKm: Double?, val remainingDays: Long?, val level: Int)

fun planStatus(p: ServicePlanEntity, currentKm: Double, now: Long = System.currentTimeMillis()): PlanStatus {
    val remKm: Double? = if (p.intervalKm > 0) p.intervalKm - (currentKm - p.lastDoneKm) else null
    val remDays: Long? = if (p.intervalDays > 0) p.intervalDays - (now - p.lastDoneAt) / DAY_MS else null
    var level = 0
    if (remKm != null) {
        val l = if (remKm < 0) 2 else if (remKm <= maxOf(300.0, p.intervalKm * 0.1)) 1 else 0
        level = maxOf(level, l)
    }
    if (remDays != null) {
        val l = if (remDays < 0) 2 else if (remDays <= 15) 1 else 0
        level = maxOf(level, l)
    }
    return PlanStatus(p, remKm, remDays, level)
}

fun docLevel(expiry: Long, now: Long = System.currentTimeMillis()): Int {
    if (expiry <= 0) return 0
    val days = (expiry - now) / DAY_MS
    return if (days < 0) 2 else if (days <= 30) 1 else 0
}

fun assetLevel(a: AssetEntity, plans: List<ServicePlanEntity>): Int {
    val now = System.currentTimeMillis()
    var l = maxOf(docLevel(a.insuranceExpiry, now), docLevel(a.registrationExpiry, now), docLevel(a.inspectionExpiry, now))
    for (p in plans) l = maxOf(l, planStatus(p, a.mileageKm, now).level)
    return l
}

fun levelLabel(level: Int): String = when (level) {
    2 -> "Vencido"
    1 -> "Próximo"
    else -> "Al día"
}

data class Alert(val level: Int, val text: String)

fun alertsFor(a: AssetEntity, plans: List<ServicePlanEntity>): List<Alert> {
    val now = System.currentTimeMillis()
    val unit = if (a.isMachine()) "h" else "km"
    val out = mutableListOf<Alert>()
    for (p in plans) {
        val s = planStatus(p, a.mileageKm, now)
        if (s.level == 0) continue
        val parts = mutableListOf<String>()
        s.remainingKm?.let { parts.add(if (it < 0) "vencido por ${(-it).km()} $unit" else "faltan ${it.km()} $unit") }
        s.remainingDays?.let { parts.add(if (it < 0) "vencido hace ${-it} d" else "faltan $it d") }
        out.add(Alert(s.level, "${p.name}: ${parts.joinToString(" · ")}"))
    }
    val docs = listOf("Seguro" to a.insuranceExpiry, "Documentos" to a.registrationExpiry, "Inspección técnica" to a.inspectionExpiry)
    for ((name, ts) in docs) {
        val l = docLevel(ts, now)
        if (l > 0) {
            val d = (ts - now) / DAY_MS
            out.add(Alert(l, if (d < 0) "$name vencido hace ${-d} d" else "$name vence en $d d"))
        }
    }
    return out.sortedByDescending { it.level }
}

// ------------------------------------------------------------ Fechas dd/MM/aaaa

fun parseDate(s: String): Long {
    val t = s.trim()
    if (t.isEmpty()) return 0L
    return try {
        val f = SimpleDateFormat("dd/MM/yyyy", Locale.US)
        f.isLenient = false
        f.parse(t)?.time ?: 0L
    } catch (e: Exception) {
        0L
    }
}

fun dateField(ts: Long): String =
    if (ts <= 0) "" else SimpleDateFormat("dd/MM/yyyy", Locale.US).format(Date(ts))
