package com.umrahcalc.pro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.umrahcalc.pro.presentation.navigation.UmrahCalcNavGraph
import com.umrahcalc.pro.presentation.theme.UmrahCalcTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UmrahCalcTheme {
                Surface(modifier = Modifier) {
                    UmrahCalcNavGraph()
                }
            }
        }
    }
}
