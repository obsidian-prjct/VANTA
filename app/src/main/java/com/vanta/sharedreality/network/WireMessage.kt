package com.vanta.sharedreality.network
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
@Serializable data class WireMessage(val version:Int=1,val sequence:Long,val sentAtMillis:Long,val type:String,val senderId:String,val payload:String="")
object WireCodec {
 private val json=Json { ignoreUnknownKeys=false;isLenient=false }; const val MAX_FRAME_BYTES=16384
 fun encode(m:WireMessage):ByteArray { require(m.version==1&&m.sequence>=0&&m.sentAtMillis>=0);require(m.type.length in 1..32&&m.senderId.length in 1..64&&m.payload.length<=8000);return json.encodeToString(m).toByteArray(Charsets.UTF_8).also{require(it.size<=MAX_FRAME_BYTES)} }
 fun decode(b:ByteArray):WireMessage { require(b.isNotEmpty()&&b.size<=MAX_FRAME_BYTES);val m=json.decodeFromString<WireMessage>(b.toString(Charsets.UTF_8));require(m.version==1&&m.sequence>=0&&m.sentAtMillis>=0&&m.type.length in 1..32&&m.senderId.length in 1..64&&m.payload.length<=8000);return m }
}