package com.vanta.sharedreality.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "match_history")
data class MatchHistoryEntity(
    @PrimaryKey val matchId: String,
    val finishedAtEpochMillis: Long,
    val hostScore: Int,
    val clientScore: Int,
    val outcome: String
)

@Dao
interface MatchHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(match: MatchHistoryEntity)

    @Query("SELECT * FROM match_history ORDER BY finishedAtEpochMillis DESC")
    fun observeAll(): Flow<List<MatchHistoryEntity>>

    @Query("DELETE FROM match_history")
    suspend fun clear()
}

@Database(entities = [MatchHistoryEntity::class], version = 1, exportSchema = false)
abstract class VantaDatabase : RoomDatabase() {
    abstract fun matchHistoryDao(): MatchHistoryDao

    companion object {
        @Volatile private var instance: VantaDatabase? = null

        fun get(context: Context): VantaDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    VantaDatabase::class.java,
                    "vanta-local.db"
                ).build().also { instance = it }
            }
    }
}
