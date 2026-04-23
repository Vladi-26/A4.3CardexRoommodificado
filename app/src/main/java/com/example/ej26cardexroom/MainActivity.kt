package com.example.ej26cardexroom

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ej26cardexroom.data.local.*
import com.example.ej26cardexroom.viewmodel.CardexViewModel
import com.example.ej26cardexroom.viewmodel.ModoFiltro
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {

    private val viewModel: CardexViewModel by viewModels {
        val db = AppDatabase.getDatabase(this)
        val repository = CardexRepository(
            materiaDao = db.materiaDao(),
            cardexDao = db.cardexDao()
        )
        CardexViewModel.Factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CardexScreen(viewModel = viewModel)
                }
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardexScreen(
    viewModel: CardexViewModel = viewModel()
) {

    val materias by viewModel.materias.collectAsStateWithLifecycle()
    val registros by viewModel.registros.collectAsStateWithLifecycle()
    val faltantes by viewModel.materiasFaltantes.collectAsStateWithLifecycle()
    val creditos by viewModel.creditosAprobados.collectAsStateWithLifecycle()
    val promedio by viewModel.promedio.collectAsStateWithLifecycle()
    val modoFiltro by viewModel.modoFiltro.collectAsStateWithLifecycle()
    val creditosFiltrados by viewModel.creditosFiltrados.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    var semestreFiltroTexto by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Cárdex con Room") })
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(12.dp)
                .verticalScroll(rememberScrollState())
        ) {

            val context = LocalContext.current

            FormularioCardex(
                materias = materias,
                materiaSeleccionada = viewModel.materiaSeleccionada,
                semestreCursado = viewModel.semestreCursado,
                anio = viewModel.anio,
                periodo = viewModel.periodo,
                calificacion = viewModel.calificacion,
                editando = viewModel.editandoId != null,
                onMateriaSeleccionada = { viewModel.seleccionarMateria(it) },
                onSemestreChange = { viewModel.semestreCursado = it },
                onAnioChange = { viewModel.anio = it },
                onPeriodoChange = { viewModel.periodo = it },
                onCalificacionChange = { viewModel.calificacion = it },
                onGuardar = {
                    scope.launch {
                        val mensaje = viewModel.guardar()
                        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                    }
                },
                onLimpiar = { viewModel.limpiarFormulario() }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 🔹 RESUMEN GENERAL
            ResumenCard(creditos = creditos, promedio = promedio)

            Spacer(modifier = Modifier.height(12.dp))

            // 🔹 FILTROS
            FiltrosCard(
                modoFiltro = modoFiltro,
                semestreFiltroTexto = semestreFiltroTexto,
                onModoSeleccionado = { viewModel.setModoFiltro(it) },
                onSemestreFiltroChange = {
                    semestreFiltroTexto = it
                    viewModel.setSemestreFiltro(it)
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 🔥 NUEVO: CRÉDITOS SEGÚN FILTRO
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Créditos según filtro", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$creditosFiltrados",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 🔹 LISTAS
            when (modoFiltro) {
                ModoFiltro.FALTANTES -> {
                    Text("Materias faltantes", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    ListaFaltantes(faltantes)
                }
                else -> {
                    Text("Registros del cárdex", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    ListaRegistros(
                        registros = registros,
                        onEditar = { viewModel.cargarParaEditar(it) },
                        onEliminar = { viewModel.eliminar(it) }
                    )
                }
            }
        }
    }
}

@Composable
fun FormularioCardex(
    materias: List<MateriaEntity>,
    materiaSeleccionada: MateriaEntity?,
    semestreCursado: String,
    anio: String,
    periodo: String,
    calificacion: String,
    editando: Boolean,
    onMateriaSeleccionada: (MateriaEntity) -> Unit,
    onSemestreChange: (String) -> Unit,
    onAnioChange: (String) -> Unit,
    onPeriodoChange: (String) -> Unit,
    onCalificacionChange: (String) -> Unit,
    onGuardar: () -> Unit,
    onLimpiar: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {

            Text(
                text = if (editando) "Editar registro" else "Nuevo registro",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = materiaSeleccionada?.let { "${it.clave} - ${it.nombre}" } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Materia") },
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { expanded = true }
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    materias.forEach {
                        DropdownMenuItem(
                            text = { Text("${it.clave} - ${it.nombre}") },
                            onClick = {
                                onMateriaSeleccionada(it)
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = semestreCursado,
                onValueChange = onSemestreChange,
                label = { Text("Semestre") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = anio,
                onValueChange = onAnioChange,
                label = { Text("Año") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = calificacion,
                onValueChange = onCalificacionChange,
                label = { Text("Calificación") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row {
                Button(onClick = onGuardar) {
                    Text(if (editando) "Actualizar" else "Guardar")
                }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = onLimpiar) {
                    Text("Limpiar")
                }
            }
        }
    }
}

@Composable
fun ResumenCard(
    creditos: Int,
    promedio: Double
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Resumen académico", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Créditos aprobados: $creditos")
            Text("Promedio: ${"%.2f".format(promedio)}")
        }
    }
}

@Composable
fun FiltrosCard(
    modoFiltro: ModoFiltro,
    semestreFiltroTexto: String,
    onModoSeleccionado: (ModoFiltro) -> Unit,
    onSemestreFiltroChange: (String) -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Filtros", style = MaterialTheme.typography.titleMedium)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { onModoSeleccionado(ModoFiltro.TODOS) },
                    label = { Text("Todos") }
                )
                AssistChip(
                    onClick = { onModoSeleccionado(ModoFiltro.POR_SEMESTRE) },
                    label = { Text("Por semestre") }
                )
                AssistChip(
                    onClick = { onModoSeleccionado(ModoFiltro.FALTANTES) },
                    label = { Text("Faltantes") }
                )
            }

            if (modoFiltro == ModoFiltro.POR_SEMESTRE) {
                OutlinedTextField(
                    value = semestreFiltroTexto,
                    onValueChange = onSemestreFiltroChange,
                    label = { Text("Semestre") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun ListaRegistros(
    registros: List<CardexDetalle>,
    onEditar: (CardexDetalle) -> Unit,
    onEliminar: (CardexDetalle) -> Unit
) {
    Column {
        registros.forEach { item ->
            Card {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${item.materiaClave} - ${item.nombre}")
                    Text("Créditos: ${item.creditos}")
                    Text("Semestre: ${item.semestreCursado}")

                    Row {
                        TextButton(onClick = { onEditar(item) }) {
                            Text("Editar")
                        }
                        TextButton(onClick = { onEliminar(item) }) {
                            Text("Eliminar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ListaFaltantes(faltantes: List<MateriaEntity>) {
    Column {
        faltantes.forEach {
            Card {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${it.clave} - ${it.nombre}")
                    Text("Créditos: ${it.creditos}")
                }
            }
        }
    }
}