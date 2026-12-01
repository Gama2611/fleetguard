package com.fleetguard.app.vm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fleetguard.app.FleetGuardApp
import com.fleetguard.app.data.AssetEntity
import com.fleetguard.app.data.DiagnosticEntity
import com.fleetguard.app.data.FuelLogEntity
import com.fleetguard.app.data.MaintenanceEntity
import com.fleetguard.app.data.ServicePlanEntity
import com.fleetguard.app.util.PlanTemplates
import com.fleetguard.app.util.Severity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = (app as FleetGuardApp).db.dao()

    private fun <T> Flow<T>.share(initial: T): StateFlow<T> =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)

    val assets: StateFlow<List<AssetEntity>> = dao.assets().share(emptyList())
    val openIssues: StateFlow<List<MaintenanceEntity>> = dao.openMaintenance().share(emptyList())
    val allFuel: StateFlow<List<FuelLogEntity>> = dao.allFuel().share(emptyList())
    val allPlans: StateFlow<List<ServicePlanEntity>> = dao.allPlans().share(emptyList())

    fun asset(id: Long): Flow<AssetEntity?> = dao.asset(id)
    fun maintenance(id: Long): Flow<List<MaintenanceEntity>> = dao.maintenance(id)
    fun fuel(id: Long): Flow<List<FuelLogEntity>> = dao.fuelLogs(id)
    fun diagnostics(id: Long): Flow<List<DiagnosticEntity>> = dao.diagnostics(id)
    fun plans(id: Long): Flow<List<ServicePlanEntity>> = dao.plans(id)

    fun addAsset(a: AssetEntity, withSuggestedPlans: Boolean = false, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val id = dao.insertAsset(a)
            if (withSuggestedPlans) insertSuggested(id, a)
            onDone()
        }
    }

    private suspend fun insertSuggested(assetId: Long, a: AssetEntity) {
        val now = System.currentTimeMillis()
        for (t in PlanTemplates.forKind(a.kind)) {
            dao.insertPlan(
                ServicePlanEntity(
                    assetId = assetId,
                    name = t.name,
                    intervalKm = t.km,
                    intervalDays = t.days,
                    lastDoneKm = a.mileageKm,
                    lastDoneAt = now,
                    createdAt = now
                )
            )
        }
    }

    fun addSuggestedPlans(a: AssetEntity) {
        viewModelScope.launch { insertSuggested(a.id, a) }
    }

    fun addPlan(p: ServicePlanEntity) {
        viewModelScope.launch { dao.insertPlan(p) }
    }

    fun deletePlan(id: Long) {
        viewModelScope.launch { dao.deletePlan(id) }
    }

    /** Marca la tarea como realizada: reinicia contadores, crea registro preventivo y actualiza km. */
    fun markPlanDone(p: ServicePlanEntity, km: Double) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            dao.updatePlan(p.copy(lastDoneKm = km, lastDoneAt = now))
            dao.insertMaintenance(
                MaintenanceEntity(
                    assetId = p.assetId,
                    title = "Servicio: ${p.name}",
                    description = "",
                    part = "",
                    costUsd = 0.0,
                    severity = Severity.INFO,
                    resolved = true,
                    preventive = true,
                    mileageKm = km,
                    createdAt = now
                )
            )
            val a = dao.assetOnce(p.assetId) ?: return@launch
            if (km > a.mileageKm) dao.updateAsset(a.copy(mileageKm = km))
        }
    }

    fun updateAsset(a: AssetEntity) {
        viewModelScope.launch { dao.updateAsset(a) }
    }

    fun deleteAsset(id: Long) {
        viewModelScope.launch { dao.deleteAsset(id) }
    }

    fun addMaintenance(m: MaintenanceEntity) {
        viewModelScope.launch {
            dao.insertMaintenance(m)
            val a = dao.assetOnce(m.assetId) ?: return@launch
            var updated = a
            if (m.mileageKm > updated.mileageKm) updated = updated.copy(mileageKm = m.mileageKm)
            if (m.preventive) {
                val base = if (m.mileageKm > 0) m.mileageKm else updated.mileageKm
                updated = updated.copy(lastServiceKm = base)
            }
            if (updated != a) dao.updateAsset(updated)
        }
    }

    fun setResolved(id: Long, resolved: Boolean) {
        viewModelScope.launch { dao.setResolved(id, resolved) }
    }

    fun deleteMaintenance(id: Long) {
        viewModelScope.launch { dao.deleteMaintenance(id) }
    }

    fun addFuel(f: FuelLogEntity) {
        viewModelScope.launch {
            dao.insertFuel(f)
            val a = dao.assetOnce(f.assetId) ?: return@launch
            if (f.mileageKm > a.mileageKm) dao.updateAsset(a.copy(mileageKm = f.mileageKm))
        }
    }

    fun deleteFuel(id: Long) {
        viewModelScope.launch { dao.deleteFuel(id) }
    }

    fun saveDiagnostic(d: DiagnosticEntity) {
        viewModelScope.launch { dao.insertDiagnostic(d) }
    }

    fun deleteDiagnostic(id: Long) {
        viewModelScope.launch { dao.deleteDiagnostic(id) }
    }
}
