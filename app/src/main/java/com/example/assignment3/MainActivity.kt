package com.example.assignment3

import android.os.Bundle
import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.assignment3.ui.theme.Assignment3Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val shuJu = ViewModelProvider(this)[CareViewModel::class.java]
        setContent {
            Assignment3Theme {
                CareApp(shuJu) { yiFuLieBiao ->
                    try {
                        startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText(yiFuLieBiao))
                        }, "Share care cards"))
                        true
                    } catch (_: ActivityNotFoundException) { false }
                }
            }
        }
    }
}
