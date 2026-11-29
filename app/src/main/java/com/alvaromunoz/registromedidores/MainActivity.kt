package com.alvaromunoz.registromedidores

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.alvaromunoz.registromedidores.ui.theme.RegistroMedidoresTheme

// ACTIVIDAD PRINCIPAL
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Inicializa Room y obtiene el acceso a los registros.
        val database = MedidoresDatabase.obtenerDatabase(
            applicationContext
        )
        val lecturaDao = database.lecturaDao()

        // Entrega el DAO al ViewModel para gestionar las lecturas.
        val lecturasViewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {

                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {
                    if (modelClass.isAssignableFrom(
                            LecturasViewModel::class.java
                        )
                    ) {
                        @Suppress("UNCHECKED_CAST")
                        return LecturasViewModel(lecturaDao) as T
                    }

                    throw IllegalArgumentException(
                        "ViewModel no reconocido"
                    )
                }
            }
        )[LecturasViewModel::class.java]

        // Aplica el tema y carga la interfaz principal.
        setContent {
            RegistroMedidoresTheme {
                AplicacionMedidores(lecturasViewModel)
            }
        }
    }
}



// -----------------------------------------------------
// FUNCIÓN PARA TRADUCIR LOS NOMBRES DE LOS SERVICIOS
// -----------------------------------------------------

// Los nombres internos permanecen en español dentro
// de SQLite, pero se muestran según el idioma del móvil.
@Composable
fun nombreServicioTraducido(tipo: String): String {

    return when (tipo) {
        "Agua" -> stringResource(R.string.agua)
        "Electricidad" -> stringResource(R.string.electricidad)
        "Gas" -> stringResource(R.string.gas)
        else -> tipo
    }
}
@Composable
fun AplicacionMedidores(
    viewModel: LecturasViewModel
) {
    val navController = rememberNavController()

    // Observa los cambios de las lecturas almacenadas en Room.
    val lecturas by viewModel.lecturas.collectAsState()

    NavHost(
        navController = navController,
        startDestination = "listado"
    ) {

        // Pantalla principal con el listado de mediciones.
        composable("listado") {
            PantallaPrincipal(
                lecturas = lecturas,
                onAgregarClick = {
                    navController.navigate("formulario")
                }
            )
        }

        // Formulario para registrar una nueva medición.
        composable("formulario") {
            PantallaFormulario(
                onGuardar = { nuevaLectura ->

                    viewModel.guardarLectura(
                        tipo = nuevaLectura.tipo,
                        valor = nuevaLectura.valor,
                        unidad = nuevaLectura.unidad,
                        fecha = nuevaLectura.fecha
                    )

                    navController.popBackStack()
                },
                onVolver = {
                    navController.popBackStack()
                }
            )
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal(
    lecturas: List<LecturaEntity>,
    onAgregarClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.titulo_app))
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.mis_lecturas),
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.descripcion_lecturas)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Muestra dinámicamente las lecturas almacenadas.
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                if (lecturas.isEmpty()) {
                    item {
                        Text(
                            stringResource(R.string.sin_lecturas)
                        )
                    }
                } else {
                    items(
                        items = lecturas,
                        key = { it.id }
                    ) { lectura ->
                        TarjetaLectura(lectura)
                    }
                }
            }

            Button(
                onClick = onAgregarClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.agregar_lectura))
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
@Composable
fun TarjetaLectura(
    lectura: LecturaEntity
) {
    // Selecciona el icono y color según el servicio.
    val (icono, colorServicio) = when (lectura.tipo) {
        "Agua" -> Pair(
            R.drawable.ic_agua,
            Color(0xFF2196F3)
        )

        "Electricidad" -> Pair(
            R.drawable.ic_electricidad,
            Color(0xFFFF9800)
        )

        "Gas" -> Pair(
            R.drawable.ic_gas,
            Color(0xFFF44336)
        )

        else -> Pair(
            R.drawable.ic_agua,
            Color.Gray
        )
    }

    // Traduce el nombre sin modificar el dato almacenado en SQLite.
    val nombreServicio = nombreServicioTraducido(lectura.tipo)

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = icono),
                    contentDescription = stringResource(
                        R.string.descripcion_icono,
                        nombreServicio
                    ),
                    modifier = Modifier.size(32.dp)
                )

                Text(
                    text = nombreServicio,
                    style = MaterialTheme.typography.titleMedium,
                    color = colorServicio
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "${stringResource(R.string.etiqueta_lectura)} " +
                        "${lectura.valor} ${lectura.unidad}"
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${stringResource(R.string.fecha)}: ${lectura.fecha}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFormulario(
    onGuardar: (LecturaEntity) -> Unit,
    onVolver: () -> Unit
) {
    // Los nombres internos se conservan en español para SQLite.
    val tipos = listOf("Agua", "Electricidad", "Gas")

    var tipoSeleccionado by remember {
        mutableStateOf("Agua")
    }

    var menuExpandido by remember {
        mutableStateOf(false)
    }

    var valor by remember {
        mutableStateOf("")
    }

    var fecha by remember {
        mutableStateOf("")
    }

    val lecturaNumerica = valor.toDoubleOrNull()

    // Comprueba que los datos sean válidos antes de guardar.
    val formularioValido =
        lecturaNumerica != null &&
                lecturaNumerica.isFinite() &&
                lecturaNumerica >= 0 &&
                fecha.isNotBlank()

    val tipoSeleccionadoTraducido =
        nombreServicioTraducido(tipoSeleccionado)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.nueva_lectura))
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = stringResource(R.string.registrar_medicion),
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = stringResource(R.string.descripcion_formulario)
            )

            // Selector de los servicios disponibles.
            ExposedDropdownMenuBox(
                expanded = menuExpandido,
                onExpandedChange = {
                    menuExpandido = !menuExpandido
                }
            ) {
                OutlinedTextField(
                    value = tipoSeleccionadoTraducido,
                    onValueChange = {},
                    readOnly = true,
                    label = {
                        Text(stringResource(R.string.tipo_servicio))
                    },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = menuExpandido
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(
                            type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                            enabled = true
                        )
                )

                ExposedDropdownMenu(
                    expanded = menuExpandido,
                    onDismissRequest = {
                        menuExpandido = false
                    }
                ) {
                    tipos.forEach { tipo ->
                        DropdownMenuItem(
                            text = {
                                Text(nombreServicioTraducido(tipo))
                            },
                            onClick = {
                                tipoSeleccionado = tipo
                                menuExpandido = false
                            }
                        )
                    }
                }
            }

            // Campo numérico para la lectura del medidor.
            OutlinedTextField(
                value = valor,
                onValueChange = {
                    valor = it
                },
                label = {
                    Text(stringResource(R.string.lectura_medidor))
                },
                placeholder = {
                    Text(stringResource(R.string.ejemplo_valor))
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Campo para ingresar la fecha de medición.
            OutlinedTextField(
                value = fecha,
                onValueChange = {
                    fecha = it
                },
                label = {
                    Text(stringResource(R.string.fecha))
                },
                placeholder = {
                    Text(stringResource(R.string.formato_fecha))
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Guarda la lectura si todos los datos son válidos.
            Button(
                onClick = {
                    val numero = valor.toDoubleOrNull()

                    if (
                        numero != null &&
                        numero.isFinite() &&
                        numero >= 0 &&
                        fecha.isNotBlank()
                    ) {
                        val unidad = when (tipoSeleccionado) {
                            "Electricidad" -> "kWh"
                            else -> "m³"
                        }

                        val nuevaLectura = LecturaEntity(
                            tipo = tipoSeleccionado,
                            valor = numero,
                            unidad = unidad,
                            fecha = fecha.trim()
                        )

                        onGuardar(nuevaLectura)
                    }
                },
                enabled = formularioValido,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.guardar_lectura))
            }

            OutlinedButton(
                onClick = onVolver,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.cancelar))
            }
        }
    }
}







