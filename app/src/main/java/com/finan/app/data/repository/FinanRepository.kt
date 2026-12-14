package com.finan.app.data.repository

import com.finan.app.data.models.Gasto
import com.finan.app.data.models.Ingreso
import com.finan.app.data.models.MetaAhorro
import com.finan.app.data.models.Presupuesto
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FinanRepository {

    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private fun uid(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Usuario no autenticado")
    }

    // --- INGRESOS ---
    suspend fun agregarIngreso(ingreso: Ingreso): Result<Unit> = runCatching {
        val doc = db.collection("ingresos").document()
        val data = ingreso.copy(id = doc.id, userId = uid())
        doc.set(data).await()
    }

    suspend fun obtenerIngresos(): Result<List<Ingreso>> = runCatching {
        val snap = db.collection("ingresos")
            .whereEqualTo("userId", uid())
            .get()
            .await()
        snap.toObjects(Ingreso::class.java).sortedByDescending { it.fecha }
    }

    suspend fun actualizarIngreso(ingreso: Ingreso): Result<Unit> = runCatching {
        db.collection("ingresos")
            .document(ingreso.id)
            .set(ingreso.copy(userId = uid()))
            .await()
    }

    suspend fun eliminarIngreso(id: String): Result<Unit> = runCatching {
        db.collection("ingresos")
            .document(id)
            .delete()
            .await()
    }

    // --- GASTOS ---
    suspend fun agregarGasto(gasto: Gasto): Result<Unit> = runCatching {
        val doc = db.collection("gastos").document()
        val data = gasto.copy(id = doc.id, userId = uid())
        doc.set(data).await()
    }

    suspend fun obtenerGastos(): Result<List<Gasto>> = runCatching {
        val snap = db.collection("gastos")
            .whereEqualTo("userId", uid())
            .get()
            .await()
        snap.toObjects(Gasto::class.java).sortedByDescending { it.fecha }
    }

    suspend fun actualizarGasto(gasto: Gasto): Result<Unit> = runCatching {
        db.collection("gastos")
            .document(gasto.id)
            .set(gasto.copy(userId = uid()))
            .await()
    }

    suspend fun eliminarGasto(id: String): Result<Unit> = runCatching {
        db.collection("gastos")
            .document(id)
            .delete()
            .await()
    }

    // --- PRESUPUESTOS ---
    suspend fun guardarPresupuesto(presupuesto: Presupuesto): Result<Unit> = runCatching {
        val doc = if (presupuesto.id.isBlank()) {
            db.collection("presupuestos").document()
        } else {
            db.collection("presupuestos").document(presupuesto.id)
        }
        val data = presupuesto.copy(id = doc.id, userId = uid())
        doc.set(data).await()
    }

    suspend fun obtenerPresupuestos(): Result<List<Presupuesto>> = runCatching {
        val snap = db.collection("presupuestos")
            .whereEqualTo("userId", uid())
            .get()
            .await()
        snap.toObjects(Presupuesto::class.java)
    }

    suspend fun eliminarPresupuesto(id: String): Result<Unit> = runCatching {
        db.collection("presupuestos")
            .document(id)
            .delete()
            .await()
    }

    // --- METAS DE AHORRO ---
    suspend fun agregarMeta(meta: MetaAhorro): Result<Unit> = runCatching {
        val doc = db.collection("metas").document()
        val data = meta.copy(id = doc.id, userId = uid())
        doc.set(data).await()
    }

    suspend fun obtenerMetas(): Result<List<MetaAhorro>> = runCatching {
        val snap = db.collection("metas")
            .whereEqualTo("userId", uid())
            .get()
            .await()
        snap.toObjects(MetaAhorro::class.java)
    }

    suspend fun abonarMeta(metaId: String, nuevoMontoActual: Double): Result<Unit> = runCatching {
        db.collection("metas")
            .document(metaId)
            .update("montoActual", nuevoMontoActual)
            .await()
    }

    suspend fun eliminarMeta(id: String): Result<Unit> = runCatching {
        db.collection("metas")
            .document(id)
            .delete()
            .await()
    }
}