package com.example.zd3_2_sokolov_ivan

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class QuestsActivity : AppCompatActivity() {

    private val API_KEY = "98122aa7"

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: QuestRecycler
    private lateinit var searchInput: EditText
    private lateinit var toolbar: Toolbar

    private var currentChannelMovies: List<MovieShort> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quests)

        toolbar = findViewById(R.id.toolbar_channels)
        setSupportActionBar(toolbar)

        searchInput = findViewById(R.id.search_input)
        recyclerView = findViewById(R.id.recyclers)

        recyclerView.layoutManager = GridLayoutManager(this, 3)
        adapter = QuestRecycler(this, emptyList()) { selectedMovie ->
            openMovieFragment(selectedMovie)
        }
        recyclerView.adapter = adapter

        // Поиск по списку фильмов текущего канала
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterMovies(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        loadChannel("Action")
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.channels_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val selectedGenre = when (item.itemId) {
            R.id.menu_action -> "Action"
            R.id.menu_comedy -> "Comedy"
            R.id.menu_scifi -> "Sci-Fi"
            R.id.menu_horror -> "Horror"
            R.id.menu_drama -> "Drama"
            else -> return super.onOptionsItemSelected(item)
        }
        searchInput.text.clear()
        loadChannel(selectedGenre)
        return true
    }

    private fun loadChannel(genre: String) {
        supportActionBar?.title = "Канал: $genre"
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.service.searchMovies(API_KEY, genre)
                if (response.Response == "True" && response.Search != null) {
                    currentChannelMovies = response.Search
                    adapter.updateData(currentChannelMovies)
                } else {
                    Toast.makeText(this@QuestsActivity, "Фильмы не найдены", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@QuestsActivity, "Ошибка сети: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun filterMovies(query: String) {
        val filtered = if (query.isBlank()) {
            currentChannelMovies
        } else {
            currentChannelMovies.filter {
                it.Title.contains(query, ignoreCase = true)
            }
        }
        adapter.updateData(filtered)
    }

    private fun openMovieFragment(movie: MovieShort) {
        val fragment = MovieDetailFragment.newInstance(movie.imdbID, API_KEY)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}
