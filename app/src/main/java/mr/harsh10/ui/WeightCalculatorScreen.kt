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
fun WeightCalculatorScreen(
    viewModel: CalculatorViewModel,
    onBack: () -> Unit
) {
    var mode by remember { mutableStateOf("QtyToPrice") } // "QtyToPrice", "PriceToQty", "PricePerUnit"
    var pricePerKgText by remember { mutableStateOf("50.0") }
    var quantityText by remember { mutableStateOf("100") }
    var selectedUnit by remember { mutableStateOf("g") } // mg, g, kg
    var availableMoneyText by remember { mutableStateOf("20") }
    var totalPriceText by remember { mutableStateOf("50") }
    var totalQuantityText by remember { mutableStateOf("1") }

    var resultText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    fun calculate() {
        errorMessage = ""
        when (mode) {
            "QtyToPrice" -> {
                val price = pricePerKgText.toDoubleOrNull()
                val qty = quantityText.toDoubleOrNull()
                if (price == null || price <= 0 || qty == null || qty <= 0) {
                    errorMessage = "Please enter valid positive numbers."
                    return
                }
                val result = viewModel.calculateQuantityToPrice(price, qty, selectedUnit, isLiquid = false)
                if (result.isSuccess) {
                    val total = result.getOrDefault(0.0)
                    resultText = "Total Price: ₹%.2f".format(total)
                    viewModel.saveHistory("Solid Weight Item", price, "$qty $selectedUnit", total, "Weight Qty->Price")
                } else {
                    errorMessage = result.exceptionOrNull()?.message ?: "Error"
                }
            }
            "PriceToQty" -> {
                val price = pricePerKgText.toDoubleOrNull()
                val money = availableMoneyText.toDoubleOrNull()
                if (price == null || price <= 0 || money == null || money <= 0) {
                    errorMessage = "Please enter valid positive numbers."
                    return
                }
                val result = viewModel.calculatePriceToQuantity(price, money, isLiquid = false)
                if (result.isSuccess) {
                    val kg = result.getOrDefault(0.0)
                    val grams = kg * 1000.0
                    val mg = grams * 1000.0
                    resultText = "Can buy: %.3f kg (%.1f g / %.0f mg)".format(kg, grams, mg)
                    viewModel.saveHistory("Solid Weight Item", price, "₹$money", money, "Weight Price->Qty")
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
                val pricePerKg = totalP / totalQ
                val pricePerGram = pricePerKg / 1000.0
                val pricePerMg = pricePerGram / 1000.0
                resultText = "Per kg: ₹%.2f\nPer gram: ₹%.4f\nPer mg: ₹%.6f".format(pricePerKg, pricePerGram, pricePerMg)
                viewModel.saveHistory("Unit Price Calculation", pricePerKg, "$totalQ kg", totalP, "Weight Price Per Unit")
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Weight Calculator (Solids)") },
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
            // Mode selector
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(selected = mode == "QtyToPrice", onClick = { mode = "QtyToPrice" }, label = { Text("Qty -> Price") })
                FilterChip(selected = mode == "PriceToQty", onClick = { mode = "PriceToQty" }, label = { Text("Money -> Qty") })
                FilterChip(selected = mode == "PricePerUnit", onClick = { mode = "PricePerUnit" }, label = { Text("Price/Unit") })
            }

            if (mode == "QtyToPrice" || mode == "PriceToQty") {
                OutlinedTextField(
                    value = pricePerKgText,
                    onValueChange = { pricePerKgText = it },
                    label = { Text("Price per Kilogram (₹)") },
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
                            listOf("mg", "g", "kg").forEach { u ->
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
                    label = { Text("Total Quantity in Kg") },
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
                        Text(text = "WEIGHT RESULT", style = MaterialTheme.typography.labelLarge)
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
