package com.example.c37.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.c37.model.ProductModel
import com.example.c37.repository.ProductRepoImpl
import com.example.c37.ui.theme.C37Theme // Assuming your theme is here
import com.example.c37.viewmodel.ProductViewModel

class AddProductActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            C37Theme {
                // The Activity hosts the Composable Screen
                Scaffold { padding ->
                    Box(modifier = Modifier.padding(padding)) {
                        // Pass a lambda that calls finish() to close the screen on success
                        AddProductScreen(onProductAdded = {
                            finish()
                        })
                    }
                }
            }
        }
    }
}

// =========================================================================
// 2. COMPOSABLE SCREEN (UI and Logic)
// =========================================================================
@Composable
fun AddProductScreen(onProductAdded: () -> Unit) {

    val context = LocalContext.current
    // Initialize the ViewModel
    val productViewModel = remember { ProductViewModel(ProductRepoImpl()) }

    // State variables for form inputs
    var name by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Add New Product",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        // --- Name Input ---
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Product Name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        // --- Price Input ---
        OutlinedTextField(
            value = priceText,
            onValueChange = { data ->
                priceText = data.filter { it.isDigit() || it == '.' }
            },
            label = { Text("Price (e.g., 99.99)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        // --- Description Input ---
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))

        // --- Category ID Input ---
        OutlinedTextField(
            value = categoryId,
            onValueChange = { categoryId = it },
            label = { Text("Category ID (e.g., 101)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(30.dp))

        // --- Add Product Button ---
        Button(
            onClick = {
                // Input Validation
                if (name.isBlank() || priceText.isBlank() || description.isBlank() || categoryId.isBlank()) {
                    Toast.makeText(context, "Please fill all fields.", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val price = priceText.toDoubleOrNull()
                if (price == null) {
                    Toast.makeText(context, "Invalid price value.", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                isLoading = true

                // 1. Create the ProductModel
                val newProduct = ProductModel(
                    name = name,
                    price = price,
                    description = description,
                    categoryId = categoryId
                )

                // 2. Call the ViewModel function to add the product
                productViewModel.addProduct(newProduct) { success, message ->
                    isLoading = false
                    if (success) {
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                        onProductAdded() // Success: calls finish() on the hosting activity
                    } else {
                        Toast.makeText(context, "Failed to add product: $message", Toast.LENGTH_LONG).show()
                    }
                }
            },
            enabled = !isLoading, // Disable button while loading
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Add Product to Database")
            }
        }
    }
}