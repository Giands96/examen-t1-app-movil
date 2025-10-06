package com.cibertec.exament1.ui.comps.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cibertec.exament1.model.Libro

@Composable
fun ItemLibro(libro: Libro, onDeleteClick: () -> Unit){
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = libro.titulo, style = MaterialTheme.typography.titleMedium)
                Text(text = "Categoria: ${libro.categorias}", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Precio: S/. ${"%.2f".format(libro.precio)}  •  Cantidad: ${libro.cantidad}",
                    style = MaterialTheme.typography.bodySmall)
                Text(text = "Subtotal: S/. ${"%.2f".format(libro.subtotal)}", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDeleteClick) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Eliminar libro")
            }
        }
    }
}