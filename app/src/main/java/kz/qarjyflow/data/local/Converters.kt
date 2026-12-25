package kz.qarjyflow.data.local

import androidx.room.TypeConverter
import kz.qarjyflow.domain.model.Category
import kz.qarjyflow.domain.model.TransactionType

/** Room enum типтерін тікелей сақтай алмайды, сондықтан оларды мәтінге (name) айналдырамыз. */
class Converters {

    @TypeConverter
    fun fromTransactionType(type: TransactionType): String = type.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)

    @TypeConverter
    fun fromCategory(category: Category): String = category.name

    @TypeConverter
    fun toCategory(value: String): Category = Category.valueOf(value)
}
