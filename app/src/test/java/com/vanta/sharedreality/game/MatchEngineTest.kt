package com.vanta.sharedreality.game
import org.junit.Assert.*
import org.junit.Test
class MatchEngineTest {
 @Test fun timerFinishesAtZero(){val e=MatchEngine();val s=MatchState("x",phase=MatchPhase.RUNNING);val n=e.reduce(s,MatchCommand.Tick(180000));assertEquals(MatchPhase.FINISHED,n.phase);assertEquals(0L,n.remainingMillis)}
 @Test fun targetCannotScoreTwice(){val e=MatchEngine();val s=MatchState("x",phase=MatchPhase.RUNNING);val a=TargetInteraction(PlayerSlot.HOST,"orb",1,1000);val once=e.reduce(s,MatchCommand.CollectTarget(a));val twice=e.reduce(once,MatchCommand.CollectTarget(a.copy(sequence=2,occurredAtMillis=1500)));assertEquals(10,twice.host.score)}
 @Test fun startCannotSkipReadyPhase(){val e=MatchEngine();assertEquals(MatchPhase.WAITING,e.reduce(MatchState("x"),MatchCommand.Start(true,true)).phase)}
}