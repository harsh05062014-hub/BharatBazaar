package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CourierPartner
import com.example.data.model.IndiaValidators
import com.example.data.model.MarketplaceOrder
import com.example.data.model.PickupStatus
import com.example.data.model.SellerStore
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EmptyMarketplaceState
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.components.statusToneFor
import com.example.ui.components.storeThemeBrush
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.SaffronAccent
import com.example.ui.viewmodel.MarketplaceViewModel
import com.example.ui.viewmodel.UiState

@Composable
fun OrdersAndStoresScreen(
    viewModel: MarketplaceViewModel,
    selectedStoreToInspect: SellerStore?,
    onSelectStore: (SellerStore?) -> Unit,
    onJumpToShop: () -> Unit
) {
    if (selectedStoreToInspect != null) {
        BackHandler { onSelectStore(null) }
        SellerMiniStorefrontViewer(
            store = selectedStoreToInspect,
            viewModel = viewModel,
            onBack = { onSelectStore(null) },
            onBuyProduct = onJumpToShop
        )
        return
    }

    var activeSegment by remember { mutableStateOf(0) } // 0 = My Orders, 1 = Mini-Stores, 2 = India Profile & Complaints
    val ordersState by viewModel.customerOrders.collectAsStateWithLifecycle()
    val storesState by viewModel.publishedStores.collectAsStateWithLifecycle()
    val profileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val complaintsState by viewModel.customerComplaints.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("My Orders", "Seller Stores", "Profile & Help").forEachIndexed { idx, label ->
                FilterChip(
                    selected = activeSegment == idx,
                    onClick = { activeSegment = idx },
                    label = { Text(label) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        when (activeSegment) {
            0 -> {
                val orders = (ordersState as? UiState.Success)?.data.orEmpty()
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        EditorialSectionHeader(
                            title = "Your Orders & Live Tracking",
                            subtitle = "Track AWB, courier pickup status, cancel or request returns"
                        )
                    }
                    if (orders.isEmpty()) {
                        item {
                            EmptyMarketplaceState(
                                icon = Icons.Default.ReceiptLong,
                                title = "No orders placed yet",
                                subtitle = "Browse Indian sellers in the Shop tab and pay via UPI or Cash on Delivery."
                            )
                        }
                    } else {
                        items(orders, key = { it.id }) { order ->
                            CustomerOrderCard(
                                order = order,
                                onOpenTracking = {
                                    if (order.trackingUrl.isNotBlank()) {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(order.trackingUrl)))
                                        }
                                    }
                                },
                                onCancelOrder = { viewModel.cancelOrderByCustomer(order) },
                                onRequestReturn = { viewModel.requestReturnByCustomer(order) }
                            )
                        }
                    }
                }
            }
            1 -> {
                val stores = (storesState as? UiState.Success)?.data.orEmpty()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        EditorialSectionHeader(
                            title = "Indian Seller Mini-Stores",
                            subtitle = "Dedicated mobile storefronts hosted inside BharatBazaar"
                        )
                    }
                    if (stores.isEmpty()) {
                        item {
                            EmptyMarketplaceState(
                                icon = Icons.Default.Storefront,
                                title = "No published mini-stores yet",
                                subtitle = "Sellers can launch their branded store in Seller Hub → Create Your Own Store."
                            )
                        }
                    } else {
                        items(stores, key = { it.id }) { store ->
                            Card(
                                onClick = { onSelectStore(store) },
                                shape = MaterialTheme.shapes.large,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(92.dp)
                                            .background(storeThemeBrush(store.themePreset))
                                            .padding(14.dp)
                                    ) {
                                        Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                            Text(store.storeName, style = MaterialTheme.typography.titleLarge, color = Color.White)
                                            Text(store.shareableUrl, style = MaterialTheme.typography.labelSmall, color = MarigoldGold)
                                        }
                                    }
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(store.description.ifBlank { "Verified Indian Multi-Vendor Store" }, style = MaterialTheme.typography.bodySmall)
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("${store.city.ifBlank { "India" }}, ${store.state.ifBlank { "IN" }} • +91 ${store.contactPhone}", style = MaterialTheme.typography.labelSmall)
                                            OutlinedButton(onClick = { onSelectStore(store) }) {
                                                Text("Open Store")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                val profile = (profileState as? UiState.Success)?.data
                val complaints = (complaintsState as? UiState.Success)?.data.orEmpty()
                CustomerProfileAndSupportTab(
                    initialName = profile?.fullName ?: viewModel.currentUserDisplayName,
                    initialMobile = profile?.mobileNumber ?: "",
                    initialPin = profile?.pinCode ?: "110001",
                    initialAddress = profile?.addressLine ?: "",
                    initiallyVerified = profile?.mobileVerified ?: false,
                    complaints = complaints,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun CustomerOrderCard(
    order: MarketplaceOrder,
    onOpenTracking: () -> Unit,
    onCancelOrder: () -> Unit,
    onRequestReturn: () -> Unit
) {
    val courierName = CourierPartner.fromCode(order.courierPartner)?.displayName ?: order.courierPartner
    val pickupLabel = PickupStatus.fromCode(order.pickupStatus).label
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(order.orderNumber, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(order.orderStatus, statusToneFor(order.orderStatus))
                    StatusPill(order.paymentStatus, statusToneFor(order.paymentStatus))
                }
            }
            Text("${order.productTitle} × ${order.quantity}", style = MaterialTheme.typography.titleMedium)
            Text(
                "Total: ${IndiaValidators.formatInr(order.totalAmountInr)} (${order.paymentMethod}) • Seller: ${order.sellerName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HorizontalDivider()
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.LocalShipping, contentDescription = null, tint = SaffronAccent, modifier = Modifier.size(18.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Courier: $courierName • Pickup: $pickupLabel", style = MaterialTheme.typography.labelMedium)
                    Text(
                        if (order.awbNumber.isNotBlank()) "AWB: ${order.awbNumber} • Scheduled: ${order.pickupDate.ifBlank { "Pending" }}"
                        else "Awaiting seller confirmation & AWB booking",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (order.trackingUrl.isNotBlank()) {
                    OutlinedButton(onClick = onOpenTracking) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Track Parcel")
                    }
                }
                if (order.orderStatus in listOf("PLACED", "CONFIRMED", "PACKED")) {
                    OutlinedButton(
                        onClick = onCancelOrder,
                        modifier = Modifier.testTag("cancel_order_${order.orderNumber}")
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Cancel Order", color = CrimsonAlert)
                    }
                }
                if (order.orderStatus == "DELIVERED") {
                    OutlinedButton(onClick = onRequestReturn) {
                        Text("Request Return")
                    }
                }
            }
        }
    }
}

@Composable
fun SellerMiniStorefrontViewer(
    store: SellerStore,
    viewModel: MarketplaceViewModel,
    onBack: () -> Unit,
    onBuyProduct: () -> Unit
) {
    val context = LocalContext.current
    val productsState by viewModel.approvedProducts.collectAsStateWithLifecycle()
    val storeProducts = (productsState as? UiState.Success)?.data.orEmpty().filter { it.sellerId == store.sellerId }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All") + storeProducts.map { it.category }.distinct()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text("Seller Mini-Store", style = MaterialTheme.typography.titleMedium)
                }
                OutlinedButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Shop ${store.storeName} on BharatBazaar India: ${store.shareableUrl}")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Store Link"))
                    }
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share URL")
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .clip(MaterialTheme.shapes.extraLarge)
            ) {
                if (store.bannerUri.isNotBlank()) {
                    AsyncImage(
                        model = store.bannerUri,
                        contentDescription = store.storeName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_seller_store_banner_1796787707424),
                        contentDescription = store.storeName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, RoyalIndigo.copy(alpha = 0.9f))))
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    StatusPill(store.shareableUrl, StatusTone.GOLD)
                    Spacer(Modifier.height(6.dp))
                    Text(store.storeName, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    if (store.tagline.isNotBlank()) {
                        Text(store.tagline, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                    }
                }
            }
        }

        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(store.description.ifBlank { "Official branded Indian store on BharatBazaar." }, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Contact: +91 ${store.contactPhone} • ${store.contactEmail} • ${store.city}, ${store.state}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (categories.size > 1) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.take(4).forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }
        }

        val visibleProducts = storeProducts.filter { selectedCategory == "All" || it.category == selectedCategory }
        if (visibleProducts.isEmpty()) {
            item {
                EmptyMarketplaceState(
                    icon = Icons.Default.Storefront,
                    title = "No approved products in this store yet",
                    subtitle = "Products appear here once uploaded by the seller and approved by the Owner."
                )
            }
        } else {
            items(visibleProducts, key = { it.id }) { prod ->
                MarketplaceProductCard(product = prod, onBuyClick = onBuyProduct)
            }
        }
    }
}

@Composable
private fun CustomerProfileAndSupportTab(
    initialName: String,
    initialMobile: String,
    initialPin: String,
    initialAddress: String,
    initiallyVerified: Boolean,
    complaints: List<com.example.data.model.Complaint>,
    viewModel: MarketplaceViewModel
) {
    var fullName by remember(initialName) { mutableStateOf(initialName) }
    var mobile by remember(initialMobile) { mutableStateOf(initialMobile) }
    var pin by remember(initialPin) { mutableStateOf(initialPin) }
    var address by remember(initialAddress) { mutableStateOf(initialAddress) }
    var generatedOtp by remember { mutableStateOf<String?>(null) }
    var enteredOtp by remember { mutableStateOf("") }
    var mobileVerified by remember(initiallyVerified) { mutableStateOf(initiallyVerified) }

    var compOrder by remember { mutableStateOf("") }
    var compSubject by remember { mutableStateOf("") }
    var compDetails by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialSectionHeader(
                title = "India Delivery Profile & OTP",
                subtitle = "Indian mobile verification & 6-digit PIN delivery address"
            )
        }
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = SaffronAccent)
                        Text(viewModel.currentUserEmail, style = MaterialTheme.typography.titleSmall)
                        if (mobileVerified) {
                            StatusPill("OTP VERIFIED", StatusTone.SUCCESS)
                        }
                    }
                    OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = mobile,
                            onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) { mobile = it; mobileVerified = false } },
                            label = { Text("India Mobile (+91)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                if (IndiaValidators.isValidIndianMobile(mobile)) {
                                    val otp = (100000..999999).random().toString()
                                    generatedOtp = otp
                                    viewModel.postMessage("Indian Mobile Verification OTP: $otp (Sandbox SMS)")
                                } else {
                                    viewModel.postMessage("Enter a valid 10-digit Indian mobile number.")
                                }
                            }
                        ) {
                            Text("Send OTP")
                        }
                    }
                    if (generatedOtp != null && !mobileVerified) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = enteredOtp,
                                onValueChange = { if (it.length <= 6) enteredOtp = it },
                                label = { Text("Enter 6-Digit OTP") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = {
                                if (enteredOtp == generatedOtp) {
                                    mobileVerified = true
                                    viewModel.postMessage("Indian mobile +91 $mobile verified!")
                                } else {
                                    viewModel.postMessage("Incorrect OTP. Please retry.")
                                }
                            }) { Text("Verify") }
                        }
                    }
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) pin = it },
                        label = { Text("6-Digit Indian PIN Code") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address Line") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = { viewModel.updateCustomerProfile(fullName, mobile, pin, address, mobileVerified) },
                        modifier = Modifier.fillMaxWidth().testTag("save_india_profile_button")
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Indian Profile")
                    }
                }
            }
        }

        item {
            EditorialSectionHeader(
                title = "Customer Support & Complaints",
                subtitle = "Direct escalation to BharatBazaar Super Admin"
            )
        }
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = compOrder, onValueChange = { compOrder = it }, label = { Text("Order Number (Optional)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = compSubject, onValueChange = { compSubject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = compDetails, onValueChange = { compDetails = it }, label = { Text("Describe your issue") }, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            if (compSubject.length >= 3 && compDetails.length >= 5) {
                                viewModel.submitCustomerComplaint(compOrder, compSubject, compDetails)
                                compOrder = ""; compSubject = ""; compDetails = ""
                            } else {
                                viewModel.postMessage("Enter a subject and details for your complaint.")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.SupportAgent, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Submit Complaint")
                    }
                }
            }
        }
        items(complaints, key = { it.id }) { c ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(c.subject, style = MaterialTheme.typography.titleSmall)
                        StatusPill(c.status, statusToneFor(c.status))
                    }
                    Text("Order: ${c.orderNumber} • ${c.details}", style = MaterialTheme.typography.bodySmall)
                    if (c.adminReply.isNotBlank()) {
                        Text("Admin Reply: ${c.adminReply}", style = MaterialTheme.typography.bodySmall, color = EmeraldVerified)
                    }
                }
            }
        }
    }
}
