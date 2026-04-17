package com.example.iestpffaacompras

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.iestpffaacompras.ui.navigation.ComprasNavHost
import com.example.iestpffaacompras.ui.theme.IESTPFFAACOMPRASTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IESTPFFAACOMPRASTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ComprasNavHost()
                }
            }
        }
    }
}
