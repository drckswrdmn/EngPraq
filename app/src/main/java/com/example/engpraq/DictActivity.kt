package com.example.engpraq

import android.content.Intent
import android.os.Bundle
import android.os.PersistableBundle
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.engpraq.adapter.DictAdapter
import com.example.engpraq.data.AppDatabase
import com.example.engpraq.data.WordDao
import kotlinx.coroutines.launch
class DictActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.dictionary_activity)

        val db = AppDatabase.getDataBase(this)
        val wordDao = db.wordDao()

        val elemsList: RecyclerView = findViewById(R.id.recyclerView)

        val adapter = DictAdapter(wordDao)

        elemsList.layoutManager = LinearLayoutManager(this)
        elemsList.adapter = adapter


        lifecycleScope.launch {
            wordDao.getAllWords().collect { elems ->
                adapter.submitList(elems)
            }
        }

        val intent = Intent(this, MainActivity::class.java)
        findViewById<Button>(R.id.train_button).setOnClickListener {
            startActivity(intent)
        }
    }
}