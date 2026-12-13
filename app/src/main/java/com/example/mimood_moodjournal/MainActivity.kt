package com.example.mimood_moodjournal

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mimood_moodjournal.data.MimoodDatabase
import com.example.mimood_moodjournal.data.MimoodViewModel
import com.example.mimood_moodjournal.data.MimoodViewModelFactory
import com.example.mimood_moodjournal.data.MoodRepository
import com.example.mimood_moodjournal.ui.MimoodApp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        val database = MimoodDatabase.getInstance(applicationContext)
        val factory = MimoodViewModelFactory(
            MoodRepository(database.moodDao())
        )

        setContent {
            val vm: MimoodViewModel = viewModel(factory = factory)
            MimoodApp(vm)
        }
    }
}