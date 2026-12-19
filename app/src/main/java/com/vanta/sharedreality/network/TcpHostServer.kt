package com.vanta.sharedreality.network

import com.vanta.sharedreality.core.MatchEngine
import com.vanta.sharedreality.core.MatchResult
import com.vanta.sharedreality.core.PlayerId
import kotlinx.coroutines.CancellationException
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
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.atomic.AtomicBoolean

sealed interface HostStatus {
    data object Stopped : HostStatus
    data class Listening(val port: Int) : HostStatus
    data object ClientConnected : HostStatus
    data class Failed(val reason: String) : HostStatus
}

/** Single-client, host-authoritative TCP transport. Callers own the MatchEngine on the host. */
class TcpHostServer(
    private val engine: MatchEngine,
    private val onStateChanged: (com.vanta.sharedreality.core.MatchState) -> Unit = {}
) : AutoCloseable {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val closed = AtomicBoolean(false)
    private var server: ServerSocket? = null
    private var activeClient: Socket? = null
    private val mutableStatus = MutableStateFlow<HostStatus>(HostStatus.Stopped)
    val status: StateFlow<HostStatus> = mutableStatus.asStateFlow()

    fun start(port: Int = DEFAULT_PORT) {
        check(server == null) { "Server already started" }
        require(port in 1024..65535)
        scope.launch {
            try {
                val listener = ServerSocket(port)
                server = listener
                mutableStatus.value = HostStatus.Listening(listener.localPort)
                while (!closed.get()) {
                    val socket = listener.accept()
                    activeClient = socket
                    try {
                        handleClient(socket)
                    } catch (error: IOException) {
                        if (!closed.get()) mutableStatus.value = HostStatus.Failed(error.message ?: "Client connection failed")
                    } finally {
                        activeClient = null
                        if (!closed.get()) mutableStatus.value = HostStatus.Listening(listener.localPort)
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                if (!closed.get()) mutableStatus.value = HostStatus.Failed(error.message ?: "Unable to open local server")
            }
        }
    }

    private suspend fun handleClient(socket: Socket) = withContext(Dispatchers.IO) {
        socket.tcpNoDelay = true
        socket.soTimeout = CLIENT_READ_TIMEOUT_MS
        val input = DataInputStream(socket.getInputStream())
        val output = DataOutputStream(socket.getOutputStream())
        val hello = FrameCodec.read(input) ?: throw IOException("Client closed before handshake")
        if (hello.type != "HELLO" || hello.sequence != 1L || hello.playerName.isNullOrBlank()) {
            throw IOException("Invalid room handshake")
        }
        if (!isTimestampAcceptable(hello.timestampMillis)) throw IOException("Client clock is outside allowed range")
        mutableStatus.value = HostStatus.ClientConnected
        send(output, WirePacket("WELCOME", 1, System.currentTimeMillis(), state = engine.state))
        var lastSequence = hello.sequence
        while (!closed.get() && !socket.isClosed) {
            val packet = FrameCodec.read(input) ?: break
            if (packet.sequence != lastSequence + 1) throw IOException("Out-of-order or repeated sequence")
            if (!isTimestampAcceptable(packet.timestampMillis)) throw IOException("Stale client packet")
            lastSequence = packet.sequence
            when (packet.type) {
                "COLLECT" -> {
                    val targetId = packet.targetId ?: throw IOException("Missing target identifier")
                    val eventId = packet.eventId ?: throw IOException("Missing event identifier")
                    when (val result = engine.collectTarget(PlayerId.CLIENT, targetId, eventId)) {
                        is MatchResult.Accepted -> {
                            onStateChanged(result.state)
                            send(output, WirePacket("STATE", packet.sequence, System.currentTimeMillis(), state = result.state))
                        }
                        is MatchResult.Rejected -> send(output, WirePacket("ERROR", packet.sequence, System.currentTimeMillis(), message = result.reason))
                    }
                }
                "HEARTBEAT" -> send(output, WirePacket("PONG", packet.sequence, System.currentTimeMillis()))
                else -> throw IOException("Client sent a server-only or unsupported message")
            }
        }
    }

    private fun send(output: DataOutputStream, packet: WirePacket) = FrameCodec.write(output, packet)

    private fun isTimestampAcceptable(timestamp: Long): Boolean {
        val delta = System.currentTimeMillis() - timestamp
        return delta in -10_000..30_000
    }

    override fun close() {
        if (!closed.compareAndSet(false, true)) return
        runCatching { activeClient?.close() }
        runCatching { server?.close() }
        scope.cancel()
        mutableStatus.value = HostStatus.Stopped
    }

    companion object {
        const val DEFAULT_PORT = 47_621
        private const val CLIENT_READ_TIMEOUT_MS = 45_000
    }
}
