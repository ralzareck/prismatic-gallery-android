package fr.ralzareck.prismaticgallery.data.local

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import fr.ralzareck.prismaticgallery.data.local.barcode.Barcode
import fr.ralzareck.prismaticgallery.data.local.brand.Brand
import fr.ralzareck.prismaticgallery.data.local.paint.Paint
import fr.ralzareck.prismaticgallery.data.local.paint.types.PaintBinder
import fr.ralzareck.prismaticgallery.data.local.paint.types.PaintFormat
import fr.ralzareck.prismaticgallery.data.local.paint.types.PaintType
import fr.ralzareck.prismaticgallery.data.local.range.Range
import fr.ralzareck.prismaticgallery.data.local.tags.PaintTag
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import androidx.core.content.edit

class CatalogSeeder(
    private val context: Context,
    private val db: AppDatabase
) {
    private data class Diff<T>(
        val toInsert: List<T>,
        val toUpdate: List<T>,
        val toDelete: List<T>
    )

    suspend fun syncIfNeeded() {
        val hash = computeCatalogHash()
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.getString(HASH_KEY, null) == hash && db.paintDao().count() > 0) return

        // ---------- Parse catalog (no DB access) ----------
        val brandsData = JSONObject(readAsset("catalog/brands.json"))
        val brands = mutableListOf<Brand>()
        val ranges = mutableListOf<Range>()
        val brandSlugByName = mutableMapOf<String, String>()
        val rangeSlugByKey = mutableMapOf<String, String>()

        for (bKey in brandsData.keys()) {
            val b = brandsData.getJSONObject(bKey)
            val brandSlug = b.optString("slug", slugify(bKey))
            brandSlugByName[bKey] = brandSlug
            brands.add(Brand(
                id = brandSlug,
                name = bKey,
                manufacturer = b.optString("manufacturer", bKey),
                country = b.optString("country"),
                link = b.optString("link"),
                discontinued = b.optBoolean("discontinued"),
                note = b.optString("note")
            ))

            Log.d("Brands", b.toString())
            val rangeData = b.getJSONObject("ranges")
            for (rKey in rangeData.keys()) {
                val r = rangeData.getJSONObject(rKey)
                val rangeSlug = r.optString("slug", slugify(rKey))
                val rId = "$brandSlug-$rangeSlug"
                ranges.add(Range(
                    id = rId,
                    name = rKey,
                    brandId = brandSlug,
                    format = PaintFormat from r.getString("format"),
                    binder = PaintBinder from r.getString("binder"),
                    defaultType = PaintType from r.getString("defaultType"),
                    discontinued = r.optBoolean("discontinued"),
                    metallic = r.optBoolean("metallic"),
                    note = r.optString("note")
                ))
                rangeSlugByKey["$bKey/$rKey"] = rangeSlug
            }
        }

        val paintFiles = context.assets.list("catalog/paints")
            ?.filter { it.endsWith(".json") }.orEmpty()
        val paintTags = mutableListOf<PaintTag>()
        val barcodes = mutableListOf<Barcode>()
        val paints = paintFiles.flatMap { fileName ->
            val array = JSONArray(readAsset("catalog/paints/$fileName"))
            List(array.length()) { i ->
                val p = array.getJSONObject(i)
                Log.d("paint", p.getString("type"))
                val brand = p.getString("brand")
                val range = p.getString("range")
                val brandSlug = brandSlugByName.getValue(brand)
                val rangeSlug = rangeSlugByKey.getValue("$brand/$range")
                val paintSlug = p.optString("slug", slugify(p.getString("name")))
                val pId = "$brandSlug-$rangeSlug-$paintSlug"
                val tagArray = p.optJSONArray("tags")
                if (tagArray != null) {
                    paintTags += List(tagArray.length()) { j ->
                        PaintTag(
                            paintId = pId,
                            tag = tagArray.getString(j)
                        )
                    }
                }
                val barcodeArray = p.optJSONArray("barcode")
                if (barcodeArray != null) {
                    barcodes += List(barcodeArray.length()) { j ->
                        Barcode(
                            value = barcodeArray.getString(j),
                            paintId = pId
                        )
                    }
                }
                Paint(
                    id = pId,
                    name = p.getString("name"),
                    rangeId = "$brandSlug-$rangeSlug",
                    type = PaintType from p.getString("type"),
                    colorHex = p.getString("colorHex"),
                    code = if (p.isNull("code")) null else p.getString("code"),
                    discontinued = p.optBoolean("discontinued", false),
                    metallic = p.optBoolean("metallic", false)
                )
            }
        }

        // ---------- Diff and apply (single transaction) ----------
        db.withTransaction {
            val brandDiff = diffById(brands, db.brandDao().getAll(), Brand::id)
            if (brandDiff.toInsert.isNotEmpty()) db.brandDao().insertAll(brandDiff.toInsert)
            if (brandDiff.toUpdate.isNotEmpty()) db.brandDao().updateAll(brandDiff.toUpdate)

            val rangeDiff = diffById(ranges, db.rangeDao().getAll(), Range::id)
            if (rangeDiff.toInsert.isNotEmpty()) db.rangeDao().insertAll(rangeDiff.toInsert)
            if (rangeDiff.toUpdate.isNotEmpty()) db.rangeDao().updateAll(rangeDiff.toUpdate)

            // Preserve user-written notes when comparing/updating paints
            val existingPaints = db.paintDao().getAll()
            val existingById = existingPaints.associateBy { it.id }
            val desiredPaints = paints.map { p ->
                p.copy(notes = existingById[p.id]?.notes ?: "")
            }
            val paintDiff = diffById(desiredPaints, existingPaints, Paint::id)
            if (paintDiff.toInsert.isNotEmpty()) db.paintDao().insertAll(paintDiff.toInsert)
            if (paintDiff.toUpdate.isNotEmpty()) db.paintDao().updateAll(paintDiff.toUpdate)
            if (paintDiff.toDelete.isNotEmpty()) db.paintDao().deleteAll(paintDiff.toDelete)

            val desiredTags = paintTags.toSet()
            val existingTags = db.paintTagDao().getAll().toSet()
            val tagsToAdd = (desiredTags - existingTags).toList()
            val tagsToRemove = (existingTags - desiredTags).toList()
            if (tagsToAdd.isNotEmpty()) db.paintTagDao().insertAll(tagsToAdd)
            if (tagsToRemove.isNotEmpty()) db.paintTagDao().deleteAll(tagsToRemove)

            val barcodeDiff = diffById(barcodes, db.barcodeDao().getAll(), Barcode::value)
            if (barcodeDiff.toInsert.isNotEmpty()) db.barcodeDao().insertAll(barcodeDiff.toInsert)
            if (barcodeDiff.toUpdate.isNotEmpty()) db.barcodeDao().updateAll(barcodeDiff.toUpdate)
            if (barcodeDiff.toDelete.isNotEmpty()) db.barcodeDao().deleteAll(barcodeDiff.toDelete)

            // Deletes last, to respect foreign keys (paints before ranges before brands)
            if (rangeDiff.toDelete.isNotEmpty()) db.rangeDao().deleteAll(rangeDiff.toDelete)
            if (brandDiff.toDelete.isNotEmpty()) db.brandDao().deleteAll(brandDiff.toDelete)
        }

        prefs.edit { putString(HASH_KEY, hash) }
    }

    private fun <T> diffById(
        desired: List<T>,
        existing: List<T>,
        idOf: (T) -> String
    ): Diff<T> {
        val existingById = existing.associateBy(idOf)
        val desiredIds = desired.map(idOf).toSet()
        return Diff(
            toInsert = desired.filter { idOf(it) !in existingById },
            toUpdate = desired.filter {
                idOf(it) in existingById && existingById.getValue(idOf(it)) != it
            },
            toDelete = existing.filter { idOf(it) !in desiredIds }
        )
    }

    private fun computeCatalogHash(): String {
        val paintFiles = context.assets.list("catalog/paints")
            ?.filter { it.endsWith(".json") }.orEmpty().sorted()
        val files = listOf("catalog/brands.json") + paintFiles.map { "catalog/paints/$it" }
        val digest = MessageDigest.getInstance("SHA-256")
        for (file in files) {
            digest.update(file.toByteArray())
            digest.update(readAsset(file).toByteArray())
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun slugify(name: String): String = name.lowercase()
        .replace(Regex("[^a-z]+"), "-")
        .replace(Regex("-+"), "-")
        .trim('-')

    private fun readAsset(path: String): String =
        context.assets.open(path).bufferedReader().use { it.readText() }

    companion object {
        private const val PREFS_NAME = "catalog_prefs"
        private const val HASH_KEY = "content_hash"
    }
}
