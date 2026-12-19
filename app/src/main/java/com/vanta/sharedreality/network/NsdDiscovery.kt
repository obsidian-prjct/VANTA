package com.vanta.sharedreality.network
import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
data class DiscoveredRoom(val name:String,val host:String,val port:Int)
class NsdRoomDiscovery(context:Context) {
 private val manager=context.getSystemService(Context.NSD_SERVICE) as NsdManager;private val type="_vanta-duel._tcp."
 private var listener:NsdManager.DiscoveryListener?=null;private var registration:NsdManager.RegistrationListener?=null
 private val mutableRooms=MutableStateFlow<List<DiscoveredRoom>>(emptyList());val rooms:StateFlow<List<DiscoveredRoom>> = mutableRooms
 fun advertise(name:String,port:Int) {
  val info=NsdServiceInfo().apply{serviceName=name.take(40);serviceType=this@NsdRoomDiscovery.type;setPort(port)}
  registration=object:NsdManager.RegistrationListener { override fun onServiceRegistered(i:NsdServiceInfo){};override fun onRegistrationFailed(i:NsdServiceInfo,e:Int){};override fun onServiceUnregistered(i:NsdServiceInfo){};override fun onUnregistrationFailed(i:NsdServiceInfo,e:Int){} }
  manager.registerService(info,NsdManager.PROTOCOL_DNS_SD,registration)
 }
 fun discover() {
  if(listener!=null)return
  listener=object:NsdManager.DiscoveryListener {
   override fun onDiscoveryStarted(t:String){}
   override fun onServiceFound(i:NsdServiceInfo) { if(i.serviceType.trimEnd('.')==type.trimEnd('.'))manager.resolveService(i,object:NsdManager.ResolveListener { override fun onResolveFailed(s:NsdServiceInfo,e:Int){};override fun onServiceResolved(s:NsdServiceInfo){val ip=s.host?.hostAddress?:return;mutableRooms.value=(mutableRooms.value.filterNot{it.name==s.serviceName}+DiscoveredRoom(s.serviceName,ip,s.port)).take(16)} }) }
   override fun onServiceLost(i:NsdServiceInfo){mutableRooms.value=mutableRooms.value.filterNot{it.name==i.serviceName}}
   override fun onDiscoveryStopped(t:String){listener=null};override fun onStartDiscoveryFailed(t:String,e:Int){listener=null};override fun onStopDiscoveryFailed(t:String,e:Int){listener=null}
  }
  manager.discoverServices(type,NsdManager.PROTOCOL_DNS_SD,listener)
 }
 fun stop(){listener?.let{runCatching{manager.stopServiceDiscovery(it)}};listener=null;registration?.let{runCatching{manager.unregisterService(it)}};registration=null}
}