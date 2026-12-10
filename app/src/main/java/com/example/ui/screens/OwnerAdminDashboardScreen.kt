package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.example.R
import com.example.data.model.AdminConfig
import com.example.data.model.CourierPartner
import com.example.data.model.IndiaValidators
import com.example.data.model.PickupStatus
import com.example.data.model.PlatformConfig
import com.example.data.model.SellerStore
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EmptyMarketplaceState
import com.example.ui.components.MetricKpiCard
import com.example.ui.components.StatusPill
import com.example.ui.components.StatusTone
import com.example.ui.components.statusToneFor
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.RoyalIndigo
import com.example.ui.theme.SaffronAccent
import com.example.ui.viewmodel.MarketplaceViewModel
import com.example.ui.viewmodel.UiState

@Composable
fun OwnerAdminDashboardScreen(
    viewModel: MarketplaceViewModel,
    onInspectStore: (SellerStore) -> Unit
) {
    if (!viewModel.isSuperAdmin) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            EmptyMarketplaceState(
                icon = Icons.Default.AdminPanelSettings,
                title = "Super Admin Access Restricted",
                subtitle = "Only the registered Owner email (${AdminConfig.PRIMARY_OWNER_EMAIL}) can access the Super Admin Console."
            )
        }
        return
    }

    val sellers = (viewModel.adminSellers.collectAsStateWithLifecycle().value as? UiState.Success)?.data.orEmpty()
    val users = (viewModel.adminUsers.collectAsStateWithLifecycle().value as? UiState.Success)?.data.orEmpty()
    val stores = (viewModel.adminStores.collectAsStateWithLifecycle().value as? UiState.Success)?.data.orEmpty()
    val catalogues = (viewModel.adminCatalogues.collectAsStateWithLifecycle().value as? UiState.Success)?.data.orEmpty()
    val products = (viewModel.adminProducts.collectAsStateWithLifecycle().value as? UiState.Success)?.data.orEmpty()
    val orders = (viewModel.adminOrders.collectAsStateWithLifecycle().value as? UiState.Success)?.data.orEmpty()
    val abandoned = (viewModel.adminAbandonedCheckouts.collectAsStateWithLifecycle().value as? UiState.Success)?.data.orEmpty()
    val smsLogs = (viewModel.adminSmsLogs.collectAsStateWithLifecycle().value as? UiState.Success)?.data.orEmpty()
    val complaints = (viewModel.adminComplaints.collectAsStateWithLifecycle().value as? UiState.Success)?.data.orEmpty()
    val plans = (viewModel.subscriptionPlans.collectAsStateWithLifecycle().value as? UiState.Success)?.data.orEmpty()
    val config by viewModel.platformConfig.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) }
    val tabs = listOf("Overview", "SMS 6204879354", "Approvals", "5 Couriers & Pickups", "Plans & Settings")

    Column(modifier = Modifier.fillMaxSize()) {
        // Owner Status Ribbon (FREE FOREVER)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(RoyalIndigo)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("SUPER ADMIN CONTROL TOWER", style = MaterialTheme.typography.labelSmall, color = MarigoldGold)
                    Text("Owner: ${viewModel.currentUserEmail}", style = MaterialTheme.typography.bodySmall, color = Color.White)
                }
                StatusPill("OWNER FREE ₹0", StatusTone.GOLD)
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs.indices.toList()) { idx ->
                FilterChip(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    label = { Text(tabs[idx]) },
                    modifier = Modifier.testTag("admin_tab_$idx")
                )
            }
        }

        when (activeTab) {
            0 -> AdminOverviewAndAbandonedTab(
                totalSellers = sellers.size,
                totalCustomers = users.size,
                totalProducts = products.size,
                totalCatalogues = catalogues.size,
                totalOrders = orders.size,
                totalRevenue = orders.filter { it.orderStatus != "CANCELLED" }.sumOf { it.totalAmountInr },
                subscriptionRevenue = sellers.filter { !AdminConfig.isSuperAdminEmail(it.email) }.sumOf { it.subscriptionPriceInr },
                pendingPayments = orders.filter { it.paymentStatus == "COD_PENDING" || it.paymentStatus == "INITIATED" }.sumOf { it.totalAmountInr },
                abandonedCheckouts = abandoned.sortedByDescending { it.createdAt?.seconds ?: 0L }
            )
            1 -> AdminSmsAlertCenterTab(
                smsLogs = smsLogs.sortedByDescending { it.createdAt?.seconds ?: 0L },
                isLiveGateway = viewModel.smsGateway.isLiveConfigured,
                onSendTestSms = { viewModel.sendTestAdminSms() }
            )
            2 -> AdminApprovalsTab(
                sellers = sellers,
                catalogues = catalogues,
                products = products,
                stores = stores,
                viewModel = viewModel,
                onInspectStore = onInspectStore
            )
            3 -> AdminCouriersAndPickupsTab(
                orders = orders.sortedByDescending { it.createdAt?.seconds ?: 0L },
                viewModel = viewModel
            )
            4 -> AdminPlansSettingsComplaintsTab(
                plans = plans,
                config = config,
                complaints = complaints,
                viewModel = viewModel
            )
        }
    }
}

@Composable
private fun AdminOverviewAndAbandonedTab(
    totalSellers: Int,
    totalCustomers: Int,
    totalProducts: Int,
    totalCatalogues: Int,
    totalOrders: Int,
    totalRevenue: Double,
    subscriptionRevenue: Double,
    pendingPayments: Double,
    abandonedCheckouts: List<com.example.data.model.AbandonedCheckout>
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EditorialSectionHeader("Executive India Analytics", "Real-time INR revenue, subscriptions & marketplace volume")
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricKpiCard("Total Revenue", IndiaValidators.formatInr(totalRevenue), Icons.Default.Payments, EmeraldVerified, Modifier.weight(1f))
                MetricKpiCard("Subscriptions", IndiaValidators.formatInr(subscriptionRevenue), Icons.Default.AdminPanelSettings, MarigoldGold, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricKpiCard("Pending COD", IndiaValidators.formatInr(pendingPayments), Icons.Default.Warning, AmberWarning, Modifier.weight(1f))
                MetricKpiCard("Total Orders", "$totalOrders", Icons.Default.ReceiptLong, SaffronAccent, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricKpiCard("Sellers", "$totalSellers", Icons.Default.Storefront, RoyalIndigo, Modifier.weight(1f))
                MetricKpiCard("Customers", "$totalCustomers", Icons.Default.People, EmeraldVerified, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricKpiCard("Products", "$totalProducts", Icons.Default.Inventory2, SaffronAccent, Modifier.weight(1f))
                MetricKpiCard("Catalogues", "$totalCatalogues", Icons.Default.LocalShipping, MarigoldGold, Modifier.weight(1f))
            }
        }

        // Abandoned / Incomplete Payment Drop-Offs (Explicitly requested!)
        item {
            Spacer(Modifier.height(4.dp))
            EditorialSectionHeader(
                title = "Incomplete & Failed Checkouts (${abandonedCheckouts.size})",
                subtitle = "Customers who initiated payment and abandoned or failed checkout"
            )
        }
        if (abandonedCheckouts.isEmpty()) {
            item {
                EmptyMarketplaceState(
                    icon = Icons.Default.CheckCircle,
                    title = "No incomplete checkout drop-offs",
                    subtitle = "Any failed UPI payment or incomplete customer checkout appears here immediately."
                )
            }
        } else {
            items(abandonedCheckouts, key = { it.id }) { drop ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(drop.customerName, style = MaterialTheme.typography.titleSmall)
                            StatusPill(drop.stage, StatusTone.ERROR)
                        }
                        Text("Mobile: +91 ${drop.customerMobile} • Amount: ${IndiaValidators.formatInr(drop.amountInr)} (${drop.paymentMethod} / ${drop.upiApp})", style = MaterialTheme.typography.bodySmall)
                        Text("Product: ${drop.productTitle}", style = MaterialTheme.typography.bodySmall)
                        if (drop.failureReason.isNotBlank()) {
                            Text(drop.failureReason, style = MaterialTheme.typography.labelSmall, color = CrimsonAlert)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSmsAlertCenterTab(
    smsLogs: List<com.example.data.model.AdminSmsLog>,
    isLiveGateway: Boolean,
    onSendTestSms: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = RoyalIndigo),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MarigoldGold)
                        Text("Admin Mobile Payment & Order Alerts", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }
                    Text(
                        "Locked Admin Mobile: +91 ${AdminConfig.ADMIN_ALERT_MOBILE}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MarigoldGold
                    )
                    Text(
                        "Instant SMS alerts on UPI Payment Success, Failed Payment, New Order, Order Cancellation, and Incomplete Checkout — exclusively delivered to +91 ${AdminConfig.ADMIN_ALERT_MOBILE}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(if (isLiveGateway) "SMS GATEWAY: LIVE" else "SMS GATEWAY: SANDBOX", if (isLiveGateway) StatusTone.SUCCESS else StatusTone.GOLD)
                        Button(
                            onClick = onSendTestSms,
                            colors = ButtonDefaults.buttonColors(containerColor = MarigoldGold, contentColor = RoyalIndigo),
                            modifier = Modifier.testTag("send_test_admin_sms_button")
                        ) {
                            Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Test SMS to 6204879354")
                        }
                    }
                }
            }
        }

        item {
            EditorialSectionHeader("Dispatched Admin SMS Logs (${smsLogs.size})", "Every alert includes Customer Name, Mobile, Order ID, ₹ Amount & Status")
        }

        if (smsLogs.isEmpty()) {
            item {
                EmptyMarketplaceState(
                    icon = Icons.Default.Sms,
                    title = "No SMS alerts triggered yet",
                    subtitle = "Place an order, cancel an order, or tap Test SMS above to verify alerts to 6204879354."
                )
            }
        } else {
            items(smsLogs, key = { it.id }) { log ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            StatusPill(log.eventType, statusToneFor(log.paymentStatus))
                            StatusPill("${log.gatewayMode} • ${log.deliveryStatus}", statusToneFor(log.deliveryStatus))
                        }
                        Text(log.messageBody, style = MaterialTheme.typography.bodySmall)
                        Text(
                            "To: +91 ${log.adminMobile} • Order: ${log.orderNumber} • Amount: ${IndiaValidators.formatInr(log.amountInr)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminApprovalsTab(
    sellers: List<com.example.data.model.SellerProfile>,
    catalogues: List<com.example.data.model.Catalogue>,
    products: List<com.example.data.model.Product>,
    stores: List<SellerStore>,
    viewModel: MarketplaceViewModel,
    onInspectStore: (SellerStore) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EditorialSectionHeader("Seller KYC & Account Control (${sellers.size})", "Approve, reject, or suspend Indian sellers")
        }
        items(sellers, key = { it.id }) { seller ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(seller.businessName, style = MaterialTheme.typography.titleSmall)
                        StatusPill(seller.approvalStatus, statusToneFor(seller.approvalStatus))
                    }
                    Text("Owner: ${seller.fullName} (${seller.email}) • +91 ${seller.mobileNumber}", style = MaterialTheme.typography.bodySmall)
                    Text("GST: ${seller.gstNumber} • PAN: ${seller.panNumber} • Aadhaar: ****${seller.aadhaarLast4}", style = MaterialTheme.typography.labelSmall)
                    Text("Plan: ${seller.subscriptionPlanName} (${IndiaValidators.formatInr(seller.subscriptionPriceInr)}) • PIN: ${seller.pickupPinCode}", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { viewModel.approveSeller(seller.id, "APPROVED", "VERIFIED") }) { Text("Approve") }
                        OutlinedButton(onClick = { viewModel.approveSeller(seller.id, "SUSPENDED", seller.kycStatus) }) { Text("Suspend") }
                        OutlinedButton(onClick = { viewModel.approveSeller(seller.id, "REJECTED", "REJECTED") }) { Text("Reject", color = CrimsonAlert) }
                    }
                }
            }
        }

        item {
            EditorialSectionHeader("Catalogue Approvals (${catalogues.size})", "Approving a catalogue publishes all linked products live")
        }
        items(catalogues, key = { it.id }) { cat ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(cat.title, style = MaterialTheme.typography.titleSmall)
                        StatusPill(cat.approvalStatus, statusToneFor(cat.approvalStatus))
                    }
                    Text("Seller: ${cat.sellerName} • ${cat.category}/${cat.subcategory} • ${cat.itemCount} items (${cat.uploadSource})", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { viewModel.approveCatalogue(cat.id, "APPROVED", "Approved by Owner") }) { Text("Approve All") }
                        OutlinedButton(onClick = { viewModel.approveCatalogue(cat.id, "REJECTED", "Needs corrections") }) { Text("Reject", color = CrimsonAlert) }
                    }
                }
            }
        }

        item {
            EditorialSectionHeader("All Seller Mini-Stores (${stores.size})", "Inspect or audit any seller's branded storefront")
        }
        items(stores, key = { it.id }) { store ->
            Card(
                onClick = { onInspectStore(store) },
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(store.storeName, style = MaterialTheme.typography.titleSmall)
                        Text(store.shareableUrl, style = MaterialTheme.typography.labelSmall, color = SaffronAccent)
                    }
                    StatusPill(if (store.published) "LIVE" else "HIDDEN", if (store.published) StatusTone.SUCCESS else StatusTone.WARNING)
                }
            }
        }
    }
}

@Composable
private fun AdminCouriersAndPickupsTab(
    orders: List<com.example.data.model.MarketplaceOrder>,
    viewModel: MarketplaceViewModel
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.dp)
                    .clip(MaterialTheme.shapes.large)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_india_logistics_1796787707988),
                    contentDescription = "Pan-India 5 Courier Network",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, RoyalIndigo.copy(alpha = 0.85f))))
                )
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                    Text("5 Integrated Indian Courier Partners", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text("Shiprocket • Ecom Express • Xpressbees • Blue Dart • Delhivery", style = MaterialTheme.typography.labelSmall, color = MarigoldGold)
                }
            }
        }

        // 5 Courier Partner Health Cards
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CourierPartner.entries) { partner ->
                    val live = viewModel.courierService.isPartnerLiveConfigured(partner)
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(partner.displayName, style = MaterialTheme.typography.titleSmall)
                            StatusPill(if (live) "LIVE API" else "SANDBOX API", if (live) StatusTone.SUCCESS else StatusTone.GOLD)
                            Text("Base ${IndiaValidators.formatInr(partner.baseRateInr)} • SLA ${partner.slaRating}★", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        item {
            EditorialSectionHeader("All Orders, Manual Courier Override & Pickup Control (${orders.size})", "Override courier partner, book AWB, print PDF label, reconcile COD or mark RTO")
        }

        items(orders, key = { it.id }) { order ->
            val currentCourier = CourierPartner.fromCode(order.courierPartner)?.displayName ?: order.courierPartner
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(order.orderNumber, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(order.orderStatus, statusToneFor(order.orderStatus))
                            StatusPill(PickupStatus.fromCode(order.pickupStatus).label, statusToneFor(order.pickupStatus))
                        }
                    }
                    Text("${order.productTitle} • ${IndiaValidators.formatInr(order.totalAmountInr)} (${order.paymentMethod})", style = MaterialTheme.typography.titleSmall)
                    Text("Pickup PIN ${order.sellerPickupPinCode} → Delivery PIN ${order.customerPinCode} • Partner: $currentCourier", style = MaterialTheme.typography.bodySmall)
                    if (order.awbNumber.isNotBlank()) {
                        Text("AWB: ${order.awbNumber} • Pickup ID: ${order.pickupBookingId}", style = MaterialTheme.typography.labelSmall, color = EmeraldVerified)
                    }

                    Text("Owner Manual Courier Override & Re-Book Pickup:", style = MaterialTheme.typography.labelSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(CourierPartner.entries) { partner ->
                            OutlinedButton(
                                onClick = { viewModel.confirmPackAndBookCourierPickup(order, manualCourierOverride = partner) }
                            ) {
                                Text(partner.displayName)
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { viewModel.downloadAndShareShippingLabelPdf(context, order) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PDF Label")
                        }
                        if (order.paymentMethod == "COD" && !order.codRemitted) {
                            Button(
                                onClick = { viewModel.markCodRemittedByAdmin(order) },
                                modifier = Modifier.weight(1f)
                            ) { Text("Remit COD") }
                        }
                        OutlinedButton(
                            onClick = { viewModel.markOrderRtoByAdmin(order) }
                        ) { Text("RTO", color = CrimsonAlert) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPlansSettingsComplaintsTab(
    plans: List<com.example.data.model.SubscriptionPlan>,
    config: PlatformConfig,
    complaints: List<com.example.data.model.Complaint>,
    viewModel: MarketplaceViewModel
) {
    var heroTitle by remember(config.heroBannerTitle) { mutableStateOf(config.heroBannerTitle) }
    var heroSubtitle by remember(config.heroBannerSubtitle) { mutableStateOf(config.heroBannerSubtitle) }
    var promoStrip by remember(config.promoStripText) { mutableStateOf(config.promoStripText) }
    var commission by remember(config.defaultCommissionPercent) { mutableStateOf(config.defaultCommissionPercent.toString()) }
    var autoCourierMode by remember(config.autoCourierMode) { mutableStateOf(config.autoCourierMode) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialSectionHeader("Homepage Design, Commission & Auto-Courier", "Control live banners, auto-selection rule & India settings")
        }
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = heroTitle, onValueChange = { heroTitle = it }, label = { Text("Hero Banner Headline") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = heroSubtitle, onValueChange = { heroSubtitle = it }, label = { Text("Hero Subtitle") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = promoStrip, onValueChange = { promoStrip = it }, label = { Text("Top Promo Bar Text") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = commission,
                        onValueChange = { commission = it },
                        label = { Text("Default Platform Commission (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Automatic Courier Selection Priority:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("BALANCED", "CHEAPEST", "FASTEST").forEach { mode ->
                            FilterChip(selected = autoCourierMode == mode, onClick = { autoCourierMode = mode }, label = { Text(mode) })
                        }
                    }
                    Button(
                        onClick = {
                            viewModel.savePlatformSettingsByAdmin(
                                config.copy(
                                    heroBannerTitle = heroTitle,
                                    heroBannerSubtitle = heroSubtitle,
                                    promoStripText = promoStrip,
                                    defaultCommissionPercent = commission.toDoubleOrNull() ?: 5.0,
                                    autoCourierMode = autoCourierMode
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save Platform Settings") }
                }
            }
        }

        item {
            EditorialSectionHeader("Seller Subscription Plans (${plans.size})", "Starter ₹20 • Basic ₹40 • Standard ₹49 • Premium ₹100 • Business ₹200 • Enterprise ₹300")
        }
        items(plans, key = { it.id }) { plan ->
            var priceStr by remember(plan.priceInr) { mutableStateOf(plan.priceInr.toInt().toString()) }
            var limitStr by remember(plan.productLimit) { mutableStateOf(plan.productLimit.toString()) }
            var validityStr by remember(plan.validityDays) { mutableStateOf(plan.validityDays.toString()) }

            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${plan.name} (${plan.code})", style = MaterialTheme.typography.titleSmall)
                        StatusPill(IndiaValidators.formatInr(plan.priceInr), StatusTone.GOLD)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = priceStr, onValueChange = { priceStr = it }, label = { Text("Price ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = validityStr, onValueChange = { validityStr = it }, label = { Text("Days") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = limitStr, onValueChange = { limitStr = it }, label = { Text("Products") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.updatePlanByAdmin(
                                planId = plan.id,
                                priceInr = priceStr.toDoubleOrNull() ?: plan.priceInr,
                                validityDays = validityStr.toLongOrNull() ?: plan.validityDays,
                                productLimit = limitStr.toLongOrNull() ?: plan.productLimit,
                                catalogueLimit = plan.catalogueLimit,
                                commissionPercent = plan.commissionPercent,
                                featuresSummary = plan.featuresSummary,
                                active = plan.active
                            )
                        }
                    ) { Text("Update ${plan.name}") }
                }
            }
        }

        item {
            EditorialSectionHeader("Customer Complaints (${complaints.size})", "Reply & mark resolved")
        }
        items(complaints, key = { it.id }) { comp ->
            var reply by remember(comp.adminReply) { mutableStateOf(comp.adminReply) }
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${comp.subject} (${comp.orderNumber})", style = MaterialTheme.typography.titleSmall)
                        StatusPill(comp.status, statusToneFor(comp.status))
                    }
                    Text("From: ${comp.customerName} — ${comp.details}", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(value = reply, onValueChange = { reply = it }, label = { Text("Owner Resolution Reply") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = { viewModel.resolveComplaintByAdmin(comp.id, reply.ifBlank { "Resolved by Super Admin." }) }) {
                        Text("Mark Resolved")
                    }
                }
            }
        }
    }
}
