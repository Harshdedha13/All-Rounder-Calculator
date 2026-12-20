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

data class GroceryItemPreset(
    val name: String,
    val defaultPrice: Double,
    val unit: String, // "kg" or "L"
    val isLiquid: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroceryScreen(
    viewModel: CalculatorViewModel,
    onBack: () -> Unit
) {
    val presets = listOf(
        GroceryItemPreset("Sugar", 50.0, "kg", false),
        GroceryItemPreset("Rice", 60.0, "kg", false),
        GroceryItemPreset("Wheat", 35.0, "kg", false),
        GroceryItemPreset("Atta", 40.0, "kg", false),
        GroceryItemPreset("Moong Dal", 120.0, "kg", false),
        GroceryItemPreset("Masoor Dal", 100.0, "kg", false),
        GroceryItemPreset("Chana Dal", 90.0, "kg", false),
        GroceryItemPreset("Urad Dal", 130.0, "kg", false),
        GroceryItemPreset("Toor Dal", 140.0, "kg", false),
        GroceryItemPreset("Cooking Oil", 150.0, "L", true),
        GroceryItemPreset("Milk", 60.0, "L", true),
        GroceryItemPreset("Salt", 25.0, "kg", false)
    )

    var selectedPreset by remember { mutableStateOf(presets[0]) }
    var productName by remember { mutableStateOf(presets[0].name) }
    var pricePerUnitText by remember { mutableStateOf(presets[0].defaultPrice.toString()) }
    var isLiquid by remember { mutableStateOf(presets[0].isLiquid) }

    var calculationMode by remember { mutableStateOf("QuantityToPrice") } // "QuantityToPrice" or "PriceToQuantity"
    var quantityValueText by remember { mutableStateOf("250") } // e.g. 250 g or ml
    var selectedUnit by remember { mutableStateOf(if (selectedPreset.isLiquid) "ml" else "g") }

    var availableMoneyText by remember { mutableStateOf("100") }

    var resultText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("")}

    fun calculate() {
        errorMessage = ""
        val price = pricePerUnitText.toDoubleOrNull()
        if (price == null || price <= 0) {
            errorMessage = "Please enter a valid price."
            return
        }

        if (calculationMode == "QuantityToPrice") {
            val qty = quantityValueText.toDoubleOrNull()
            if (qty == null || qty <= 0) {
                errorMessage = "Please enter a valid quantity."
                return
            }
            val result = viewModel.calculateQuantityToPrice(price, qty, selectedUnit, isLiquid)
            if (result.isSuccess) {
                val total = result.getOrDefault(0.0)
                resultText = "Total Price: ₹%.2f".format(total)
                viewModel.saveHistory(
                    productName = productName,
                    unitPrice = price,
                    quantityText = "$qty $selectedUnit",
                    totalAmount = total,
                    mode = "Grocery Qty to Price"
                )
            } else {
                errorMessage = result.exceptionOrNull()?.message ?: "Calculation error"
            }
        } else {
            val money = availableMoneyText.toDoubleOrNull()
            if (money == null || money <= 0) {
                errorMessage = "Please enter available money."
                return
            }
            val result = viewModel.calculatePriceToQuantity(price, money, isLiquid)
            if (result.isSuccess) {
                val stdQty = result.getOrDefault(0.0) // in kg or L
                val displayQty = if (isLiquid) "${"%.3f".format(stdQty)} Litres (${"%.0f".format(stdQty * 1000)} ml)" else "${"%.3f".format(stdQty)} kg (${"%.0f".format(stdQty * 1000)} g)"
                resultText = "Quantity you can buy: $displayQty"
                viewModel.saveHistory(
                    productName = productName,
                    unitPrice = price,
                    quantityText = "₹$money",
                    totalAmount = money,
                    mode = "Grocery Price to Qty"
                )
            } else {
                errorMessage = result.exceptionOrNull()?.message ?: "Calculation error"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Grocery Calculator") },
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
            Text("Select Grocery Item:", fontWeight = FontWeight.Bold)

            // Preset Chips Grid / Row
            androidx.compose.foundation.lazy.LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(presets.size) { index ->
                    val preset = presets[index]
                    FilterChip(
                        selected = productName == preset.name,
                        onClick = {
                            selectedPreset = preset
                            productName = preset.name
                            pricePerUnitText = preset.defaultPrice.toString()
                            isLiquid = preset.isLiquid
                            selectedUnit = if (preset.isLiquid) "ml" else "g"
                        },
                        label = { Text(preset.name) }
                    )
                }
            }

            OutlinedTextField(
                value = productName,
                onValueChange = { productName = it },
                label = { Text("Product Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = pricePerUnitText,
                onValueChange = { pricePerUnitText = it },
                label = { Text("Price per ${if (isLiquid) "Litre" else "Kilogram"} (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Mode Selector
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { calculationMode = "QuantityToPrice" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (calculationMode == "QuantityToPrice") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text("Qty -> Price")
                }
                OutlinedButton(
                    onClick = { calculationMode = "PriceToQuantity" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (calculationMode == "PriceToQuantity") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Text("Money -> Qty")
                }
            }

            if (calculationMode == "QuantityToPrice") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quantityValueText,
                        onValueChange = { quantityValueText = it },
                        label = { Text("Quantity") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(2f),
                        singleLine = true
                    )
                    // Unit selector
                    val units = if (isLiquid) listOf("ml", "L") else listOf("mg", "g", "kg")
                    // Simple unit dropdown / toggle
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Unit", style = MaterialTheme.typography.labelSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            units.forEach { u ->
                                TextButton(
                                    onClick = { selectedUnit = u },
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = if (selectedUnit == u) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                ) {
                                    Text(u)
                                }
                            }
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = availableMoneyText,
                    onValueChange = { availableMoneyText = it },
                    label = { Text("Available Money (₹)") },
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
                        Text(text = "PRODUCT: ${productName.uppercase()}", style = MaterialTheme.typography.labelLarge)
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
