package com.example.engpraq.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray

@Database(entities = [B1WordEntity::class], version = 1, exportSchema = false)
abstract class B1AppDatabase : RoomDatabase() {

    abstract fun b1WordDao(): B1WordDao

    companion object {
        @Volatile
        private var INSTANCE: B1AppDatabase? = null

        fun getDataBase(context: Context): B1AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    B1AppDatabase::class.java,
                    "b1_words"
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                val jsonString = loadJSONFromAsset(context, "b1_words.json")
                                if (jsonString != null) {
                                    val words = parseJsonToWords(jsonString)
                                    getDataBase(context).b1WordDao().insertAll(words)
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

        private fun parseJsonToWords(jsonString: String): List<B1WordEntity> {
            val wordsList = mutableListOf<B1WordEntity>()
            try {
                val jsonArray = JSONArray(jsonString)
                for (i in 0 until jsonArray.length()) {
                    val jsonObject = jsonArray.getJSONObject(i)

                    val id = jsonObject.getInt("id")
                    val word = jsonObject.getString("en")
                    val translation = jsonObject.getString("ru")
                    val description = jsonObject.getString("dr")
                    val example = jsonObject.getString("ex")

                    wordsList.add(
                        B1WordEntity(
                            id = id,
                            word = word,
                            translation = translation,
                            description = description,
                            example = example
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            return wordsList
        }

    }
}