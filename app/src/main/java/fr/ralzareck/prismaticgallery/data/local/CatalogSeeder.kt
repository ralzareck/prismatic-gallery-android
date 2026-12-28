package fr.ralzareck.prismaticgallery.data.local

import android.content.Context
import android.util.Log
import fr.ralzareck.prismaticgallery.data.local.brand.Brand
import fr.ralzareck.prismaticgallery.data.local.paint.Paint
import fr.ralzareck.prismaticgallery.data.local.paint.types.PaintBinder
import fr.ralzareck.prismaticgallery.data.local.paint.types.PaintFormat
import fr.ralzareck.prismaticgallery.data.local.paint.types.PaintType
import fr.ralzareck.prismaticgallery.data.local.range.Range
import org.json.JSONArray
import org.json.JSONObject

class CatalogSeeder(
    private val context: Context,
    private val db: AppDatabase
) {
    suspend fun seedIfEmpty() {
        if (db.paintDao().count() > 0) return
        val brandsData = JSONObject(readAsset("catalog/brands.json"))
        val brands = mutableListOf<Brand>()
        val ranges = mutableListOf<Range>()

        for (bKey in brandsData.keys()) {
            val b = brandsData.getJSONObject(bKey)
            val bId = formatId(bKey)
            brands.add(Brand(
                id = bId,
                name = bKey,
                manufacturer = b.optString("manufacturer") ?: bKey,
                country = b.optString("country"),
                link = b.getString("link"),
                discontinued = b.optBoolean("discontinued"),
                note = b.optString("note")
            ))

            Log.d("Brands", b.toString())
            val rangeData = b.getJSONObject("ranges")
            for (rKey in rangeData.keys()) {
                val r = rangeData.getJSONObject(rKey)
                val rId = formatId(arrayOf(
                    bKey,
                    rKey
                ).joinToString("-"))
                ranges.add(Range(
                    id = rId,
                    name = rKey,
                    brandId = bId,
                    format = PaintFormat from r.getString("format"),
                    binder = PaintBinder from r.getString("binder"),
                    defaultType = PaintType from r.getString("defaultType"),
                    discontinued = r.optBoolean("discontinued"),
                    metallic = r.optBoolean("metallic"),
                    note = r.optString("note")
                ))
            }

        }
        db.brandDao().insertAll(brands)
        db.rangeDao().insertAll(ranges)

        val rangeIdByKey = db.rangeDao().getAllWithBrand()
            .associateBy { "${it.brandName}/${it.name}" }.mapValues { it.value.id }

        val paintFiles = context.assets.list("catalog/paints")
            ?.filter { it.endsWith(".json") }.orEmpty()
        val paints = paintFiles.flatMap { fileName ->
            val array = JSONArray(readAsset("catalog/paints/$fileName"))
            List(array.length()) { i ->
                val p = array.getJSONObject(i)
                Log.d("paint", p.getString("type"))
                val brand = p.getString("brand")
                val range = p.getString("range")
                val pId = formatId(arrayOf(
                    brand,
                    range,
                    p.getString("name")
                ).joinToString("-"))
                Paint(
                    id = pId,
                    name = p.getString("name"),
                    rangeId = rangeIdByKey.getValue("$brand/$range"),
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