package com.expressivenotes.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.expressivenotes.app.ui.AppRoot
import com.expressivenotes.app.ui.theme.ExpressiveNotesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExpressiveNotesTheme {
                AppRoot()
            }
        }
    }
}
