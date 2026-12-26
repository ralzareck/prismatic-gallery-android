package fr.ralzareck.prismaticgallery.data.local.manufacturer

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ManufacturerDao {
    @Insert
    suspend fun insertAll(items: List<Manufacturer>)

    @Query("SELECT * FROM manufacturers")
    suspend fun getAll(): List<Manufacturer>

    @Query("SELECT * FROM manufacturers WHERE id == :manufacturerId")
    fun get(manufacturerId: Long?): Manufacturer

    @Query("SELECT COUNT(*) FROM manufacturers")
    suspend fun count(): Int
}