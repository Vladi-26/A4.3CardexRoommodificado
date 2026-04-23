package com.example.ej26cardexroom.data.local

import kotlinx.coroutines.flow.Flow

class CardexRepository(
    private val materiaDao: MateriaDao,
    private val cardexDao: CardexDao
) {

    val materias: Flow<List<MateriaEntity>> = materiaDao.getAllMaterias()
    val materiasFaltantes: Flow<List<MateriaEntity>> = materiaDao.getMateriasFaltantes()
    val creditosAprobados: Flow<Int> = cardexDao.getCreditosAprobados()
    val promedio: Flow<Double> = cardexDao.getPromedio()

    fun getRegistros(): Flow<List<CardexDetalle>> = cardexDao.getAllDetalles()

    fun getRegistrosBySemestre(semestre: Int): Flow<List<CardexDetalle>> =
        cardexDao.getDetallesBySemestre(semestre)

    suspend fun insertRegistro(registro: CardexEntity) = cardexDao.insert(registro)
    suspend fun updateRegistro(registro: CardexEntity) = cardexDao.update(registro)
    suspend fun deleteRegistro(registro: CardexEntity) = cardexDao.delete(registro)
    suspend fun getRegistroById(id: Int) = cardexDao.getById(id)

    suspend fun seedMateriasSiNecesario() {
        if (materiaDao.countMaterias() == 0) {
            materiaDao.insertAll(
                listOf(
                    MateriaEntity("ACF0901", "Cálculo Diferencial", 5, 1),
                    MateriaEntity("AED1285", "Fundamentos de Programación", 5, 1),
                    MateriaEntity("AEF1041", "Matemáticas Discretas", 5, 1),
                    MateriaEntity("ACF0902", "Cálculo Integral", 5, 2),
                    MateriaEntity("ACF0903", "Álgebra Lineal", 5, 2),
                    MateriaEntity("AEF1031", "Fundamentos de Bases de Datos", 5, 2),
                    MateriaEntity("AED1286", "Programación Orientada a Objetos", 5, 3),
                    MateriaEntity("AED1026", "Estructura de Datos", 5, 3),
                    MateriaEntity("SCD1003", "Arquitectura de Computadoras", 5, 3),
                    MateriaEntity("AEB1055", "Programación Web", 5, 4),
                    MateriaEntity("SCA1025", "Taller de Bases de Datos", 4, 4),
                    MateriaEntity("SCC1007", "Fundamentos de Ingeniería de Software", 4, 4),
                    MateriaEntity("SCD1011", "Ingeniería de Software", 5, 5),
                    MateriaEntity("AEF1052", "Probabilidad y Estadística", 5, 5),
                    MateriaEntity("SCC1010", "Graficación", 4, 5)
                )
            )
        }
    }
}