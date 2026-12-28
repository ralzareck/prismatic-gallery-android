package fr.ralzareck.prismaticgallery.ui.paint

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.ralzareck.prismaticgallery.ui.ColorSwatch

@Composable
fun PaintsScreen(viewModel: PaintsViewModel = viewModel()) {
    val rows by viewModel.items.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = { showDialog = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Add custom paint")
        }
        LazyColumn(Modifier.fillMaxSize().padding(top = 8.dp)) {
            items(rows, key = { it.paint.id }) { item ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ColorSwatch(item.paint.colorHex)
                    Text(item.paint.name, Modifier.padding(horizontal = 12.dp).weight(1f))
                    TextButton(onClick = { viewModel.decrement(item) }) { Text("−") }
                    Text("${item.paint.quantityOwned}")
                    TextButton(onClick = { viewModel.increment(item) }) { Text("+") }
                    IconButton(onClick = { viewModel.remove(item) }) {
                        Icon(Icons.Default.Delete, contentDescription = "remove")
                    }
                }
            }
        }
    }

    /*
    if (showDialog) CustomPaintDialog(
        onDismiss = { showDialog = false },
        onSave = { name, hex ->
            viewModel.addCustom(name, hex)
            showDialog = false
        }
    )
    */
}

@Composable
fun CustomPaintDialog(onDismiss: () -> Unit, onSave: (String, String?) -> Unit) {
    var name by remember { mutableStateOf("") }
    var hex by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom paint") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") }
                )
                OutlinedTextField(
                    value = hex,
                    onValueChange = { hex = it },
                    label = { Text("Color hex (optional)") }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (name.isNotBlank()) onSave(name, hex.takeIf { it.isNotBlank() }) }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
