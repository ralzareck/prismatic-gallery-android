package fr.ralzareck.prismaticgallery.ui.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.ralzareck.prismaticgallery.data.local.paint.CatalogPaint
import fr.ralzareck.prismaticgallery.data.local.paint.types.PaintType
import fr.ralzareck.prismaticgallery.ui.ColorSwatch
import androidx.compose.material.icons.filled.Tune
import fr.ralzareck.prismaticgallery.ui.utils.RoundButton
import fr.ralzareck.prismaticgallery.ui.utils.SearchBar


@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun CatalogScreen(viewModel: CatalogViewModel = viewModel()) {
    val rows by viewModel.items.collectAsState()
    val filters by viewModel.filters.collectAsState()
    val ranges by viewModel.ranges.collectAsState()
    val types by viewModel.types.collectAsState()

    val grouped = rows.groupBy { it.brandName to it.rangeName }

    var showFilters by remember { mutableStateOf(false) }
    val textFieldState = rememberTextFieldState(filters.query ?: "")

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text }.collect { text ->
            viewModel.setQuery(text.toString())
        }
    }
    LaunchedEffect(filters.query) {
        val query = filters.query ?: ""
        if (textFieldState.text.toString() != query) {
            textFieldState.setTextAndPlaceCursorAtEnd(query)
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Catalog",
            fontSize = 6.em,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SearchBar(
                textFieldState = textFieldState,
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .padding(end = 8.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), CircleShape)
                    .padding(horizontal = 16.dp)
            )
            RoundButton(
                modifier = Modifier
                    .size(42.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), CircleShape)
                    .clip(CircleShape)
                    .clickable { showFilters = true }
            )
        }
        LazyColumn(Modifier.fillMaxSize().padding(top = 8.dp)) {
            grouped.forEach { (key, group) ->
                item(key = "header-${key.first}-${key.second}") {
                    Text(
                        "${key.first} · ${key.second}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                items(group, key = { it.paint.id }) { item ->
                    CatalogRow(item, onAdd = { viewModel.addToCollection(item.paint) })
                }
            }
        }
        if (showFilters) {
            ModalBottomSheet(
                onDismissRequest = { showFilters = false }
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Filters", style = MaterialTheme.typography.titleMedium)
                    FilterChips(
                        ranges = ranges,
                        types = types,
                        filters = filters,
                        onRangeClick = viewModel::toggleRange,
                        onTypeClick = viewModel::toggleType,
                        onMetallicClick = viewModel::cycleMetallic,
                        onDiscontinuedChange = viewModel::setIncludeDiscontinued
                    )
                }
            }
        }
    }
}

@Composable
fun FilterChips(
    ranges: List<String>,
    types: List<PaintType>,
    filters: CatalogFilters,
    onRangeClick: (String) -> Unit,
    onTypeClick: (String) -> Unit,
    onMetallicClick: () -> Unit,
    onDiscontinuedChange: (Boolean) -> Unit
) {
    Column {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            items(ranges) { range ->
                FilterChip(
                    selected = filters.rangeId == range,
                    onClick = { onRangeClick(range) },
                    label = { Text(range) }
                )
            }
            items(types) { type ->
                FilterChip(
                    selected = filters.type == type,
                    onClick = { onTypeClick(type.value) },
                    label = { Text(type.value) }
                )
            }
            item {
                FilterChip(
                    selected = filters.metallic != null,
                    onClick = onMetallicClick,
                    label = {
                        Text(
                            when (filters.metallic) {
                                null -> "Metallic: any"
                                true -> "Metallic: yes"
                                false -> "Metallic: no"
                            }
                        )
                    }
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Show discontinued")
            Switch(
                checked = filters.includeDiscontinued,
                onCheckedChange = onDiscontinuedChange
            )
        }
    }
}

@Composable
fun CatalogRow(item: CatalogPaint, onAdd: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ColorSwatch(item.paint.colorHex)
        Column(Modifier.padding(horizontal = 12.dp).weight(1f)) {
            Text(item.paint.name, style = MaterialTheme.typography.titleMedium)
            Text(
                "${item.rangeName} · ${item.paint.type.value.replaceFirstChar { it.titlecase() }}" +
                        if (item.paint.metallic) " · metallic" else "",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                if (item.quantity > 0) "Owned ×${item.quantity}" else "Not owned",
                style = MaterialTheme.typography.bodySmall,
                color = if (item.quantity == 0)
                    MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary
            )
        }
        if (item.quantity == 0) {
            TextButton(onClick = onAdd) { Text("Add") }
        }
    }
}