package mr.harsh10

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import mr.harsh10.ui.*
import mr.harsh10.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val viewModel: CalculatorViewModel = viewModel()

                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") {
                            HomeScreen(viewModel = viewModel, onNavigate = { route -> navController.navigate(route) })
                        }
                        composable("petrol_diesel") {
                            PetrolDieselScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable("grocery") {
                            GroceryScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable("weight") {
                            WeightCalculatorScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable("liquid") {
                            LiquidCalculatorScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable("custom_products") {
                            CustomProductsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                        composable("history") {
                            HistoryScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
