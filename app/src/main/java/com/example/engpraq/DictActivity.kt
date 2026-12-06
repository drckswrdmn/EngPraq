package com.example.engpraq

import android.content.Intent
import android.os.Bundle
import android.os.PersistableBundle
import android.util.Log
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.engpraq.adapter.B1DictAdapter
import com.example.engpraq.adapter.DictAdapter
import com.example.engpraq.data.AppDatabase
import com.example.engpraq.data.B1AppDatabase
import com.example.engpraq.data.WordDao
import kotlinx.coroutines.launch
class DictActivity : AppCompatActivity() {
    private lateinit var wordDao: com.example.engpraq.data.B1WordDao
    private lateinit var adapter: B1DictAdapter

    var isChoosen = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dictionary_activity)

        val db = B1AppDatabase.getDataBase(this)
        wordDao = db.b1WordDao()
        adapter = B1DictAdapter(wordDao)

        val elemsList: RecyclerView = findViewById(R.id.recyclerView)

        elemsList.layoutManager = LinearLayoutManager(this)
        elemsList.adapter = adapter

        updateDict()

        findViewById<Button>(R.id.only_saved_btn).setOnClickListener {
            isChoosen = !isChoosen
            updateDict()
            val bkgr = if (!isChoosen) R.drawable.dict_choosen_button_off else R.drawable.dict_choosen_button
            findViewById<Button>(R.id.only_saved_btn).setBackgroundResource(bkgr)
        }


        val intent = Intent(this, MainActivity::class.java)
        findViewById<Button>(R.id.train_button).setOnClickListener {
            startActivity(intent)
        }
    }
    private fun updateDict() {
        lifecycleScope.launch {
            var wordsForDict = if (!isChoosen) wordDao.getAllWords() else wordDao.getSavedWords()
            wordsForDict.collect { elems ->
                Log.d("DICT_DEBUG", "=== ПОЛУЧЕНО СЛОВ: ${elems.size} ===")
                adapter.submitList(elems)
            }
        }
    }
}