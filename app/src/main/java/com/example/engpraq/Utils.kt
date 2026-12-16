package com.example.engpraq

import android.widget.Button
import android.widget.PopupMenu

object Utils {
    fun changeLevel(levelBtn: Button, onLevelSelected: (String) -> Unit) {
        val popup = PopupMenu(levelBtn.context, levelBtn)

        popup.menuInflater.inflate(R.menu.change_level, popup.menu)

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.A1 -> {
                    levelBtn.text = "A1 ▼"

                    levelBtn.setBackgroundResource(R.drawable.a1)
                    true
                }
                R.id.A2 -> {
                    levelBtn.text = "A2 ▼"
                    onLevelSelected("A2")
                    levelBtn.setBackgroundResource(R.drawable.a2)
                    true
                }
                R.id.B1 -> {
                    levelBtn.text = "B1 ▼"
                    onLevelSelected("B1")
                    levelBtn.setBackgroundResource(R.drawable.b1)
                    true
                }
                R.id.B2 -> {
                    levelBtn.text = "B2 ▼"
                    onLevelSelected("B2")
                    levelBtn.setBackgroundResource(R.drawable.b2)
                    true
                }
                R.id.C1 -> {
                    levelBtn.text = "C1 ▼"
                    onLevelSelected("C1")
                    levelBtn.setBackgroundResource(R.drawable.c1)
                    true
                }
                else -> false
            }
        }
        popup.show()
    }
}