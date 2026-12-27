package fr.ralzareck.prismaticgallery.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import fr.ralzareck.prismaticgallery.data.local.brand.Brand
import fr.ralzareck.prismaticgallery.data.local.brand.BrandDao
import fr.ralzareck.prismaticgallery.data.local.manufacturer.Manufacturer
import fr.ralzareck.prismaticgallery.data.local.manufacturer.ManufacturerDao
import fr.ralzareck.prismaticgallery.data.local.paint.Paint
import fr.ralzareck.prismaticgallery.data.local.paint.PaintDao

@Database(
    entities = [Manufacturer::class, Brand::class, Paint::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun manufacturerDao(): ManufacturerDao
    abstract fun brandDao(): BrandDao
    abstract fun paintDao(): PaintDao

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