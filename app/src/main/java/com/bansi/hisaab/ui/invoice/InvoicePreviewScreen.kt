package com.bansi.hisaab.ui.invoice

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.bansi.hisaab.data.local.entity.CustomerEntity
import com.bansi.hisaab.data.local.entity.OrderEntity
import com.bansi.hisaab.ui.theme.HisaabTheme
import com.bansi.hisaab.ui.theme.app_bg_color
import com.bansi.hisaab.ui.theme.app_color
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoicePreviewScreen(
    customerId: Long,
    onBackClick: () -> Unit,
    viewModel: InvoicePreviewViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val customer = uiState.customer ?: CustomerEntity(
        id = customerId,
        name = "Customer",
        phone = "",
        notes = ""
    )

    var invoiceGraphicsLayer by remember { mutableStateOf<GraphicsLayer?>(null) }

    InvoicePreviewContent(
        isLoading = uiState.isLoading,
        customer = customer,
        orders = uiState.orders,
        totalOrderAmount = uiState.totalOrderAmount,
        totalAdvance = uiState.totalAdvance,
        balance = uiState.balance,
        onBackClick = onBackClick,
        onGraphicsLayerReady = { layer ->
            invoiceGraphicsLayer = layer
        },
        onShareWhatsApp = {
            coroutineScope.launch {
                shareInvoiceAsJpg(context, invoiceGraphicsLayer, customer, uiState.totalOrderAmount)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoicePreviewContent(
    isLoading: Boolean,
    customer: CustomerEntity,
    orders: List<OrderEntity>,
    totalOrderAmount: Double,
    totalAdvance: Double,
    balance: Double,
    onBackClick: () -> Unit,
    onGraphicsLayerReady: (GraphicsLayer) -> Unit = {},
    onShareWhatsApp: () -> Unit
) {
    val invoiceGraphicsLayer = rememberGraphicsLayer()

    LaunchedEffect(invoiceGraphicsLayer) {
        onGraphicsLayerReady(invoiceGraphicsLayer)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Invoice Preview", fontWeight = FontWeight.Bold, color = Color(0xFF1E293B)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF1E293B))
                    }
                },
                actions = {
                    IconButton(onClick = onShareWhatsApp) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = app_color)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = app_bg_color)
            )
        },
        containerColor = app_bg_color
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = app_color)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                item {
                    // Main Invoice Card Container (captured for JPG sharing)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawWithContent {
                                invoiceGraphicsLayer.record {
                                    this@drawWithContent.drawContent()
                                }
                                drawLayer(invoiceGraphicsLayer)
                            },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Top Decorative Green Header Banner
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(app_color)
                                    .padding(vertical = 1.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "◆     ◆     ◆     ◆     ◆     ◆     ◆",
                                    color = Color(0xFFD4AF37),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Billed To Section
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Default.LocationOn,
                                                contentDescription = null,
                                                tint = Color(0xFF64748B),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "BILLED TO",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF64748B),
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 1.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = customer.name,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A)
                                        )
                                        if (customer.phone.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    Icons.Default.Call,
                                                    contentDescription = null,
                                                    tint = app_color,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = customer.phone,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = app_color,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }

                                    // Profile Avatar
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFE2E8F0)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (!customer.imageUri.isNullOrBlank()) {
                                            AsyncImage(
                                                model = customer.imageUri,
                                                contentDescription = customer.name,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Icon(
                                                Icons.Default.Face,
                                                contentDescription = null,
                                                tint = Color(0xFF64748B),
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 0.5.dp)

                                // Item Manifest Header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "ITEM MANIFEST (${orders.size})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF64748B),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "AMOUNT",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF64748B),
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Items List
                                if (orders.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "No orders added yet for this customer.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                } else {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        orders.forEach { order ->
                                            val itemSubtotal = order.sellingPrice * order.quantity
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F6F2)),
                                                border = BorderStroke(0.5.dp, Color(0xFFEAE3DC))
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        // Product Thumbnail
                                                        Box(
                                                            modifier = Modifier
                                                                .size(44.dp)
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(Color(0xFFE2E8F0)),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            if (!order.photoUri.isNullOrBlank()) {
                                                                AsyncImage(
                                                                    model = order.photoUri,
                                                                    contentDescription = null,
                                                                    modifier = Modifier.fillMaxSize(),
                                                                    contentScale = ContentScale.Crop
                                                                )
                                                            } else {
                                                                Icon(
                                                                    Icons.Default.CheckCircle,
                                                                    contentDescription = null,
                                                                    tint = app_color,
                                                                    modifier = Modifier.size(24.dp)
                                                                )
                                                            }
                                                        }
                                                        Spacer(modifier = Modifier.width(10.dp))
                                                        Column(modifier = Modifier.weight(1f)) {
                                                            Text(
                                                                text = order.itemName,
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color(0xFF0F172A)
                                                            )
                                                            val subtitle = if (order.productLink.isNotBlank()) order.productLink else "Qty: ${order.quantity}"
                                                            Text(
                                                                text = subtitle,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = Color(0xFF64748B)
                                                            )
                                                        }
                                                    }

                                                    Text(
                                                        text = String.format(Locale.getDefault(), "₹%,.0f", itemSubtotal),
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = app_color
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Subtotal & Total Bill Summary Card
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F6F2)),
                                    border = BorderStroke(0.5.dp, Color(0xFFEAE3DC))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Items Subtotal (${orders.size} articles)",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color(0xFF334155)
                                            )
                                            Text(
                                                text = String.format(Locale.getDefault(), "₹%,.0f", totalOrderAmount),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF0F172A)
                                            )
                                        }

                                        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 0.5.dp)

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Total Bill Amount",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF0F172A)
                                            )
                                            Text(
                                                text = String.format(Locale.getDefault(), "₹%,.0f", totalOrderAmount),
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = app_color
                                            )
                                        }
                                    }
                                }

                                // Advance & Balance Due Card
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F6F2)),
                                    border = BorderStroke(0.5.dp, Color(0xFFEAE3DC))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("🟩", fontSize = 12.sp)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Prepaid Advance Deposited",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = Color(0xFF334155)
                                                )
                                            }
                                            Text(
                                                text = String.format(Locale.getDefault(), "₹%,.0f", totalAdvance),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF166534)
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Less Current Parcel Deductions",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color(0xFF334155)
                                            )
                                            Text(
                                                text = String.format(Locale.getDefault(), "-₹%,.0f", totalOrderAmount),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF991B1B)
                                            )
                                        }

                                        HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 0.5.dp)

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                val isDue = balance < 0
                                                val dueText = if (isDue) "REMAINING BALANCE DUE" else "REMAINING ADVANCE"
                                                Text(
                                                    text = dueText,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF64748B),
                                                    letterSpacing = 0.5.sp
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                val displayAmount = if (isDue) -balance else balance
                                                Text(
                                                    text = String.format(Locale.getDefault(), "₹%,.0f", displayAmount),
                                                    style = MaterialTheme.typography.headlineSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isDue) Color(0xFF9A3412) else Color(0xFF166534)
                                                )
                                            }

                                            // Orange Pill Badge
                                            Surface(
                                                shape = RoundedCornerShape(20.dp),
                                                color = if (balance < 0) Color(0xFFE69A32) else Color(0xFF2E7D32)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(if (balance < 0) "🕒" else "✅", fontSize = 12.sp)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = if (balance < 0) "Next batch advance needed" else "Fully Paid / Credited",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Perforated Bottom Footer line
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "○  ○  ○  ○  ○  ○  ○  ○  ○  ○  ○  ○  ○  ○  ○  ○",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 12.sp,
                                    letterSpacing = 2.sp
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))

                    // WhatsApp Share Button
                    Button(
                        onClick = onShareWhatsApp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF075E54))
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Share Directly to ${customer.name.substringBefore(" ")} on WhatsApp",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

private suspend fun shareInvoiceAsJpg(
    context: Context,
    graphicsLayer: GraphicsLayer?,
    customer: CustomerEntity,
    totalOrderAmount: Double
) {
    if (graphicsLayer == null) return
    try {
        val imageBitmap = graphicsLayer.toImageBitmap()
        val bitmap = imageBitmap.asAndroidBitmap()

        val file = File(context.cacheDir, "invoice_${customer.id}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
        }

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

        val caption = "Hi ${customer.name}, here is your Hisaab bill summary amounting to ₹${String.format(Locale.getDefault(), "%,.0f", totalOrderAmount)}. Thank you! 🙏"

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooserIntent = Intent.createChooser(intent, "Share Invoice JPG via").apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(chooserIntent)
    } catch (_: Exception) {
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFBF7)
@Composable
fun InvoicePreviewScreenPreview() {
    HisaabTheme {
        InvoicePreviewContent(
            isLoading = false,
            customer = CustomerEntity(
                id = 1,
                name = "Priya Sharma",
                phone = "+1 (408) 555-0192",
                notes = "VIP Reseller"
            ),
            orders = listOf(
                OrderEntity(id = 1, customerId = 1, itemName = "Banarasi Silk Saree", productLink = "Emerald Green • Qty: 1", sellingPrice = 3200.0, buyingPrice = 2500.0, quantity = 1),
                OrderEntity(id = 2, customerId = 1, itemName = "Kundan Choker Jewelry Set", productLink = "With matching earrings • Qty: 1", sellingPrice = 1850.0, buyingPrice = 1400.0, quantity = 1),
                OrderEntity(id = 3, customerId = 1, itemName = "Jaipuri Anarkali Kurti & Dupatta", productLink = "Indigo floral print • Qty: 1", sellingPrice = 2600.0, buyingPrice = 2000.0, quantity = 1),
                OrderEntity(id = 4, customerId = 1, itemName = "Brass Pooja Thali Set", productLink = "Carved Mor Pankh finish • Qty: 1", sellingPrice = 2400.0, buyingPrice = 1800.0, quantity = 1),
                OrderEntity(id = 5, customerId = 1, itemName = "Embroidered Chikankari Kurta", productLink = "Pastel Peach • Qty: 1", sellingPrice = 2800.0, buyingPrice = 2100.0, quantity = 1)
            ),
            totalOrderAmount = 12850.0,
            totalAdvance = 15000.0,
            balance = -2150.0,
            onBackClick = {},
            onShareWhatsApp = {}
        )
    }
}
