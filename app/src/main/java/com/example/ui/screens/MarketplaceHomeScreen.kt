package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AdminConfig
import com.example.data.model.IndiaValidators
import com.example.data.model.Product
import com.example.data.model.SellerStore
import com.example.data.remote.UpiAppOption
import com.example.ui.components.CourierQuoteRow
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EmptyMarketplaceState
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.components.UpiQrCodeView
import com.example.ui.components.storeThemeBrush
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.SaffronAccent
import com.example.ui.viewmodel.MarketplaceViewModel
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceHomeScreen(
    viewModel: MarketplaceViewModel,
    onOpenStore: (SellerStore) -> Unit,
    onOpenSellerHub: () -> Unit
) {
    val config by viewModel.platformConfig.collectAsStateWithLifecycle()
    val productsState by viewModel.approvedProducts.collectAsStateWithLifecycle()
    val storesState by viewModel.publishedStores.collectAsStateWithLifecycle()
    val userProfileState by viewModel.userProfile.collectAsStateWithLifecycle()
    val busy by viewModel.busy.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var deliveryPin by remember { mutableStateOf("110001") }
    var selectedProductForCheckout by remember { mutableStateOf<Product?>(null) }

    val profile = (userProfileState as? UiState.Success)?.data
    LaunchedEffect(profile?.pinCode) {
        if (!profile?.pinCode.isNullOrBlank()) {
            deliveryPin = profile!!.pinCode
        }
    }

    val allProducts = (productsState as? UiState.Success)?.data.orEmpty()
    val allStores = (storesState as? UiState.Success)?.data.orEmpty()

    val filteredProducts = remember(allProducts, searchQuery, selectedCategory) {
        allProducts.filter { prod ->
            val matchesCat = selectedCategory == "All" || prod.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = searchQuery.isBlank() ||
                prod.title.contains(searchQuery, ignoreCase = true) ||
                prod.storeName.contains(searchQuery, ignoreCase = true) ||
                prod.category.contains(searchQuery, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Promo Strip (India Only / INR Only)
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MarigoldGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Verified, contentDescription = "India Only", tint = SaffronAccent, modifier = Modifier.size(16.dp))
                    Text(
                        text = config.promoStripText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Luxury Editorial Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
                    .clip(MaterialTheme.shapes.extraLarge)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_bharat_1796787705917),
                    contentDescription = "BharatBazaar Hero Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(RoyalIndigo.copy(alpha = 0.94f), RoyalIndigo.copy(alpha = 0.55f), Color.Transparent)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(18.dp)
                        .fillMaxWidth(0.75f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusPill("PAN-INDIA EXPRESS", StatusTone.GOLD)
                    Text(
                        text = config.heroBannerTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        maxLines = 2
                    )
                    Text(
                        text = config.heroBannerSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 2
                    )
                }
            }
        }

        // Search & India PIN Code Checker Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search Indian brands, silk, electronics, GST stores...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("marketplace_search_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = deliveryPin,
                        onValueChange = { if (it.length <= 6 && it.all { ch -> ch.isDigit() }) deliveryPin = it },
                        label = { Text("Deliver to India PIN") },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = "PIN Code") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                    val pinValid = IndiaValidators.isValidIndianPin(deliveryPin)
                    val (city, state) = IndiaValidators.cityStateForPin(deliveryPin)
                    Surface(
                        color = if (pinValid) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.height(54.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = if (pinValid) "Serviceable" else "India 6-Digit PIN",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (pinValid) EmeraldVerified else CrimsonAlert
                            )
                            Text(
                                text = if (pinValid) "$city, $state" else "Domestic only",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Category Filter Chips
        item {
            val categories = listOf("All") + config.featuredCategories.ifEmpty { AdminConfig.MARKETPLACE_CATEGORIES }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) }
                    )
                }
            }
        }

        // Featured Seller Mini-Stores Carousel
        if (allStores.isNotEmpty()) {
            item {
                EditorialSectionHeader(
                    title = "Verified Seller Mini-Stores",
                    subtitle = "Branded storefronts at bharatbazaar.in/store/..."
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(allStores, key = { it.id }) { store ->
                        Card(
                            onClick = { onOpenStore(store) },
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .width(236.dp)
                                .testTag("store_card_${store.storeSlug}")
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(82.dp)
                                        .background(storeThemeBrush(store.themePreset))
                                        .padding(12.dp)
                                ) {
                                    Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                        Text(
                                            store.storeName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "bharatbazaar.in/store/${store.storeSlug}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MarigoldGold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "${store.city.ifBlank { "India" }} • Visit Store",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(Icons.Default.Storefront, contentDescription = "Open Store", tint = SaffronAccent, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Approved Products Section
        item {
            EditorialSectionHeader(
                title = "Marketplace Catalogue",
                subtitle = "${filteredProducts.size} approved INR listings • UPI & COD eligible"
            )
        }

        when (productsState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
            is UiState.Error -> {
                item {
                    EmptyMarketplaceState(
                        icon = Icons.Default.ErrorOutline,
                        title = "Unable to load products",
                        subtitle = (productsState as UiState.Error).message
                    )
                }
            }
            is UiState.Success -> {
                if (filteredProducts.isEmpty()) {
                    item {
                        EmptyMarketplaceState(
                            icon = Icons.Default.ShoppingBag,
                            title = "No live products yet",
                            subtitle = "Upload a seller catalogue from the Seller Hub (and approve it as Owner) to start accepting UPI & COD orders.",
                            action = {
                                Button(
                                    onClick = onOpenSellerHub,
                                    modifier = Modifier.testTag("empty_open_seller_hub_button")
                                ) {
                                    Text("Open Seller Hub & Upload Catalogue")
                                }
                            }
                        )
                    }
                } else {
                    items(filteredProducts, key = { it.id }) { product ->
                        MarketplaceProductCard(
                            product = product,
                            onBuyClick = {
                                selectedProductForCheckout = product
                                viewModel.checkCourierServiceability(
                                    pickupPin = product.pickupPinCode,
                                    deliveryPin = deliveryPin,
                                    weightGrams = product.weightGrams,
                                    isCod = false
                                )
                            }
                        )
                    }
                }
            }
        }
    }

    // Checkout Bottom Sheet (UPI + COD + 5 Courier Quotes + Admin SMS Trigger)
    selectedProductForCheckout?.let { product ->
        BackHandler { selectedProductForCheckout = null }
        ModalBottomSheet(
            onDismissRequest = { selectedProductForCheckout = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            CustomerCheckoutSheet(
                product = product,
                initialName = profile?.fullName?.ifBlank { viewModel.currentUserDisplayName } ?: viewModel.currentUserDisplayName,
                initialMobile = profile?.mobileNumber?.ifBlank { "" } ?: "",
                initialAddress = profile?.addressLine?.ifBlank { "" } ?: "",
                initialPin = deliveryPin,
                viewModel = viewModel,
                busy = busy,
                onDismiss = { selectedProductForCheckout = null }
            )
        }
    }
}

@Composable
fun MarketplaceProductCard(
    product: Product,
    onBuyClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onBuyClick)
            .testTag("product_card_${product.sku}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (product.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = product.imageUrl,
                            contentDescription = product.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            Icons.Default.ShoppingBag,
                            contentDescription = product.title,
                            tint = MarigoldGold,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(product.category, StatusTone.GOLD)
                        if (product.discountPercent > 0) {
                            StatusPill("${product.discountPercent}% OFF", StatusTone.SUCCESS)
                        }
                    }
                    Text(
                        text = product.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Sold by ${product.storeName} • PIN ${product.pickupPinCode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = IndiaValidators.formatInr(product.sellingPriceInr),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (product.mrpInr > product.sellingPriceInr) {
                            Text(
                                text = IndiaValidators.formatInr(product.mrpInr),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }
                }
            }

            if (product.description.isNotBlank()) {
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HSN ${product.hsnCode} • GST ${product.gstPercent.toInt()}% • Stock: ${product.stockQty}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onBuyClick,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.testTag("buy_product_${product.sku}")
                ) {
                    Text("Buy • UPI / COD")
                }
            }
        }
    }
}

@Composable
private fun CustomerCheckoutSheet(
    product: Product,
    initialName: String,
    initialMobile: String,
    initialAddress: String,
    initialPin: String,
    viewModel: MarketplaceViewModel,
    busy: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val quotes by viewModel.activeQuotes.collectAsStateWithLifecycle()

    var qty by remember { mutableStateOf(1L) }
    var customerName by remember { mutableStateOf(initialName) }
    var customerMobile by remember { mutableStateOf(initialMobile) }
    var customerAddress by remember { mutableStateOf(initialAddress) }
    var customerPin by remember { mutableStateOf(initialPin) }
    var paymentMethod by remember { mutableStateOf("UPI") }
    var selectedUpiApp by remember { mutableStateOf(UpiAppOption.GPAY) }
    var upiIdInput by remember { mutableStateOf("") }
    var upiInitiated by remember { mutableStateOf(false) }

    LaunchedEffect(customerPin, paymentMethod, qty) {
        if (IndiaValidators.isValidIndianPin(customerPin)) {
            viewModel.checkCourierServiceability(
                pickupPin = product.pickupPinCode,
                deliveryPin = customerPin,
                weightGrams = product.weightGrams * qty,
                isCod = paymentMethod == "COD"
            )
        }
    }

    val bestQuote = viewModel.courierService.selectBestCourier(quotes, viewModel.platformConfig.value.autoCourierMode)
    val shippingFee = bestQuote?.estimatedRateInr ?: 50.0
    val itemTotal = product.sellingPriceInr * qty
    val grandTotal = itemTotal + shippingFee

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("India Express Checkout", style = MaterialTheme.typography.headlineMedium)
                Text("${product.title} • ${IndiaValidators.formatInr(product.sellingPriceInr)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = {
                if (upiInitiated) {
                    viewModel.recordAbandonedPaymentDropOff(product, grandTotal, customerName, customerMobile, selectedUpiApp)
                }
                onDismiss()
            }) {
                Icon(Icons.Default.Close, contentDescription = "Close Checkout")
            }
        }

        // Quantity Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Quantity (Stock: ${product.stockQty})", style = MaterialTheme.typography.titleSmall)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { if (qty > 1) qty-- }) { Text("-") }
                Text("$qty", style = MaterialTheme.typography.titleMedium)
                OutlinedButton(onClick = { if (qty < product.stockQty.coerceAtLeast(1L)) qty++ }) { Text("+") }
            }
        }

        // Indian Delivery Details
        OutlinedTextField(
            value = customerName,
            onValueChange = { customerName = it },
            label = { Text("Customer Full Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = customerMobile,
                onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) customerMobile = it },
                label = { Text("India Mobile (+91)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.weight(1.2f)
            )
            OutlinedTextField(
                value = customerPin,
                onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) customerPin = it },
                label = { Text("6-Digit PIN") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = customerAddress,
            onValueChange = { customerAddress = it },
            label = { Text("Complete Indian Delivery Address") },
            modifier = Modifier.fillMaxWidth()
        )

        // Live 5-Courier Serviceability Quotes
        if (quotes.isNotEmpty()) {
            Text("5-Courier Pan-India Serviceability (PIN ${product.pickupPinCode} → $customerPin)", style = MaterialTheme.typography.titleSmall)
            quotes.take(3).forEach { q ->
                CourierQuoteRow(
                    quote = q,
                    selected = q.partner == bestQuote?.partner,
                    recommended = q.partner == bestQuote?.partner,
                    onClick = {}
                )
            }
        }

        HorizontalDivider()

        // Payment Method Selector: UPI vs COD
        Text("Select Payment Method (INR ₹ Only)", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            FilterChip(
                selected = paymentMethod == "UPI",
                onClick = { paymentMethod = "UPI" },
                label = { Text("UPI (Razorpay)") },
                leadingIcon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.weight(1f).testTag("payment_method_upi")
            )
            FilterChip(
                selected = paymentMethod == "COD",
                onClick = { paymentMethod = "COD" },
                label = { Text("Cash on Delivery") },
                leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.weight(1f).testTag("payment_method_cod")
            )
        }

        if (paymentMethod == "UPI") {
            val modeLabel = if (viewModel.paymentGateway.isLiveConfigured) "Razorpay LIVE" else "Razorpay SANDBOX"
            StatusPill("Gateway: $modeLabel • Auto-Verification Active", StatusTone.GOLD)

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(UpiAppOption.entries) { app ->
                    FilterChip(
                        selected = selectedUpiApp == app,
                        onClick = { selectedUpiApp = app },
                        label = { Text(app.displayName) }
                    )
                }
            }

            if (selectedUpiApp == UpiAppOption.UPI_ID) {
                OutlinedTextField(
                    value = upiIdInput,
                    onValueChange = { upiIdInput = it },
                    label = { Text("Enter UPI ID (e.g. rohit@okicici)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            } else if (selectedUpiApp == UpiAppOption.UPI_QR) {
                val qrUri = viewModel.paymentGateway.buildUpiIntentUri("PRE-${product.sku}", grandTotal).toString()
                UpiQrCodeView(upiPayload = qrUri, amountInr = grandTotal)
            } else {
                OutlinedButton(
                    onClick = {
                        upiInitiated = true
                        val uri = viewModel.paymentGateway.buildUpiIntentUri("PRE-${product.sku}", grandTotal)
                        val launched = viewModel.paymentGateway.launchUpiAppIntent(context, selectedUpiApp, uri)
                        if (!launched) {
                            viewModel.postMessage("${selectedUpiApp.displayName} app not installed on emulator — click Verify & Pay below to complete via Razorpay Gateway.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Launch ${selectedUpiApp.displayName} UPI Intent")
                }
            }
        }

        // Order Cost Breakdown
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Items ($qty × ${IndiaValidators.formatInr(product.sellingPriceInr)})", style = MaterialTheme.typography.bodySmall)
                    Text(IndiaValidators.formatInr(itemTotal), style = MaterialTheme.typography.bodySmall)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Courier Shipping (${bestQuote?.partner?.displayName ?: "Auto"})", style = MaterialTheme.typography.bodySmall)
                    Text(IndiaValidators.formatInr(shippingFee), style = MaterialTheme.typography.bodySmall)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Payable (Incl. GST ${product.gstPercent.toInt()}%)", style = MaterialTheme.typography.titleSmall)
                    Text(IndiaValidators.formatInr(grandTotal), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Confirm Payment / Place Order Button
        Button(
            onClick = {
                upiInitiated = true
                viewModel.placeCustomerOrder(
                    product = product,
                    quantity = qty,
                    customerName = customerName,
                    customerMobile = customerMobile,
                    customerAddress = customerAddress,
                    customerPinCode = customerPin,
                    paymentMethod = paymentMethod,
                    upiApp = selectedUpiApp,
                    upiIdOrRef = upiIdInput,
                    simulatePaymentFailure = false,
                    onComplete = { ok -> if (ok) onDismiss() }
                )
            },
            enabled = !busy,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("confirm_place_order_button"),
            colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo, contentColor = Color.White)
        ) {
            if (busy) {
                CircularProgressIndicator(Modifier.size(20.dp), color = MarigoldGold, strokeWidth = 2.dp)
            } else {
                Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (paymentMethod == "UPI") "Verify UPI & Pay ${IndiaValidators.formatInr(grandTotal)}"
                    else "Confirm COD Order (${IndiaValidators.formatInr(grandTotal)})"
                )
            }
        }

        if (paymentMethod == "UPI") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(
                    onClick = {
                        viewModel.placeCustomerOrder(
                            product = product,
                            quantity = qty,
                            customerName = customerName,
                            customerMobile = customerMobile,
                            customerAddress = customerAddress,
                            customerPinCode = customerPin,
                            paymentMethod = "UPI",
                            upiApp = selectedUpiApp,
                            upiIdOrRef = upiIdInput,
                            simulatePaymentFailure = true,
                            onComplete = {}
                        )
                    }
                ) {
                    Text("Test Failed Payment Alert", color = CrimsonAlert, style = MaterialTheme.typography.labelSmall)
                }
                TextButton(
                    onClick = {
                        viewModel.recordAbandonedPaymentDropOff(product, grandTotal, customerName, customerMobile, selectedUpiApp)
                        onDismiss()
                    }
                ) {
                    Text("Leave Incomplete (Log Drop-Off)", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}
