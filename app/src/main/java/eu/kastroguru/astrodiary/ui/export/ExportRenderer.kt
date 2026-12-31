package eu.kastroguru.astrodiary.ui.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Picture
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import eu.kastroguru.astrodiary.R
import eu.kastroguru.astrodiary.ui.common.richText
import java.io.OutputStream
import kotlin.math.max
import kotlin.math.min

/** Lays an [ExportDoc] out as an A4 report or as one tall picture. Touches no view, so it runs off the main thread. */
class ExportRenderer(private val context: Context) {

    // ── PDF ───────────────────────────────────────────────────────────────────

    fun writePdf(doc: ExportDoc, out: OutputStream) {
        val pdf = PdfDocument()
        try {
            Pages(pdf, doc).run {
                doc.picture?.let { picture(it) }
                if (doc.facts.isNotEmpty()) facts(doc.facts)
                for (section in doc.sections) section(section)
                finish()
            }
            pdf.writeTo(out)
        } finally {
            pdf.close()
        }
    }

    /** A cursor running down A4 pages, opening the next one whenever something no longer fits. */
    private inner class Pages(private val pdf: PdfDocument, private val doc: ExportDoc) {
        private var number = 0
        private var page: PdfDocument.Page? = null
        private lateinit var canvas: Canvas
        private var y = 0f
        private val inner = PAGE_W - 2 * MARGIN

        init { open() }

        private fun open() {
            number++
            page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_W.toInt(), PAGE_H.toInt(), number).create())
            canvas = page!!.canvas
            y = if (number == 1) header(canvas, PAGE_W, 1f, doc) + 18f else MARGIN
            val foot = paint(8f, MUTED)
            canvas.drawText(context.getString(R.string.app_name), MARGIN, PAGE_H - 22f, foot)
            foot.textAlign = Paint.Align.RIGHT
            canvas.drawText("$number", PAGE_W - MARGIN, PAGE_H - 22f, foot)
        }

        private fun next() { pdf.finishPage(page); page = null; open() }
        fun finish() { pdf.finishPage(page); page = null }
        private fun room() = PAGE_H - BOTTOM - y

        fun picture(picture: Picture) {
            val ratio = picture.height / picture.width.toFloat()
            // The facts belong on the same page as the picture, so it leaves them their place
            val factRows = (doc.facts.size + 1) / 2
            val height = min(inner * ratio, max(260f, room() - factRows * 17f - 16f))
            val width = height / ratio
            val left = (PAGE_W - width) / 2f
            canvas.drawPicture(picture, RectF(left, y, left + width, y + height))
            y += height + 14f
        }

        fun facts(facts: List<Pair<String, String>>) {
            // Two columns when every value is short, one when any of them needs the line
            val label = paint(8.5f, GOLD, MEDIUM)
            val value = paint(10f, INK)
            val half = (inner - 18f) / 2f
            val fits = facts.all { label.measureText(it.first) + value.measureText(it.second) + 12f < half }
            val columns = if (fits) 2 else 1
            val rows = (facts.size + columns - 1) / columns
            for (r in 0 until rows) {
                if (room() < 17f) next()
                for (c in 0 until columns) {
                    val (name, text) = facts.getOrNull(c * rows + r) ?: continue
                    val x = MARGIN + c * (half + 18f)
                    val end = x + if (columns == 2) half else inner
                    canvas.drawText(name, x, y + 11f, label)
                    canvas.drawText(text, end - value.measureText(text), y + 11f, value)
                    canvas.drawLine(x, y + 16f, end, y + 16f, Paint().apply { color = RULE; strokeWidth = 0.5f })
                }
                y += 17f
            }
            y += 14f
        }

        fun section(s: ExportSection) {
            val pictureH = s.picture?.let { min(inner * it.height / it.width, SECTION_PICTURE) } ?: 0f
            if (room() < 90f + pictureH) next() else y += 8f
            paragraph(s.title.uppercase(java.util.Locale.getDefault()), paint(9f, GOLD, MEDIUM).apply { letterSpacing = 0.1f }, 3f)
            s.heading?.let { paragraph(it, paint(14f, INK, MEDIUM), 5f) }
            s.picture?.let {
                val half = pictureH * it.width / it.height / 2f
                canvas.drawPicture(it, RectF(PAGE_W / 2f - half, y, PAGE_W / 2f + half, y + pictureH))
                y += pictureH + 12f
            }
            for ((label, text) in s.items) {
                if (label.isNotEmpty()) {
                    if (room() < 46f) next()              // never a label alone at the foot of a page
                    paragraph(label, paint(10.5f, INK, MEDIUM), 2f)
                }
                if (text.isNotEmpty()) paragraph(richText(text), paint(10f, BODY), 9f)
            }
        }

        private fun paragraph(text: CharSequence, paint: TextPaint, after: Float) {
            val layout = layout(text, paint, inner)
            var line = 0
            while (line < layout.lineCount) {
                val top = layout.getLineTop(line)
                var last = line
                while (last < layout.lineCount && layout.getLineBottom(last) - top <= room()) last++
                if (last == line) { next(); continue }
                val bottom = layout.getLineBottom(last - 1)
                canvas.save()
                canvas.translate(MARGIN, y - top)
                canvas.clipRect(0f, top.toFloat(), inner, bottom.toFloat())
                layout.draw(canvas)
                canvas.restore()
                y += bottom - top
                line = last
                if (line < layout.lineCount) next()
            }
            y += after
        }
    }

    // ── Image ─────────────────────────────────────────────────────────────────

    fun drawImage(doc: ExportDoc): Bitmap {
        val w = IMAGE_W
        val k = w / PAGE_W * 1.35f                         // a phone is read closer than a page
        val measured = header(Canvas(), w, k, doc)
        val pictureH = doc.imagePicture?.let { (w - 2 * GAP) * it.height / it.width } ?: 0f
        val value = paint(11f * k, INK)
        val label = paint(9.5f * k, GOLD, MEDIUM)
        val half = (w - 3 * GAP) / 2f
        val fits = doc.facts.all { label.measureText(it.first) + value.measureText(it.second) + 24f < half }
        val columns = if (fits) 2 else 1
        val rowH = 19f * k
        val rows = (doc.facts.size + columns - 1) / columns
        val height = measured + GAP + pictureH + GAP * 0.6f + rows * rowH + GAP * 1.8f

        val bitmap = Bitmap.createBitmap(w.toInt(), height.toInt(), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        header(canvas, w, k, doc)
        var y = measured + GAP
        doc.imagePicture?.let {
            canvas.drawPicture(it, RectF(GAP, y, w - GAP, y + pictureH))
            y += pictureH + GAP * 0.6f
        }
        for (r in 0 until rows) {
            for (c in 0 until columns) {
                val (name, text) = doc.facts.getOrNull(c * rows + r) ?: continue
                val x = GAP + c * (half + GAP)
                val end = x + if (columns == 2) half else w - 2 * GAP
                canvas.drawText(name, x, y + rowH * 0.66f, label)
                canvas.drawText(text, end - value.measureText(text), y + rowH * 0.66f, value)
                canvas.drawLine(x, y + rowH * 0.95f, end, y + rowH * 0.95f, Paint().apply { color = RULE; strokeWidth = 1.5f })
            }
            y += rowH
        }
        val foot = paint(9f * k, MUTED).apply { textAlign = Paint.Align.CENTER }
        canvas.drawText(context.getString(R.string.app_name), w / 2f, height - GAP * 0.6f, foot)
        return bitmap
    }

    // ── Shared ────────────────────────────────────────────────────────────────

    /** The night-violet band both formats open with. Returns its height; drawing on an empty canvas measures it. */
    private fun header(canvas: Canvas, w: Float, k: Float, doc: ExportDoc): Float {
        val pad = 34f * k
        val title = layout(doc.title, paint(21f * k, Color.WHITE, SERIF), w - 2 * pad)
        val subtitle = layout(doc.subtitle, paint(10.5f * k, Color.parseColor("#D9D3F2")), w - 2 * pad)
        val height = pad * 0.75f + title.height + 4f * k + subtitle.height + pad * 0.65f
        canvas.drawRect(0f, 0f, w, height, Paint().apply {
            shader = LinearGradient(0f, 0f, w, height, Color.parseColor("#1C1844"), Color.parseColor("#4A3A80"), Shader.TileMode.CLAMP)
        })
        // The eight-ray star of the app's icon, faint, in the corner
        val star = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E8C87A"); strokeCap = Paint.Cap.ROUND }
        val sx = w - pad * 1.1f; val sy = height / 2f
        for (i in 0 until 8) {
            val a = Math.toRadians(i * 45.0)
            val r = (if (i % 2 == 0) 15f else 9f) * k
            star.strokeWidth = (if (i % 2 == 0) 1.6f else 1.1f) * k
            canvas.drawLine(sx, sy, sx + r * Math.cos(a).toFloat(), sy + r * Math.sin(a).toFloat(), star)
        }
        canvas.save()
        canvas.translate(pad, pad * 0.75f); title.draw(canvas)
        canvas.translate(0f, title.height + 4f * k); subtitle.draw(canvas)
        canvas.restore()
        return height
    }

    private fun paint(size: Float, color: Int, face: Typeface = Typeface.SANS_SERIF) =
        // Page units are large: without these flags letters snap to whole points and words fall apart
        TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG or Paint.LINEAR_TEXT_FLAG).apply {
        textSize = size; this.color = color; typeface = face
    }

    @Suppress("DEPRECATION")   // the builder needs API 23, the app starts at 21
    private fun layout(text: CharSequence, paint: TextPaint, width: Float) =
        StaticLayout(text, paint, width.toInt(), Layout.Alignment.ALIGN_NORMAL, 1.18f, 0f, false)

    private companion object {
        const val PAGE_W = 595f
        const val PAGE_H = 842f
        const val MARGIN = 44f
        const val BOTTOM = 44f
        const val SECTION_PICTURE = 600f
        const val IMAGE_W = 1240f
        const val GAP = 48f
        val INK = Color.parseColor("#2F2A45")
        val BODY = Color.parseColor("#4A4660")
        val GOLD = Color.parseColor("#9A7430")
        val MUTED = Color.parseColor("#9A95AE")
        val RULE = Color.parseColor("#E4E0EF")
        val MEDIUM: Typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        val SERIF: Typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
    }
}
