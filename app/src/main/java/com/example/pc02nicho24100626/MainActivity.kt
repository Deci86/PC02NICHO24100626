package com.example.pc02nicho24100626

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.pc02nicho24100626.presentation.auth.LoginScreen
import com.example.pc02nicho24100626.presentation.navigation.AppNavGraph
import com.example.pc02nicho24100626.ui.theme.UESANAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UESANAppTheme {
                AppNavGraph()
            }
        }
    }
}
