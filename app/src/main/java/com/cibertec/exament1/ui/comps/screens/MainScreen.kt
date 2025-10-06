package com.cibertec.exament1.ui.comps.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cibertec.exament1.model.Libro
import com.cibertec.exament1.ui.comps.components.ItemLibro
import com.cibertec.exament1.viewmodel.LibroViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(vm: LibroViewModel = viewModel()) {
    val tituloState = remember { mutableStateOf("") }
    val precioState = remember { mutableStateOf("") }
    val cantidadState = remember { mutableStateOf("") }
    val categorias = listOf("Ficción", "Fantasía", "Fábula", "Terror", "Novela", "Poesía")
    var categoriaSelected by remember { mutableStateOf(categorias[0]) }

    // Snackbar y corrutinas
    val estadoSnackBar = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Estados de dialogs
    var mostrarDialogCampoFaltante by remember { mutableStateOf<Pair<Boolean, String>>(false to "") }
    var mostrarDialogConfirmacion by remember { mutableStateOf(false) }
    var libroAEliminar by remember { mutableStateOf<Libro?>(null) }
    var mostrarEliminarDialog by remember { mutableStateOf(false) }
    var lastSnackbarColor by remember { mutableStateOf<Color>(Color.Gray) }

    // --- DIÁLOGOS DE LA APLICACIÓN ---
    // Diálogo para campos faltantes de validación
    if (mostrarDialogCampoFaltante.first) {
        AlertDialog(
            onDismissRequest = { mostrarDialogCampoFaltante = false to "" },
            title = { Text("Campo Faltante") },
            text = { Text(mostrarDialogCampoFaltante.second) },
            confirmButton = {
                Button(onClick = { mostrarDialogCampoFaltante = false to "" }) { Text("Aceptar") }
            }
        )
    }

    // Diálogo para confirmar la limpieza del carrito
    if (mostrarDialogConfirmacion) {
        AlertDialog(
            onDismissRequest = { mostrarDialogConfirmacion = false },
            title = { Text("Limpiar Carrito") },
            text = { Text("¿Estás seguro de que deseas eliminar todos los libros del carrito?") },
            confirmButton = {
                Button(
                    onClick = {
                        vm.limpiarCarrito()
                        vm.mostrarResumen.value = false
                        mostrarDialogConfirmacion = false
                        lastSnackbarColor = Color(0xFFEB4334)
                        coroutineScope.launch { estadoSnackBar.showSnackbar("Carrito limpiado con éxito.") }
                    }
                ) { Text("Sí, Limpiar") }
            },
            dismissButton = {
                OutlinedButton(onClick = { mostrarDialogConfirmacion = false }) { Text("Cancelar") }
            }
        )
    }

    // Diálogo para confirmar la eliminación de un libro
    if (mostrarEliminarDialog && libroAEliminar != null) {
        AlertDialog(
            onDismissRequest = { mostrarEliminarDialog = false; libroAEliminar = null },
            title = { Text("Eliminar Libro") },
            text = { Text("¿Seguro que quieres eliminar el libro \"${libroAEliminar?.titulo}\"?") },
            confirmButton = {
                Button(
                    onClick = {
                        libroAEliminar?.let { vm.eliminarLibro(it) }
                        mostrarEliminarDialog = false
                        libroAEliminar = null
                        lastSnackbarColor = Color(0xFFEF9A9A) // Rojo claro
                        coroutineScope.launch { estadoSnackBar.showSnackbar("Libro eliminado.") }
                    }
                ) { Text("Eliminar") }
            },
            dismissButton = {
                OutlinedButton(onClick = { mostrarEliminarDialog = false; libroAEliminar = null }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title={
                Text("LibroMundo - Carrito de Compras", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                })
            },
        floatingActionButton = {
            val isEnabled = vm.listaLibros.isNotEmpty()
            val containerColor = if (isEnabled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
            val contentColor = if (isEnabled) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.74f)
            ExtendedFloatingActionButton(
                onClick = {
                    val resumen = buildString {
                        append("Subtotal: S/. ${"%.2f".format(vm.subtotal.value)}\n")
                        append("Descuento (${(vm.porcentaje.value * 100).toInt()}%): S/. ${"%.2f".format(vm.descuento.value)}\n")
                        append("Total: S/. ${"%.2f".format(vm.total.value)}\n\n")
                        append("Libros:\n")
                        vm.listaLibros.forEach {
                            append("- ${it.titulo} x${it.cantidad} = S/. ${"%.2f".format(it.subtotal)}\n")
                        }
                    }
                    coroutineScope.launch {
                        estadoSnackBar.showSnackbar(resumen, duration = SnackbarDuration.Long)
                    }
                },
                icon = { Icon(Icons.Default.Check, contentDescription = null) },
                text = { Text("Mostrar Resumen") },
                containerColor = containerColor,
                contentColor = contentColor,
                expanded = vm.mostrarResumen.value && isEnabled

            )
        },
        snackbarHost = {
            SnackbarHost(hostState = estadoSnackBar) { data ->
                Snackbar(
                    containerColor = lastSnackbarColor,
                    content = { Text(data.visuals.message) }
                )
            }
        },
        content = { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Campos de texto
                OutlinedTextField(
                    value = tituloState.value,
                    onValueChange = { tituloState.value = it },
                    label = { Text("Título del Libro") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = precioState.value,
                    onValueChange = { precioState.value = it },
                    label = { Text("Precio Unitario") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = cantidadState.value,
                    onValueChange = { cantidadState.value = it },
                    label = { Text("Cantidad") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Categoría
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Categoría:", modifier = Modifier.padding(end = 8.dp))
                    DropdownMenuWrapper(
                        opciones = categorias,
                        selected = categoriaSelected,
                        onSelected = { categoriaSelected = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Botón Agregar
                Button(onClick = {
                    if (tituloState.value.isBlank()) {
                        mostrarDialogCampoFaltante = true to "Ingrese el título del libro"
                        return@Button
                    }

                    val precioDouble = precioState.value.toDoubleOrNull()
                    val cantidadInt = cantidadState.value.toIntOrNull()

                    if (precioDouble == null || precioDouble <= 0.0) {
                        mostrarDialogCampoFaltante = true to "Precio debe ser mayor a 0"
                        return@Button
                    }

                    if (cantidadInt == null || cantidadInt <= 0) {
                        mostrarDialogCampoFaltante = true to "Cantidad debe ser mayor a 0"
                        return@Button
                    }

                    val libro = Libro(
                        titulo = tituloState.value.trim(),
                        precio = precioDouble,
                        cantidad = cantidadInt,
                        categorias = categoriaSelected
                    )

                    vm.agregarLibro(libro)

                    lastSnackbarColor = Color(0xFF4588DE)
                    coroutineScope.launch {
                        estadoSnackBar.showSnackbar("Libro agregado al carrito")
                    }

                    tituloState.value = ""
                    precioState.value = ""
                    cantidadState.value = ""
                    categoriaSelected = categorias[0]
                }) {
                    Text("Agregar Libro")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Lista de libros
                Text("Libros en el Carrito:", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))

                if (vm.listaLibros.isEmpty()) {
                    Text("Aún no hay libros en el carrito", style = MaterialTheme.typography.bodyMedium)
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        items(vm.listaLibros) { libro ->
                            ItemLibro(libro = libro, onDeleteClick = {
                                libroAEliminar = libro
                                mostrarEliminarDialog = true
                            })
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Totales
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    color = Color(0xFFE0E0E0),
                    shape = RoundedCornerShape(12.dp),
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.dp, Color.Gray)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "Subtotal: S/. ${"%.2f".format(vm.subtotal.value)}",
                            color = Color.Black,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Descuento: S/. ${"%.2f".format(vm.descuento.value)}  (${(vm.porcentaje.value * 100).toInt()}%)",
                            color = Color.DarkGray,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Total: S/. ${"%.2f".format(vm.total.value)}",
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }


                Spacer(modifier = Modifier.height(12.dp))

                Row {
                    OutlinedButton(onClick = { mostrarDialogConfirmacion = true}) {
                        Text("Limpiar Carrito")
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(onClick = {
                        if (vm.listaLibros.isEmpty()) {
                            mostrarDialogCampoFaltante = true to "Debe haber al menos 1 libro en el carrito"
                            return@Button
                        }
                        vm.recalcularTotales()
                        vm.mostrarResumen.value = true

                        val pct = vm.porcentaje.value
                        val ahorro = vm.descuento.value
                        
                        // Lógica de snackbar corregida: usar enteros para la comparación
                        when ((pct * 100).roundToInt()) {
                            0 -> {
                                lastSnackbarColor = Color.Gray
                                coroutineScope.launch {
                                    estadoSnackBar.showSnackbar("No hay descuento aplicado")
                                }
                            }
                            10 -> {
                                lastSnackbarColor = Color(0xFF65B569)
                                coroutineScope.launch {
                                    estadoSnackBar.showSnackbar("¡Genial! Ahorraste S/. ${"%.2f".format(ahorro)}")
                                }
                            }
                            15 -> {
                                lastSnackbarColor = Color(0xFF90CAF9)
                                coroutineScope.launch {
                                    estadoSnackBar.showSnackbar("¡Excelente! Ahorraste S/. ${"%.2f".format(ahorro)}")
                                }
                            }
                            20 -> {
                                lastSnackbarColor = Color(0xFFFFD54F)
                                coroutineScope.launch {
                                    estadoSnackBar.showSnackbar("¡Increíble! Ahorraste S/. ${"%.2f".format(ahorro)}")
                                }
                            }
                        }
                    }) {
                        Text("Calcular Total")
                    }
                }
            }
        }
    )
}

@Composable
fun DropdownMenuWrapper(
    opciones: List<String>,
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedButton(onClick = { expanded = true }) {
            Text(selected)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        onSelected(opcion)
                        expanded = false
                    }
                )
            }
        }
    }
}
