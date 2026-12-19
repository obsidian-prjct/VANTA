package com.vanta.sharedreality.network
import org.junit.Assert.*
import org.junit.Test
class WireCodecTest {
 @Test fun roundTrip(){val m=WireMessage(sequence=4,sentAtMillis=99,type="PING",senderId="host");assertEquals(m,WireCodec.decode(WireCodec.encode(m)))}
 @Test(expected=IllegalArgumentException::class) fun rejectsOversized(){WireCodec.encode(WireMessage(sequence=1,sentAtMillis=1,type="EVENT",senderId="x",payload="z".repeat(9000)))}
}