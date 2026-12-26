package com.shivansh.settings.core.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey val queryText: String,
    val timestampMs: Long,
)

@Entity(tableName = "focus_profiles")
data class FocusProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val scheduleSummary: String,
    val isEnabled: Boolean,
)

@Dao
interface SettingsDao {
    @Query("SELECT * FROM recent_searches ORDER BY timestampMs DESC LIMIT 8")
    fun observeRecentSearches(): Flow<List<RecentSearchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecentSearch(item: RecentSearchEntity)

    @Query("DELETE FROM recent_searches")
    suspend fun clearRecentSearches()

    @Query("SELECT * FROM focus_profiles ORDER BY name ASC")
    fun observeFocusProfiles(): Flow<List<FocusProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFocusProfile(profile: FocusProfileEntity)

    @Query("SELECT COUNT(*) FROM focus_profiles")
    suspend fun countFocusProfiles(): Int
}

@Database(
    entities = [RecentSearchEntity::class, FocusProfileEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class SettingsDatabase : RoomDatabase() {
    abstract fun settingsDao(): SettingsDao
}
