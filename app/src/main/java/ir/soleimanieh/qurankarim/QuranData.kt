package ir.soleimanieh.qurankarim

import android.content.Context
import com.google.gson.JsonParser

internal data class QuranVerse(val number: Int, val arabic: String, val translation: String)
internal object QuranData {
    private val codes = mapOf("فولادوند" to "fooladvand", "مکارم شیرازی" to "makarem", "الهی قمشه‌ای" to "ghomshei", "انصاریان" to "ansarian")
    fun loadSurah(context: Context, surah: Int, translation: String): List<QuranVerse> {
        val ar = read(context, "quran/arabic/$surah.json")
        val tr = read(context, "quran/translations/${codes[translation] ?: "fooladvand"}/$surah.json")
        require(ar.size == tr.size) { "تعداد آیات متن و ترجمه یکسان نیست." }
        return ar.indices.map { QuranVerse(it + 1, ar[it], tr[it]) }
    }
    private fun read(context: Context, path: String): List<String> {
        val raw = context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
        return JsonParser.parseString(raw).asJsonArray.map { it.asString }
    }
}
