package com.mysteryquest.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mysteryquest.app.navigation.MysteryQuestNavHost
import com.mysteryquest.app.ui.theme.MysteryQuestTheme

/**
 * Single entry Activity for Mystery Quest.
 * Hosts the Jetpack Compose UI tree inside [MysteryQuestTheme].
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MysteryQuestTheme {
                MysteryQuestNavHost()
            }
        }
    }
}
