package com.example.zd3_2_sokolov_ivan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import kotlinx.coroutines.launch

class MovieDetailFragment : Fragment() {

    companion object {
        private const val ARG_IMDB_ID = "imdb_id"
        private const val ARG_API_KEY = "api_key"

        fun newInstance(imdbId: String, apiKey: String): MovieDetailFragment {
            val fragment = MovieDetailFragment()
            val args = Bundle()
            args.putString(ARG_IMDB_ID, imdbId)
            args.putString(ARG_API_KEY, apiKey)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_movie_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val imdbId = arguments?.getString(ARG_IMDB_ID) ?: return
        val apiKey = arguments?.getString(ARG_API_KEY) ?: return

        val posterView: ImageView = view.findViewById(R.id.detail_poster)
        val titleView: TextView = view.findViewById(R.id.detail_title)
        val metaView: TextView = view.findViewById(R.id.detail_meta)
        val plotView: TextView = view.findViewById(R.id.detail_plot)
        val backBtn: Button = view.findViewById(R.id.btn_back)

        backBtn.requestFocus()
        backBtn.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        lifecycleScope.launch {
            try {
                val info = RetrofitClient.service.getMovieDetails(apiKey, imdbId)
                titleView.text = "${info.Title} (${info.Year})"
                metaView.text = "Жанр: ${info.Genre} | Рейтинг IMDb: ${info.imdbRating}\nРежиссер: ${info.Director}\nВ ролях: ${info.Actors}"
                plotView.text = info.Plot

                Glide.with(requireContext())
                    .load(info.Poster)
                    .placeholder(R.drawable.kazan)
                    .into(posterView)
            } catch (e: Exception) {
                titleView.text = "Ошибка загрузки"
                plotView.text = e.localizedMessage
            }
        }
    }
}
