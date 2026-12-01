package com.example.engpraq.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.engpraq.R
import com.example.engpraq.data.WordDao
import com.example.engpraq.data.WordEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DictAdapter(private val wordDao: WordDao) : RecyclerView.Adapter<DictAdapter.myViewHolder>()  {

    private var elems: List<WordEntity> = emptyList()

    fun submitList(newList: List<WordEntity>) {
        elems = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): myViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.dictionary_elem, parent, false)
        return myViewHolder(view)
    }

    override fun onBindViewHolder(holder: myViewHolder, position: Int) { // <- ЭТО ПО СУТИ ЦИКЛ
        holder.engWord.text = elems[position].word
        var dict_tr = elems[position].translation
        val list = dict_tr.split(",", ";")
        val dict_status = elems[position].isSaved
        dict_tr = list[0]
        holder.ruWord.text = dict_tr

        val iconStatus = if (!dict_status) R.drawable.unsaved else R.drawable.saved
        holder.dictStatus.setImageResource(iconStatus)

        holder.dictStatus.setOnClickListener {
            val newStatus = !dict_status

            val newIcon = if (!newStatus) R.drawable.unsaved else R.drawable.saved
            holder.dictStatus.setImageResource(newIcon)

            CoroutineScope(Dispatchers.IO).launch {
                wordDao.updateSavedStatus(elems[position].word, newStatus)
            }
        }

    }

    override fun getItemCount(): Int {
        return elems.size
    }

    class myViewHolder(view: View): RecyclerView.ViewHolder(view) {
        val engWord: TextView = view.findViewById(R.id.dict_word)
        val ruWord: TextView = view.findViewById(R.id.dict_translate)
        val dictStatus: ImageView = view.findViewById(R.id.dict_status)
    }

}