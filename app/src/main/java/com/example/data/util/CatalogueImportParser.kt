package com.example.data.util

import android.content.Context
import android.net.Uri
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.zip.ZipInputStream

data class ParsedCatalogueProduct(
    val title: String,
    val description: String,
    val specifications: String,
    val category: String,
    val subcategory: String,
    val sku: String,
    val hsnCode: String,
    val gstPercent: Double,
    val mrpInr: Double,
    val sellingPriceInr: Double,
    val stockQty: Long,
    val weightGrams: Long,
    val dimensionsCm: String,
    val variantsSummary: String,
    val imageUrl: String = ""
)

data class CatalogueImportResult(
    val sourceType: String,
    val products: List<ParsedCatalogueProduct>,
    val extractedImageNames: List<String>,
    val summaryMessage: String
)

object CatalogueImportParser {

    /**
     * Parses CSV, Excel-exported CSV/TSV, or ZIP archives (containing catalogue CSV + product images)
     * selected via Android Storage Access Framework (zero storage permissions required).
     */
    fun parseFromUri(context: Context, uri: Uri): Result<CatalogueImportResult> {
        return try {
            val mimeType = context.contentResolver.getType(uri).orEmpty().lowercase()
            val pathLower = uri.toString().lowercase()
            val isZip = mimeType.contains("zip") || pathLower.endsWith(".zip")

            if (isZip) {
                parseZipArchive(context, uri)
            } else {
                val lines = context.contentResolver.openInputStream(uri)?.use { stream ->
                    BufferedReader(InputStreamReader(stream)).readLines()
                }.orEmpty()
                val products = parseDelimitedLines(lines)
                val source = if (pathLower.endsWith(".tsv") || pathLower.contains("excel") || mimeType.contains("sheet")) "EXCEL" else "CSV"
                Result.success(
                    CatalogueImportResult(
                        sourceType = source,
                        products = products,
                        extractedImageNames = emptyList(),
                        summaryMessage = "Parsed ${products.size} products from $source file."
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseZipArchive(context: Context, uri: Uri): Result<CatalogueImportResult> {
        val products = mutableListOf<ParsedCatalogueProduct>()
        val imageNames = mutableListOf<String>()
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            ZipInputStream(inputStream).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val name = entry.name
                    if (!entry.isDirectory) {
                        val lower = name.lowercase()
                        when {
                            lower.endsWith(".csv") || lower.endsWith(".tsv") -> {
                                val text = zis.readBytes().toString(Charsets.UTF_8)
                                products += parseDelimitedLines(text.lines())
                            }
                            lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png") || lower.endsWith(".webp") -> {
                                imageNames += name.substringAfterLast('/')
                            }
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }
        }
        return Result.success(
            CatalogueImportResult(
                sourceType = "ZIP",
                products = products,
                extractedImageNames = imageNames,
                summaryMessage = "Extracted ${products.size} products and ${imageNames.size} product images from ZIP."
            )
        )
    }

    /**
     * Expected columns:
     * title,description,category,subcategory,sku,hsn,gst,mrp,selling_price,stock,weight_grams,dimensions,variants,specs
     */
    fun parseDelimitedLines(lines: List<String>): List<ParsedCatalogueProduct> {
        val cleaned = lines.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleaned.isEmpty()) return emptyList()
        val delimiter = if (cleaned.first().contains('\t')) '\t' else ','
        val startIndex = if (cleaned.first().lowercase().contains("title") || cleaned.first().lowercase().contains("sku")) 1 else 0

        return cleaned.drop(startIndex).mapIndexedNotNull { idx, line ->
            val cols = line.split(delimiter).map { it.trim().trim('"') }
            if (cols.size < 2) return@mapIndexedNotNull null
            val title = cols.getOrNull(0)?.takeIf { it.length >= 2 } ?: return@mapIndexedNotNull null
            val mrp = cols.getOrNull(7)?.toDoubleOrNull()?.coerceAtLeast(10.0) ?: 999.0
            val selling = cols.getOrNull(8)?.toDoubleOrNull()?.coerceIn(1.0, mrp) ?: mrp
            ParsedCatalogueProduct(
                title = title.take(150),
                description = cols.getOrNull(1)?.ifBlank { "$title crafted in India" } ?: "$title crafted in India",
                category = cols.getOrNull(2)?.ifBlank { "Ethnic Fashion" } ?: "Ethnic Fashion",
                subcategory = cols.getOrNull(3)?.ifBlank { "General" } ?: "General",
                sku = cols.getOrNull(4)?.ifBlank { "BB-BULK-${1000 + idx}" } ?: "BB-BULK-${1000 + idx}",
                hsnCode = cols.getOrNull(5)?.filter { it.isDigit() }?.take(8)?.ifBlank { "6204" } ?: "6204",
                gstPercent = cols.getOrNull(6)?.toDoubleOrNull()?.coerceIn(0.0, 28.0) ?: 12.0,
                mrpInr = mrp,
                sellingPriceInr = selling,
                stockQty = cols.getOrNull(9)?.toLongOrNull()?.coerceIn(1L, 100000L) ?: 25L,
                weightGrams = cols.getOrNull(10)?.toLongOrNull()?.coerceIn(50L, 50000L) ?: 450L,
                dimensionsCm = cols.getOrNull(11)?.ifBlank { "24x18x8" } ?: "24x18x8",
                variantsSummary = cols.getOrNull(12)?.ifBlank { "Standard" } ?: "Standard",
                specifications = cols.getOrNull(13)?.ifBlank { "Made in India • GST Verified" } ?: "Made in India • GST Verified"
            )
        }
    }
}
