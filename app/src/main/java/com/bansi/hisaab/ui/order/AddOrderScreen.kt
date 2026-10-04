package com.bansi.hisaab.ui.order

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bansi.hisaab.ui.theme.HisaabTheme
import com.bansi.hisaab.ui.theme.ProfitGreen
import com.bansi.hisaab.ui.theme.app_bg_color
import com.bansi.hisaab.ui.theme.app_color
import java.io.File

private fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val file = File(context.filesDir, "order_${System.currentTimeMillis()}.jpg")
        file.outputStream().use { outputStream ->
            inputStream.copyTo(outputStream)
        }
        file.absolutePath
    } catch (_: Exception) {
        null
    }
}

private fun saveBitmapToInternalStorage(context: Context, bitmap: Bitmap): String? {
    return try {
        val file = File(context.filesDir, "order_${System.currentTimeMillis()}.jpg")
        file.outputStream().use { outputStream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
        }
        file.absolutePath
    } catch (_: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrderScreen(
    onBackClick: () -> Unit,
    viewModel: AddOrderViewModel
) {
    val itemName by viewModel.itemName.collectAsState()
    val productLink by viewModel.productLink.collectAsState()
    val sellingPrice by viewModel.sellingPrice.collectAsState()
    val buyingPrice by viewModel.buyingPrice.collectAsState()
    val shippingCost by viewModel.shippingCost.collectAsState()
    val selectedPlatform by viewModel.selectedPlatform.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val productPhotoUri by viewModel.productPhotoUri.collectAsState()
    val context = LocalContext.current

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val savedPath = saveImageToInternalStorage(context, it)
            if (savedPath != null) {
                viewModel.productPhotoUri.value = savedPath
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let {
            val savedPath = saveBitmapToInternalStorage(context, it)
            if (savedPath != null) {
                viewModel.productPhotoUri.value = savedPath
            }
        }
    }

    AddOrderScreen(
        itemName = itemName,
        onItemNameChange = { viewModel.itemName.value = it },
        productLink = productLink,
        onProductLinkChange = { viewModel.productLink.value = it },
        sellingPrice = sellingPrice,
        onSellingPriceChange = { viewModel.sellingPrice.value = it },
        buyingPrice = buyingPrice,
        onBuyingPriceChange = { viewModel.buyingPrice.value = it },
        shippingCost = shippingCost,
        onShippingCostChange = { viewModel.shippingCost.value = it },
        selectedPlatform = selectedPlatform,
        onPlatformSelected = { viewModel.selectedPlatform.value = it },
        errorMessage = errorMessage,
        productPhotoUri = productPhotoUri,
        onGalleryClick = { galleryLauncher.launch("image/*") },
        onCameraClick = { cameraLauncher.launch(null) },
        onRemovePhoto = { viewModel.productPhotoUri.value = null },
        onBackClick = onBackClick,
        onSaveClick = {
            viewModel.saveOrder {
                onBackClick()
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrderScreen(
    itemName: String,
    onItemNameChange: (String) -> Unit,
    productLink: String,
    onProductLinkChange: (String) -> Unit,
    sellingPrice: String,
    onSellingPriceChange: (String) -> Unit,
    buyingPrice: String,
    onBuyingPriceChange: (String) -> Unit,
    shippingCost: String,
    onShippingCostChange: (String) -> Unit,
    selectedPlatform: String,
    onPlatformSelected: (String) -> Unit,
    errorMessage: String?,
    productPhotoUri: String?,
    onGalleryClick: () -> Unit,
    onCameraClick: () -> Unit,
    onRemovePhoto: () -> Unit,
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    val sell = sellingPrice.toDoubleOrNull() ?: 0.0
    val buy = buyingPrice.toDoubleOrNull() ?: 0.0
    val shipping = shippingCost.toDoubleOrNull() ?: 0.0
    val netProfit = sell - buy - shipping
    val margin = if (sell > 0) (netProfit / sell) * 100 else 0.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Order Entry", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                },
                actions = {
                    Button(
                        onClick = onSaveClick,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = app_color),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = app_bg_color)
            )
        },
        containerColor = app_bg_color
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    start = 16.dp,
                    end = 16.dp
                )
                .imePadding()
                .padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (errorMessage != null) {
                item {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Product Name / Item *
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(0.5.dp, Color(0xFFE0E0E0))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Product Name",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        OutlinedTextField(
                            value = itemName,
                            onValueChange = onItemNameChange,
                            placeholder = { Text("Embroidered Georgette Chikankari Kur...", color = Color.Gray) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = app_bg_color,
                                unfocusedContainerColor = app_bg_color,
                                focusedBorderColor = app_color,
                                unfocusedBorderColor = Color(0xFFE0E0E0)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Product Photo Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(0.5.dp, Color(0xFFE0E0E0))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Product Photo",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFFFF0E6)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!productPhotoUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = productPhotoUri,
                                        contentDescription = "Product photo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Text("👚", fontSize = 36.sp)
                                }
                            }

                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = onGalleryClick,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = app_color),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.height(36.dp)
                                    ) {
                                        Text("Gallery", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                    }

                                    Button(
                                        onClick = onCameraClick,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = app_color),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.height(36.dp)
                                    ) {
                                        Text("Camera", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }

                                if (!productPhotoUri.isNullOrBlank()) {
                                    TextButton(
                                        onClick = onRemovePhoto,
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text("Remove Photo", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Product URL
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(0.5.dp, Color(0xFFE0E0E0))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Product Link",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )

                        OutlinedTextField(
                            value = productLink,
                            onValueChange = onProductLinkChange,
                            placeholder = { Text("https://meesho.com/s/p/4v91lk...", color = Color.Gray) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = app_bg_color,
                                unfocusedContainerColor = app_bg_color,
                                focusedBorderColor = app_color,
                                unfocusedBorderColor = Color(0xFFE0E0E0)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Financial Ledger
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(0.5.dp, Color(0xFFE0E0E0))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Financial Ledger",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFE8F5E9)
                            ) {
                                Text(
                                    text = "Live Calc",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    color = ProfitGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Selling Price to Customer Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F6F0))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Selling Price to Customer", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("₹", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = app_color)
                                    OutlinedTextField(
                                        value = sellingPrice,
                                        onValueChange = onSellingPriceChange,
                                        placeholder = { Text("0", color = Color.Gray) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = Color.White,
                                            unfocusedContainerColor = Color.White,
                                            focusedBorderColor = app_color,
                                            unfocusedBorderColor = Color(0xFFE0E0E0)
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                // Quick add chips
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val increments = listOf(50, 100, 250, 500)
                                    increments.forEach { inc ->
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(32.dp)
                                                .clickable {
                                                    val current = sellingPrice.toDoubleOrNull() ?: 0.0
                                                    onSellingPriceChange((current + inc).toString())
                                                },
                                            shape = RoundedCornerShape(16.dp),
                                            color = Color(0xFFFFE0B2).copy(alpha = 0.5f),
                                            border = BorderStroke(1.dp, Color(0xFFFFCC80))
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "+₹$inc",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFE65100)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Buying / Cost & Shipping & Pkg side by side
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F6F0))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("Buying / Cost", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    OutlinedTextField(
                                        value = buyingPrice,
                                        onValueChange = onBuyingPriceChange,
                                        placeholder = { Text("₹ 0", color = Color.Gray) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(8.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = Color.White,
                                            unfocusedContainerColor = Color.White,
                                            focusedBorderColor = app_color,
                                            unfocusedBorderColor = Color(0xFFE0E0E0)
                                        )
                                    )
                                }
                            }

                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F6F0))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("Shipping & Pkg", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    OutlinedTextField(
                                        value = shippingCost,
                                        onValueChange = onShippingCostChange,
                                        placeholder = { Text("₹ 0", color = Color.Gray) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(8.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = Color.White,
                                            unfocusedContainerColor = Color.White,
                                            focusedBorderColor = app_color,
                                            unfocusedBorderColor = Color(0xFFE0E0E0)
                                        )
                                    )
                                }
                            }
                        }

                        // Net Profit Summary Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F6F0))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "📦 Your Net Profit",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ProfitGreen
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Calculation: ₹${String.format("%,.0f", sell)} - ₹${String.format("%,.0f", buy)} - ₹${String.format("%,.0f", shipping)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.Gray
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "+₹${String.format("%,.0f", netProfit)}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = ProfitGreen
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = ProfitGreen
                                    ) {
                                        Text(
                                            text = "${String.format("%.1f", margin)}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom spacer so content can scroll above keyboard
            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddOrderScreenPreview() {
    HisaabTheme {
        AddOrderScreen(
            itemName = "Embroidered Chikankari Kurti",
            onItemNameChange = {},
            productLink = "https://meesho.com/s/p/4v91lk",
            onProductLinkChange = {},
            sellingPrice = "1200",
            onSellingPriceChange = {},
            buyingPrice = "800",
            onBuyingPriceChange = {},
            shippingCost = "100",
            onShippingCostChange = {},
            selectedPlatform = "Meesho",
            onPlatformSelected = {},
            errorMessage = null,
            productPhotoUri = null,
            onGalleryClick = {},
            onCameraClick = {},
            onRemovePhoto = {},
            onBackClick = {},
            onSaveClick = {}
        )
    }
}
