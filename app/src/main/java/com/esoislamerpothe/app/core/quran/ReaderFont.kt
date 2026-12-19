package com.esoislamerpothe.app.core.quran

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.esoislamerpothe.app.R
import java.io.File
import java.io.IOException

/** Private copy of a user-supplied, licensed font. The original Quran text is untouched. */
object ReaderFont {
    private const val MAX_BYTES = 12L * 1024 * 1024
    private fun file(context: Context) = File(context.filesDir, "quran_custom_font")
    fun isCustom(context: Context) = file(context).isFile

    fun family(context: Context): FontFamily {
        val f = file(context)
        if (f.isFile) {
            runCatching { FontFamily(Typeface.createFromFile(f)) }.getOrNull()?.let { return it }
        }
        return FontFamily(Font(R.font.amiri_quran))
    }

    fun install(context: Context, uri: Uri) {
        // Stage on the same volume; replace only after successful parsing.
        val temp = File.createTempFile("quran_font_", ".tmp", context.filesDir)
        try {
            val stream = context.contentResolver.openInputStream(uri) ?: throw IOException("Cannot open font")
            stream.use { input ->
                temp.outputStream().use { output ->
                    val buf = ByteArray(8192)
                    var size = 0L
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        size += n
                        if (size > MAX_BYTES) throw IOException("Font too large")
                        output.write(buf, 0, n)
                    }
                }
            }
            val magic = ByteArray(4)
            val read = temp.inputStream().use { it.read(magic) }
            val trueType = byteArrayOf(0, 1, 0, 0)
            val openType = byteArrayOf(79, 84, 84, 79) // OTTO
            if (read != 4 || !(magic.contentEquals(trueType) || magic.contentEquals(openType))) throw IOException("Unsupported font")
            Typeface.createFromFile(temp) // Android parser must accept the file.
            if (!temp.renameTo(file(context))) throw IOException("Could not install font")
        } finally { temp.delete() }
    }

    fun reset(context: Context): Boolean = !file(context).exists() || file(context).delete()
}
