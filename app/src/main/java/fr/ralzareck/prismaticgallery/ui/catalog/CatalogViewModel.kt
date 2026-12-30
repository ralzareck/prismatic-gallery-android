package fr.ralzareck.prismaticgallery.ui.catalog

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import fr.ralzareck.prismaticgallery.data.local.AppDatabase
import fr.ralzareck.prismaticgallery.data.local.paint.CatalogPaint
import fr.ralzareck.prismaticgallery.data.local.paint.Paint
import fr.ralzareck.prismaticgallery.data.local.paint.types.PaintType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.get(application)

    private val _filters = MutableStateFlow(CatalogFilters())
    val filters: StateFlow<CatalogFilters> = _filters

    val ranges: StateFlow<List<String>> = db.paintDao().getRanges()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val types: StateFlow<List<PaintType>> = db.paintDao().getTypes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val items: StateFlow<List<CatalogPaint>> = _filters
        .flatMapLatest { f ->
            db.paintDao().filterCatalog(
                brandId = f.brandId,
                rangeId = f.rangeId,
                type = f.type,
                metallic = f.metallic,
                includeDiscontinued = f.includeDiscontinued,
                query = f.query
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun toggleRange(value: String) {
        _filters.update { it.copy(rangeId = if (it.rangeId == value) null else value) }
    }

    fun toggleType(value: String) {
        _filters.update { it.copy(type = if (it.type == PaintType from value) null else PaintType from value) }
    }

    fun cycleMetallic() {
        _filters.update { f ->
            f.copy(metallic = when (f.metallic) {
                null -> true
                true -> false
                false -> null
            })
        }
    }

    fun setIncludeDiscontinued(value: Boolean) {
        _filters.update { it.copy(includeDiscontinued = value) }
    }

    fun setQuery(value: String) {
        _filters.update { it.copy(query = value.ifBlank { null }) }
    }

    fun addToCollection(paint: Paint) {
        viewModelScope.launch {
            db.ownedPaintDao().addToCollection(paint.id)
        }
    }
}
