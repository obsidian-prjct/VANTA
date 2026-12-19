package com.vanta.sharedreality

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vanta.sharedreality.ar.ARCalibrationScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var calibrationOpen by remember { mutableStateOf(false) }
            if (calibrationOpen) {
                ARCalibrationScreen(onBack = { calibrationOpen = false })
            } else {
                VantaEntry(onCalibrate = { calibrationOpen = true })
            }
        }
    }
}

@Composable
private fun VantaEntry(onCalibrate: () -> Unit) {
    val background = Brush.verticalGradient(listOf(Color(0xFF080711), Color(0xFF17102B), Color(0xFF080A12)))
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF080711)) {
            Column(
                modifier = Modifier.fillMaxSize().background(background).padding(horizontal = 24.dp, vertical = 36.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("VANTA", color = Color(0xFFF4F0FF), fontSize = 38.sp, fontWeight = FontWeight.Black, letterSpacing = 8.sp)
                    Text("ENTER THE SHARED REALITY.", color = Color(0xFF6DEBFF), fontSize = 10.sp, letterSpacing = 3.sp)
                    Spacer(Modifier.height(42.dp))
                    Text("LOCAL AR DUEL", color = Color(0xFFBDA7FF), fontSize = 11.sp, letterSpacing = 2.sp)
                    Text("Two devices.\nOne shared arena.", color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.SemiBold, lineHeight = 38.sp)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "A camera-based arcade experience anchored to a printed physical reference.",
                        color = Color(0xFFB7B2C5), fontSize = 14.sp, lineHeight = 21.sp
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ActionButton("CALIBRATE AR", onCalibrate)
                    ActionButton("CREATE ROOM") { }
                    ActionButton("JOIN ROOM") { }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("OFFLINE-FIRST", color = Color(0xFF8C879C), fontSize = 10.sp, letterSpacing = 1.sp)
                        Text("ARCORE REQUIRED", color = Color(0xFF8C879C), fontSize = 10.sp, letterSpacing = 1.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionButton(label: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7651D8), contentColor = Color.White)
    ) {
        Text(label, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
    }
}
