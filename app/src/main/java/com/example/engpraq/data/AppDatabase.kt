package com.example.engpraq.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray

@Database(entities = [WordEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun wordDao(): WordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDataBase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "word_database"
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                val jsonString = loadJSONFromAsset(context, "words.json")
                                if (jsonString != null) {
                                    val words = parseJsonToWords(jsonString)
                                    getDataBase(context).wordDao().insertAll(words)
                                }
                            }
                        }
                    })
                    .build()
                    INSTANCE = instance
                    instance
            }
        }

        private fun loadJSONFromAsset(context: Context, fileName: String): String? {
            return try {
                val is_ = context.assets.open(fileName)
                val size = is_.available()
                val buffer = ByteArray(size)
                is_.read(buffer)
                is_.close()
                String(buffer, Charsets.UTF_8)
            } catch (ex: Exception) {
                ex.printStackTrace()
                null
            }
        }

        private fun parseJsonToWords(jsonString: String): List<WordEntity> {
            val wordsList = mutableListOf<WordEntity>()
            try {
                val jsonArray = JSONArray(jsonString)
                for (i in 0 until jsonArray.length()) {
                    val jsonObject = jsonArray.getJSONObject(i)

                    val word = jsonObject.getString("en")
                    val translation = jsonObject.getString("ru")

                    wordsList.add(WordEntity(word = word, translation = translation))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return wordsList
        }
    }
}