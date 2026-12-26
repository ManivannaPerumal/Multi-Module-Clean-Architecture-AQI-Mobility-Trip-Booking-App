package com.mvldev.assignment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import com.mvldev.assignment.core.ui.R
import com.mvldev.assignment.ui.navigation.AppNavGraph
import com.mvldev.assignment.ui.theme.AndroidAppTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single host activity for the app. UI is entirely Compose; navigation lives in
 * [com.mvldev.assignment.ui.navigation.AppNavGraph].
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val safeArea = ContextCompat.getColor(this, R.color.safe_area)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(safeArea),
            navigationBarStyle = SystemBarStyle.dark(safeArea)
        )
        setContent {
            AndroidAppTheme {
                AppNavGraph()
            }
        }
    }
}
