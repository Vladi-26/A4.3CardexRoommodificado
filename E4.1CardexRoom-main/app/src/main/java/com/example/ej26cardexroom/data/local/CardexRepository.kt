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
                    MateriaEntity("ACC-101", "Cálculo Diferencial", 5, 1),
                    MateriaEntity("ACC-102", "Fundamentos de Programación", 5, 1),
                    MateriaEntity("ACC-103", "Matemáticas Discretas", 5, 1),
                    MateriaEntity("ACC-201", "Cálculo Integral", 5, 2),
                    MateriaEntity("ACC-202", "Programación Orientada a Objetos", 5, 2),
                    MateriaEntity("ACC-203", "Álgebra Lineal", 5, 2),
                    MateriaEntity("ACC-301", "Estructura de Datos", 5, 3),
                    MateriaEntity("ACC-302", "Bases de Datos", 5, 3),
                    MateriaEntity("ACC-303", "Probabilidad y Estadística", 5, 3),
                    MateriaEntity("ACC-401", "Ingeniería de Software", 5, 4),
                    MateriaEntity("ACC-402", "Taller de Bases de Datos", 5, 4),
                    MateriaEntity("ACC-403", "Desarrollo Android", 5, 4)
                )
            )
        }
    }
}
