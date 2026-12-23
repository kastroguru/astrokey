package eu.kastroguru.astrodiary.ui.export

import android.content.ClipData
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Log
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import eu.kastroguru.astrodiary.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.OutputStream

/**
 * The share button's menu. One button in the toolbar, whose content is whatever screen is open —
 * so no screen needs export buttons of its own. The file goes only where the person sends it.
 *
 * Create it with the activity: the save-to-phone pickers must be registered before it starts.
 */
class ExportSheet(private val activity: AppCompatActivity) {

    private enum class Format(val mime: String, val extension: String) {
        PDF("application/pdf", "pdf"), IMAGE("image/png", "png")
    }

    private val savePdf = activity.registerForActivityResult(ActivityResultContracts.CreateDocument(Format.PDF.mime)) { save(it, Format.PDF) }
    private val saveImage = activity.registerForActivityResult(ActivityResultContracts.CreateDocument(Format.IMAGE.mime)) { save(it, Format.IMAGE) }

    fun show(doc: ExportDoc) {
        val choices = arrayOf(
            activity.getString(R.string.export_share_pdf), activity.getString(R.string.export_share_image),
            activity.getString(R.string.export_save_pdf), activity.getString(R.string.export_save_image),
        )
        MaterialAlertDialogBuilder(activity)
            .setTitle(R.string.export_title)
            .setItems(choices) { _, which ->
                when (which) {
                    0 -> share(doc, Format.PDF)
                    1 -> share(doc, Format.IMAGE)
                    2 -> prepare(doc, Format.PDF, savePdf)
                    3 -> prepare(doc, Format.IMAGE, saveImage)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun share(doc: ExportDoc, format: Format) = working {
        val file = withContext(Dispatchers.Default) {
            val dir = File(activity.cacheDir, "exports").apply { mkdirs() }
            dir.listFiles()?.forEach { it.delete() }          // only our own previous exports live here
            File(dir, "${doc.fileName}.${format.extension}").also { f -> f.outputStream().use { write(doc, format, it) } }
        }
        val uri = FileProvider.getUriForFile(activity, "${activity.packageName}.exports", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = format.mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, doc.title)
            clipData = ClipData.newRawUri(doc.title, uri)      // lets the chooser show a preview
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        activity.startActivity(Intent.createChooser(send, activity.getString(R.string.export_title)))
    }

    /**
     * The report is written before the picker opens, not after. Android may close this screen while
     * the picker is in front; anything kept in memory is then gone, and the picker has already
     * created an empty file. A file in the cache is still there when the answer comes.
     */
    private fun pending(format: Format) = File(activity.cacheDir, "pending-export.${format.extension}")

    private fun prepare(doc: ExportDoc, format: Format, picker: ActivityResultLauncher<String>) = working {
        withContext(Dispatchers.Default) { pending(format).outputStream().use { write(doc, format, it) } }
        picker.launch("${doc.fileName}.${format.extension}")
    }

    private fun save(uri: Uri?, format: Format) {
        val ready = pending(format)
        if (uri == null) { ready.delete(); return }
        working {
            withContext(Dispatchers.IO) {
                try {
                    ready.inputStream().use { from -> activity.contentResolver.openOutputStream(uri)!!.use { from.copyTo(it) } }
                } catch (e: IOException) {
                    // Better no file than an empty one that looks saved
                    runCatching { DocumentsContract.deleteDocument(activity.contentResolver, uri) }
                    throw e
                } finally {
                    ready.delete()
                }
            }
            Toast.makeText(activity, R.string.export_saved, Toast.LENGTH_SHORT).show()
        }
    }

    private fun write(doc: ExportDoc, format: Format, out: OutputStream) {
        val renderer = ExportRenderer(activity)
        when (format) {
            Format.PDF -> renderer.writePdf(doc, out)
            Format.IMAGE -> renderer.drawImage(doc).run { compress(Bitmap.CompressFormat.PNG, 100, out); recycle() }
        }
    }

    private fun working(block: suspend () -> Unit) {
        activity.lifecycleScope.launch {
            try {
                block()
            } catch (e: Exception) {
                Log.e("ExportSheet", "Export failed", e)
                Toast.makeText(activity, R.string.export_failed, Toast.LENGTH_LONG).show()
            }
        }
    }

    companion object {
        /** "Мария — Хюман Дизайн" as a file name every system accepts. */
        fun fileName(vararg parts: String) =
            parts.filter { it.isNotBlank() }.joinToString(" - ").replace(Regex("[\\\\/:*?\"<>|\\n]"), " ").trim().take(80)
    }
}
