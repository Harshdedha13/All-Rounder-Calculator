package mr.harsh10.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class CalculationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val productName: String,
    val unitPrice: Double,
    val quantityText: String,
    val totalAmount: Double,
    val mode: String,
    val timestamp: Long = System.currentTimeMillis()
)
