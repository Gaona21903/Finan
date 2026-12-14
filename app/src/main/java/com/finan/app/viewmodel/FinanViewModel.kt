package com.finan.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finan.app.data.models.Gasto
import com.finan.app.data.models.Ingreso
import com.finan.app.data.models.MetaAhorro
import com.finan.app.data.models.Presupuesto
import com.finan.app.data.remote.GeminiService
import com.finan.app.data.repository.AuthRepository
import com.finan.app.data.repository.FinanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FinanViewModel : ViewModel() {

    private val authRepo = AuthRepository()
    private val finanRepo = FinanRepository()
    private val geminiService = GeminiService()

    private val _usuarioAutenticado = MutableStateFlow(authRepo.currentUser != null)
    val usuarioAutenticado: StateFlow<Boolean> = _usuarioAutenticado.asStateFlow()

    private val _ingresos = MutableStateFlow<List<Ingreso>>(emptyList())
    val ingresos: StateFlow<List<Ingreso>> = _ingresos.asStateFlow()

    private val _gastos = MutableStateFlow<List<Gasto>>(emptyList())
    val gastos: StateFlow<List<Gasto>> = _gastos.asStateFlow()

    private val _presupuestos = MutableStateFlow<List<Presupuesto>>(emptyList())
    val presupuestos: StateFlow<List<Presupuesto>> = _presupuestos.asStateFlow()

    private val _metas = MutableStateFlow<List<MetaAhorro>>(emptyList())
    val metas: StateFlow<List<MetaAhorro>> = _metas.asStateFlow()

    private val _analisisIA = MutableStateFlow("")
    val analisisIA: StateFlow<String> = _analisisIA.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _mensajeEstado = MutableStateFlow<String?>(null)
    val mensajeEstado: StateFlow<String?> = _mensajeEstado.asStateFlow()

    init {
        if (_usuarioAutenticado.value) {
            cargarTodosLosDatos()
        }
    }

    fun limpiarMensaje() {
        _mensajeEstado.value = null
    }

    fun iniciarSesion(correo: String, pass: String) {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeEstado.value = null
            try {
                authRepo.iniciarSesion(correo, pass).getOrThrow()
                _usuarioAutenticado.value = true
                cargarTodosLosDatos()
            } catch (e: Exception) {
                _mensajeEstado.value = "Error al iniciar sesión: ${e.localizedMessage ?: e.message}"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun registrarUsuario(correo: String, pass: String) {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeEstado.value = null
            try {
                authRepo.registrarUsuario(correo, pass).getOrThrow()
                _usuarioAutenticado.value = true
                cargarTodosLosDatos()
            } catch (e: Exception) {
                _mensajeEstado.value = "Error al registrar: ${e.localizedMessage ?: e.message}"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun cerrarSesion() {
        authRepo.cerrarSesion()
        _usuarioAutenticado.value = false
        _ingresos.value = emptyList()
        _gastos.value = emptyList()
        _presupuestos.value = emptyList()
        _metas.value = emptyList()
        _analisisIA.value = ""
        _mensajeEstado.value = null
    }

    fun cargarTodosLosDatos() {
        viewModelScope.launch {
            try {
                _ingresos.value = finanRepo.obtenerIngresos().getOrThrow()
                _gastos.value = finanRepo.obtenerGastos().getOrThrow()
                _presupuestos.value = finanRepo.obtenerPresupuestos().getOrThrow()
                _metas.value = finanRepo.obtenerMetas().getOrThrow()
            } catch (e: Exception) {
                _mensajeEstado.value = "Error al cargar datos: ${e.localizedMessage ?: e.message}"
            }
        }
    }

    fun agregarIngreso(monto: Double, categoria: String, descripcion: String) {
        viewModelScope.launch {
            try {
                finanRepo.agregarIngreso(
                    Ingreso(monto = monto, categoria = categoria, descripcion = descripcion)
                ).getOrThrow()
                _mensajeEstado.value = "Ingreso guardado correctamente."
                cargarTodosLosDatos()
            } catch (e: Exception) {
                _mensajeEstado.value = "Error al guardar ingreso: ${e.localizedMessage ?: e.message}"
            }
        }
    }

    fun actualizarIngreso(ingreso: Ingreso) {
        if (ingreso.id.isBlank()) return
        viewModelScope.launch {
            try {
                finanRepo.actualizarIngreso(ingreso).getOrThrow()
                _mensajeEstado.value = "Ingreso actualizado."
                cargarTodosLosDatos()
            } catch (e: Exception) {
                _mensajeEstado.value = "Error al actualizar ingreso: ${e.localizedMessage ?: e.message}"
            }
        }
    }

    fun eliminarIngreso(id: String) {
        if (id.isBlank()) return
        viewModelScope.launch {
            try {
                finanRepo.eliminarIngreso(id).getOrThrow()
                _mensajeEstado.value = "Ingreso eliminado."
                cargarTodosLosDatos()
            } catch (e: Exception) {
                _mensajeEstado.value = "Error al eliminar ingreso: ${e.localizedMessage ?: e.message}"
            }
        }
    }

    fun agregarGasto(monto: Double, categoria: String, descripcion: String) {
        viewModelScope.launch {
            try {
                finanRepo.agregarGasto(
                    Gasto(monto = monto, categoria = categoria, descripcion = descripcion)
                ).getOrThrow()
                _mensajeEstado.value = "Gasto guardado: $$monto ($categoria)"
                cargarTodosLosDatos()
            } catch (e: Exception) {
                _mensajeEstado.value = "Error al guardar gasto: ${e.localizedMessage ?: e.message}"
            }
        }
    }

    fun actualizarGasto(gasto: Gasto) {
        if (gasto.id.isBlank()) return
        viewModelScope.launch {
            try {
                finanRepo.actualizarGasto(gasto).getOrThrow()
                _mensajeEstado.value = "Gasto actualizado."
                cargarTodosLosDatos()
            } catch (e: Exception) {
                _mensajeEstado.value = "Error al actualizar gasto: ${e.localizedMessage ?: e.message}"
            }
        }
    }

    fun eliminarGasto(id: String) {
        if (id.isBlank()) return
        viewModelScope.launch {
            try {
                finanRepo.eliminarGasto(id).getOrThrow()
                _mensajeEstado.value = "Gasto eliminado."
                cargarTodosLosDatos()
            } catch (e: Exception) {
                _mensajeEstado.value = "Error al eliminar gasto: ${e.localizedMessage ?: e.message}"
            }
        }
    }

    fun registrarGastoConIA(texto: String) {
        viewModelScope.launch {
            _cargando.value = true
            _mensajeEstado.value = "Analizando movimiento con Google IA..."
            try {
                val resultado = geminiService.clasificarMovimiento(texto)
                if (resultado.monto > 0.0) {
                    if (resultado.tipo == "ingreso") {
                        finanRepo.agregarIngreso(
                            Ingreso(
                                monto = resultado.monto,
                                categoria = resultado.categoria,
                                descripcion = resultado.descripcion
                            )
                        ).getOrThrow()
                        _mensajeEstado.value = "IA registró ingreso: +$${resultado.monto} en ${resultado.categoria} (${resultado.descripcion})"
                    } else {
                        finanRepo.agregarGasto(
                            Gasto(
                                monto = resultado.monto,
                                categoria = resultado.categoria,
                                descripcion = resultado.descripcion
                            )
                        ).getOrThrow()
                        _mensajeEstado.value = "IA registró gasto: -$${resultado.monto} en ${resultado.categoria} (${resultado.descripcion})"
                    }
                    cargarTodosLosDatos()
                } else {
                    _mensajeEstado.value = "La IA no detectó un monto mayor a 0 en el texto."
                }
            } catch (e: Exception) {
                _mensajeEstado.value = "Error IA: ${e.localizedMessage ?: e.message}"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun guardarPresupuesto(categoria: String, limite: Double, periodo: String = "") {
        viewModelScope.launch {
            try {
                finanRepo.guardarPresupuesto(
                    Presupuesto(categoria = categoria, limiteMensual = limite)
                ).getOrThrow()
                _mensajeEstado.value = "Presupuesto guardado para $categoria."
                cargarTodosLosDatos()
            } catch (e: Exception) {
                _mensajeEstado.value = "Error al guardar presupuesto: ${e.localizedMessage ?: e.message}"
            }
        }
    }

    fun eliminarPresupuesto(id: String) {
        if (id.isBlank()) return
        viewModelScope.launch {
            try {
                finanRepo.eliminarPresupuesto(id).getOrThrow()
                _mensajeEstado.value = "Presupuesto eliminado."
                cargarTodosLosDatos()
            } catch (e: Exception) {
                _mensajeEstado.value = "Error al eliminar presupuesto: ${e.localizedMessage ?: e.message}"
            }
        }
    }

    fun agregarMeta(titulo: String, objetivo: Double) {
        viewModelScope.launch {
            try {
                finanRepo.agregarMeta(
                    MetaAhorro(titulo = titulo, montoObjetivo = objetivo, montoActual = 0.0)
                ).getOrThrow()
                _mensajeEstado.value = "Meta creada: $titulo."
                cargarTodosLosDatos()
            } catch (e: Exception) {
                _mensajeEstado.value = "Error al guardar meta: ${e.localizedMessage ?: e.message}"
            }
        }
    }

    fun abonarMeta(
        metaId: String,
        nuevoMontoActual: Double,
        tituloMeta: String = "Meta",
        montoAbonado: Double = 0.0
    ) {
        viewModelScope.launch {
            try {
                finanRepo.abonarMeta(metaId, nuevoMontoActual).getOrThrow()
                if (montoAbonado > 0.0) {
                    finanRepo.agregarGasto(
                        Gasto(
                            monto = montoAbonado,
                            categoria = "Ahorro",
                            descripcion = "Abono a meta: $tituloMeta"
                        )
                    ).getOrThrow()
                }
                _mensajeEstado.value = "Abono registrado en $tituloMeta."
                cargarTodosLosDatos()
            } catch (e: Exception) {
                _mensajeEstado.value = "Error al abonar meta: ${e.localizedMessage ?: e.message}"
            }
        }
    }

    fun eliminarMeta(id: String) {
        if (id.isBlank()) return
        viewModelScope.launch {
            try {
                finanRepo.eliminarMeta(id).getOrThrow()
                _mensajeEstado.value = "Meta eliminada."
                cargarTodosLosDatos()
            } catch (e: Exception) {
                _mensajeEstado.value = "Error al eliminar meta: ${e.localizedMessage ?: e.message}"
            }
        }
    }

    fun generarConsejosIA() {
        viewModelScope.launch {
            _cargando.value = true
            try {
                val totalIngresos = _ingresos.value.sumOf { it.monto }
                val totalGastos = _gastos.value.sumOf { it.monto }
                val resumen = """
                    Total de ingresos: $$totalIngresos
                    Total de gastos: $$totalGastos
                    Balance actual: $${totalIngresos - totalGastos}
                    Detalle de gastos por categoría: ${_gastos.value.groupBy { it.categoria }.mapValues { entry -> entry.value.sumOf { it.monto } }}
                    Presupuestos definidos: ${_presupuestos.value.map { "${it.categoria}: límite $${it.limiteMensual}" }}
                    Metas de ahorro: ${_metas.value.map { "${it.titulo}: $${it.montoActual} de $${it.montoObjetivo}" }}
                """.trimIndent()

                _analisisIA.value = geminiService.analizarFinanzas(resumen)
            } catch (e: Exception) {
                _analisisIA.value = "No se pudo conectar con Gemini: ${e.localizedMessage ?: e.message}"
            } finally {
                _cargando.value = false
            }
        }
    }
}