package mr.harsh10.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import mr.harsh10.data.CalculationHistoryEntity
import mr.harsh10.data.CalculatorDatabase
import mr.harsh10.data.CalculatorRepository
import mr.harsh10.data.CustomProductEntity
import io.appwrite.Client
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.math.RoundingMode

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CalculatorRepository

    val history: StateFlow<List<CalculationHistoryEntity>>
    val customProducts: StateFlow<List<CustomProductEntity>>

    // Appwrite Client configuration
    private val appwriteClient by lazy {
        Client(application)
            .setEndpoint("https://sfo.cloud.appwrite.io/v1")
            .setProject("6b27849f000c121ce4a8")
    }

    private val _appwriteStatus = androidx.compose.runtime.mutableStateOf<String?>(null)
    val appwriteStatus: androidx.compose.runtime.State<String?> = _appwriteStatus

    fun testAppwritePing() {
        viewModelScope.launch {
            _appwriteStatus.value = "Pinging Appwrite..."
            try {
                val response = withContext(Dispatchers.IO) {
                    appwriteClient.ping()
                }
                _appwriteStatus.value = "Appwrite Connected! Response: $response"
            } catch (e: Exception) {
                _appwriteStatus.value = "Appwrite Ping Failed: ${e.localizedMessage ?: "Unknown error"}"
            }
        }
    }

    init {
        val dao = CalculatorDatabase.getDatabase(application).calculatorDao()
        repository = CalculatorRepository(dao)
        history = repository.historyFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        customProducts = repository.customProductsFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun saveHistory(
        productName: String,
        unitPrice: Double,
        quantityText: String,
        totalAmount: Double,
        mode: String
    ) {
        viewModelScope.launch {
            repository.insertHistory(
                CalculationHistoryEntity(
                    productName = productName,
                    unitPrice = unitPrice,
                    quantityText = quantityText,
                    totalAmount = totalAmount,
                    mode = mode
                )
            )
        }
    }

    fun deleteHistory(id: Long) {
        viewModelScope.launch {
            repository.deleteHistory(id)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun addCustomProduct(name: String, category: String, measurementType: String, price: Double, priceUnit: String, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.insertCustomProduct(
                CustomProductEntity(
                    name = name,
                    category = category,
                    measurementType = measurementType,
                    price = price,
                    priceUnit = priceUnit,
                    isFavorite = isFavorite
                )
            )
        }
    }

    fun updateCustomProduct(product: CustomProductEntity) {
        viewModelScope.launch {
            repository.updateCustomProduct(product)
        }
    }

    fun deleteCustomProduct(product: CustomProductEntity) {
        viewModelScope.launch {
            repository.deleteCustomProduct(product)
        }
    }

    // Calculation helper functions adhering to test requirements
    fun calculateQuantityToPrice(pricePerUnit: Double, quantityValue: Double, unit: String, isLiquid: Boolean): Result<Double> {
        if (pricePerUnit <= 0) return Result.failure(IllegalArgumentException("Price must be greater than zero."))
        if (quantityValue <= 0) return Result.failure(IllegalArgumentException("Quantity must be greater than zero."))

        val maxLimit = 5000.0 // 5000 kg or 5000 L
        val quantityInStandardUnit = when (unit.lowercase()) {
            "mg" -> quantityValue / 1_000_000.0
            "g" -> quantityValue / 1_000.0
            "kg" -> quantityValue
            "ml" -> quantityValue / 1_000.0
            "l", "litre", "litres" -> quantityValue
            else -> quantityValue
        }

        if (quantityInStandardUnit > maxLimit) {
            return Result.failure(IllegalArgumentException("Quantity exceeds maximum limit of 5,000 ${if (isLiquid) "litres" else "kg"}."))
        }

        // Formula: Total Price = (Price per unit * Required grams/ml) / 1000 or * kg/L
        val priceBD = BigDecimal(pricePerUnit.toString())
        val qtyStandardBD = BigDecimal(quantityInStandardUnit.toString())
        val total = priceBD.multiply(qtyStandardBD).setScale(4, RoundingMode.HALF_UP).toDouble()
        return Result.success(total)
    }

    fun calculatePriceToQuantity(pricePerUnit: Double, availableMoney: Double, isLiquid: Boolean): Result<Double> {
        if (pricePerUnit <= 0) return Result.failure(IllegalArgumentException("Price must be greater than zero."))
        if (availableMoney <= 0) return Result.failure(IllegalArgumentException("Available money must be greater than zero."))

        // Formula: Quantity in standard unit (kg or L) = Available Money / Price per unit
        val moneyBD = BigDecimal(availableMoney.toString())
        val priceBD = BigDecimal(pricePerUnit.toString())
        val quantityStandard = moneyBD.divide(priceBD, 6, RoundingMode.HALF_UP).toDouble()

        val maxLimit = 5000.0
        if (quantityStandard > maxLimit) {
            return Result.failure(IllegalArgumentException("Calculated quantity exceeds maximum limit of 5,000 ${if (isLiquid) "litres" else "kg"}."))
        }

        return Result.success(quantityStandard)
    }
}
