package kz.qarjyflow.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import kz.qarjyflow.data.local.dao.TransactionDao
import kz.qarjyflow.data.local.entity.TransactionEntity

/**
 * Қолданбаның жергілікті Room дерекқоры (singleton).
 * Кейін 9-қадамда Нұрасылдың RateEntity-і қосылып, version = 2 және Migration(1, 2) жазылады.
 */
@Database(
    entities = [TransactionEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class QarjyDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao

    companion object {
        private const val DB_NAME = "qarjyflow.db"

        @Volatile
        private var instance: QarjyDatabase? = null

        fun getInstance(context: Context): QarjyDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    QarjyDatabase::class.java,
                    DB_NAME
                ).build().also { instance = it }
            }
    }
}
