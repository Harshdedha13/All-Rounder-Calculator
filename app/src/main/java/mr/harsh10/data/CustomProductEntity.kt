package mr.harsh10.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_products")
data class CustomProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val category: String,
    val measurementType: String, // "WEIGHT" or "LIQUID"
    val price: Double,
    val priceUnit: String, // "per kg" or "per litre"
    val isFavorite: Boolean = false,
    val lastUsedTimestamp: Long = System.currentTimeMillis()
)
