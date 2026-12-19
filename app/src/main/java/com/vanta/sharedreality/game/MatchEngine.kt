package com.vanta.sharedreality.game
enum class MatchPhase { WAITING, CALIBRATING, READY, RUNNING, FINISHED }
enum class PlayerSlot { HOST, CLIENT }
data class PlayerState(val slot:PlayerSlot,val shield:Int=100,val score:Int=0,val connected:Boolean=true)
data class MatchState(val matchId:String,val phase:MatchPhase=MatchPhase.WAITING,val remainingMillis:Long=180000,val host:PlayerState=PlayerState(PlayerSlot.HOST),val client:PlayerState=PlayerState(PlayerSlot.CLIENT),val lastEventSequence:Long=0)
data class TargetInteraction(val player:PlayerSlot,val targetId:String,val sequence:Long,val occurredAtMillis:Long)
sealed interface MatchCommand { data class Start(val hostCalibrated:Boolean,val clientCalibrated:Boolean):MatchCommand; data class CollectTarget(val interaction:TargetInteraction):MatchCommand; data class Tick(val elapsedMillis:Long):MatchCommand; data class Disconnect(val player:PlayerSlot):MatchCommand; data object Rematch:MatchCommand }
class MatchEngine {
 private val consumed=mutableSetOf<String>(); private val lastAccepted=mutableMapOf<PlayerSlot,Long>()
 fun reduce(s:MatchState,c:MatchCommand):MatchState=when(c) {
  is MatchCommand.Start -> if(s.phase==MatchPhase.READY&&c.hostCalibrated&&c.clientCalibrated)s.copy(phase=MatchPhase.RUNNING) else s
  is MatchCommand.CollectTarget -> collect(s,c.interaction)
  is MatchCommand.Tick -> if(s.phase==MatchPhase.RUNNING){val left=(s.remainingMillis-c.elapsedMillis.coerceAtLeast(0)).coerceAtLeast(0);s.copy(remainingMillis=left,phase=if(left==0L)MatchPhase.FINISHED else s.phase)}else s
  is MatchCommand.Disconnect -> if(s.phase==MatchPhase.RUNNING)s.copy(host=if(c.player==PlayerSlot.HOST)s.host.copy(connected=false)else s.host,client=if(c.player==PlayerSlot.CLIENT)s.client.copy(connected=false)else s.client,phase=MatchPhase.FINISHED)else s
  MatchCommand.Rematch -> MatchState(s.matchId+"-next")
 }
 private fun collect(s:MatchState,e:TargetInteraction):MatchState {
  if(s.phase!=MatchPhase.RUNNING||e.sequence<=s.lastEventSequence||e.targetId.isBlank()||e.targetId.length>64||e.occurredAtMillis<0)return s
  if(e.occurredAtMillis-(lastAccepted[e.player]?:0L)<250L||!consumed.add(e.targetId))return s
  lastAccepted[e.player]=e.occurredAtMillis
  return if(e.player==PlayerSlot.HOST)s.copy(host=s.host.copy(score=s.host.score+10),lastEventSequence=e.sequence)else s.copy(client=s.client.copy(score=s.client.score+10),lastEventSequence=e.sequence)
 }
}