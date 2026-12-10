package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AdminConfig
import com.example.data.model.CourierPartner
import com.example.data.model.IndiaValidators
import com.example.data.model.MarketplaceOrder
import com.example.data.model.PickupStatus
import com.example.data.model.SellerProfile
import com.example.data.model.SellerStore
import com.example.data.model.SubscriptionPlan
import com.example.data.util.ParsedCatalogueProduct
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.EmptyMarketplaceState
import com.example.ui.components.MetricKpiCard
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
fun SellerDashboardScreen(
    viewModel: MarketplaceViewModel,
    onPreviewStore: (SellerStore) -> Unit
) {
    val sellerState by viewModel.mySellerProfile.collectAsStateWithLifecycle()
    val storeState by viewModel.mySellerStore.collectAsStateWithLifecycle()
    val plansState by viewModel.subscriptionPlans.collectAsStateWithLifecycle()
    val cataloguesState by viewModel.mySellerCatalogues.collectAsStateWithLifecycle()
    val productsState by viewModel.mySellerProducts.collectAsStateWithLifecycle()
    val sellerOrdersState by viewModel.mySellerOrders.collectAsStateWithLifecycle()

    val seller = (sellerState as? UiState.Success)?.data
    val myStore = (storeState as? UiState.Success)?.data
    val plans = (plansState as? UiState.Success)?.data.orEmpty().ifEmpty {
        AdminConfig.DEFAULT_SUBSCRIPTION_PLANS.map {
            SubscriptionPlan(
                id = it.id, code = it.code, name = it.name, priceInr = it.priceInr,
                validityDays = it.validityDays, productLimit = it.productLimit,
                catalogueLimit = it.catalogueLimit, commissionPercent = it.commissionPercent,
                featuresSummary = it.featuresSummary, active = true
            )
        }
    }
    val catalogues = (cataloguesState as? UiState.Success)?.data.orEmpty()
    val products = (productsState as? UiState.Success)?.data.orEmpty()
    val orders = (sellerOrdersState as? UiState.Success)?.data.orEmpty()

    var activeTab by remember { mutableStateOf(0) } // 0 = Overview/KYC, 1 = Catalogue Upload, 2 = Create Your Own Store, 3 = Pickup & Orders

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf("Seller Profile & KYC", "Catalogue Upload", "Create Your Own Store", "Pickup & Orders")
            items(tabs.indices.toList()) { idx ->
                FilterChip(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    label = { Text(tabs[idx]) },
                    modifier = Modifier.testTag("seller_tab_$idx")
                )
            }
        }

        when (activeTab) {
            0 -> SellerProfileAndKycTab(
                seller = seller,
                plans = plans,
                orders = orders,
                productsCount = products.size,
                viewModel = viewModel
            )
            1 -> SellerCatalogueUploadTab(
                seller = seller,
                catalogues = catalogues,
                productsCount = products.size,
                viewModel = viewModel
            )
            2 -> SellerMiniStoreBuilderTab(
                seller = seller,
                existingStore = myStore,
                viewModel = viewModel,
                onPreviewStore = onPreviewStore
            )
            3 -> SellerPickupAndOrdersTab(
                seller = seller,
                orders = orders,
                viewModel = viewModel
            )
        }
    }
}

@Composable
private fun SellerProfileAndKycTab(
    seller: SellerProfile?,
    plans: List<SubscriptionPlan>,
    orders: List<MarketplaceOrder>,
    productsCount: Int,
    viewModel: MarketplaceViewModel
) {
    var businessName by remember(seller?.businessName) { mutableStateOf(seller?.businessName ?: "") }
    var mobile by remember(seller?.mobileNumber) { mutableStateOf(seller?.mobileNumber ?: "") }
    var gst by remember(seller?.gstNumber) { mutableStateOf(seller?.gstNumber ?: "") }
    var pan by remember(seller?.panNumber) { mutableStateOf(seller?.panNumber ?: "") }
    var aadhaarLast4 by remember(seller?.aadhaarLast4) { mutableStateOf(seller?.aadhaarLast4 ?: "") }
    var businessAddress by remember(seller?.businessAddress) { mutableStateOf(seller?.businessAddress ?: "") }
    var pickupPin by remember(seller?.pickupPinCode) { mutableStateOf(seller?.pickupPinCode ?: "110001") }
    var bankHolder by remember(seller?.bankAccountHolder) { mutableStateOf(seller?.bankAccountHolder ?: viewModel.currentUserDisplayName) }
    var bankAccount by remember(seller?.bankAccountNumber) { mutableStateOf(seller?.bankAccountNumber ?: "") }
    var ifsc by remember(seller?.ifscCode) { mutableStateOf(seller?.ifscCode ?: "") }
    var selectedPlan by remember(plans) { mutableStateOf(plans.firstOrNull()) }
    var otpCode by remember { mutableStateOf<String?>(null) }
    var enteredOtp by remember { mutableStateOf("") }
    var otpVerified by remember(seller?.otpVerified) { mutableStateOf(seller?.otpVerified == true || viewModel.isSuperAdmin) }

    val grossSales = orders.filter { it.orderStatus != "CANCELLED" }.sumOf { it.totalAmountInr }
    val pendingCod = orders.filter { it.paymentMethod == "COD" && !it.codRemitted && it.orderStatus != "CANCELLED" }.sumOf { it.totalAmountInr }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (seller != null) {
            item {
                EditorialSectionHeader(
                    title = seller.businessName,
                    subtitle = "GST: ${seller.gstNumber} • Pickup PIN: ${seller.pickupPinCode}",
                    trailing = { StatusPill(seller.approvalStatus, statusToneFor(seller.approvalStatus)) }
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricKpiCard("Sales (INR)", IndiaValidators.formatInr(grossSales), Icons.Default.Payments, EmeraldVerified, Modifier.weight(1f))
                    MetricKpiCard("Orders", "${orders.size}", Icons.Default.LocalShipping, SaffronAccent, Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricKpiCard("Listings", "$productsCount", Icons.Default.Inventory2, MarigoldGold, Modifier.weight(1f))
                    MetricKpiCard("Pending COD", IndiaValidators.formatInr(pendingCod), Icons.Default.Schedule, RoyalIndigo, Modifier.weight(1f))
                }
            }
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                    border = BorderStroke(1.dp, MarigoldGold)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Active Plan: ${seller.subscriptionPlanName} (${if (viewModel.isSuperAdmin) "FREE ₹0 — Owner" else IndiaValidators.formatInr(seller.subscriptionPriceInr)})",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            "KYC Status: ${seller.kycStatus} • Bank: ${seller.bankAccountHolder} (IFSC: ${seller.ifscCode})",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        } else {
            item {
                EditorialSectionHeader(
                    title = "Indian Seller Registration & KYC",
                    subtitle = if (viewModel.isSuperAdmin) "Owner Subscription is 100% FREE (₹0) forever"
                    else "GST, PAN, Aadhaar KYC, Bank Settlement & INR Subscription Plan"
                )
            }
        }

        // Subscription Plans Grid (Starter ₹20 – Enterprise ₹300)
        item {
            Text(
                if (viewModel.isSuperAdmin) "Seller Subscription Tiers (Owner Always FREE ₹0)"
                else "Choose Seller Subscription Plan (INR ₹)",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(plans, key = { it.id.ifBlank { it.code } }) { plan ->
                    val isSelected = selectedPlan?.code == plan.code
                    Card(
                        onClick = { selectedPlan = plan },
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) MarigoldGold else MaterialTheme.colorScheme.outline),
                        modifier = Modifier.width(176.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(plan.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                if (viewModel.isSuperAdmin) "₹0 (Owner FREE)" else IndiaValidators.formatInr(plan.priceInr),
                                style = MaterialTheme.typography.titleLarge,
                                color = if (viewModel.isSuperAdmin) EmeraldVerified else SaffronAccent
                            )
                            Text("${plan.validityDays}d • ${plan.productLimit} products • ${plan.catalogueLimit} catalogues", style = MaterialTheme.typography.labelSmall)
                            Text("Commission: ${plan.commissionPercent}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // KYC Registration Form
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Business, KYC & Bank Settlement Details", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = businessName, onValueChange = { businessName = it }, label = { Text("Business / Store Legal Name") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = mobile,
                            onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) mobile = it },
                            label = { Text("Indian Mobile (+91)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                if (IndiaValidators.isValidIndianMobile(mobile)) {
                                    val code = (100000..999999).random().toString()
                                    otpCode = code
                                    viewModel.postMessage("Seller Mobile & Email OTP: $code (Sandbox)")
                                } else {
                                    viewModel.postMessage("Enter valid 10-digit Indian mobile.")
                                }
                            }
                        ) { Text(if (otpVerified) "Verified ✓" else "Send OTP") }
                    }
                    if (otpCode != null && !otpVerified) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = enteredOtp,
                                onValueChange = { if (it.length <= 6) enteredOtp = it },
                                label = { Text("Enter 6-Digit OTP") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = {
                                if (enteredOtp == otpCode) {
                                    otpVerified = true
                                    viewModel.postMessage("Seller OTP Verified!")
                                } else {
                                    viewModel.postMessage("Invalid OTP.")
                                }
                            }) { Text("Verify") }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = gst,
                            onValueChange = { gst = it.uppercase().take(15) },
                            label = { Text("GST Number (15 chars)") },
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = pan,
                            onValueChange = { pan = it.uppercase().take(10) },
                            label = { Text("PAN Card") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = aadhaarLast4,
                            onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) aadhaarLast4 = it },
                            label = { Text("Aadhaar Last 4 (KYC)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = pickupPin,
                            onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) pickupPin = it },
                            label = { Text("Pickup PIN (6-digit)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(value = businessAddress, onValueChange = { businessAddress = it }, label = { Text("Registered Business / Pickup Address") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bankHolder, onValueChange = { bankHolder = it }, label = { Text("Bank Account Holder Name") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = bankAccount,
                            onValueChange = { if (it.length <= 24 && it.all { c -> c.isDigit() }) bankAccount = it },
                            label = { Text("Bank Account Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1.3f)
                        )
                        OutlinedTextField(
                            value = ifsc,
                            onValueChange = { ifsc = it.uppercase().take(11) },
                            label = { Text("IFSC Code") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            val plan = selectedPlan ?: plans.first()
                            viewModel.registerAsSeller(
                                businessName = businessName,
                                mobileNumber = mobile,
                                gstNumber = gst,
                                panNumber = pan,
                                aadhaarLast4 = aadhaarLast4,
                                businessAddress = businessAddress,
                                pickupPinCode = pickupPin,
                                bankAccountHolder = bankHolder,
                                bankAccountNumber = bankAccount,
                                ifscCode = ifsc,
                                plan = plan,
                                otpVerified = otpVerified
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_seller_registration_button")
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (viewModel.isSuperAdmin) "Activate Owner Seller Account (FREE ₹0)"
                            else "Submit KYC & Activate ${selectedPlan?.name ?: "Plan"} (${IndiaValidators.formatInr(selectedPlan?.priceInr ?: 20.0)})"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SellerCatalogueUploadTab(
    seller: SellerProfile?,
    catalogues: List<com.example.data.model.Catalogue>,
    productsCount: Int,
    viewModel: MarketplaceViewModel
) {
    val context = LocalContext.current
    val importPreview by viewModel.lastImportPreview.collectAsStateWithLifecycle()

    var catalogueTitle by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(AdminConfig.MARKETPLACE_CATEGORIES.first()) }
    var subcategory by remember { mutableStateOf("Premium") }

    // Manual product fields
    var prodTitle by remember { mutableStateOf("") }
    var prodDesc by remember { mutableStateOf("") }
    var prodSpecs by remember { mutableStateOf("") }
    var prodSku by remember { mutableStateOf("") }
    var prodHsn by remember { mutableStateOf("6204") }
    var prodGst by remember { mutableStateOf("12") }
    var prodMrp by remember { mutableStateOf("") }
    var prodPrice by remember { mutableStateOf("") }
    var prodStock by remember { mutableStateOf("25") }
    var prodWeight by remember { mutableStateOf("450") }
    var prodDims by remember { mutableStateOf("24x18x8") }
    var prodVariants by remember { mutableStateOf("Standard") }
    var prodImageUri by remember { mutableStateOf("") }
    val draftItems = remember { mutableStateListOf<ParsedCatalogueProduct>() }

    // Zero-permission Android Photo Picker for product photographs
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            prodImageUri = uri.toString()
            viewModel.postMessage("Product image attached via Photo Picker.")
        }
    }

    // Zero-permission SAF Document Picker for CSV, Excel CSV/TSV, and ZIP catalogue archives
    val bulkFilePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            viewModel.parseBulkCatalogueUri(context, uri)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialSectionHeader(
                title = "Complete Catalogue Upload",
                subtitle = "Bulk CSV / Excel / ZIP import or multi-product catalogue builder ($productsCount products live/pending)"
            )
        }

        // Bulk Import Card (ZIP + CSV + Excel)
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Bulk Upload (ZIP with Images, CSV, or Excel)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Columns: title,description,category,subcategory,sku,hsn,gst,mrp,selling_price,stock,weight_grams,dimensions,variants,specs",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                bulkFilePicker.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "application/vnd.ms-excel", "*/*"))
                            },
                            modifier = Modifier.weight(1f).testTag("import_csv_excel_button")
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("CSV / Excel")
                        }
                        OutlinedButton(
                            onClick = { bulkFilePicker.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) },
                            modifier = Modifier.weight(1f).testTag("import_zip_button")
                        ) {
                            Icon(Icons.Default.FolderZip, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Upload ZIP")
                        }
                    }

                    importPreview?.let { preview ->
                        HorizontalDivider()
                        StatusPill("Preview: ${preview.products.size} items (${preview.sourceType}) • ${preview.extractedImageNames.size} images", StatusTone.SUCCESS)
                        preview.products.take(4).forEach { item ->
                            Text("• ${item.title} (${IndiaValidators.formatInr(item.sellingPriceInr)} | HSN ${item.hsnCode} | Stock ${item.stockQty})", style = MaterialTheme.typography.bodySmall)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    viewModel.uploadCatalogue(
                                        catalogueTitle = catalogueTitle.ifBlank { "Bulk ${preview.sourceType} Catalogue" },
                                        category = category,
                                        subcategory = subcategory,
                                        uploadSource = preview.sourceType,
                                        items = preview.products,
                                        submitForApproval = true
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Submit Bulk Catalogue") }
                            OutlinedButton(onClick = { viewModel.clearImportPreview() }) { Text("Clear") }
                        }
                    }
                }
            }
        }

        // Manual Multi-Product Catalogue Builder
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Create & Preview Multi-Product Catalogue", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = catalogueTitle, onValueChange = { catalogueTitle = it }, label = { Text("Catalogue Name (e.g. Festive Banarasi Edit)") }, modifier = Modifier.fillMaxWidth())

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AdminConfig.MARKETPLACE_CATEGORIES) { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                        }
                    }
                    OutlinedTextField(value = subcategory, onValueChange = { subcategory = it }, label = { Text("Subcategory") }, modifier = Modifier.fillMaxWidth())

                    HorizontalDivider()
                    Text("Add Product to Catalogue Queue (${draftItems.size} queued)", style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(value = prodTitle, onValueChange = { prodTitle = it }, label = { Text("Product Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = prodDesc, onValueChange = { prodDesc = it }, label = { Text("Product Description") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = prodSpecs, onValueChange = { prodSpecs = it }, label = { Text("Specifications (Fabric, Material, Warranty)") }, modifier = Modifier.fillMaxWidth())

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = prodMrp, onValueChange = { prodMrp = it }, label = { Text("MRP (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = prodPrice, onValueChange = { prodPrice = it }, label = { Text("Selling Price (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = prodStock, onValueChange = { prodStock = it }, label = { Text("Stock") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(0.8f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = prodHsn, onValueChange = { prodHsn = it }, label = { Text("HSN Code") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = prodGst, onValueChange = { prodGst = it }, label = { Text("GST %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(0.8f))
                        OutlinedTextField(value = prodSku, onValueChange = { prodSku = it }, label = { Text("SKU") }, modifier = Modifier.weight(1.1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = prodWeight, onValueChange = { prodWeight = it }, label = { Text("Weight (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = prodDims, onValueChange = { prodDims = it }, label = { Text("Dims (LxWxH cm)") }, modifier = Modifier.weight(1.2f))
                    }
                    OutlinedTextField(value = prodVariants, onValueChange = { prodVariants = it }, label = { Text("Variants (Sizes / Colors)") }, modifier = Modifier.fillMaxWidth())

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (prodImageUri.isBlank()) "Add Photo" else "Photo Added ✓")
                        }
                        Button(
                            onClick = {
                                val mrpVal = prodMrp.toDoubleOrNull() ?: 0.0
                                val sellVal = prodPrice.toDoubleOrNull() ?: mrpVal
                                if (prodTitle.trim().length < 2 || mrpVal < 1.0 || sellVal > mrpVal) {
                                    viewModel.postMessage("Enter valid title, MRP (₹), and Selling Price <= MRP.")
                                } else {
                                    draftItems.add(
                                        ParsedCatalogueProduct(
                                            title = prodTitle.trim(),
                                            description = prodDesc.ifBlank { "${prodTitle.trim()} — Genuine Indian quality" },
                                            specifications = prodSpecs.ifBlank { "GST Verified • Made in India" },
                                            category = category,
                                            subcategory = subcategory.ifBlank { "General" },
                                            sku = prodSku.ifBlank { "BB-${(1000..9999).random()}" },
                                            hsnCode = prodHsn.ifBlank { "6204" },
                                            gstPercent = prodGst.toDoubleOrNull() ?: 12.0,
                                            mrpInr = mrpVal,
                                            sellingPriceInr = sellVal,
                                            stockQty = prodStock.toLongOrNull() ?: 10L,
                                            weightGrams = prodWeight.toLongOrNull() ?: 400L,
                                            dimensionsCm = prodDims.ifBlank { "20x15x8" },
                                            variantsSummary = prodVariants.ifBlank { "Standard" },
                                            imageUrl = prodImageUri
                                        )
                                    )
                                    prodTitle = ""; prodDesc = ""; prodSpecs = ""; prodMrp = ""; prodPrice = ""; prodSku = ""; prodImageUri = ""
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("add_product_to_catalogue_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Queue Product")
                        }
                    }

                    if (draftItems.isNotEmpty()) {
                        HorizontalDivider()
                        Text("Catalogue Preview (${draftItems.size} products)", style = MaterialTheme.typography.titleSmall)
                        draftItems.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${idx + 1}. ${item.title} • ${IndiaValidators.formatInr(item.sellingPriceInr)} (GST ${item.gstPercent.toInt()}%)",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { draftItems.removeAt(idx) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        Button(
                            onClick = {
                                val title = catalogueTitle.ifBlank { "$category Collection" }
                                viewModel.uploadCatalogue(
                                    catalogueTitle = title,
                                    category = category,
                                    subcategory = subcategory,
                                    uploadSource = "MANUAL",
                                    items = draftItems.toList(),
                                    submitForApproval = true
                                )
                                draftItems.clear()
                                catalogueTitle = ""
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_catalogue_approval_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo, contentColor = Color.White)
                        ) {
                            Text(if (viewModel.isSuperAdmin) "Publish Catalogue Live Now" else "Submit Catalogue for Owner Approval")
                        }
                    }
                }
            }
        }

        // Existing Catalogues Management (Duplicate / Delete / Status)
        item {
            EditorialSectionHeader(title = "Your Catalogues (${catalogues.size})", subtitle = "Duplicate, track Owner approval, or remove catalogues")
        }
        items(catalogues, key = { it.id }) { cat ->
            Card(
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
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(cat.title, style = MaterialTheme.typography.titleSmall)
                            StatusPill(cat.approvalStatus, statusToneFor(cat.approvalStatus))
                        }
                        Text("${cat.category} • ${cat.itemCount} items • Source: ${cat.uploadSource}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row {
                        IconButton(onClick = { viewModel.duplicateCatalogue(cat) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate Catalogue")
                        }
                        IconButton(onClick = { viewModel.deleteCatalogue(cat.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Catalogue", tint = CrimsonAlert)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SellerMiniStoreBuilderTab(
    seller: SellerProfile?,
    existingStore: SellerStore?,
    viewModel: MarketplaceViewModel,
    onPreviewStore: (SellerStore) -> Unit
) {
    val context = LocalContext.current
    var storeName by remember(existingStore?.storeName) { mutableStateOf(existingStore?.storeName ?: seller?.businessName ?: "") }
    var storeSlug by remember(existingStore?.storeSlug) { mutableStateOf(existingStore?.storeSlug ?: IndiaValidators.sanitizeSlug(seller?.businessName ?: "")) }
    var tagline by remember(existingStore?.tagline) { mutableStateOf(existingStore?.tagline ?: "Authentic Indian Quality • Pan-India Express Shipping") }
    var description by remember(existingStore?.description) { mutableStateOf(existingStore?.description ?: "") }
    var contactPhone by remember(existingStore?.contactPhone) { mutableStateOf(existingStore?.contactPhone ?: seller?.mobileNumber ?: "") }
    var city by remember(existingStore?.city) { mutableStateOf(existingStore?.city ?: seller?.pickupCity ?: "Jaipur") }
    var state by remember(existingStore?.state) { mutableStateOf(existingStore?.state ?: seller?.pickupState ?: "Rajasthan") }
    var themePreset by remember(existingStore?.themePreset) { mutableStateOf(existingStore?.themePreset ?: "ROYAL_INDIGO") }
    var logoUri by remember(existingStore?.logoUri) { mutableStateOf(existingStore?.logoUri ?: "") }
    var bannerUri by remember(existingStore?.bannerUri) { mutableStateOf(existingStore?.bannerUri ?: "") }
    var published by remember(existingStore?.published) { mutableStateOf(existingStore?.published ?: true) }

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) logoUri = uri.toString()
    }
    val bannerPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) bannerUri = uri.toString()
    }

    val cleanSlug = IndiaValidators.sanitizeSlug(storeSlug.ifBlank { storeName })
    val shareUrl = "https://${AdminConfig.MARKETPLACE_DOMAIN}/store/$cleanSlug"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialSectionHeader(
                title = "Create Your Own Store",
                subtitle = "Branded Seller Mini-Website hosted inside BharatBazaar"
            )
        }

        // Live Branded Storefront Preview Card
        item {
            Card(shape = MaterialTheme.shapes.extraLarge, border = BorderStroke(1.dp, MarigoldGold)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                        .background(storeThemeBrush(themePreset))
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.align(Alignment.BottomStart), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        StatusPill(shareUrl, StatusTone.GOLD)
                        Text(storeName.ifBlank { "Your Indian Store Name" }, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        Text(tagline, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                    }
                }
            }
        }

        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = storeName, onValueChange = { storeName = it; if (existingStore == null) storeSlug = IndiaValidators.sanitizeSlug(it) }, label = { Text("Store Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = storeSlug, onValueChange = { storeSlug = IndiaValidators.sanitizeSlug(it) }, label = { Text("Custom URL Slug (bharatbazaar.in/store/...)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Store Tagline") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Store Story & Catalogue Description") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = contactPhone,
                            onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) contactPhone = it },
                            label = { Text("Contact Mobile (+91)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, modifier = Modifier.weight(1f))
                    }

                    Text("Store Theme Preset", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val themes = listOf(
                            "ROYAL_INDIGO" to "Royal Indigo",
                            "SAFFRON_GOLD" to "Saffron Gold",
                            "EMERALD_SILK" to "Emerald Silk",
                            "OBSIDIAN_LUXE" to "Obsidian Luxe"
                        )
                        items(themes) { (code, label) ->
                            FilterChip(selected = themePreset == code, onClick = { themePreset = code }, label = { Text(label) })
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f)
                        ) { Text(if (logoUri.isBlank()) "Pick Store Logo" else "Logo Ready ✓") }
                        OutlinedButton(
                            onClick = { bannerPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f)
                        ) { Text(if (bannerUri.isBlank()) "Pick Store Banner" else "Banner Ready ✓") }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Publish Store Publicly", style = MaterialTheme.typography.titleSmall)
                        Switch(checked = published, onCheckedChange = { published = it })
                    }

                    Button(
                        onClick = {
                            viewModel.saveMiniStore(
                                storeName = storeName,
                                storeSlug = cleanSlug,
                                tagline = tagline,
                                description = description,
                                themePreset = themePreset,
                                contactPhone = contactPhone,
                                city = city,
                                state = state,
                                logoUri = logoUri,
                                bannerUri = bannerUri,
                                published = published
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_mini_store_button")
                    ) {
                        Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save & Publish Mini-Store")
                    }

                    if (existingStore != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { onPreviewStore(existingStore) },
                                modifier = Modifier.weight(1f)
                            ) { Text("Live Preview") }
                            OutlinedButton(
                                onClick = {
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "Visit ${existingStore.storeName} on BharatBazaar: ${existingStore.shareableUrl}")
                                    }
                                    context.startActivity(Intent.createChooser(share, "Share Store Link"))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share Link")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SellerPickupAndOrdersTab(
    seller: SellerProfile?,
    orders: List<MarketplaceOrder>,
    viewModel: MarketplaceViewModel
) {
    val context = LocalContext.current
    val sortedOrders = orders.sortedByDescending { it.createdAt?.seconds ?: 0L }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            EditorialSectionHeader(
                title = "Pickup Management & Shipping Labels",
                subtitle = "5-Courier PIN check • Auto AWB • Printable PDF Label • Scheduled Pickup API"
            )
        }
        if (seller != null) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Registered Seller Pickup Hub", style = MaterialTheme.typography.labelMedium)
                            Text("${seller.businessAddress} • PIN ${seller.pickupPinCode}", style = MaterialTheme.typography.bodySmall)
                        }
                        StatusPill("5 COURIERS", StatusTone.GOLD)
                    }
                }
            }
        }

        if (sortedOrders.isEmpty()) {
            item {
                EmptyMarketplaceState(
                    icon = Icons.Default.LocalShipping,
                    title = "No incoming seller orders yet",
                    subtitle = "When customers place UPI or COD orders for your products, they appear here for packing, PDF labels, and courier pickup scheduling."
                )
            }
        } else {
            items(sortedOrders, key = { it.id }) { order ->
                SellerOrderPickupCard(
                    order = order,
                    onBookAutoPickup = { viewModel.confirmPackAndBookCourierPickup(order) },
                    onDownloadPdfLabel = { viewModel.downloadAndShareShippingLabelPdf(context, order) },
                    onUpdatePickupStatus = { nextStatus, nextOrderStatus, reschedule ->
                        viewModel.updatePickupAndDeliveryMilestone(order, nextStatus, nextOrderStatus, reschedule)
                    }
                )
            }
        }
    }
}

@Composable
private fun SellerOrderPickupCard(
    order: MarketplaceOrder,
    onBookAutoPickup: () -> Unit,
    onDownloadPdfLabel: () -> Unit,
    onUpdatePickupStatus: (PickupStatus, String?, Boolean) -> Unit
) {
    val courierName = CourierPartner.fromCode(order.courierPartner)?.displayName ?: order.courierPartner
    val pickupStatus = PickupStatus.fromCode(order.pickupStatus)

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
                    StatusPill(pickupStatus.label, statusToneFor(pickupStatus.code))
                }
            }
            Text("${order.productTitle} × ${order.quantity} • ${IndiaValidators.formatInr(order.totalAmountInr)} (${order.paymentMethod})", style = MaterialTheme.typography.titleSmall)
            Text("Customer: ${order.customerName} (+91 ${order.customerMobile}) → PIN ${order.customerPinCode}", style = MaterialTheme.typography.bodySmall)
            Text("Pickup From: PIN ${order.sellerPickupPinCode} • Courier: $courierName", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (order.awbNumber.isNotBlank()) {
                Text(
                    "AWB: ${order.awbNumber} • Pickup ID: ${order.pickupBookingId} • Slot: ${order.pickupDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldVerified
                )
            }

            HorizontalDivider()

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                if (order.awbNumber.isBlank() && order.orderStatus !in listOf("CANCELLED", "DELIVERED")) {
                    Button(
                        onClick = onBookAutoPickup,
                        modifier = Modifier.weight(1f).testTag("book_pickup_${order.orderNumber}")
                    ) {
                        Text("Pack, AWB & Book Pickup")
                    }
                } else {
                    Button(
                        onClick = onDownloadPdfLabel,
                        modifier = Modifier.weight(1f).testTag("download_label_${order.orderNumber}"),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalIndigo, contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Download PDF Label")
                    }
                }
            }

            if (order.awbNumber.isNotBlank() && order.orderStatus !in listOf("CANCELLED", "DELIVERED")) {
                Text("Pickup Lifecycle Actions:", style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        OutlinedButton(onClick = { onUpdatePickupStatus(PickupStatus.PICKUP_ASSIGNED, null, false) }) {
                            Text("Assigned")
                        }
                    }
                    item {
                        OutlinedButton(onClick = { onUpdatePickupStatus(PickupStatus.PICKUP_ARRIVED, null, false) }) {
                            Text("Arrived")
                        }
                    }
                    item {
                        OutlinedButton(onClick = { onUpdatePickupStatus(PickupStatus.PARCEL_PICKED_UP, "SHIPPED", false) }) {
                            Text("Picked Up")
                        }
                    }
                    item {
                        OutlinedButton(onClick = { onUpdatePickupStatus(PickupStatus.PICKUP_FAILED, null, false) }) {
                            Text("Pickup Failed", color = CrimsonAlert)
                        }
                    }
                    item {
                        OutlinedButton(onClick = { onUpdatePickupStatus(PickupStatus.RESCHEDULE_PICKUP, null, true) }) {
                            Text("Reschedule")
                        }
                    }
                    item {
                        Button(onClick = { onUpdatePickupStatus(PickupStatus.PARCEL_PICKED_UP, "DELIVERED", false) }) {
                            Text("Mark Delivered")
                        }
                    }
                }
            }
        }
    }
}
