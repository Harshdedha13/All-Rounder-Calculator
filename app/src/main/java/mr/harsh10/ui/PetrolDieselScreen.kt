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
fun PetrolDieselScreen(
    viewModel: CalculatorViewModel,
    onBack: () -> Unit
) {
    var fuelType by remember { mutableStateOf("Petrol") } // Petrol or Diesel
    var pricePerLitreText by remember { mutableStateOf(if (fuelType == "Petrol") "95.0" else "88.0") }
    var inputMode by remember { mutableStateOf("Amount") } // "Amount" or "Litres"
    var inputValueText by remember { mutableStateOf("200") }

    var resultText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    fun calculate() {
        errorMessage = ""
        val price = pricePerLitreText.toDoubleOrNull()
        val value = inputValueText.toDoubleOrNull()

        if (price == null || price <= 0) {
            errorMessage = "Please enter a valid price per litre."
            return
        }
        if (value == null || value <= 0) {
            errorMessage = "Please enter a valid ${if (inputMode == "Amount") "amount in ₹" else "quantity in litres"}."
            return
        }

        if (inputMode == "Amount") {
            val result = viewModel.calculatePriceToQuantity(price, value, isLiquid = true)
            if (result.isSuccess) {
                val litres = result.getOrDefault(0.0)
                resultText = "%.6f Litres".format(litres)
                viewModel.saveHistory(
                    productName = fuelType,
                    unitPrice = price,
                    quantityText = "₹$value",
                    totalAmount = value,
                    mode = "Fuel Amount to Litres"
                )
            } else {
                errorMessage = result.exceptionOrNull()?.message ?: "Calculation error"
            }
        } else {
            val result = viewModel.calculateQuantityToPrice(price, value, unit = "L", isLiquid = true)
            if (result.isSuccess) {
                val cost = result.getOrDefault(0.0)
                resultText = "₹%.2f".format(cost)
                viewModel.saveHistory(
                    productName = fuelType,
                    unitPrice = price,
                    quantityText = "$value L",
                    totalAmount = cost,
                    mode = "Fuel Litres to Cost"
                )
            } else {
                errorMessage = result.exceptionOrNull()?.message ?: "Calculation error"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Petrol & Diesel Calculator") },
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
            // Fuel Type Selector
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        fuelType = "Petrol"
                        pricePerLitreText = "95.0"
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (fuelType == "Petrol") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = if (fuelType == "Petrol") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text("Petrol")
                }
                Button(
                    onClick = {
                        fuelType = "Diesel"
                        pricePerLitreText = "88.0"
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (fuelType == "Diesel") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = if (fuelType == "Diesel") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text("Diesel")
                }
            }

            OutlinedTextField(
                value = pricePerLitreText,
                onValueChange = { pricePerLitreText = it },
                label = { Text("Price per Litre (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Mode Selector
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { inputMode = "Amount" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (inputMode == "Amount") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text("Enter Amount (₹)")
                }
                OutlinedButton(
                    onClick = { inputMode = "Litres" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (inputMode == "Litres") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text("Enter Litres (L)")
                }
            }

            OutlinedTextField(
                value = inputValueText,
                onValueChange = { inputValueText = it },
                label = { Text(if (inputMode == "Amount") "Available Money (₹)" else "Required Litres (L)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Quick Amount Buttons
            if (inputMode == "Amount") {
                Text("Quick Amounts:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("50", "100", "200", "500").forEach { amt ->
                        OutlinedButton(
                            onClick = {
                                inputValueText = amt
                                calculate()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("₹$amt")
                        }
                    }
                }
            } else {
                Text("Quick Litres:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("1", "2", "5", "10").forEach { lit ->
                        OutlinedButton(
                            onClick = {
                                inputValueText = lit
                                calculate()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("${lit}L")
                        }
                    }
                }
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
                Text(text = errorMessage, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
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
                        Text(text = "RESULT ($fuelType)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = resultText,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}
