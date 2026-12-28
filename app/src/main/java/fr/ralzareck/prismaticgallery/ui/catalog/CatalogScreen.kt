package fr.ralzareck.prismaticgallery.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.ralzareck.prismaticgallery.data.local.paint.CatalogPaint
import fr.ralzareck.prismaticgallery.data.local.paint.types.PaintType
import fr.ralzareck.prismaticgallery.ui.ColorSwatch


@Composable
fun CatalogScreen(viewModel: CatalogViewModel = viewModel()) {
    val rows by viewModel.items.collectAsState()
    val filters by viewModel.filters.collectAsState()
    val ranges by viewModel.ranges.collectAsState()
    val types by viewModel.types.collectAsState()

    val grouped = rows.groupBy { it.brandName to it.rangeName }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        FilterChips(
            ranges = ranges,
            types = types,
            filters = filters,
            onRangeClick = viewModel::toggleRange,
            onTypeClick = viewModel::toggleType,
            onMetallicClick = viewModel::cycleMetallic,
            onDiscontinuedChange = viewModel::setIncludeDiscontinued
        )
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
                "${item.paint.rangeId} · ${item.paint.type.value.replaceFirstChar { it.titlecase() }}" +
                        if (item.paint.metallic) " · metallic" else "",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                if (item.paint.quantityOwned > 0) "Owned ×${item.paint.quantityOwned}" else "Not owned",
                style = MaterialTheme.typography.bodySmall,
                color = if (item.paint.quantityOwned == 0)
                    MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary
            )
        }
        if (item.paint.quantityOwned == 0) {
            TextButton(onClick = onAdd) { Text("Add") }
        }
    }
}