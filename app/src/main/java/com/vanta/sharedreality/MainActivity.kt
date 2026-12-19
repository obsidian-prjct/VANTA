package com.vanta.sharedreality
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.vanta.sharedreality.ui.VantaApp
class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState:Bundle?) {
  super.onCreate(savedInstanceState)
  window.statusBarColor=android.graphics.Color.rgb(7,7,17)
  window.navigationBarColor=android.graphics.Color.rgb(7,7,17)
  setContent { MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFF8B5CFF),secondary=Color(0xFF00DDF5),background=Color(0xFF070711),surface=Color(0xFF141323))) { VantaApp() } }
 }
}