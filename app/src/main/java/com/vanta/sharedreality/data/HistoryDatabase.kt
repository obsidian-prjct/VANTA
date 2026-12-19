package com.vanta.sharedreality.data
import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Entity(tableName="matches")
data class MatchRecord(@PrimaryKey val matchId:String,val playedAtEpochMillis:Long,val hostScore:Int,val clientScore:Int,val durationMillis:Long,val result:String)
@Dao interface MatchDao {
 @Insert suspend fun insert(record:MatchRecord)
 @Query("SELECT * FROM matches ORDER BY playedAtEpochMillis DESC LIMIT 100") fun observeRecent():Flow<List<MatchRecord>>
}
@Database(entities=[MatchRecord::class],version=1,exportSchema=false)
abstract class HistoryDatabase:RoomDatabase() {
 abstract fun matches():MatchDao
 companion object {
  @Volatile private var instance:HistoryDatabase?=null
  fun get(context:Context):HistoryDatabase=instance?: synchronized(this) { instance?:Room.databaseBuilder(context.applicationContext,HistoryDatabase::class.java,"vanta-history.db").build().also{instance=it} }
 }
}