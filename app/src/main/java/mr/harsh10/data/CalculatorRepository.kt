package mr.harsh10.data

import kotlinx.coroutines.flow.Flow

class CalculatorRepository(private val dao: CalculatorDao) {
    val historyFlow: Flow<List<CalculationHistoryEntity>> = dao.getAllHistory()
    val customProductsFlow: Flow<List<CustomProductEntity>> = dao.getAllCustomProducts()

    suspend fun insertHistory(item: CalculationHistoryEntity) {
        dao.insertHistory(item)
    }

    suspend fun deleteHistory(id: Long) {
        dao.deleteHistoryItem(id)
    }

    suspend fun clearHistory() {
        dao.clearAllHistory()
    }

    suspend fun insertCustomProduct(product: CustomProductEntity) {
        dao.insertCustomProduct(product)
    }

    suspend fun updateCustomProduct(product: CustomProductEntity) {
        dao.updateCustomProduct(product)
    }

    suspend fun deleteCustomProduct(product: CustomProductEntity) {
        dao.deleteCustomProduct(product)
    }
}
