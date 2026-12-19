package com.vanta.sharedreality.game
import org.junit.Assert.*
import org.junit.Test
class MatchEngineTest {
 private var now=1000L
 private fun engine()=MatchEngine{now}
 @Test fun timerFinishesAtZero(){val e=engine();val s=MatchState("x",phase=MatchPhase.RUNNING);val n=e.reduce(s,MatchCommand.Tick(180000));assertEquals(MatchPhase.FINISHED,n.phase);assertEquals(0L,n.remainingMillis)}
 @Test fun calibrationRequiresBothPlayers(){val e=engine();var s=MatchState("x");s=e.reduce(s,MatchCommand.Calibration(PlayerSlot.HOST,true));assertEquals(MatchPhase.CALIBRATING,s.phase);s=e.reduce(s,MatchCommand.Calibration(PlayerSlot.CLIENT,true));assertEquals(MatchPhase.READY,s.phase);s=e.reduce(s,MatchCommand.Start);assertEquals(MatchPhase.RUNNING,s.phase)}
 @Test fun targetCannotScoreTwice(){val e=engine();val s=MatchState("x",phase=MatchPhase.RUNNING);val request=TargetInteraction("orb",1);val once=e.reduce(s,MatchCommand.CollectTarget(PlayerSlot.HOST,request));now+=500;val twice=e.reduce(once,MatchCommand.CollectTarget(PlayerSlot.HOST,request.copy(sequence=2)));assertEquals(10,twice.host.score)}
 @Test fun clientCannotClaimHostSlot(){val e=engine();val s=MatchState("x",phase=MatchPhase.RUNNING);val next=e.reduce(s,MatchCommand.CollectTarget(PlayerSlot.CLIENT,TargetInteraction("orb",1)));assertEquals(0,next.host.score);assertEquals(10,next.client.score)}
 @Test fun timerAndCalibrationCannotBeSkipped(){val e=engine();assertEquals(MatchPhase.WAITING,e.reduce(MatchState("x"),MatchCommand.Start).phase)}
}