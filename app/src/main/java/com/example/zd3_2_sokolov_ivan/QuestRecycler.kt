package com.example.zd3_2_sokolov_ivan

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class QuestRecycler(
    private val context: Context,
    private var list: List<MovieShort>,
    private val onDetailsClick: (MovieShort) -> Unit
) : RecyclerView.Adapter<QuestRecycler.MyVH>() {

    class MyVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.image_quests)
        val title: TextView = itemView.findViewById(R.id.title_quests)
        val descr: TextView = itemView.findViewById(R.id.descr)
        val btnDetails: Button = itemView.findViewById(R.id.bt_details)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyVH {
        val root = LayoutInflater.from(context).inflate(R.layout.quests_adapter, parent, false)
        return MyVH(root)
    }

    override fun onBindViewHolder(holder: MyVH, position: Int) {
        val movie = list[position]
        holder.title.text = movie.Title
        holder.descr.text = "Год выпуска: ${movie.Year} | Тип: ${movie.Type}"

        Glide.with(context)
            .load(movie.Poster)
            .placeholder(R.drawable.kazan)
            .error(R.drawable.kazan)
            .into(holder.imageView)

        holder.btnDetails.setOnClickListener {
            onDetailsClick(movie)
        }
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<MovieShort>) {
        list = newList
        notifyDataSetChanged()
    }
}
