package com.example.ej26cardexroom.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ej26cardexroom.data.local.CardexRepository
import com.example.ej26cardexroom.data.local.CardexDetalle
import com.example.ej26cardexroom.data.local.CardexEntity
import com.example.ej26cardexroom.data.local.MateriaEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class ModoFiltro {
    TODOS,
    POR_SEMESTRE,
    FALTANTES
}

class CardexViewModel(
    private val repository: CardexRepository
) : ViewModel() {

    var materiaSeleccionada by mutableStateOf<MateriaEntity?>(null)
        private set

    var semestreCursado by mutableStateOf("")
    var anio by mutableStateOf("")
    var periodo by mutableStateOf("Enero-Junio")
    var calificacion by mutableStateOf("")
    var editandoId by mutableStateOf<Int?>(null)
        private set

    // 👇 IMPORTANTES (ahora sí reactivos)
    val modoFiltro = MutableStateFlow(ModoFiltro.TODOS)
    private val semestreFiltro = MutableStateFlow<Int?>(null)

    val materias: StateFlow<List<MateriaEntity>> = repository.materias.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val materiasFaltantes: StateFlow<List<MateriaEntity>> = repository.materiasFaltantes.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    // ✅ AQUÍ ESTÁ EL ARREGLO REAL
    val registros: StateFlow<List<CardexDetalle>> =
        combine(modoFiltro, semestreFiltro) { modo, semestre ->
            Pair(modo, semestre)
        }.flatMapLatest { (modo, semestre) ->

            when (modo) {

                ModoFiltro.TODOS -> {
                    repository.getRegistros()
                }

                ModoFiltro.POR_SEMESTRE -> {
                    if (semestre != null) {
                        repository.getRegistrosBySemestre(semestre)
                    } else {
                        repository.getRegistros()
                    }
                }

                ModoFiltro.FALTANTES -> {
                    repository.getRegistros()
                }
            }

        }.map { lista ->
            when (modoFiltro.value) {
                ModoFiltro.FALTANTES -> lista.filter { it.calificacion == 0 }
                else -> lista
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val creditosFiltrados: StateFlow<Int> =
        registros.map { lista ->
            lista.sumOf { it.creditos }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0
        )
    val creditosAprobados: StateFlow<Int> = repository.creditosAprobados.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0
    )

    val promedio: StateFlow<Double> = repository.promedio.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0.0
    )

    init {
        viewModelScope.launch {
            repository.seedMateriasSiNecesario()
        }
    }

    fun seleccionarMateria(materia: MateriaEntity) {
        materiaSeleccionada = materia
    }

    fun setModoFiltro(modo: ModoFiltro) {
        modoFiltro.value = modo
    }

    fun getModoFiltro(): ModoFiltro = modoFiltro.value

    fun setSemestreFiltro(valor: String) {
        semestreFiltro.value = valor.toIntOrNull()
    }

    fun limpiarFormulario() {
        materiaSeleccionada = null
        semestreCursado = ""
        anio = ""
        periodo = "Enero-Junio"
        calificacion = ""
        editandoId = null
    }

    fun cargarParaEditar(detalle: CardexDetalle) {
        materiaSeleccionada = materias.value.firstOrNull { it.clave == detalle.materiaClave }
        semestreCursado = detalle.semestreCursado.toString()
        anio = detalle.anio.toString()
        periodo = detalle.periodo
        calificacion = detalle.calificacion.toString()
        editandoId = detalle.id
    }

    suspend fun guardar(): String {
        val materia = materiaSeleccionada ?: return "Selecciona una materia."
        val semestre = semestreCursado.toIntOrNull() ?: return "Semestre inválido."
        val anioInt = anio.toIntOrNull() ?: return "Año inválido."
        val calif = calificacion.toIntOrNull() ?: return "Calificación inválida."

        if (calif !in 0..100) return "La calificación debe estar entre 0 y 100."

        val registro = CardexEntity(
            id = editandoId ?: 0,
            materiaClave = materia.clave,
            semestreCursado = semestre,
            anio = anioInt,
            periodo = periodo,
            calificacion = calif
        )

        return try {
            if (editandoId == null) {
                repository.insertRegistro(registro)
                limpiarFormulario()
                "Registro guardado correctamente."
            } else {
                repository.updateRegistro(registro)
                limpiarFormulario()
                "Registro actualizado correctamente."
            }
        } catch (e: Exception) {
            "No se pudo guardar. Es posible que esa materia ya exista en el cárdex."
        }
    }

    fun eliminar(detalle: CardexDetalle) {
        viewModelScope.launch {
            repository.deleteRegistro(
                CardexEntity(
                    id = detalle.id,
                    materiaClave = detalle.materiaClave,
                    semestreCursado = detalle.semestreCursado,
                    anio = detalle.anio,
                    periodo = detalle.periodo,
                    calificacion = detalle.calificacion
                )
            )
        }
    }

    class Factory(
        private val repository: CardexRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CardexViewModel(repository) as T
        }
    }
}