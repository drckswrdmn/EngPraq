package com.example.engpraq

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.PopupMenu
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.engpraq.adapter.DictAdapter
import com.example.engpraq.data.AppDatabase
import com.example.engpraq.data.WordDao
import kotlinx.coroutines.launch

class DictActivity : AppCompatActivity() {
    private lateinit var wordDao: WordDao
    private lateinit var adapter: DictAdapter

    private var wordsLevel = "A1"
    private var isSelected = false
    private var btnColor = "#DDc9c9c9"

    private fun loadWords() {
        lifecycleScope.launch {
            val words = if (!isSelected) {
                wordDao.getAllLevelWordsList(wordsLevel)
            } else {
                wordDao.getSavedWordsList(wordsLevel)
            }
            adapter.submitList(words)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dict_activity)

        val db = AppDatabase.getDataBase(this)
        wordDao = db.wordDao()
        adapter = DictAdapter(wordDao)

        val elemsList: RecyclerView = findViewById<RecyclerView>(R.id.dict_dict)

        elemsList.layoutManager = LinearLayoutManager(this)
        elemsList.adapter = adapter

        loadWords()

        val dictTitleView = findViewById<View>(R.id.dict_title)

        val levelButton = dictTitleView.findViewById<Button>(R.id.dict_level)
        val selectedWordsButton = dictTitleView.findViewById<Button>(R.id.dict_only_saved)

        selectedWordsButton.setOnClickListener {
            isSelected = !isSelected
            btnColor = if (!isSelected) "#DDc9c9c9" else "#DDffdc00"
            selectedWordsButton.setBackgroundColor(Color.parseColor(btnColor))
            loadWords()
        }

        levelButton.setOnClickListener {
            Utils.changeLevel(levelButton) {selectedLevel ->
                wordsLevel = selectedLevel
                loadWords()
            }
        }

        NavBarHelper.setupNavBar(this)
    }
}