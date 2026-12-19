package com.vanta.sharedreality.ar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.ar.core.AugmentedImage
import com.google.ar.core.Config
import com.google.ar.core.TrackingState
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.node.AugmentedImageNode
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.abs

@Composable
fun ARCalibrationScreen(onBack: () -> Unit) {
    val marker = remember { ReferenceMarkerGenerator.createBitmap() }
    val stableFrames = remember { AtomicInteger(0) }
    var trackedImage by remember { mutableStateOf<AugmentedImage?>(null) }
    var ready by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("LOOKING FOR VANTA REFERENCE") }
    var failure by remember { mutableStateOf<String?>(null) }
    var frameNumber = remember { 0 }

    Box(Modifier.fillMaxSize().background(Color(0xFF080711))) {
        ARSceneView(
            modifier = Modifier.fillMaxSize(),
            planeRenderer = false,
            sessionConfiguration = { session, config ->
                config.focusMode = Config.FocusMode.AUTO
                config.augmentedImageDatabase = ReferenceMarkerGenerator.createDatabase(session, marker)
            },
            onSessionUpdated = { _, frame ->
                frameNumber++
                frame.getUpdatedTrackables(AugmentedImage::class.java)
                    .firstOrNull { it.name == ReferenceMarkerGenerator.IMAGE_NAME }
                    ?.let { trackedImage = it }

                val image = trackedImage
                val fullyTracked = image?.trackingState == TrackingState.TRACKING &&
                    image.trackingMethod == AugmentedImage.TrackingMethod.FULL_TRACKING
                val count = if (fullyTracked) stableFrames.incrementAndGet() else {
                    stableFrames.set(0)
                    0
                }
                if (frameNumber % 6 == 0) {
                    val widthError = image?.let {
                        abs(it.extentX - ReferenceMarkerGenerator.PHYSICAL_WIDTH_METERS) /
                            ReferenceMarkerGenerator.PHYSICAL_WIDTH_METERS
                    } ?: Float.MAX_VALUE
                    ready = fullyTracked && count >= 45 && widthError <= 0.08f
                    status = when {
                        !fullyTracked -> "REFERENCE NOT TRACKED"
                        count < 45 -> "HOLD STILL — STABILIZING"
                        widthError > 0.08f -> "MARKER SIZE MISMATCH"
                        else -> "CALIBRATION READY"
                    }
                }
            },
            onSessionFailed = { error ->
                failure = error.message ?: "AR session could not start"
                ready = false
                status = "AR SESSION ERROR"
            }
        ) {
            trackedImage?.takeIf { it.trackingState == TrackingState.TRACKING }?.let { image ->
                AugmentedImageNode(augmentedImage = image, applyImageScale = true)
            }
        }

        Column(
            Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("VANTA / CALIBRATION", color = Color.White, style = MaterialTheme.typography.titleMedium)
                Button(onClick = onBack) { Text("EXIT") }
            }
            Surface(color = Color(0xDD171326), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(status, color = if (ready) Color(0xFF55E7F0) else Color(0xFFE5C5FF), fontSize = 13.sp)
                    Text(
                        if (ready) "Reference pose is stable. This device is calibrated; the second device must pass independently."
                        else "Point the rear camera at the printed VANTA marker. Keep the full marker visible and move slowly.",
                        color = Color(0xFFE2DDEE), fontSize = 12.sp
                    )
                    failure?.let { Text(it, color = Color(0xFFFF9B9B), fontSize = 12.sp) }
                }
            }
        }

        Surface(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(18.dp),
            color = Color(0xDD171326), shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(if (ready) "LOCAL CALIBRATION: READY" else "LOCAL CALIBRATION: NOT READY", color = if (ready) Color(0xFF55E7F0) else Color(0xFFFFC47A))
                Text("Marker width: 180 mm  •  Stable samples: ${stableFrames.get()} / 45", color = Color(0xFFBEB7D0), fontSize = 11.sp)
                Text("Alignment is approximate. Interactions must remain disabled if tracking is lost.", color = Color(0xFFBEB7D0), fontSize = 11.sp)
            }
        }
    }
}
