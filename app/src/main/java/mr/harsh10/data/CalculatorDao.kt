package mr.harsh10.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CalculatorDao {
    @Query("SELECT * FROM calculation_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<CalculationHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(item: CalculationHistoryEntity)

    @Query("DELETE FROM calculation_history WHERE id = :id")
    suspend fun deleteHistoryItem(id: Long)

    @Query("DELETE FROM calculation_history")
    suspend fun clearAllHistory()

    @Query("SELECT * FROM custom_products ORDER BY isFavorite DESC, lastUsedTimestamp DESC")
    fun getAllCustomProducts(): Flow<List<CustomProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomProduct(product: CustomProductEntity)

    @Update
    suspend fun updateCustomProduct(product: CustomProductEntity)

    @Delete
    suspend fun deleteCustomProduct(product: CustomProductEntity)

    @Query("SELECT * FROM custom_products WHERE id = :id")
    suspend fun getProductById(id: Long): CustomProductEntity?
}
