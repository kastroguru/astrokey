package eu.kastroguru.astrodiary.ui.export

import android.graphics.Picture
import android.view.View

/**
 * What a screen hands over to be shared: the same content it shows, in an order made for paper.
 * One shape for every screen, so the PDF and the image look alike wherever they come from.
 */
class ExportDoc(
    val title: String,
    val subtitle: String,
    /** Base of the file name, without the extension. */
    val fileName: String,
    val picture: Picture?,
    /** The short facts: on the image under the picture, and on the first page of the PDF. */
    val facts: List<Pair<String, String>> = emptyList(),
    /** The texts; only in the PDF, an image could not carry them. */
    val sections: List<ExportSection> = emptyList(),
    /** What the image shows when the open page has a picture of its own; the PDF puts that one in its section. */
    val imagePicture: Picture? = picture,
)

/** [items] pair a small label with its text; an empty label continues the paragraph above. [picture] stands before them. */
class ExportSection(val title: String, val heading: String?, val items: List<Pair<String, String>>, val picture: Picture? = null)

/** A screen with something worth sharing. Null while it is still loading. */
interface Exportable {
    fun export(): ExportDoc?
}

/** The view as drawing commands, so a PDF gets lines and letters instead of pixels. */
fun View.record(): Picture? {
    if (width == 0 || height == 0) return null
    return Picture().also {
        draw(it.beginRecording(width, height))
        it.endRecording()
    }
}
