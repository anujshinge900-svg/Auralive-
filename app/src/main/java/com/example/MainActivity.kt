package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.ui.navigation.AuraLiveNavGraph
import com.example.ui.theme.AuraDarkBackground
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.LiveStreamViewModel
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()
    private val liveViewModel: LiveStreamViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = AuraDarkBackground
                ) {
                    val navController = rememberNavController()
                    AuraLiveNavGraph(
                        navController = navController,
                        mainViewModel = mainViewModel,
                        liveViewModel = liveViewModel
                    )
                }
            }
        }
    }
}
