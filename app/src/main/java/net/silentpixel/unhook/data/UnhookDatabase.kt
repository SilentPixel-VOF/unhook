package net.silentpixel.unhook.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import net.silentpixel.unhook.checklist.ProgressStore
import net.silentpixel.unhook.checklist.ScanSummary
import net.silentpixel.unhook.checklist.StoredItem

/** One finished scan. Only the numbers: which apps were found is not kept per scan. */
@Entity(tableName = "scans")
data class ScanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val takenAt: Long,
    val score: Int,
    val appCount: Int,
)

/** A checklist item, open or done. */
@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey val packageName: String,
    val label: String,
    val points: Int,
    val firstSeenAt: Long,
    val doneAt: Long?,
)

@Dao
abstract class ProgressDao {
    @Query("SELECT * FROM items") abstract suspend fun items(): List<ItemEntity>

    // By id, not by time: the phone's clock can be set back, the order scans ran in cannot.
    @Query("SELECT * FROM scans ORDER BY id ASC LIMIT 1")
    abstract suspend fun firstScan(): ScanEntity?

    @Query("SELECT * FROM scans ORDER BY id DESC LIMIT 1")
    abstract suspend fun lastScan(): ScanEntity?

    @Insert protected abstract suspend fun insert(scan: ScanEntity)

    @Insert protected abstract suspend fun insert(items: List<ItemEntity>)

    @Query("DELETE FROM items") protected abstract suspend fun clearItems()

    @Transaction
    open suspend fun record(scan: ScanEntity, items: List<ItemEntity>) {
        insert(scan)
        clearItems()
        insert(items)
    }
}

/**
 * Scan history and checklist progress, on the phone only: the app has no network permission and its
 * data is excluded from backups (AndroidManifest.xml).
 */
@Database(entities = [ScanEntity::class, ItemEntity::class], version = 1)
abstract class UnhookDatabase : RoomDatabase() {
    abstract fun progress(): ProgressDao

    companion object {
        @Volatile private var instance: UnhookDatabase? = null

        /** One database for the process: a second one on the same file would not see its writes. */
        fun get(context: Context): UnhookDatabase =
            instance
                ?: synchronized(this) {
                    instance
                        ?: Room.databaseBuilder(
                                context.applicationContext,
                                UnhookDatabase::class.java,
                                "unhook.db",
                            )
                            .build()
                            .also { instance = it }
                }
    }
}

/** [ProgressStore] over the database. No rules here: those are in ProgressTracker, with tests. */
class RoomProgressStore(private val dao: ProgressDao) : ProgressStore {

    override suspend fun items(): List<StoredItem> =
        dao.items().map {
            StoredItem(it.packageName, it.label, it.points, it.firstSeenAt, it.doneAt)
        }

    override suspend fun firstScan(): ScanSummary? = dao.firstScan()?.toSummary()

    override suspend fun lastScan(): ScanSummary? = dao.lastScan()?.toSummary()

    override suspend fun record(scan: ScanSummary, items: List<StoredItem>) =
        dao.record(
            ScanEntity(takenAt = scan.takenAt, score = scan.score, appCount = scan.appCount),
            items.map {
                ItemEntity(it.packageName, it.label, it.points, it.firstSeenAt, it.doneAt)
            },
        )

    private fun ScanEntity.toSummary() = ScanSummary(takenAt, score, appCount)
}
