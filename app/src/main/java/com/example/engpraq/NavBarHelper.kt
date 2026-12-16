package com.example.engpraq

import android.app.Activity
import android.content.Intent
import android.view.View
import android.widget.ImageView

object NavBarHelper {
    fun setupNavBar(activity: Activity) {
        val dictIntent = Intent(activity, DictActivity::class.java)
        val homeIntent = Intent(activity, HomeActivity::class.java)
        val trainIntent = Intent(activity, TrainActivity::class.java)

        val navBarView = activity.findViewById<View>(R.id.nav_bar)

        val trainBtn = navBarView.findViewById<ImageView>(R.id.to_train)
        val homeBtn = navBarView.findViewById<ImageView>(R.id.to_home)
        val dictBtn = navBarView.findViewById<ImageView>(R.id.to_dict)

        dictBtn.setOnClickListener {
            activity.startActivity(dictIntent)
            //activity.overridePendingTransition(0, 0)
        }
        homeBtn.setOnClickListener {
            activity.startActivity(homeIntent)
            //activity.overridePendingTransition(0,0)
        }
        trainBtn.setOnClickListener {
            activity.startActivity(trainIntent)
            //activity.overridePendingTransition(0,0)
        }
    }
}