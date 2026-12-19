package com.vanta.sharedreality.network
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketTimeoutException
import java.util.concurrent.atomic.AtomicBoolean
class TcpMatchHost(private val port:Int=39171) {
 private var server:ServerSocket?=null;private val running=AtomicBoolean(false)
 suspend fun serve(onMessage:suspend (WireMessage)->Unit)=withContext(Dispatchers.IO) {
  if(!running.compareAndSet(false,true))return@withContext
  try { ServerSocket(port).use { ss->server=ss;ss.soTimeout=1000
   while(running.get())try { val peer=ss.accept();peer.tcpNoDelay=true;peer.soTimeout=5000;peer.use { val input=DataInputStream(it.getInputStream());val n=input.readInt();require(n in 1..WireCodec.MAX_FRAME_BYTES);val b=ByteArray(n);input.readFully(b);onMessage(WireCodec.decode(b)) } }catch(_:SocketTimeoutException){}
  } } finally {server=null;running.set(false)}
 }
 fun stop(){running.set(false);runCatching{server?.close()}}
}
class TcpMatchClient { suspend fun send(host:String,port:Int,message:WireMessage)=withContext(Dispatchers.IO) { Socket().use { s->s.connect(java.net.InetSocketAddress(host,port),3000);s.soTimeout=5000;val b=WireCodec.encode(message);DataOutputStream(s.getOutputStream()).apply{writeInt(b.size);write(b);flush()} } } }