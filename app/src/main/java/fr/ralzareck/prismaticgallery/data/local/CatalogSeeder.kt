package fr.ralzareck.prismaticgallery.data.local

import android.content.Context
import android.util.Log
import fr.ralzareck.prismaticgallery.data.local.brand.Brand
import fr.ralzareck.prismaticgallery.data.local.manufacturer.Manufacturer
import fr.ralzareck.prismaticgallery.data.local.paint.Paint
import fr.ralzareck.prismaticgallery.data.local.paint.PaintType
import org.json.JSONArray

class CatalogSeeder(
    private val context: Context,
    private val db: AppDatabase
) {
    suspend fun seedIfEmpty() {
        if (db.paintDao().count() > 0) return
        Log.d("manufacturerDao", db.manufacturerDao().count().toString())
        val manufacturerData = JSONArray(readAsset("catalog/manufacturers.json"))
        val manufacturers = mutableListOf<Manufacturer>()
        val brands = mutableListOf<Brand>()

        for (i in 0 until manufacturerData.length()) {
            val m = manufacturerData.getJSONObject(i)
            Log.d("seedIfEmpty", m.toString())
            val mId = formatId(m.getString("name"))
            manufacturers.add(Manufacturer(
                id = mId,
                name = m.getString("name"),
                link = m.getString("link"),
                country = m.optString("country")
            ))

            val brandData = m.getJSONArray("brands")
            for (j in 0 until brandData.length()) {
                val b = brandData.getJSONObject(j)
                val bId = formatId(arrayOf(
                    m.getString("name"),
                    b.getString("name")
                ).joinToString("-"))
                brands.add(Brand(
                    id = bId,
                    name = b.getString("name"),
                    manufacturerId = mId
                ))
            }

        }
        db.manufacturerDao().insertAll(manufacturers)
        db.brandDao().insertAll(brands)

        val brandIdByKey = db.brandDao().getAllWithManufacturer()
            .associateBy { "${it.manufacturerName}/${it.name}" }.mapValues { it.value.id }

        val paintFiles = context.assets.list("catalog/paints")
            ?.filter { it.endsWith(".json") }.orEmpty()
        val paints = paintFiles.flatMap { fileName ->
            val array = JSONArray(readAsset("catalog/paints/$fileName"))
            List(array.length()) { i ->
                val p = array.getJSONObject(i)
                Log.d("paint", p.getString("type"))
                val manufacturer = p.getString("manufacturer")
                val brand = p.getString("brand")
                val pId = formatId(arrayOf(
                    manufacturer,
                    brand,
                    p.getString("name")
                ).joinToString("-"))
                Paint(
                    id = pId,
                    name = p.getString("name"),
                    brandId = brandIdByKey.getValue("$manufacturer/$brand"),
                    range = p.getString("range"),
                    type = PaintType from p.getString("type"),
                    colorHex = p.getString("colorHex"),
                    code = if (p.isNull("code")) null else p.getString("code"),
                    discontinued = p.optBoolean("discontinued", false),
                    metallic = p.optBoolean("metallic", false)
                )
            }
        }
        db.paintDao().insertAll(paints)
    }

    private fun readAsset(path: String): String =
        context.assets.open(path).bufferedReader().use { it.readText() }
}