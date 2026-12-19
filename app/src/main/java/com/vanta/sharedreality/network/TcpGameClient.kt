package com.vanta.sharedreality.network

import com.vanta.sharedreality.core.MatchState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.net.InetAddress
import java.net.Socket
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong

sealed interface ClientStatus {
    data object Disconnected : ClientStatus
    data object Connecting : ClientStatus
    data object Connected : ClientStatus
    data class Failed(val reason: String) : ClientStatus
}

class TcpGameClient : AutoCloseable {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sequence = AtomicLong(0)
    private val mutableStatus = MutableStateFlow<ClientStatus>(ClientStatus.Disconnected)
    private val mutableMatch = MutableStateFlow<MatchState?>(null)
    val status: StateFlow<ClientStatus> = mutableStatus.asStateFlow()
    val match: StateFlow<MatchState?> = mutableMatch.asStateFlow()
    private var socket: Socket? = null
    private var output: DataOutputStream? = null

    suspend fun connect(address: InetAddress, port: Int, playerName: String): MatchState =
        withContext(Dispatchers.IO) {
            require(playerName.isNotBlank() && playerName.length <= 32)
            require(port in 1024..65535)
            mutableStatus.value = ClientStatus.Connecting
            try {
                val connection = Socket(address, port)
                connection.tcpNoDelay = true
                connection.soTimeout = 45_000
                socket = connection
                val input = DataInputStream(connection.getInputStream())
                output = DataOutputStream(connection.getOutputStream())
                send("HELLO", playerName = playerName)
                val welcome = FrameCodec.read(input) ?: throw IOException("Host closed during handshake")
                if (welcome.type != "WELCOME" || welcome.state == null) throw IOException("Host rejected room handshake")
                mutableMatch.value = welcome.state
                mutableStatus.value = ClientStatus.Connected
                scope.launch { readLoop(input) }
                welcome.state
            } catch (error: Exception) {
                mutableStatus.value = ClientStatus.Failed(error.message ?: "Unable to connect")
                closeSocket()
                throw error
            }
        }

    suspend fun collectTarget(targetId: String, eventId: String = UUID.randomUUID().toString()) =
        withContext(Dispatchers.IO) {
            require(targetId.isNotBlank() && targetId.length <= 64)
            require(eventId.isNotBlank() && eventId.length <= 80)
            send("COLLECT", targetId = targetId, eventId = eventId)
        }

    suspend fun heartbeat() = withContext(Dispatchers.IO) { send("HEARTBEAT") }

    private fun send(type: String, playerName: String? = null, targetId: String? = null, eventId: String? = null) {
        val stream = output ?: throw IOException("Not connected to a host")
        FrameCodec.write(
            stream,
            WirePacket(type, sequence.incrementAndGet(), System.currentTimeMillis(), playerName, targetId, eventId)
        )
    }

    private suspend fun readLoop(input: DataInputStream) = withContext(Dispatchers.IO) {
        try {
            while (true) {
                val packet = FrameCodec.read(input) ?: break
                when (packet.type) {
                    "STATE", "WELCOME" -> packet.state?.let { mutableMatch.value = it }
                    "ERROR" -> mutableStatus.value = ClientStatus.Failed(packet.message ?: "Host rejected request")
                    "PONG" -> Unit
                    else -> throw IOException("Unexpected host message")
                }
            }
            if (mutableStatus.value !is ClientStatus.Failed) mutableStatus.value = ClientStatus.Disconnected
        } catch (error: Exception) {
            mutableStatus.value = ClientStatus.Failed(error.message ?: "Connection lost")
        } finally {
            closeSocket()
        }
    }

    private fun closeSocket() {
        runCatching { socket?.close() }
        socket = null
        output = null
    }

    override fun close() {
        closeSocket()
        scope.cancel()
        mutableStatus.value = ClientStatus.Disconnected
    }
}
