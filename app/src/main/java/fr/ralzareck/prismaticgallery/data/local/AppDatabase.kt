package fr.ralzareck.prismaticgallery.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import fr.ralzareck.prismaticgallery.data.local.barcode.Barcode
import fr.ralzareck.prismaticgallery.data.local.barcode.BarcodeDao
import fr.ralzareck.prismaticgallery.data.local.brand.Brand
import fr.ralzareck.prismaticgallery.data.local.brand.BrandDao
import fr.ralzareck.prismaticgallery.data.local.paint.OwnedPaint
import fr.ralzareck.prismaticgallery.data.local.paint.OwnedPaintDao
import fr.ralzareck.prismaticgallery.data.local.paint.Paint
import fr.ralzareck.prismaticgallery.data.local.paint.PaintDao
import fr.ralzareck.prismaticgallery.data.local.range.Range
import fr.ralzareck.prismaticgallery.data.local.range.RangeDao
import fr.ralzareck.prismaticgallery.data.local.tags.PaintTag
import fr.ralzareck.prismaticgallery.data.local.tags.PaintTagDao

@Database(
    entities = [Brand::class, Range::class, Paint::class, OwnedPaint::class, PaintTag::class, Barcode::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun brandDao(): BrandDao
    abstract fun rangeDao(): RangeDao
    abstract fun paintDao(): PaintDao
    abstract fun ownedPaintDao(): OwnedPaintDao
    abstract fun paintTagDao(): PaintTagDao
    abstract fun barcodeDao(): BarcodeDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "prismatic_gallery.db"
                ).fallbackToDestructiveMigration(false).build().also { instance = it }
            }
    }
}