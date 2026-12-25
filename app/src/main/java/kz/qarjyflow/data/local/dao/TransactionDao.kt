package kz.qarjyflow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import kz.qarjyflow.data.local.entity.TransactionEntity

/** Операциялар кестесімен жұмыс істейтін DAO сұраныстары. */
@Dao
interface TransactionDao {

    /** Барлық операцияны бақылау (жаңалары жоғарыда). */
    @Query("SELECT * FROM transactions ORDER BY dateMillis DESC, id DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    /** Жаңа операция қосу немесе бар болса жаңарту. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TransactionEntity)

    /** Операцияны id бойынша өшіру. */
    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)
}
