package com.nova.ioslauncher.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "home_items")
data class HomeItemEntity(
    @PrimaryKey val id: String,
    val itemType: String, // "APP", "FOLDER", "DOCK"
    val packageName: String? = null,
    val folderName: String? = null,
    val folderAppsJson: String? = null,
    val page: Int = 0,
    val orderIndex: Int = 0
)

@Entity(tableName = "placed_widgets")
data class PlacedWidgetEntity(
    @PrimaryKey val id: String,
    val builtInType: String? = null,
    val appWidgetId: Int? = null,
    val label: String,
    val page: Int = 0,
    val orderIndex: Int = 0,
    val sizeName: String = "WIDE"
)

@Entity(tableName = "app_usage")
data class AppUsageEntity(
    @PrimaryKey val packageName: String,
    val launchCount: Int = 0,
    val lastLaunchedAt: Long = 0L
)

@Entity(tableName = "hidden_apps")
data class HiddenAppEntity(
    @PrimaryKey val packageName: String,
    val hiddenAt: Long = System.currentTimeMillis()
)

@Dao
interface HomeItemDao {
    @Query("SELECT * FROM home_items ORDER BY page ASC, orderIndex ASC")
    fun observeAll(): Flow<List<HomeItemEntity>>

    @Query("SELECT * FROM home_items ORDER BY page ASC, orderIndex ASC")
    suspend fun getAll(): List<HomeItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<HomeItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: HomeItemEntity)

    @Query("DELETE FROM home_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM home_items WHERE itemType = :type")
    suspend fun deleteByType(type: String)

    @Query("DELETE FROM home_items")
    suspend fun clearAll()
}

@Dao
interface WidgetDao {
    @Query("SELECT * FROM placed_widgets ORDER BY page ASC, orderIndex ASC")
    fun observeAll(): Flow<List<PlacedWidgetEntity>>

    @Query("SELECT * FROM placed_widgets ORDER BY page ASC, orderIndex ASC")
    suspend fun getAll(): List<PlacedWidgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(widget: PlacedWidgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(widgets: List<PlacedWidgetEntity>)

    @Query("DELETE FROM placed_widgets WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM placed_widgets")
    suspend fun clearAll()
}

@Dao
interface AppUsageDao {
    @Query("SELECT * FROM app_usage ORDER BY lastLaunchedAt DESC")
    fun observeAll(): Flow<List<AppUsageEntity>>

    @Query("SELECT * FROM app_usage WHERE packageName = :pkg LIMIT 1")
    suspend fun getByPackage(pkg: String): AppUsageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(usage: AppUsageEntity)

    @Query("DELETE FROM app_usage")
    suspend fun clearAll()
}

@Dao
interface HiddenAppDao {
    @Query("SELECT * FROM hidden_apps")
    fun observeAll(): Flow<List<HiddenAppEntity>>

    @Query("SELECT * FROM hidden_apps")
    suspend fun getAll(): List<HiddenAppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun hide(entity: HiddenAppEntity)

    @Query("DELETE FROM hidden_apps WHERE packageName = :pkg")
    suspend fun unhide(pkg: String)

    @Query("DELETE FROM hidden_apps")
    suspend fun clearAll()
}

@Database(
    entities = [
        HomeItemEntity::class,
        PlacedWidgetEntity::class,
        AppUsageEntity::class,
        HiddenAppEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class NovaDatabase : RoomDatabase() {
    abstract fun homeItemDao(): HomeItemDao
    abstract fun widgetDao(): WidgetDao
    abstract fun appUsageDao(): AppUsageDao
    abstract fun hiddenAppDao(): HiddenAppDao
}
