package com.example.engpraq

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.engpraq.Utils.changeLevel
import com.example.engpraq.data.AppDatabase

import com.example.engpraq.data.WordDao
import com.example.engpraq.data.WordEntity
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TrainActivity : AppCompatActivity() {
    private lateinit var db: AppDatabase
    private lateinit var wordDao: WordDao

    private var index = 0
    private var indexmode = 0

    private lateinit var text: TextView
    private lateinit var enter: EditText
    private lateinit var statusButton: Button
    private lateinit var modeButton: Button
    private lateinit var levelBtn: Button

    private var curWordEntity: WordEntity? = null

    private var wordsLevel = "A1"

    val statuses = listOf(
        R.drawable.unsaved,
        R.drawable.saved
    )

    val modes = listOf(
        R.drawable.button_choosen,
        R.drawable.button_choosen_on
    )

    private fun showNextWord(message: String, rootView: View, isCorrect: Boolean, time : Long, vararg buttons: Button) {
        buttons.forEach { it.isEnabled = false }

        val snackbar = Snackbar.make(rootView, message, 1800)

        if (isCorrect) {
            snackbar.setBackgroundTint(Color.parseColor("#DD09d30b"))
        } else {
            snackbar.setBackgroundTint(Color.parseColor("#DDd3090e"))
        }

        snackbar.show()

        lifecycleScope.launch {
            delay(time)
            var allWords = mutableListOf<WordEntity>()

            if (indexmode == 0) {
                allWords = wordDao.getAllLevelWordsList(wordsLevel).toMutableList()
            } else {
                allWords = wordDao.getSavedWords(wordsLevel).first().toMutableList()
            }
            if (allWords.isNotEmpty()) {
                curWordEntity = allWords.random()
                text.text = curWordEntity?.en
            }

            enter.text?.clear()
            enter.requestFocus()

            val imn = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imn.showSoftInput(enter, InputMethodManager.SHOW_IMPLICIT)

            updateStatusIcon()

            buttons.forEach { it.isEnabled = true }
        }
    }

    private fun updateStatusIcon() {
        val isSaved = curWordEntity?.isSaved ?: false
        index = if (isSaved) 1 else 0
        statusButton.setBackgroundResource(statuses[index])
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.train_voc_activity)

        db = AppDatabase.getDataBase(this)
        wordDao = db.wordDao()

        val rootLayout = findViewById<View>(R.id.main_layout)
        val ansButton = findViewById<Button>(R.id.answering)
        val idkButton = findViewById<Button>(R.id.idk)
        modeButton = findViewById<Button>(R.id.mode)

        text = findViewById<TextView>(R.id.word)
        enter = findViewById<EditText>(R.id.enter)
        statusButton = findViewById<Button>(R.id.status)

        text.text = "Загрузка . . ."

        lifecycleScope.launch {
            wordDao.getAllLevelWords(wordsLevel).collect { allWords ->
                if (allWords.isNotEmpty()) {
                    if (curWordEntity == null) {
                        curWordEntity = allWords.random()
                        text.text = curWordEntity?.en
                        updateStatusIcon()
                    }
                } else {
                    text.text = "Cловарь пуст"
                }
            }
        }

        ansButton.setOnClickListener {
            val userInput = enter.text.toString().replace(" ", "").lowercase()
            val curTranslation = curWordEntity?.ru ?: ""

            var acceptWords = curTranslation.split(",").toMutableList()

            for (i in acceptWords.indices) {
                val elem = acceptWords[i]
                val start = elem.indexOf("(")
                val end = elem.indexOf(")")

                if (start != -1 && end != -1) {
                    val before = elem.substring(0, start)
                    val after = elem.substring(end + 1)

                    acceptWords[i] = (before + after)
                }
                acceptWords[i] = acceptWords[i].replace(" ", "").lowercase()

            }

            if (userInput in acceptWords) {
                showNextWord("Верно! Перевод: ${curTranslation}", rootLayout, true, 1500L,idkButton, ansButton)
            } else {
                showNextWord("Неверно! Перевод: ${curTranslation}", rootLayout, false, 2000L,idkButton, ansButton)
            }
        }

        idkButton.setOnClickListener {
            val curTranslation = curWordEntity?.ru ?: ""
            showNextWord("Перевод: ${curTranslation}", rootLayout, false, 2000L,idkButton, ansButton)
        }

        statusButton.setOnClickListener {
            val curWord = curWordEntity
            if (curWord != null) {
                val newStatus = !curWord.isSaved

                lifecycleScope.launch {
                    wordDao.updateSavedStatus(curWord.id, newStatus)
                    curWordEntity = curWord.copy(isSaved = newStatus)
                    updateStatusIcon()
                }
            }
        }
        updateStatusIcon()

        modeButton.setOnClickListener {
            if (indexmode == 0) {
                indexmode++
            } else {
                indexmode--
            }
            modeButton.setBackgroundResource(modes[indexmode])
        }

        levelBtn = findViewById<Button>(R.id.train_level)

        levelBtn.setOnClickListener {
            Utils.changeLevel(levelBtn = levelBtn) {selectedLevel ->
                wordsLevel = selectedLevel
            }
        }


        NavBarHelper.setupNavBar(this)
    }
}
