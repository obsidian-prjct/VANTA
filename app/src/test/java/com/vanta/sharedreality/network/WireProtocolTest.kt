package com.vanta.sharedreality.network

import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException

class WireProtocolTest {
    @Test fun frameRoundTripsWithLengthPrefix() {
        val bytes = ByteArrayOutputStream()
        FrameCodec.write(DataOutputStream(bytes), WirePacket("HEARTBEAT", 4, 1234))
        val decoded = FrameCodec.read(DataInputStream(ByteArrayInputStream(bytes.toByteArray())))
        assertEquals("HEARTBEAT", decoded?.type)
        assertEquals(4L, decoded?.sequence)
    }

    @Test fun rejectsOversizedFrameBeforeAllocation() {
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).writeInt(WireProtocol.MAX_PACKET_BYTES + 1)
        try {
            FrameCodec.read(DataInputStream(ByteArrayInputStream(bytes.toByteArray())))
            fail("Expected IOException")
        } catch (_: IOException) { }
    }

    @Test fun rejectsUnknownPacketType() {
        try {
            WireProtocol.decode("""{"type":"EXECUTE","sequence":1,"timestampMillis":1}""".toByteArray())
            fail("Expected IOException")
        } catch (_: IOException) { }
    }

    @Test fun rejectsInvalidSequence() {
        try {
            WireProtocol.encode(WirePacket("HEARTBEAT", 0, 1234))
            fail("Expected IOException")
        } catch (_: IOException) { }
    }
}
