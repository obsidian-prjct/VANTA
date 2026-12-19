package com.vanta.sharedreality.network

import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.vanta.sharedreality.core.MatchState
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.EOFException
import java.io.IOException

data class WirePacket(
    val type: String,
    val sequence: Long,
    val timestampMillis: Long,
    val playerName: String? = null,
    val targetId: String? = null,
    val eventId: String? = null,
    val state: MatchState? = null,
    val message: String? = null
)

object WireProtocol {
    const val MAX_PACKET_BYTES = 16 * 1024
    private val gson = Gson()

    fun encode(packet: WirePacket): ByteArray {
        validateHeader(packet)
        val bytes = gson.toJson(packet).toByteArray(Charsets.UTF_8)
        if (bytes.isEmpty() || bytes.size > MAX_PACKET_BYTES) {
            throw IOException("Packet exceeds the allowed size")
        }
        return bytes
    }

    fun decode(bytes: ByteArray): WirePacket {
        if (bytes.isEmpty() || bytes.size > MAX_PACKET_BYTES) throw IOException("Invalid packet size")
        val packet = try {
            gson.fromJson(bytes.toString(Charsets.UTF_8), WirePacket::class.java)
        } catch (error: JsonParseException) {
            throw IOException("Malformed network packet", error)
        } ?: throw IOException("Empty network packet")
        validateHeader(packet)
        if (packet.type !in setOf("HELLO", "WELCOME", "COLLECT", "STATE", "HEARTBEAT", "PONG", "ERROR")) {
            throw IOException("Unsupported packet type")
        }
        if ((packet.playerName?.length ?: 0) > 32) throw IOException("Player name too long")
        if ((packet.targetId?.length ?: 0) > 64) throw IOException("Target identifier too long")
        if ((packet.eventId?.length ?: 0) > 80) throw IOException("Event identifier too long")
        if ((packet.message?.length ?: 0) > 160) throw IOException("Message too long")
        return packet
    }

    private fun validateHeader(packet: WirePacket) {
        if (packet.type.length !in 1..16 || packet.sequence < 1 || packet.timestampMillis < 0) {
            throw IOException("Invalid packet header")
        }
    }
}

object FrameCodec {
    fun write(output: DataOutputStream, packet: WirePacket) {
        val payload = WireProtocol.encode(packet)
        synchronized(output) {
            output.writeInt(payload.size)
            output.write(payload)
            output.flush()
        }
    }

    fun read(input: DataInputStream): WirePacket? {
        val length = try {
            input.readInt()
        } catch (_: EOFException) {
            return null
        }
        if (length !in 1..WireProtocol.MAX_PACKET_BYTES) throw IOException("Invalid frame length")
        val payload = ByteArray(length)
        input.readFully(payload)
        return WireProtocol.decode(payload)
    }
}
