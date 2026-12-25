package kz.qarjyflow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import kz.qarjyflow.data.local.entity.RateEntity

/** Валюта бағамдары кестесімен жұмыс істейтін DAO сұраныстары. */
@Dao
interface RateDao {

    /** Барлық сақталған валюта бағамын код бойынша реттеп бақылайды. */
    @Query("SELECT * FROM rates ORDER BY code ASC")
    fun observeAll(): Flow<List<RateEntity>>

    /** Жаңа бағамдарды сақтайды, ал бұрынғы код болса жаңартады. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(rates: List<RateEntity>)
}
