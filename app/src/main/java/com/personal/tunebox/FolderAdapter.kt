package com.personal.tunebox

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

class FolderAdapter(
    private val entries: List<Entry>,
    private val onFolderClick: (Entry.Folder) -> Unit,
    private val onFolderLongClick: (Entry.Folder) -> Unit,
    private val onSongClick: (Song) -> Unit,
    private val onSongLongClick: (Song, View) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    sealed class Entry {
        data class Folder(val name: String, val count: Int, val samplePath: String) : Entry()
        data class Track(val song: Song) : Entry()
    }

    var playingPath: String? = null
        set(v) { field = v; notifyDataSetChanged() }

    class FolderVH(v: View) : RecyclerView.ViewHolder(v) {
        val card: MaterialCardView = v as MaterialCardView
        val ivIcon: ImageView = v.findViewById(R.id.ivFolderIcon)
        val tvName: TextView = v.findViewById(R.id.tvFolderName)
        val tvCount: TextView = v.findViewById(R.id.tvFolderCount)
    }

    class SongVH(v: View) : RecyclerView.ViewHolder(v) {
        val card: MaterialCardView = v as MaterialCardView
        val tvIndex: TextView = v.findViewById(R.id.tvIndex)
        val tvTitle: TextView = v.findViewById(R.id.tvTitle)
        val tvSub: TextView = v.findViewById(R.id.tvSub)
        val tvDuration: TextView = v.findViewById(R.id.tvDuration)
    }

    override fun getItemViewType(pos: Int): Int =
        if (entries[pos] is Entry.Folder) 0 else 1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inf = LayoutInflater.from(parent.context)
        return if (viewType == 0) {
            FolderVH(inf.inflate(R.layout.item_folder, parent, false))
        } else {
            SongVH(inf.inflate(R.layout.item_song, parent, false))
        }
    }

    override fun getItemCount() = entries.size

    override fun onBindViewHolder(h: RecyclerView.ViewHolder, pos: Int) {
        val e = entries[pos]
        if (h is FolderVH && e is Entry.Folder) {
            h.tvName.text = e.name
            h.tvCount.text = h.tvCount.context.getString(R.string.folder_count, e.count)
            h.card.setCardBackgroundColor(0xFF14161D.toInt())
            h.card.strokeColor = 0x00000000
            h.itemView.setOnClickListener { onFolderClick(e) }
            h.itemView.setOnLongClickListener { onFolderLongClick(e); true }
        } else if (h is SongVH && e is Entry.Track) {
            val s = e.song
            val playing = s.path == playingPath
            h.tvTitle.text = s.title
            h.tvSub.text = s.artist + " · " + s.album
            h.tvDuration.text = format(s.durationMs)
            if (playing) {
                h.tvIndex.text = "♪"
                h.tvIndex.setTextColor(0xFF8B7CFF.toInt())
                h.tvTitle.setTextColor(0xFF8B7CFF.toInt())
                h.tvTitle.typeface = Typeface.DEFAULT_BOLD
                h.card.setCardBackgroundColor(0xFF2B2650.toInt())
                h.card.strokeColor = 0xFF8B7CFF.toInt()
            } else {
                h.tvIndex.text = (dirPos(pos) + 1).toString()
                h.tvIndex.setTextColor(0xFF6B7180.toInt())
                h.tvTitle.setTextColor(0xFFF5F6FA.toInt())
                h.tvTitle.typeface = Typeface.DEFAULT
                h.card.setCardBackgroundColor(0xFF14161D.toInt())
                h.card.strokeColor = 0x00000000
            }
            h.itemView.setOnClickListener { onSongClick(s) }
            h.itemView.setOnLongClickListener { onSongLongClick(s, h.itemView); true }
        }
    }

    private fun dirPos(pos: Int): Int {
        var n = 0
        for (i in 0 until pos) if (entries[i] is Entry.Track) n++
        return n
    }

    private fun format(ms: Long): String {
        val s = ms / 1000
        return "%d:%02d".format(s / 60, s % 60)
    }
}
