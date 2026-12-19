package com.vanta.sharedreality.ar
import kotlin.math.abs
import kotlin.math.sqrt
data class MarkerPose(val x:Float,val y:Float,val z:Float,val qx:Float,val qy:Float,val qz:Float,val qw:Float)
data class CalibrationSample(val pose:MarkerPose,val tracked:Boolean,val fullTracking:Boolean,val timestampNanos:Long)
data class CalibrationReport(val reliable:Boolean,val confidence:Float,val samples:Int,val reason:String)
class CalibrationQuality(private val requiredSamples:Int=24) {
 private val samples=ArrayDeque<CalibrationSample>()
 fun add(s:CalibrationSample):CalibrationReport { if(!s.tracked||!s.fullTracking){samples.clear();return CalibrationReport(false,0f,0,"Reference image is not fully tracked")};if(samples.lastOrNull()?.timestampNanos!=s.timestampNanos)samples.addLast(s);while(samples.size>requiredSamples)samples.removeFirst();return report() }
 fun reset(){samples.clear()}
 private fun report():CalibrationReport { if(samples.size<requiredSamples)return CalibrationReport(false,samples.size.toFloat()/requiredSamples,samples.size,"Hold both devices steady while tracking stabilizes");val a=samples.first().pose;val variance=samples.map{distance(a,it.pose)}.average().toFloat();val confidence=(1f-variance/0.035f).coerceIn(0f,1f);val stable=variance<=0.035f;return CalibrationReport(stable,confidence,samples.size,if(stable)"Alignment stable; not guaranteed exact" else "Movement detected; stabilize the device") }
 private fun distance(a:MarkerPose,b:MarkerPose):Float { val p=sqrt((a.x-b.x)*(a.x-b.x)+(a.y-b.y)*(a.y-b.y)+(a.z-b.z)*(a.z-b.z));val q=abs(a.qx*b.qx+a.qy*b.qy+a.qz*b.qz+a.qw*b.qw).coerceIn(0f,1f);return p+(1f-q)*0.1f }
}