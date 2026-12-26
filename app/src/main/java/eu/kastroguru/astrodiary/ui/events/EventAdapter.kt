package eu.kastroguru.astrodiary.ui.events

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import eu.kastroguru.astrodiary.data.db.entity.HistoryEventEntity
import eu.kastroguru.astrodiary.databinding.ItemEventThumbnailBinding
import eu.kastroguru.astrodiary.domain.EventAspects
import eu.kastroguru.astrodiary.domain.model.Planet
import eu.kastroguru.astrodiary.domain.model.ZodiacSign
import eu.kastroguru.astrodiary.ui.chart.PlanetColors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Instagram-style gallery of events: a portrait thumbnail per event. If the event has an uploaded
 * image we show it; otherwise we draw the generated thumbnail of its most-exact aspect.
 */
class EventAdapter(
    private val scope: CoroutineScope,
    private val onClick: (HistoryEventEntity) -> Unit,
    private val onLongClick: (HistoryEventEntity) -> Unit
) : ListAdapter<HistoryEventEntity, EventAdapter.ViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEventThumbnailBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    inner class ViewHolder(private val b: ItemEventThumbnailBinding) : RecyclerView.ViewHolder(b.root) {
        private var loading: Job? = null

        /** Lets go of the photo while the gallery is not on screen; binding again brings it back. */
        fun release() {
            loading?.cancel()
            b.thumbView.bitmap = null
        }

        fun bind(entity: HistoryEventEntity) {
            // The custom view draws the photo (if any) as its base and overlays the info band; when
            // there's no photo it draws the most-exact-aspect art instead.
            loading?.cancel()
            val path = entity.imagePath
            b.thumbView.bitmap = path?.let { EventPhotos.cached(it, EventPhotos.THUMB_PX) }
            if (path != null && b.thumbView.bitmap == null)
                loading = scope.launch { b.thumbView.bitmap = EventPhotos.load(path, EventPhotos.THUMB_PX) }
            b.thumbView.data = buildThumbData(entity, b.root.context)
            b.root.setOnClickListener { onClick(entity) }
            b.root.setOnLongClickListener { onLongClick(entity); true }
        }
    }

    override fun onViewRecycled(holder: ViewHolder) = holder.release()

    private fun buildThumbData(entity: HistoryEventEntity, context: android.content.Context): EventThumbnailView.Data {
        val asp = EventAspects.mostExact(entity)
        val a = asp?.pointA ?: "sun"
        val c = asp?.pointB ?: "moon"
        val datetime = "%04d-%02d-%02d  %02d:%02d".format(entity.year, entity.month, entity.day, entity.hour, entity.minutes)
        fun sign(id: Int) = try { ZodiacSign.fromId(id) } catch (e: Exception) { null }
        return EventThumbnailView.Data(
            glyphA = glyphOf(a), colorA = PlanetColors.of(a),
            glyphB = glyphOf(c), colorB = PlanetColors.of(c),
            aspectSymbol = aspectSymbol(asp?.angle ?: 0), aspectColor = aspectColor(asp?.angle ?: 0),
            aspectLabel = EventAspectPhrase.aspectName(context, asp?.angle ?: 0),
            sunSign = sign(entity.sunS), sunColor = PlanetColors.of("sun"),
            moonSign = sign(entity.moonS), moonColor = PlanetColors.of("moon"),
            city = entity.city, datetime = datetime,
        )
    }

    private fun glyphOf(key: String): String = when (key) {
        "asc" -> "Asc"
        "mc"  -> "MC"
        else  -> Planet.values().find { it.key == key }?.glyph ?: "•"
    }

    private fun aspectSymbol(angle: Int): String = when (angle) {
        0 -> "☌"; 60 -> "✶"; 90 -> "□"; 120 -> "△"; 150 -> "⚻"; 180 -> "☍"; else -> "$angle°"
    }

    private fun aspectColor(angle: Int): Int = when (angle) {
        0 -> Color.parseColor("#8E8CEB"); 60 -> Color.parseColor("#5A9A6A")
        90 -> Color.parseColor("#E53935"); 120 -> Color.parseColor("#2196F3")
        150 -> Color.parseColor("#FF9800"); 180 -> Color.parseColor("#9C27B0")
        else -> Color.parseColor("#6D7691")
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<HistoryEventEntity>() {
            override fun areItemsTheSame(a: HistoryEventEntity, b: HistoryEventEntity) = a.id == b.id
            override fun areContentsTheSame(a: HistoryEventEntity, b: HistoryEventEntity) = a == b
        }
    }
}
