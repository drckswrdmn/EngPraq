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
import com.example.engpraq.data.B1WordDao
import com.example.engpraq.data.B1WordEntity
import com.example.engpraq.data.WordDao
import com.example.engpraq.data.WordEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class B1DictAdapter(private val wordDao: B1WordDao) : RecyclerView.Adapter<B1DictAdapter.B1ViewHolder>()  {

    private var elems: List<B1WordEntity> = emptyList()

    fun submitList(newList: List<B1WordEntity>) {
        elems = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): B1ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.dictionary_elem, parent, false)
        return B1ViewHolder(view)
    }

    override fun onBindViewHolder(holder: B1ViewHolder, position: Int) {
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

            CoroutineScope(Dispatchers.IO).launch {
                wordDao.updateSavedStatus(elems[position].id, newStatus)
            }
        }
    }

    override fun getItemCount(): Int {
        return elems.size
    }

    class B1ViewHolder(view: View): RecyclerView.ViewHolder(view) {
        val engWord: TextView = view.findViewById(R.id.dict_word)
        val ruWord: TextView = view.findViewById(R.id.dict_translate)
        val dictStatus: ImageView = view.findViewById(R.id.dict_status)
    }

}