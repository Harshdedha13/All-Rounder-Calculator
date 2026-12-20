package mr.harsh10.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiquidCalculatorScreen(
    viewModel: CalculatorViewModel,
    onBack: () -> Unit
) {
    var mode by remember { mutableStateOf("QtyToPrice") }
    var pricePerLitreText by remember { mutableStateOf("60.0") }
    var quantityText by remember { mutableStateOf("500") }
    var selectedUnit by remember { mutableStateOf("ml") } // ml, L
    var availableMoneyText by remember { mutableStateOf("100") }
    var totalPriceText by remember { mutableStateOf("60") }
    var totalQuantityText by remember { mutableStateOf("1") }

    var resultText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    fun calculate() {
        errorMessage = ""
        when (mode) {
            "QtyToPrice" -> {
                val price = pricePerLitreText.toDoubleOrNull()
                val qty = quantityText.toDoubleOrNull()
                if (price == null || price <= 0 || qty == null || qty <= 0) {
                    errorMessage = "Please enter valid positive numbers."
                    return
                }
                val result = viewModel.calculateQuantityToPrice(price, qty, selectedUnit, isLiquid = true)
                if (result.isSuccess) {
                    val total = result.getOrDefault(0.0)
                    resultText = "Total Price: ₹%.2f".format(total)
                    viewModel.saveHistory("Liquid Item", price, "$qty $selectedUnit", total, "Liquid Qty->Price")
                } else {
                    errorMessage = result.exceptionOrNull()?.message ?: "Error"
                }
            }
            "PriceToQty" -> {
                val price = pricePerLitreText.toDoubleOrNull()
                val money = availableMoneyText.toDoubleOrNull()
                if (price == null || price <= 0 || money == null || money <= 0) {
                    errorMessage = "Please enter valid positive numbers."
                    return
                }
                val result = viewModel.calculatePriceToQuantity(price, money, isLiquid = true)
                if (result.isSuccess) {
                    val litres = result.getOrDefault(0.0)
                    val ml = litres * 1000.0
                    resultText = "Can buy: %.3f Litres (%.0f ml)".format(litres, ml)
                    viewModel.saveHistory("Liquid Item", price, "₹$money", money, "Liquid Price->Qty")
                } else {
                    errorMessage = result.exceptionOrNull()?.message ?: "Error"
                }
            }
            "PricePerUnit" -> {
                val totalP = totalPriceText.toDoubleOrNull()
                val totalQ = totalQuantityText.toDoubleOrNull()
                if (totalP == null || totalP <= 0 || totalQ == null || totalQ <= 0) {
                    errorMessage = "Please enter valid positive numbers."
                    return
                }
                val pricePerL = totalP / totalQ
                val pricePerMl = pricePerL / 1000.0
                resultText = "Per Litre: ₹%.2f\nPer ml: ₹%.4f".format(pricePerL, pricePerMl)
                viewModel.saveHistory("Liquid Unit Price", pricePerL, "$totalQ Litres", totalP, "Liquid Price Per Unit")
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Liquid Calculator") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(selected = mode == "QtyToPrice", onClick = { mode = "QtyToPrice" }, label = { Text("Qty -> Price") })
                FilterChip(selected = mode == "PriceToQty", onClick = { mode = "PriceToQty" }, label = { Text("Money -> Qty") })
                FilterChip(selected = mode == "PricePerUnit", onClick = { mode = "PricePerUnit" }, label = { Text("Price/Unit") })
            }

            if (mode == "QtyToPrice" || mode == "PriceToQty") {
                OutlinedTextField(
                    value = pricePerLitreText,
                    onValueChange = { pricePerLitreText = it },
                    label = { Text("Price per Litre (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            if (mode == "QtyToPrice") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = { quantityText = it },
                        label = { Text("Quantity") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(2f),
                        singleLine = true
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Unit", style = MaterialTheme.typography.labelSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("ml", "L").forEach { u ->
                                TextButton(onClick = { selectedUnit = u }) {
                                    Text(u, color = if (selectedUnit == u) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            } else if (mode == "PriceToQty") {
                OutlinedTextField(
                    value = availableMoneyText,
                    onValueChange = { availableMoneyText = it },
                    label = { Text("Available Money (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            } else {
                OutlinedTextField(
                    value = totalPriceText,
                    onValueChange = { totalPriceText = it },
                    label = { Text("Total Price (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = totalQuantityText,
                    onValueChange = { totalQuantityText = it },
                    label = { Text("Total Quantity in Litres") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            Button(
                onClick = { calculate() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Calculate", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            if (errorMessage.isNotEmpty()) {
                Text(text = errorMessage, color = MaterialTheme.colorScheme.error)
            }

            if (resultText.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "LIQUID RESULT", style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = resultText,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}
