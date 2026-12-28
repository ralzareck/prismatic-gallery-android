package fr.ralzareck.prismaticgallery.ui.paint

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import fr.ralzareck.prismaticgallery.data.local.AppDatabase
import fr.ralzareck.prismaticgallery.data.local.paint.CatalogPaint
import fr.ralzareck.prismaticgallery.data.local.paint.Paint
import fr.ralzareck.prismaticgallery.data.local.paint.PaintType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PaintsViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.get(application).paintDao()

    val items: StateFlow<List<CatalogPaint>> = dao.getOwned()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun increment(item: CatalogPaint) {
        viewModelScope.launch {
            dao.update(item.paint.copy(quantityOwned = item.paint.quantityOwned + 1))
        }
    }

    fun decrement(item: CatalogPaint) {
        viewModelScope.launch {
            if (item.paint.quantityOwned >= 1) {
                dao.update(item.paint.copy(quantityOwned = item.paint.quantityOwned - 1))
            }
        }
    }

    fun remove(item: CatalogPaint) {
        viewModelScope.launch {
            dao.update(item.paint.copy(quantityOwned = 0))
        }
    }

    /*
    fun addCustom(name: String, colorHex: String?) {
        viewModelScope.launch {
            val paint = Paint(
                id = name.lowercase().replace(" ", "_"),
                name = name,
                brandId = "custom",
                range = "Custom",
                type = PaintType.OTHER,
                colorHex = colorHex ?: "#FF888888",
                quantityOwned = 1
            )
            dao.insert(paint)
        }
    }
    */
}
