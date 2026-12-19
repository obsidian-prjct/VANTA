package com.vanta.sharedreality.ui
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.ar.core.AugmentedImage
import com.google.ar.core.TrackingState
import com.vanta.sharedreality.ar.ArMarkerConfig
import com.vanta.sharedreality.ar.CalibrationQuality
import com.vanta.sharedreality.ar.CalibrationSample
import com.vanta.sharedreality.ar.MarkerPose
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelLoader

private val cyan=Color(0xFF43E8FF); private val violet=Color(0xFF9B72FF); private val panel=Color(0xCC171528)
@Composable fun VantaApp() {
 var page by remember{mutableStateOf("home")}
 Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF090814),Color(0xFF111027),Color(0xFF070711))))) {
  when(page) {
   "home"->Home({page="lobby"},{page="join"},{page="history"},{page="settings"})
   "join"->Basic("JOIN ROOM","Room discovery is provided by Android Network Service Discovery on the local Wi-Fi network.",{page="home"})
   "lobby"->Basic("MULTIPLAYER LOBBY","Host / Client • local Wi-Fi • both players must scan the same printed reference marker.",{page="calibration"})
   "calibration"->CalibrationScreen(onBack={page="lobby"},onReady={page="arena"})
   "arena"->Basic("ARENA HUD","180 seconds • 100 Shield each • abstract energy targets only. Match orchestration is not yet wired.",{page="results"})
   "results"->Basic("MATCH RESULTS","Local result persistence and complete duel flow are still being integrated.",{page="home"})
   "history"->Basic("MATCH HISTORY","Room database schema is ready; completed match records are not yet wired to this screen.",{page="home"})
   else->Basic("SETTINGS","Offline preferences and device compatibility.",{page="home"})
  }
 }
}
@Composable private fun CalibrationScreen(onBack:()->Unit,onReady:()->Unit) {
 val context= LocalContext.current
 val engine= rememberEngine()
 val modelLoader= rememberModelLoader(engine)
 val quality= remember { CalibrationQuality() }
 var permission by remember { mutableStateOf(ContextCompat.checkSelfPermission(context,Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED) }
 var status by remember { mutableStateOf("Camera permission is required to start AR calibration.") }
 var confidence by remember { mutableFloatStateOf(0f) }
 val request= rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { permission=it; if(!it) status="Camera permission denied. Enable it in Android Settings." }
 Box(Modifier.fillMaxSize()) {
  if(permission) {
   ARSceneView(modifier=Modifier.fillMaxSize(),engine=engine,modelLoader=modelLoader,planeRenderer=false,
    sessionConfiguration={session,config->ArMarkerConfig.configure(context,session,config)},
    onSessionUpdated={session,frame->
     val image=session.getAllTrackables(AugmentedImage::class.java).firstOrNull{it.name=="VANTA_REFERENCE_18CM"}
     if(image==null || image.trackingState!=TrackingState.TRACKING || image.trackingMethod!=AugmentedImage.TrackingMethod.FULL_TRACKING) {
      quality.reset();status="SEARCHING FOR VANTA REFERENCE";confidence=0f
     } else {
      val p=image.centerPose
      val report=quality.add(CalibrationSample(MarkerPose(p.tx(),p.ty(),p.tz(),p.qx(),p.qy(),p.qz(),p.qw()),true,true,frame.timestamp))
      confidence=report.confidence;status=report.reason
     }
    })
  } else {
   Column(Modifier.fillMaxSize().background(Color(0xFF090814)).padding(24.dp),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally) {
    Text("CAMERA ACCESS",color=Color.White,fontWeight=FontWeight.Bold);Text(status,color=Color.LightGray)
    Button(onClick={request.launch(Manifest.permission.CAMERA)}){Text("GRANT CAMERA")}
   }
  }
  Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color(0xE6100F20)).padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
   Text("VANTA / SHARED FRAME",color=cyan,fontWeight=FontWeight.Bold)
   Text(status,color=Color.White,fontSize=13.sp)
   LinearProgressIndicator(progress={confidence},modifier=Modifier.fillMaxWidth(),color=cyan)
   Text("ALIGNMENT IS ESTIMATED — NOT GUARANTEED PERFECT",color=Color.LightGray,fontSize=9.sp)
   Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
    TextButton(onClick=onBack){Text("BACK",color=cyan)}
    TextButton(onClick=onReady,enabled=confidence>=0.9f){Text("CONTINUE",color=if(confidence>=0.9f)cyan else Color.Gray)}
   }
  }
 }
}
@Composable private fun Brand(){Text("VANTA",color=Color.White,fontSize=34.sp,fontWeight=FontWeight.Black,letterSpacing=8.sp);Text("ENTER THE SHARED REALITY.",color=cyan,fontSize=10.sp,letterSpacing=2.sp)}
@Composable private fun Shell(content:@Composable ColumnScope.()->Unit){Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(24.dp),verticalArrangement=Arrangement.spacedBy(18.dp),content=content)}
@Composable private fun Card(title:String,body:String){Column(Modifier.fillMaxWidth().background(panel,RoundedCornerShape(22.dp)).padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(title,color=Color.White,fontWeight=FontWeight.Bold);Text(body,color=Color(0xFFD0CCDF),fontSize=13.sp)}}
@Composable private fun Action(label:String,onClick:()->Unit,secondary:Boolean=false){Button(onClick=onClick,modifier=Modifier.fillMaxWidth().height(54.dp),shape=RoundedCornerShape(16.dp),colors=ButtonDefaults.buttonColors(containerColor=if(secondary)Color(0xFF252238) else violet)){Text(label,fontWeight=FontWeight.Bold,letterSpacing=1.sp)}}
@Composable private fun Home(create:()->Unit,join:()->Unit,history:()->Unit,settings:()->Unit)=Shell {
 Spacer(Modifier.height(30.dp));Brand();Spacer(Modifier.height(22.dp));Card("LOCAL DUEL","Two devices. One physical arena. No cloud dependency.")
 Action("CREATE ROOM",create);Action("JOIN ROOM",join,true);Spacer(Modifier.weight(1f))
 Row {TextButton(history,Modifier.weight(1f)){Text("MATCH HISTORY",color=cyan)};TextButton(settings,Modifier.weight(1f)){Text("SETTINGS",color=cyan)}}
 Text("OFFLINE-FIRST  •  LOCAL WI-FI  •  ARCORE",color=Color.Gray,fontSize=9.sp)
}
@Composable private fun Basic(title:String,body:String,next:()->Unit)=Shell {
 TextButton(onClick=next){Text("← BACK / CONTINUE",color=cyan)};Brand();Text(title,color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold);Card(title,body);Action("CONTINUE",next)
}