package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.MarketplaceRepository
import com.example.data.model.AbandonedCheckout
import com.example.data.model.AdminConfig
import com.example.data.model.AdminSmsLog
import com.example.data.model.Catalogue
import com.example.data.model.Complaint
import com.example.data.model.CourierPartner
import com.example.data.model.IndiaValidators
import com.example.data.model.MarketplaceOrder
import com.example.data.model.PickupStatus
import com.example.data.model.PlatformConfig
import com.example.data.model.Product
import com.example.data.model.SellerProfile
import com.example.data.model.SellerStore
import com.example.data.model.SubscriptionPlan
import com.example.data.model.UserProfile
import com.example.data.remote.AdminSmsGatewayService
import com.example.data.remote.CourierAggregatorService
import com.example.data.remote.CourierQuote
import com.example.data.remote.PaymentGatewayService
import com.example.data.remote.UpiAppOption
import com.example.data.util.CatalogueImportParser
import com.example.data.util.CatalogueImportResult
import com.example.data.util.ParsedCatalogueProduct
import com.example.data.util.ShippingLabelPdfGenerator
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class MarketplaceViewModel(
    private val repository: MarketplaceRepository,
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserDisplayName: String,
    val paymentGateway: PaymentGatewayService = PaymentGatewayService(),
    val courierService: CourierAggregatorService = CourierAggregatorService(),
    val smsGateway: AdminSmsGatewayService = AdminSmsGatewayService()
) : ViewModel() {

    val isSuperAdmin: Boolean = AdminConfig.isSuperAdminEmail(currentUserEmail)

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _activeQuotes = MutableStateFlow<List<CourierQuote>>(emptyList())
    val activeQuotes: StateFlow<List<CourierQuote>> = _activeQuotes.asStateFlow()

    private val _lastImportPreview = MutableStateFlow<CatalogueImportResult?>(null)
    val lastImportPreview: StateFlow<CatalogueImportResult?> = _lastImportPreview.asStateFlow()

    private fun <T> Flow<T>.toSafeStateFlow(tag: String, fallbackLabel: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val rootError = fsError ?: error
                Log.w(tag, "Stream error ($fallbackLabel)", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load $fallbackLabel"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toSafeStateFlow("ProfileVM", "profile")

    val platformConfig: StateFlow<PlatformConfig> =
        repository.observePlatformConfig().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), PlatformConfig())

    val subscriptionPlans: StateFlow<UiState<List<SubscriptionPlan>>> =
        repository.observeSubscriptionPlans(isSuperAdmin).toSafeStateFlow("PlansVM", "subscription plans")

    val approvedProducts: StateFlow<UiState<List<Product>>> =
        repository.observeApprovedProducts().toSafeStateFlow("ProductsVM", "products")

    val publishedStores: StateFlow<UiState<List<SellerStore>>> =
        repository.observePublishedStores().toSafeStateFlow("StoresVM", "seller stores")

    val customerOrders: StateFlow<UiState<List<MarketplaceOrder>>> =
        repository.observeCustomerOrders(currentUserId).toSafeStateFlow("CustOrdersVM", "your orders")

    val customerComplaints: StateFlow<UiState<List<Complaint>>> =
        repository.observeCustomerComplaints(currentUserId).toSafeStateFlow("ComplaintsVM", "complaints")

    // Seller-scoped streams
    val mySellerProfile: StateFlow<UiState<SellerProfile?>> =
        repository.observeMySellerProfile(currentUserId).toSafeStateFlow("SellerVM", "seller profile")

    val mySellerStore: StateFlow<UiState<SellerStore?>> =
        repository.observeMyStore(currentUserId).toSafeStateFlow("MyStoreVM", "my store")

    val mySellerCatalogues: StateFlow<UiState<List<Catalogue>>> =
        repository.observeSellerCatalogues(currentUserId).toSafeStateFlow("SellerCatsVM", "catalogues")

    val mySellerProducts: StateFlow<UiState<List<Product>>> =
        repository.observeSellerProducts(currentUserId).toSafeStateFlow("SellerProdsVM", "seller products")

    val mySellerOrders: StateFlow<UiState<List<MarketplaceOrder>>> =
        repository.observeSellerOrders(currentUserId).toSafeStateFlow("SellerOrdersVM", "seller orders")

    // Super Admin ONLY streams — strictly guarded so non-admins never run admin queries
    val adminSellers: StateFlow<UiState<List<SellerProfile>>> =
        (if (isSuperAdmin) repository.observeAllSellersForAdmin() else flowOf(emptyList()))
            .toSafeStateFlow("AdminSellersVM", "all sellers")

    val adminStores: StateFlow<UiState<List<SellerStore>>> =
        (if (isSuperAdmin) repository.observeAllStoresForAdmin() else flowOf(emptyList()))
            .toSafeStateFlow("AdminStoresVM", "all stores")

    val adminCatalogues: StateFlow<UiState<List<Catalogue>>> =
        (if (isSuperAdmin) repository.observeAllCataloguesForAdmin() else flowOf(emptyList()))
            .toSafeStateFlow("AdminCatsVM", "all catalogues")

    val adminProducts: StateFlow<UiState<List<Product>>> =
        (if (isSuperAdmin) repository.observeAllProductsForAdmin() else flowOf(emptyList()))
            .toSafeStateFlow("AdminProdsVM", "all products")

    val adminOrders: StateFlow<UiState<List<MarketplaceOrder>>> =
        (if (isSuperAdmin) repository.observeAllOrdersForAdmin() else flowOf(emptyList()))
            .toSafeStateFlow("AdminOrdersVM", "all orders")

    val adminAbandonedCheckouts: StateFlow<UiState<List<AbandonedCheckout>>> =
        (if (isSuperAdmin) repository.observeAbandonedCheckoutsForAdmin() else flowOf(emptyList()))
            .toSafeStateFlow("AdminAbandonedVM", "abandoned checkouts")

    val adminSmsLogs: StateFlow<UiState<List<AdminSmsLog>>> =
        (if (isSuperAdmin) repository.observeAdminSmsLogsForAdmin() else flowOf(emptyList()))
            .toSafeStateFlow("AdminSmsVM", "SMS notification logs")

    val adminComplaints: StateFlow<UiState<List<Complaint>>> =
        (if (isSuperAdmin) repository.observeAllComplaintsForAdmin() else flowOf(emptyList()))
            .toSafeStateFlow("AdminCompVM", "customer complaints")

    val adminUsers: StateFlow<UiState<List<UserProfile>>> =
        (if (isSuperAdmin) repository.observeAllUsersForAdmin() else flowOf(emptyList()))
            .toSafeStateFlow("AdminUsersVM", "users")

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(
                fullName = currentUserDisplayName.ifBlank { "BharatBazaar Member" },
                email = currentUserEmail,
                mobileNumber = if (isSuperAdmin) AdminConfig.ADMIN_ALERT_MOBILE else "9876543210",
                pinCode = "110001",
                mobileVerified = isSuperAdmin
            )
            if (isSuperAdmin) {
                repository.seedDefaultSubscriptionPlansIfOwner()
            }
        }
    }

    fun clearMessage() {
        _toastMessage.value = null
    }

    fun postMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun updateCustomerProfile(
        fullName: String,
        mobile: String,
        pinCode: String,
        addressLine: String,
        mobileVerified: Boolean
    ) {
        if (!IndiaValidators.isValidIndianMobile(mobile)) {
            postMessage("India only: Enter a valid 10-digit Indian mobile number starting with 6-9.")
            return
        }
        if (!IndiaValidators.isValidIndianPin(pinCode)) {
            postMessage("India only: Enter a valid 6-digit Indian PIN code.")
            return
        }
        viewModelScope.launch {
            _busy.value = true
            val (city, state) = IndiaValidators.cityStateForPin(pinCode)
            val res = repository.ensureUserProfile(
                fullName = fullName,
                email = currentUserEmail,
                mobileNumber = mobile,
                pinCode = pinCode,
                addressLine = addressLine,
                city = city,
                state = state,
                mobileVerified = mobileVerified
            )
            _busy.value = false
            postMessage(if (res.isSuccess) "Indian profile & PIN $pinCode saved." else res.exceptionOrNull()?.localizedMessage ?: "Update failed")
        }
    }

    // --- Courier Serviceability ---

    fun checkCourierServiceability(pickupPin: String, deliveryPin: String, weightGrams: Long, isCod: Boolean) {
        if (!IndiaValidators.isValidIndianPin(deliveryPin)) {
            postMessage("Enter a valid 6-digit Indian delivery PIN code.")
            _activeQuotes.value = emptyList()
            return
        }
        viewModelScope.launch {
            val quotes = courierService.getServiceabilityQuotes(
                pickupPin = if (IndiaValidators.isValidIndianPin(pickupPin)) pickupPin else "110001",
                deliveryPin = deliveryPin,
                weightGrams = weightGrams,
                isCod = isCod
            )
            _activeQuotes.value = quotes
        }
    }

    // --- Customer Checkout (UPI + COD + Admin Mobile 6204879354 SMS Alerts) ---

    fun placeCustomerOrder(
        product: Product,
        quantity: Long,
        customerName: String,
        customerMobile: String,
        customerAddress: String,
        customerPinCode: String,
        paymentMethod: String,
        upiApp: UpiAppOption,
        upiIdOrRef: String,
        simulatePaymentFailure: Boolean = false,
        onComplete: (Boolean) -> Unit
    ) {
        if (!IndiaValidators.isValidIndianMobile(customerMobile)) {
            postMessage("Enter a valid 10-digit Indian mobile number.")
            onComplete(false)
            return
        }
        if (!IndiaValidators.isValidIndianPin(customerPinCode)) {
            postMessage("Delivery is available in India only. Enter a valid 6-digit Indian PIN code.")
            onComplete(false)
            return
        }
        if (customerAddress.trim().length < 5) {
            postMessage("Enter a complete Indian delivery address.")
            onComplete(false)
            return
        }
        if (paymentMethod == "UPI" && upiApp == UpiAppOption.UPI_ID && !paymentGateway.isValidUpiId(upiIdOrRef)) {
            postMessage("Enter a valid UPI ID (e.g., name@upi or mobile@okaxis).")
            onComplete(false)
            return
        }

        viewModelScope.launch {
            _busy.value = true
            val quotes = courierService.getServiceabilityQuotes(
                pickupPin = product.pickupPinCode,
                deliveryPin = customerPinCode,
                weightGrams = product.weightGrams * quantity,
                isCod = paymentMethod == "COD"
            )
            val bestQuote = courierService.selectBestCourier(quotes, platformConfig.value.autoCourierMode)
            val shippingFee = bestQuote?.estimatedRateInr ?: 50.0
            val subtotal = product.sellingPriceInr * quantity
            val gstAmount = kotlin.math.round(subtotal * (product.gstPercent / (100.0 + product.gstPercent)) * 100) / 100.0
            val totalAmount = subtotal + shippingFee
            val orderNumber = "BB-${SimpleDateFormat("yyMMdd", Locale.US).format(Date())}-${UUID.randomUUID().toString().take(5).uppercase()}"

            if (paymentMethod == "UPI") {
                val verification = paymentGateway.createAndVerifyUpiPayment(
                    orderNumber = orderNumber,
                    amountInr = totalAmount,
                    upiApp = upiApp,
                    upiIdOrRef = upiIdOrRef,
                    simulateFailure = simulatePaymentFailure
                )

                if (!verification.verified) {
                    // Record abandoned/failed checkout for Admin Dashboard + send SMS alert to 6204879354
                    repository.logAbandonedCheckout(
                        customerName = customerName,
                        customerMobile = customerMobile,
                        productId = product.id,
                        productTitle = product.title,
                        amountInr = totalAmount,
                        paymentMethod = "UPI",
                        upiApp = upiApp.code,
                        stage = "PAYMENT_FAILED",
                        failureReason = verification.message
                    )
                    dispatchAdminSms(
                        eventType = "PAYMENT_FAILED",
                        customerName = customerName,
                        customerMobile = customerMobile,
                        orderNumber = orderNumber,
                        amountInr = totalAmount,
                        paymentStatus = "FAILED"
                    )
                    _busy.value = false
                    postMessage("UPI Payment Failed: ${verification.message} Admin alert sent to ${AdminConfig.ADMIN_ALERT_MOBILE}.")
                    onComplete(false)
                    return@launch
                }

                // Verified UPI Order
                val (custCity, custState) = IndiaValidators.cityStateForPin(customerPinCode)
                val (sellCity, sellState) = IndiaValidators.cityStateForPin(product.pickupPinCode)
                val order = MarketplaceOrder(
                    orderNumber = orderNumber,
                    customerId = currentUserId,
                    customerName = customerName,
                    customerMobile = customerMobile,
                    customerPinCode = customerPinCode,
                    customerAddress = customerAddress,
                    customerCity = custCity,
                    customerState = custState,
                    sellerId = product.sellerId,
                    sellerName = product.storeName,
                    sellerPickupAddress = "${product.storeName} Warehouse, $sellCity, $sellState",
                    sellerPickupPinCode = product.pickupPinCode,
                    productId = product.id,
                    productTitle = product.title,
                    quantity = quantity,
                    unitPriceInr = product.sellingPriceInr,
                    shippingFeeInr = shippingFee,
                    gstAmountInr = gstAmount,
                    totalAmountInr = totalAmount,
                    paymentMethod = "UPI",
                    upiApp = upiApp.code,
                    upiIdOrRef = upiIdOrRef.ifBlank { upiApp.displayName },
                    paymentStatus = "PAID",
                    razorpayPaymentId = verification.paymentId,
                    orderStatus = "PLACED",
                    courierPartner = bestQuote?.partner?.code ?: CourierPartner.SHIPROCKET.code,
                    pickupStatus = PickupStatus.PICKUP_PENDING.code
                )
                val createRes = repository.createOrder(order)
                if (createRes.isSuccess) {
                    dispatchAdminSms(
                        eventType = "PAYMENT_SUCCESS",
                        customerName = customerName,
                        customerMobile = customerMobile,
                        orderNumber = orderNumber,
                        amountInr = totalAmount,
                        paymentStatus = "PAID (${upiApp.displayName})"
                    )
                    dispatchAdminSms(
                        eventType = "NEW_ORDER",
                        customerName = customerName,
                        customerMobile = customerMobile,
                        orderNumber = orderNumber,
                        amountInr = totalAmount,
                        paymentStatus = "PREPAID_UPI"
                    )
                    _busy.value = false
                    postMessage("Order $orderNumber confirmed! ${verification.message}. SMS alert sent to Admin ${AdminConfig.ADMIN_ALERT_MOBILE}.")
                    onComplete(true)
                } else {
                    _busy.value = false
                    postMessage(createRes.exceptionOrNull()?.localizedMessage ?: "Failed to create order.")
                    onComplete(false)
                }
            } else {
                // COD Order
                val (custCity, custState) = IndiaValidators.cityStateForPin(customerPinCode)
                val (sellCity, sellState) = IndiaValidators.cityStateForPin(product.pickupPinCode)
                val order = MarketplaceOrder(
                    orderNumber = orderNumber,
                    customerId = currentUserId,
                    customerName = customerName,
                    customerMobile = customerMobile,
                    customerPinCode = customerPinCode,
                    customerAddress = customerAddress,
                    customerCity = custCity,
                    customerState = custState,
                    sellerId = product.sellerId,
                    sellerName = product.storeName,
                    sellerPickupAddress = "${product.storeName} Warehouse, $sellCity, $sellState",
                    sellerPickupPinCode = product.pickupPinCode,
                    productId = product.id,
                    productTitle = product.title,
                    quantity = quantity,
                    unitPriceInr = product.sellingPriceInr,
                    shippingFeeInr = shippingFee,
                    gstAmountInr = gstAmount,
                    totalAmountInr = totalAmount,
                    paymentMethod = "COD",
                    upiApp = "NONE",
                    paymentStatus = "COD_PENDING",
                    orderStatus = "PLACED",
                    courierPartner = bestQuote?.partner?.code ?: CourierPartner.DELHIVERY.code,
                    pickupStatus = PickupStatus.PICKUP_PENDING.code
                )
                val createRes = repository.createOrder(order)
                if (createRes.isSuccess) {
                    dispatchAdminSms(
                        eventType = "NEW_ORDER",
                        customerName = customerName,
                        customerMobile = customerMobile,
                        orderNumber = orderNumber,
                        amountInr = totalAmount,
                        paymentStatus = "COD_PENDING"
                    )
                    _busy.value = false
                    postMessage("COD Order $orderNumber confirmed (${IndiaValidators.formatInr(totalAmount)}). Admin SMS alert dispatched.")
                    onComplete(true)
                } else {
                    _busy.value = false
                    postMessage(createRes.exceptionOrNull()?.localizedMessage ?: "Failed to create COD order.")
                    onComplete(false)
                }
            }
        }
    }

    fun recordAbandonedPaymentDropOff(
        product: Product,
        amountInr: Double,
        customerName: String,
        customerMobile: String,
        upiApp: UpiAppOption
    ) {
        viewModelScope.launch {
            val safeMobile = if (IndiaValidators.isValidIndianMobile(customerMobile)) customerMobile else "9876543210"
            repository.logAbandonedCheckout(
                customerName = customerName.ifBlank { currentUserDisplayName },
                customerMobile = safeMobile,
                productId = product.id,
                productTitle = product.title,
                amountInr = amountInr,
                paymentMethod = "UPI",
                upiApp = upiApp.code,
                stage = "ABANDONED",
                failureReason = "Customer initiated UPI payment (${upiApp.displayName}) and left checkout incomplete."
            )
            dispatchAdminSms(
                eventType = "ABANDONED_PAYMENT",
                customerName = customerName.ifBlank { currentUserDisplayName },
                customerMobile = safeMobile,
                orderNumber = "INCOMPLETE-${product.sku.take(8)}",
                amountInr = amountInr,
                paymentStatus = "INCOMPLETE_ABANDONED"
            )
            postMessage("Incomplete checkout logged in Admin Dashboard & alert dispatched to ${AdminConfig.ADMIN_ALERT_MOBILE}.")
        }
    }

    fun cancelOrderByCustomer(order: MarketplaceOrder) {
        viewModelScope.launch {
            _busy.value = true
            val res = repository.updateOrderWorkflow(
                orderId = order.id,
                orderStatus = "CANCELLED",
                paymentStatus = if (order.paymentStatus == "PAID") "REFUNDED" else order.paymentStatus
            )
            if (res.isSuccess) {
                dispatchAdminSms(
                    eventType = "ORDER_CANCELLED",
                    customerName = order.customerName,
                    customerMobile = order.customerMobile,
                    orderNumber = order.orderNumber,
                    amountInr = order.totalAmountInr,
                    paymentStatus = "CANCELLED_${order.paymentMethod}"
                )
                postMessage("Order ${order.orderNumber} cancelled. Admin notified via SMS (${AdminConfig.ADMIN_ALERT_MOBILE}).")
            } else {
                postMessage(res.exceptionOrNull()?.localizedMessage ?: "Unable to cancel order.")
            }
            _busy.value = false
        }
    }

    fun requestReturnByCustomer(order: MarketplaceOrder) {
        viewModelScope.launch {
            val res = repository.updateOrderWorkflow(
                orderId = order.id,
                orderStatus = "RETURN_REQUESTED"
            )
            postMessage(if (res.isSuccess) "Return requested for ${order.orderNumber}." else "Failed to request return.")
        }
    }

    private suspend fun dispatchAdminSms(
        eventType: String,
        customerName: String,
        customerMobile: String,
        orderNumber: String,
        amountInr: Double,
        paymentStatus: String
    ) {
        val smsRes = smsGateway.notifyAdmin(
            eventType = eventType,
            customerName = customerName,
            customerMobile = customerMobile,
            orderNumber = orderNumber,
            amountInr = amountInr,
            paymentStatus = paymentStatus
        )
        repository.recordAdminSmsLog(
            eventType = eventType,
            customerName = customerName,
            customerMobile = customerMobile,
            orderNumber = orderNumber,
            amountInr = amountInr,
            paymentStatus = paymentStatus,
            messageBody = smsRes.messageBody,
            gatewayMode = smsRes.gatewayMode,
            deliveryStatus = smsRes.deliveryStatus
        )
    }

    fun sendTestAdminSms() {
        viewModelScope.launch {
            _busy.value = true
            dispatchAdminSms(
                eventType = "PAYMENT_SUCCESS",
                customerName = currentUserDisplayName.ifBlank { "Owner Verification" },
                customerMobile = AdminConfig.ADMIN_ALERT_MOBILE,
                orderNumber = "BB-TEST-${UUID.randomUUID().toString().take(4).uppercase()}",
                amountInr = 499.0,
                paymentStatus = "TEST_VERIFIED"
            )
            _busy.value = false
            postMessage("Test SMS dispatched to Admin ${AdminConfig.ADMIN_ALERT_MOBILE} (${if (smsGateway.isLiveConfigured) "LIVE Gateway" else "Sandbox Mode"}).")
        }
    }

    // --- Seller Registration, Mini-Store, Catalogue & Bulk Upload ---

    fun registerAsSeller(
        businessName: String,
        mobileNumber: String,
        gstNumber: String,
        panNumber: String,
        aadhaarLast4: String,
        businessAddress: String,
        pickupPinCode: String,
        bankAccountHolder: String,
        bankAccountNumber: String,
        ifscCode: String,
        plan: SubscriptionPlan,
        otpVerified: Boolean
    ) {
        if (!otpVerified && !isSuperAdmin) {
            postMessage("Complete Indian Mobile & Email OTP verification first.")
            return
        }
        viewModelScope.launch {
            _busy.value = true
            val res = repository.registerSeller(
                businessName = businessName,
                fullName = currentUserDisplayName.ifBlank { businessName },
                email = currentUserEmail,
                mobileNumber = mobileNumber,
                gstNumber = gstNumber,
                panNumber = panNumber,
                aadhaarLast4 = aadhaarLast4,
                businessAddress = businessAddress,
                pickupPinCode = pickupPinCode,
                bankAccountHolder = bankAccountHolder,
                bankAccountNumber = bankAccountNumber,
                ifscCode = ifscCode,
                plan = plan,
                otpVerified = true
            )
            _busy.value = false
            postMessage(
                if (res.isSuccess) {
                    if (isSuperAdmin) "Owner Seller Account activated FREE (₹0) & pre-approved!"
                    else "Seller registration submitted with ${plan.name} (${IndiaValidators.formatInr(plan.priceInr)}). Pending Owner approval."
                } else {
                    res.exceptionOrNull()?.localizedMessage ?: "Seller registration failed."
                }
            )
        }
    }

    fun saveMiniStore(
        storeName: String,
        storeSlug: String,
        tagline: String,
        description: String,
        themePreset: String,
        contactPhone: String,
        city: String,
        state: String,
        logoUri: String,
        bannerUri: String,
        published: Boolean
    ) {
        viewModelScope.launch {
            _busy.value = true
            val res = repository.saveSellerStore(
                storeName = storeName,
                storeSlug = storeSlug,
                tagline = tagline,
                description = description,
                themePreset = themePreset,
                contactPhone = contactPhone,
                contactEmail = currentUserEmail,
                city = city,
                state = state,
                logoUri = logoUri,
                bannerUri = bannerUri,
                published = published
            )
            _busy.value = false
            val cleanSlug = IndiaValidators.sanitizeSlug(storeSlug.ifBlank { storeName })
            postMessage(
                if (res.isSuccess) "Mini-store live at bharatbazaar.in/store/$cleanSlug"
                else res.exceptionOrNull()?.localizedMessage ?: "Failed to save store."
            )
        }
    }

    fun parseBulkCatalogueUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _busy.value = true
            val result = CatalogueImportParser.parseFromUri(context, uri)
            _busy.value = false
            result.onSuccess { parsed ->
                _lastImportPreview.value = parsed
                postMessage(parsed.summaryMessage)
            }.onFailure { err ->
                postMessage("Unable to parse file: ${err.localizedMessage ?: "Invalid format"}")
            }
        }
    }

    fun clearImportPreview() {
        _lastImportPreview.value = null
    }

    fun uploadCatalogue(
        catalogueTitle: String,
        category: String,
        subcategory: String,
        uploadSource: String,
        items: List<ParsedCatalogueProduct>,
        submitForApproval: Boolean
    ) {
        val seller = (mySellerProfile.value as? UiState.Success)?.data
        val store = (mySellerStore.value as? UiState.Success)?.data
        val sellerName = store?.storeName?.ifBlank { seller?.businessName } ?: seller?.businessName ?: currentUserDisplayName.ifBlank { "Bharat Seller" }
        val storeSlug = store?.storeSlug?.ifBlank { IndiaValidators.sanitizeSlug(sellerName) } ?: IndiaValidators.sanitizeSlug(sellerName)
        val pickupPin = seller?.pickupPinCode?.ifBlank { "110001" } ?: "110001"

        viewModelScope.launch {
            _busy.value = true
            val res = repository.uploadCatalogueWithProducts(
                sellerName = sellerName,
                storeSlug = storeSlug,
                pickupPinCode = pickupPin,
                catalogueTitle = catalogueTitle,
                category = category,
                subcategory = subcategory,
                uploadSource = uploadSource,
                items = items,
                submitForApproval = submitForApproval
            )
            _busy.value = false
            if (res.isSuccess) {
                _lastImportPreview.value = null
                postMessage(
                    if (isSuperAdmin && submitForApproval) "Catalogue '${catalogueTitle}' & ${items.size} product(s) published live!"
                    else "Catalogue '${catalogueTitle}' (${items.size} items) submitted for Owner approval."
                )
            } else {
                postMessage(res.exceptionOrNull()?.localizedMessage ?: "Catalogue upload failed.")
            }
        }
    }

    fun duplicateCatalogue(catalogue: Catalogue) {
        viewModelScope.launch {
            val res = repository.duplicateCatalogue(catalogue)
            postMessage(if (res.isSuccess) "Catalogue duplicated as draft." else "Failed to duplicate catalogue.")
        }
    }

    fun deleteCatalogue(catalogueId: String) {
        viewModelScope.launch {
            val res = repository.deleteCatalogue(catalogueId)
            postMessage(if (res.isSuccess) "Catalogue removed." else "Failed to delete catalogue.")
        }
    }

    // --- Shipping, 5-Courier AWB, PDF Labels & Pickup Management ---

    fun confirmPackAndBookCourierPickup(
        order: MarketplaceOrder,
        manualCourierOverride: CourierPartner? = null
    ) {
        viewModelScope.launch {
            _busy.value = true
            val quotes = courierService.getServiceabilityQuotes(
                pickupPin = order.sellerPickupPinCode,
                deliveryPin = order.customerPinCode,
                weightGrams = 500L * order.quantity,
                isCod = order.paymentMethod == "COD"
            )
            val chosenPartner = manualCourierOverride
                ?: courierService.selectBestCourier(quotes, platformConfig.value.autoCourierMode)?.partner
                ?: CourierPartner.fromCode(order.courierPartner)
                ?: CourierPartner.SHIPROCKET

            val booking = courierService.bookShipmentAndSchedulePickup(
                orderNumber = order.orderNumber,
                partner = chosenPartner,
                pickupPin = order.sellerPickupPinCode,
                pickupAddress = order.sellerPickupAddress,
                deliveryPin = order.customerPinCode,
                weightGrams = 500L * order.quantity,
                isCod = order.paymentMethod == "COD"
            )

            val res = repository.updateOrderWorkflow(
                orderId = order.id,
                orderStatus = "PACKED",
                courierPartner = booking.partner,
                awbNumber = booking.awbNumber,
                trackingUrl = booking.trackingUrl,
                pickupStatus = booking.pickupStatus,
                pickupDate = booking.pickupDate,
                pickupBookingId = booking.pickupBookingId
            )
            _busy.value = false
            postMessage(if (res.isSuccess) booking.message else res.exceptionOrNull()?.localizedMessage ?: "Booking failed.")
        }
    }

    fun updatePickupAndDeliveryMilestone(
        order: MarketplaceOrder,
        newPickupStatus: PickupStatus,
        newOrderStatus: String? = null,
        rescheduleTomorrow: Boolean = false
    ) {
        viewModelScope.launch {
            _busy.value = true
            val updatedDate = if (rescheduleTomorrow) {
                val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 2) }
                SimpleDateFormat("dd MMM yyyy, 02:00 PM", Locale("en", "IN")).format(cal.time)
            } else {
                order.pickupDate.ifBlank { null }
            }
            val derivedOrderStatus = newOrderStatus ?: when (newPickupStatus) {
                PickupStatus.PARCEL_PICKED_UP -> "SHIPPED"
                else -> order.orderStatus
            }
            val derivedPaymentStatus = if (derivedOrderStatus == "DELIVERED" && order.paymentMethod == "COD") {
                "COD_COLLECTED"
            } else {
                null
            }
            val res = repository.updateOrderWorkflow(
                orderId = order.id,
                orderStatus = derivedOrderStatus,
                pickupStatus = newPickupStatus,
                pickupDate = updatedDate,
                paymentStatus = derivedPaymentStatus
            )
            _busy.value = false
            postMessage(
                if (res.isSuccess) "Order ${order.orderNumber} updated → ${newPickupStatus.label} / $derivedOrderStatus"
                else res.exceptionOrNull()?.localizedMessage ?: "Status update failed."
            )
        }
    }

    fun downloadAndShareShippingLabelPdf(context: Context, order: MarketplaceOrder) {
        viewModelScope.launch {
            val result = ShippingLabelPdfGenerator.generateLabelPdf(context, order)
            result.onSuccess { pdfFile ->
                val launched = ShippingLabelPdfGenerator.shareOrOpenLabelPdf(context, pdfFile)
                postMessage(
                    if (launched) "Printable PDF shipping label generated: ${pdfFile.name}"
                    else "Shipping label saved to ${pdfFile.name}"
                )
            }.onFailure { err ->
                postMessage("Label PDF generation failed: ${err.localizedMessage}")
            }
        }
    }

    // --- Super Admin Actions ---

    fun approveSeller(sellerId: String, approvalStatus: String, kycStatus: String) {
        if (!isSuperAdmin) return
        viewModelScope.launch {
            val res = repository.updateSellerApprovalByAdmin(sellerId, approvalStatus, kycStatus)
            postMessage(if (res.isSuccess) "Seller updated to $approvalStatus (KYC: $kycStatus)." else "Seller update failed.")
        }
    }

    fun approveCatalogue(catalogueId: String, status: String, notes: String) {
        if (!isSuperAdmin) return
        viewModelScope.launch {
            val res = repository.approveCatalogueByAdmin(catalogueId, status, notes)
            postMessage(if (res.isSuccess) "Catalogue & linked products marked $status." else "Catalogue approval failed.")
        }
    }

    fun updateProductApproval(productId: String, status: String) {
        if (!isSuperAdmin) return
        viewModelScope.launch {
            val res = repository.updateProductApprovalByAdmin(productId, status)
            postMessage(if (res.isSuccess) "Product marked $status." else "Product update failed.")
        }
    }

    fun markCodRemittedByAdmin(order: MarketplaceOrder) {
        if (!isSuperAdmin) return
        viewModelScope.launch {
            val res = repository.updateOrderWorkflow(
                orderId = order.id,
                paymentStatus = "COD_COLLECTED",
                codRemitted = true
            )
            postMessage(if (res.isSuccess) "COD remitted for ${order.orderNumber}." else "Failed to mark COD remitted.")
        }
    }

    fun markOrderRtoByAdmin(order: MarketplaceOrder) {
        if (!isSuperAdmin) return
        viewModelScope.launch {
            val res = repository.updateOrderWorkflow(
                orderId = order.id,
                orderStatus = "RTO",
                pickupStatus = PickupStatus.PICKUP_FAILED
            )
            postMessage(if (res.isSuccess) "Order ${order.orderNumber} marked RTO (Return to Origin)." else "RTO update failed.")
        }
    }

    fun updatePlanByAdmin(
        planId: String,
        priceInr: Double,
        validityDays: Long,
        productLimit: Long,
        catalogueLimit: Long,
        commissionPercent: Double,
        featuresSummary: String,
        active: Boolean
    ) {
        if (!isSuperAdmin) return
        viewModelScope.launch {
            val res = repository.updateSubscriptionPlan(
                planId, priceInr, validityDays, productLimit, catalogueLimit, commissionPercent, featuresSummary, active
            )
            postMessage(if (res.isSuccess) "Subscription plan updated." else "Plan update failed.")
        }
    }

    fun savePlatformSettingsByAdmin(config: PlatformConfig) {
        if (!isSuperAdmin) return
        viewModelScope.launch {
            val res = repository.savePlatformConfig(config)
            postMessage(if (res.isSuccess) "Marketplace settings saved." else "Settings save failed.")
        }
    }

    fun submitCustomerComplaint(orderNumber: String, subject: String, details: String) {
        viewModelScope.launch {
            val res = repository.createComplaint(
                customerName = currentUserDisplayName.ifBlank { "Customer" },
                orderNumber = orderNumber.ifBlank { "GENERAL" },
                subject = subject,
                details = details
            )
            postMessage(if (res.isSuccess) "Complaint submitted to Super Admin." else "Failed to submit complaint.")
        }
    }

    fun resolveComplaintByAdmin(complaintId: String, reply: String) {
        if (!isSuperAdmin) return
        viewModelScope.launch {
            val res = repository.resolveComplaintByAdmin(complaintId, "RESOLVED", reply)
            postMessage(if (res.isSuccess) "Complaint marked resolved." else "Failed to resolve complaint.")
        }
    }
}
