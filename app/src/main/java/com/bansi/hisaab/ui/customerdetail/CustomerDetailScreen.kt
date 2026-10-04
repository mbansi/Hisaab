package com.bansi.hisaab.ui.customerdetail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.bansi.hisaab.data.local.entity.AdvanceEntity
import com.bansi.hisaab.data.local.entity.CustomerEntity
import com.bansi.hisaab.data.local.entity.HistoryEntity
import com.bansi.hisaab.data.local.entity.OrderEntity
import com.bansi.hisaab.ui.theme.HisaabTheme
import com.bansi.hisaab.ui.theme.ProfitGreen
import com.bansi.hisaab.ui.theme.app_bg_color
import com.bansi.hisaab.ui.theme.app_color
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDetailScreen(
    customerId: Long,
    onBackClick: () -> Unit,
    onAddOrderClick: (Long) -> Unit,
    onPreviewInvoiceClick: (Long) -> Unit,
    viewModel: CustomerDetailViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddAdvanceSheet by remember { mutableStateOf(false) }
    var advanceAmount by remember { mutableStateOf("") }
    var advanceNotes by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    CustomerDetailScreen(
        customerId = customerId,
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBackClick = onBackClick,
        onAddOrderClick = onAddOrderClick,
        onAddAdvanceClick = { showAddAdvanceSheet = true },
        onPreviewInvoiceClick = onPreviewInvoiceClick,
        onDeleteOrder = { viewModel.deleteOrder(it) },
        onDeleteAdvance = { viewModel.deleteAdvance(it) },
        onShareBillClick = {
            viewModel.clearBillAndSaveHistory()
        }
    )

    if (showAddAdvanceSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAddAdvanceSheet = false },
            sheetState = sheetState,
            containerColor = app_bg_color
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Add Advance Payment",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                OutlinedTextField(
                    value = advanceAmount,
                    onValueChange = { advanceAmount = it },
                    label = { Text("Advance Amount (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = app_color,
                        unfocusedBorderColor = Color(0xFFE0E0E0)
                    )
                )

                OutlinedTextField(
                    value = advanceNotes,
                    onValueChange = { advanceNotes = it },
                    label = { Text("Notes / Payment Source (e.g. GPay)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = app_color,
                        unfocusedBorderColor = Color(0xFFE0E0E0)
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        viewModel.addAdvance(advanceAmount, advanceNotes) {
                            advanceAmount = ""
                            advanceNotes = ""
                            showAddAdvanceSheet = false
                        }
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = app_color),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Save Advance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDetailScreen(
    customerId: Long,
    uiState: CustomerDetailUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onBackClick: () -> Unit,
    onAddOrderClick: (Long) -> Unit,
    onAddAdvanceClick: (Long) -> Unit,
    onPreviewInvoiceClick: (Long) -> Unit = {},
    onDeleteOrder: (OrderEntity) -> Unit = {},
    onDeleteAdvance: (AdvanceEntity) -> Unit = {},
    onShareBillClick: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Orders, 1 = Advances
    var searchQuery by remember { mutableStateOf("") }

    val customerName = uiState.customer?.name ?: "Customer"
    val initials = customerName
        .split(" ")
        .mapNotNull { it.firstOrNull()?.toString() }
        .take(2)
        .joinToString("")
        .uppercase()


    val avatarColors = listOf(
        Color(0xFFB2DFDB),
        Color(0xFFFFCCBC),
        Color(0xFFD1C4E9),
        Color(0xFFFFE0B2),
        Color(0xFFC8E6C9)
    )
    val avatarColor =
        avatarColors.getOrElse((customerId % avatarColors.size).toInt()) { Color(0xFFB2DFDB) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.Black
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { onPreviewInvoiceClick(customerId) }) {
                            Icon(
                                Icons.Default.Share,
                                contentDescription = "Preview Invoice",
                                tint = app_color
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = app_bg_color
                    )
                )
            },
            containerColor = app_bg_color
        ) { paddingValues ->
            if (uiState.isLoading) {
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
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Customer Profile Header Row
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(avatarColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!uiState.customer?.imageUri.isNullOrBlank()) {
                                        AsyncImage(
                                            model = uiState.customer?.imageUri,
                                            contentDescription = "Customer photo",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Text(
                                            text = initials.ifEmpty { "CS" },
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF333333),
                                            fontSize = 18.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = customerName,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(ProfitGreen)
                                        )
                                    }
                                    if (!uiState.customer?.phone.isNullOrBlank()) {
                                        Text(
                                            text = uiState.customer?.phone ?: "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }

                            // Phone Call Button
                            IconButton(
                                onClick = {
                                    val phone = uiState.customer?.phone
                                    if (!phone.isNullOrBlank()) {
                                        val intent =
                                            Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                                        context.startActivity(intent)
                                    }
                                },
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE8F5E9))
                            ) {
                                Icon(
                                    Icons.Default.Phone,
                                    contentDescription = "Call",
                                    tint = ProfitGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Teal Summary Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = app_color),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // Advance Balance
                                Column {
                                    val balanceVal = uiState.balance
                                    val balanceText = if (balanceVal >= 0) "₹${
                                        String.format(
                                            "%,.0f",
                                            balanceVal
                                        )
                                    }" else "-₹${String.format("%,.0f", -balanceVal)}"
                                    Text(
                                        text = balanceText,
                                        style = MaterialTheme.typography.headlineLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Advance Balance",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF80CBC4)
                                    )
                                }

                                // Inner Box
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = Color(
                                            0xFF147D7C
                                        )
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = "Total Orders",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF80CBC4)
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "₹${
                                                    String.format(
                                                        "%,.0f",
                                                        uiState.totalOrderAmount
                                                    )
                                                }",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "${uiState.orders.size} items billed",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFB2DFDB)
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "Net Profit",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF80CBC4)
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "+₹${
                                                    String.format(
                                                        "%,.0f",
                                                        uiState.totalProfit
                                                    )
                                                }",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFA5D6A7)
                                            )
                                            val margin =
                                                if (uiState.totalOrderAmount > 0) (uiState.totalProfit / uiState.totalOrderAmount) * 100 else 0.0
                                            Text(
                                                text = "${String.format("%.1f", margin)}% margin",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFB2DFDB)
                                            )
                                        }
                                    }
                                }

                                // Total Advance Received
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Total Advance Received:",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFB2DFDB)
                                    )
                                    Text(
                                        text = "₹${String.format("%,.0f", uiState.totalAdvance)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Action Buttons Row (Order, Advance, Clear Bill)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally)
                        ) {
                            Button(
                                onClick = { onAddOrderClick(customerId) },
                                modifier = Modifier
                                    .height(46.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = app_color)
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Order", fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { onAddAdvanceClick(customerId) },
                                modifier = Modifier
                                    .height(46.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(
                                        0xFF9E4700
                                    )
                                )
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Advance", fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = onShareBillClick,
                                modifier = Modifier
                                    .height(46.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(
                                        0xFF147D7C
                                    )
                                )
                            ) {
                                Text("Clear Bill", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Tab Row (Orders / Advances Deposited)
                    item {
                        TabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = Color.Transparent,
                            contentColor = app_color
                        ) {
                            Tab(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                text = { Text("Orders", fontWeight = FontWeight.Bold) }
                            )
                            Tab(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                text = { Text("Advances", fontWeight = FontWeight.Bold) }
                            )
                            Tab(
                                selected = selectedTab == 2,
                                onClick = { selectedTab = 2 },
                                text = { Text("History", fontWeight = FontWeight.Bold) }
                            )
                        }
                    }

                    // Search header if Orders tab
                    if (selectedTab == 0) {
                        item {
                            Text(
                                text = "ITEM COST",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray,
                                letterSpacing = 1.sp
                            )
                        }

                        item {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Search items...", color = Color.Gray) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = null,
                                        tint = Color.Gray
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(24.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = app_color,
                                    unfocusedBorderColor = Color(0xFFE0E0E0),
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White
                                )
                            )
                        }
                    }

                    // List content based on tab
                    when (selectedTab) {
                        0 -> {
                            val filteredOrders =
                                if (searchQuery.isBlank()) uiState.orders else uiState.orders.filter {
                                    it.itemName.contains(
                                        searchQuery,
                                        ignoreCase = true
                                    ) || it.productLink.contains(searchQuery, ignoreCase = true)
                                }

                            if (filteredOrders.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "No orders found. Tap 'Order' to add one.",
                                            color = Color.Gray
                                        )
                                    }
                                }
                            } else {
                                items(filteredOrders, key = { "order_${it.id}" }) { order ->
                                    OrderItemSaheliCard(
                                        order = order,
                                        onDelete = { onDeleteOrder(order) }
                                    )
                                }
                            }
                        }

                        1 -> {
                            if (uiState.advances.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "No advances recorded yet. Tap 'Advance' to add.",
                                            color = Color.Gray
                                        )
                                    }
                                }
                            } else {
                                items(uiState.advances, key = { "advance_${it.id}" }) { advance ->
                                    AdvanceItemSaheliCard(
                                        advance = advance,
                                        onDelete = { onDeleteAdvance(advance) }
                                    )
                                }
                            }
                        }

                        2 -> {
                            if (uiState.history.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("No history records found.", color = Color.Gray)
                                    }
                                }
                            } else {
                                items(uiState.history, key = { it.id }) { history ->
                                    HistoryItemCard(history = history)
                                }
                            }
                        }
                    }



                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .zIndex(1f)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = Color(0xFF323232),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CustomerDetailScreenPreview() {
    HisaabTheme {
        CustomerDetailScreen(
            customerId = 1L,
            uiState = CustomerDetailUiState(
                customer = CustomerEntity(
                    id = 1L,
                    name = "Ananya Patel",
                    phone = "9876543210",
                    notes = "VIP Reseller"
                ),
                orders = listOf(
                    OrderEntity(
                        id = 1L,
                        customerId = 1L,
                        itemName = "Designer Kurti",
                        sellingPrice = 1200.0,
                        buyingPrice = 900.0,
                        quantity = 2
                    )
                ),
                advances = listOf(
                    AdvanceEntity(
                        id = 1L,
                        customerId = 1L,
                        amount = 3000.0,
                        notes = "Advance deposit"
                    )
                ),
                totalOrderAmount = 2400.0,
                totalProfit = 600.0,
                totalAdvance = 3000.0,
                balance = 600.0,
                isLoading = false
            ),
            onBackClick = {},
            onAddOrderClick = {},
            onAddAdvanceClick = {},
            onPreviewInvoiceClick = {}
        )
    }
}

// AdvanceItemSaheliCard
@Composable
fun AdvanceItemSaheliCard(
    advance: AdvanceEntity,
    onDelete: () -> Unit
) {
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(0.5.dp, Color(0xFFE0E0E0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Advance Deposited: ₹${String.format("%,.0f", advance.amount)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ProfitGreen
                )
                if (advance.notes.isNotBlank()) {
                    Text(
                        text = advance.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.DarkGray
                    )
                }
                Text(
                    text = sdf.format(Date(advance.timestamp)),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.LightGray)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AdvanceItemSaheliCardPreview() {
    HisaabTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            AdvanceItemSaheliCard(
                advance = AdvanceEntity(
                    id = 1L,
                    customerId = 1L,
                    amount = 1500.0,
                    notes = "GPay deposit",
                    timestamp = System.currentTimeMillis()
                ),
                onDelete = {}
            )
        }
    }
}

// OrderItemSaheliCard
@Composable
fun OrderItemSaheliCard(
    order: OrderEntity,
    onDelete: () -> Unit
) {
    val profit = (order.sellingPrice - order.buyingPrice) * order.quantity
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(0.5.dp, Color(0xFFE0E0E0))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF0F4C3)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👗", fontSize = 22.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = order.itemName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = "${sdf.format(Date(order.timestamp))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.LightGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Inner cream box for Sell Price, Buying Cost, Reseller Profit
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F6F0))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Sell Price",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                        Text(
                            "₹${String.format("%,.0f", order.sellingPrice * order.quantity)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column {
                        Text(
                            "Buying Cost",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            "₹${String.format("%,.0f", order.buyingPrice * order.quantity)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "Reseller Profit",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFE8F5E9)
                        ) {
                            Text(
                                text = "+₹${String.format("%,.0f", profit)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = ProfitGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OrderItemSaheliCardPreview() {
    HisaabTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            OrderItemSaheliCard(
                order = OrderEntity(
                    id = 1L,
                    customerId = 1L,
                    itemName = "Cotton Kurti",
                    sellingPrice = 1200.0,
                    buyingPrice = 800.0,
                    quantity = 1,
                    timestamp = System.currentTimeMillis()
                ),
                onDelete = {}
            )
        }
    }
}


// HistoryItemCard
@Composable
fun HistoryItemCard(
    history: HistoryEntity
) {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sdf.format(Date(history.timestamp)),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE8F5E9)
                ) {
                    Text(
                        text = "Cleared Bill",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        color = ProfitGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = history.orderSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.DarkGray
            )

            HorizontalDivider(color = Color(0xFFF0F0F0))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Total Orders Price",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                    Text(
                        "₹${String.format("%,.0f", history.totalOrderAmount)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "Net Profit",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                    Text(
                        "+₹${String.format("%,.0f", history.totalProfit)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ProfitGreen
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HistoryItemCardPreview() {
    HisaabTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            HistoryItemCard(
                history = HistoryEntity(
                    id = 1L,
                    customerId = 1L,
                    orderSummary = "2x Designer Kurti, 1x Silk Saree",
                    totalOrderAmount = 4500.0,
                    totalProfit = 1200.0,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }
}