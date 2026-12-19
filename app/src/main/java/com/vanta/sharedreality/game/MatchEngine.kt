package com.vanta.sharedreality.game
enum class MatchPhase { WAITING, CALIBRATING, READY, RUNNING, FINISHED }
enum class PlayerSlot { HOST, CLIENT }
data class PlayerState(val slot:PlayerSlot,val shield:Int=100,val score:Int=0,val connected:Boolean=true)
data class MatchState(
 val matchId:String,
 val phase:MatchPhase=MatchPhase.WAITING,
 val remainingMillis:Long=180000,
 val host:PlayerState=PlayerState(PlayerSlot.HOST),
 val client:PlayerState=PlayerState(PlayerSlot.CLIENT),
 val hostCalibrated:Boolean=false,
 val clientCalibrated:Boolean=false
)
data class TargetInteraction(val targetId:String,val sequence:Long)
sealed interface MatchCommand {
 data class Calibration(val player:PlayerSlot,val reliable:Boolean):MatchCommand
 data object Start:MatchCommand
 data class CollectTarget(val authenticatedPlayer:PlayerSlot,val interaction:TargetInteraction):MatchCommand
 data class Tick(val elapsedMillis:Long):MatchCommand
 data class Disconnect(val player:PlayerSlot):MatchCommand
 data object Rematch:MatchCommand
}
class MatchEngine(private val clockMillis:()->Long=System::currentTimeMillis) {
 private val consumed=mutableSetOf<String>()
 private val lastSequences=mutableMapOf<PlayerSlot,Long>()
 private val lastAcceptedAt=mutableMapOf<PlayerSlot,Long>()
 fun reduce(s:MatchState,c:MatchCommand):MatchState=when(c) {
  is MatchCommand.Calibration -> if(s.phase==MatchPhase.WAITING||s.phase==MatchPhase.CALIBRATING) {
   val h=if(c.player==PlayerSlot.HOST)c.reliable else s.hostCalibrated
   val cl=if(c.player==PlayerSlot.CLIENT)c.reliable else s.clientCalibrated
   s.copy(hostCalibrated=h,clientCalibrated=cl,phase=if(h&&cl)MatchPhase.READY else MatchPhase.CALIBRATING)
  } else s
  MatchCommand.Start -> if(s.phase==MatchPhase.READY&&s.hostCalibrated&&s.clientCalibrated)s.copy(phase=MatchPhase.RUNNING)else s
  is MatchCommand.CollectTarget -> collect(s,c.authenticatedPlayer,c.interaction)
  is MatchCommand.Tick -> if(s.phase==MatchPhase.RUNNING){val left=(s.remainingMillis-c.elapsedMillis.coerceAtLeast(0)).coerceAtLeast(0);s.copy(remainingMillis=left,phase=if(left==0L)MatchPhase.FINISHED else s.phase)}else s
  is MatchCommand.Disconnect -> if(s.phase==MatchPhase.RUNNING)s.copy(host=if(c.player==PlayerSlot.HOST)s.host.copy(connected=false)else s.host,client=if(c.player==PlayerSlot.CLIENT)s.client.copy(connected=false)else s.client,phase=MatchPhase.FINISHED)else s
  MatchCommand.Rematch -> MatchState(s.matchId+"-next")
 }
 private fun collect(s:MatchState,actor:PlayerSlot,e:TargetInteraction):MatchState {
  val previous=lastSequences[actor]?:0L
  if(s.phase!=MatchPhase.RUNNING||e.sequence<=previous||e.targetId.isBlank()||e.targetId.length>64)return s
  val now=clockMillis()
  if(now-(lastAcceptedAt[actor]?:0L)<250L||!consumed.add(e.targetId))return s
  lastSequences[actor]=e.sequence
  lastAcceptedAt[actor]=now
  return if(actor==PlayerSlot.HOST)s.copy(host=s.host.copy(score=s.host.score+10))else s.copy(client=s.client.copy(score=s.client.score+10))
 }
}