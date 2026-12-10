package com.example.data.firebase

import android.content.Context
import com.example.R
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
import com.example.data.util.ParsedCatalogueProduct
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class MarketplaceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("User must be signed in with Google.")

    private fun isOwnerSession(): Boolean =
        AdminConfig.isSuperAdminEmail(auth.currentUser?.email)

    private inline fun <reified T> Flow<List<T>>.withSafeErrorLogging(path: String, uid: String): Flow<List<T>> =
        catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val toLog = fsError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, OperationType.LIST, path)
            }
            throw error
        }

    // --- User Profile ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else null
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(
        fullName: String,
        email: String,
        mobileNumber: String = "9876543210",
        pinCode: String = "110001",
        addressLine: String = "India",
        city: String = "New Delhi",
        state: String = "Delhi",
        mobileVerified: Boolean = false
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            val safeMobile = if (IndiaValidators.isValidIndianMobile(mobileNumber)) mobileNumber else "9876543210"
            val safePin = if (IndiaValidators.isValidIndianPin(pinCode)) pinCode else "110001"
            val role = if (AdminConfig.isSuperAdminEmail(email)) "OWNER" else "CUSTOMER"
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "fullName" to fullName.trim().ifBlank { "BharatBazaar User" }.take(100),
                    "email" to email.trim().take(150),
                    "mobileNumber" to safeMobile,
                    "mobileVerified" to mobileVerified,
                    "role" to role,
                    "addressLine" to addressLine.take(300),
                    "city" to city.take(80),
                    "state" to state.take(80),
                    "pinCode" to safePin,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val update = mapOf(
                    "fullName" to fullName.trim().ifBlank { "BharatBazaar User" }.take(100),
                    "mobileNumber" to safeMobile,
                    "mobileVerified" to mobileVerified,
                    "addressLine" to addressLine.take(300),
                    "city" to city.take(80),
                    "state" to state.take(80),
                    "pinCode" to safePin,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(update).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Platform Config & Subscription Plans ---

    fun observePlatformConfig(): Flow<PlatformConfig> = flow {
        val path = "platformSettings/config"
        emitAll(
            db.collection("platformSettings").document("config")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(PlatformConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: PlatformConfig()
                    } else {
                        PlatformConfig()
                    }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    emit(PlatformConfig())
                }
        )
    }

    suspend fun savePlatformConfig(config: PlatformConfig): Result<Unit> {
        val path = "platformSettings/config"
        return try {
            requireUserId()
            val payload = mapOf(
                "heroBannerTitle" to config.heroBannerTitle.trim().take(120).ifBlank { "BharatBazaar India" },
                "heroBannerSubtitle" to config.heroBannerSubtitle.trim().take(240),
                "promoStripText" to config.promoStripText.trim().take(160),
                "defaultCommissionPercent" to config.defaultCommissionPercent.coerceIn(0.0, 50.0),
                "autoCourierMode" to config.autoCourierMode,
                "sandboxMode" to config.sandboxMode,
                "adminAlertMobile" to AdminConfig.ADMIN_ALERT_MOBILE,
                "featuredCategories" to config.featuredCategories.take(12),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("platformSettings").document("config").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeSubscriptionPlans(isAdmin: Boolean): Flow<List<SubscriptionPlan>> = flow {
        val uid = requireUserId()
        val query = if (isAdmin) {
            db.collection("subscriptionPlans")
        } else {
            db.collection("subscriptionPlans").whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(SubscriptionPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.priceInr }
                }
                .withSafeErrorLogging("subscriptionPlans", uid)
        )
    }

    suspend fun seedDefaultSubscriptionPlansIfOwner(): Result<Unit> {
        if (!isOwnerSession()) return Result.success(Unit)
        return try {
            val existing = db.collection("subscriptionPlans").get().await()
            if (existing.isEmpty) {
                for (seed in AdminConfig.DEFAULT_SUBSCRIPTION_PLANS) {
                    val payload = mapOf(
                        "code" to seed.code,
                        "name" to seed.name,
                        "priceInr" to seed.priceInr,
                        "validityDays" to seed.validityDays,
                        "productLimit" to seed.productLimit,
                        "catalogueLimit" to seed.catalogueLimit,
                        "commissionPercent" to seed.commissionPercent,
                        "featuresSummary" to seed.featuresSummary,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    db.collection("subscriptionPlans").document(seed.id).set(payload).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "subscriptionPlans")
            Result.failure(e)
        }
    }

    suspend fun updateSubscriptionPlan(
        planId: String,
        priceInr: Double,
        validityDays: Long,
        productLimit: Long,
        catalogueLimit: Long,
        commissionPercent: Double,
        featuresSummary: String,
        active: Boolean
    ): Result<Unit> {
        val path = "subscriptionPlans/$planId"
        return try {
            requireUserId()
            db.collection("subscriptionPlans").document(planId).update(
                mapOf(
                    "priceInr" to priceInr.coerceIn(0.0, 100000.0),
                    "validityDays" to validityDays.coerceIn(1L, 3650L),
                    "productLimit" to productLimit.coerceIn(1L, 1000000L),
                    "catalogueLimit" to catalogueLimit.coerceIn(1L, 100000L),
                    "commissionPercent" to commissionPercent.coerceIn(0.0, 50.0),
                    "featuresSummary" to featuresSummary.trim().take(400),
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Sellers ---

    fun observeMySellerProfile(userId: String): Flow<SellerProfile?> = flow {
        val path = "sellers/$userId"
        emitAll(
            db.collection("sellers").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(SellerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else null
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllSellersForAdmin(): Flow<List<SellerProfile>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("sellers")
                .snapshots()
                .map { snap -> snap.toObjects(SellerProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .withSafeErrorLogging("sellers", uid)
        )
    }

    suspend fun registerSeller(
        businessName: String,
        fullName: String,
        email: String,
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
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "sellers/$uid"
        return try {
            require(IndiaValidators.isValidIndianMobile(mobileNumber)) { "Enter a valid 10-digit Indian mobile number." }
            require(IndiaValidators.isValidIndianPin(pickupPinCode)) { "Enter a valid 6-digit Indian pickup PIN code." }
            require(IndiaValidators.isValidGst(gstNumber)) { "Enter a valid GST Number (10-20 chars)." }
            require(IndiaValidators.isValidPan(panNumber)) { "Enter a valid 10-character PAN Card number." }
            require(aadhaarLast4.length == 4 && aadhaarLast4.all { it.isDigit() }) { "Enter valid last 4 digits of Aadhaar for KYC." }
            require(IndiaValidators.isValidIfsc(ifscCode)) { "Enter a valid 11-character Indian IFSC code." }

            val isOwner = AdminConfig.isSuperAdminEmail(email)
            val (city, state) = IndiaValidators.cityStateForPin(pickupPinCode)
            val payload = mapOf(
                "userId" to uid,
                "businessName" to businessName.trim().take(120),
                "fullName" to fullName.trim().take(100),
                "email" to email.trim().take(150),
                "mobileNumber" to mobileNumber.trim(),
                "gstNumber" to gstNumber.trim().uppercase(),
                "panNumber" to panNumber.trim().uppercase(),
                "aadhaarLast4" to aadhaarLast4.trim(),
                "kycStatus" to if (isOwner) "VERIFIED" else "PENDING",
                "businessAddress" to businessAddress.trim().take(300),
                "pickupPinCode" to pickupPinCode.trim(),
                "pickupCity" to city,
                "pickupState" to state,
                "bankAccountHolder" to bankAccountHolder.trim().take(100),
                "bankAccountNumber" to bankAccountNumber.trim().take(24),
                "ifscCode" to ifscCode.trim().uppercase(),
                "subscriptionPlanId" to plan.id.ifBlank { plan.code },
                "subscriptionPlanName" to if (isOwner) "Owner Lifetime FREE" else plan.name,
                "subscriptionPriceInr" to if (isOwner) 0.0 else plan.priceInr,
                "subscriptionPaid" to true,
                "approvalStatus" to if (isOwner) "APPROVED" else "PENDING",
                "otpVerified" to otpVerified,
                "totalEarningsInr" to 0.0,
                "pendingSettlementInr" to 0.0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("sellers").document(uid).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSellerApprovalByAdmin(
        sellerId: String,
        approvalStatus: String,
        kycStatus: String
    ): Result<Unit> {
        val path = "sellers/$sellerId"
        return try {
            requireUserId()
            db.collection("sellers").document(sellerId).update(
                mapOf(
                    "approvalStatus" to approvalStatus,
                    "kycStatus" to kycStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Seller Mini-Stores ("Create Your Own Store") ---

    fun observePublishedStores(): Flow<List<SellerStore>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("stores")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap -> snap.toObjects(SellerStore::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .withSafeErrorLogging("stores", uid)
        )
    }

    fun observeAllStoresForAdmin(): Flow<List<SellerStore>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("stores")
                .snapshots()
                .map { snap -> snap.toObjects(SellerStore::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .withSafeErrorLogging("stores", uid)
        )
    }

    fun observeMyStore(sellerId: String): Flow<SellerStore?> = flow {
        val path = "stores/$sellerId"
        emitAll(
            db.collection("stores").document(sellerId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(SellerStore::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else null
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == sellerId) {
                        handleFirestoreError(fsError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveSellerStore(
        storeName: String,
        storeSlug: String,
        tagline: String,
        description: String,
        themePreset: String,
        contactPhone: String,
        contactEmail: String,
        city: String,
        state: String,
        logoUri: String,
        bannerUri: String,
        published: Boolean
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "stores/$uid"
        return try {
            val cleanSlug = IndiaValidators.sanitizeSlug(storeSlug.ifBlank { storeName })
            require(IndiaValidators.isValidSlug(cleanSlug)) { "Store URL slug must be lowercase letters, numbers, or hyphens." }
            require(IndiaValidators.isValidIndianMobile(contactPhone)) { "Enter a valid 10-digit Indian contact number." }
            val docRef = db.collection("stores").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "sellerId" to uid,
                    "storeSlug" to cleanSlug,
                    "storeName" to storeName.trim().take(100),
                    "tagline" to tagline.trim().take(160),
                    "description" to description.trim().take(600),
                    "themePreset" to themePreset,
                    "logoUri" to logoUri.take(500),
                    "bannerUri" to bannerUri.take(500),
                    "contactPhone" to contactPhone.trim(),
                    "contactEmail" to contactEmail.trim().take(150),
                    "city" to city.trim().take(80),
                    "state" to state.trim().take(80),
                    "published" to published,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "storeSlug" to cleanSlug,
                        "storeName" to storeName.trim().take(100),
                        "tagline" to tagline.trim().take(160),
                        "description" to description.trim().take(600),
                        "themePreset" to themePreset,
                        "logoUri" to logoUri.take(500),
                        "bannerUri" to bannerUri.take(500),
                        "contactPhone" to contactPhone.trim(),
                        "contactEmail" to contactEmail.trim().take(150),
                        "city" to city.trim().take(80),
                        "state" to state.trim().take(80),
                        "published" to published,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Catalogues & Products ---

    fun observeSellerCatalogues(sellerId: String): Flow<List<Catalogue>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("catalogues")
                .whereEqualTo("sellerId", sellerId)
                .snapshots()
                .map { snap -> snap.toObjects(Catalogue::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .withSafeErrorLogging("catalogues", uid)
        )
    }

    fun observeAllCataloguesForAdmin(): Flow<List<Catalogue>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("catalogues")
                .snapshots()
                .map { snap -> snap.toObjects(Catalogue::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .withSafeErrorLogging("catalogues", uid)
        )
    }

    fun observeApprovedProducts(): Flow<List<Product>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("products")
                .whereEqualTo("approvalStatus", "APPROVED")
                .snapshots()
                .map { snap -> snap.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .withSafeErrorLogging("products", uid)
        )
    }

    fun observeSellerProducts(sellerId: String): Flow<List<Product>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("products")
                .whereEqualTo("sellerId", sellerId)
                .snapshots()
                .map { snap -> snap.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .withSafeErrorLogging("products", uid)
        )
    }

    fun observeAllProductsForAdmin(): Flow<List<Product>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("products")
                .snapshots()
                .map { snap -> snap.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .withSafeErrorLogging("products", uid)
        )
    }

    suspend fun uploadCatalogueWithProducts(
        sellerName: String,
        storeSlug: String,
        pickupPinCode: String,
        catalogueTitle: String,
        category: String,
        subcategory: String,
        uploadSource: String,
        items: List<ParsedCatalogueProduct>,
        submitForApproval: Boolean
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val catRef = db.collection("catalogues").document()
        return try {
            require(items.isNotEmpty()) { "Add at least one product to upload a catalogue." }
            val safePin = if (IndiaValidators.isValidIndianPin(pickupPinCode)) pickupPinCode else "110001"
            val isOwner = isOwnerSession()
            val catStatus = when {
                isOwner && submitForApproval -> "APPROVED"
                submitForApproval -> "SUBMITTED"
                else -> "DRAFT"
            }
            val prodStatus = if (isOwner && submitForApproval) "APPROVED" else "PENDING"

            val catPayload = mapOf(
                "sellerId" to uid,
                "sellerName" to sellerName.trim().take(120).ifBlank { "Indian Seller" },
                "storeSlug" to IndiaValidators.sanitizeSlug(storeSlug.ifBlank { sellerName }),
                "title" to catalogueTitle.trim().take(140),
                "category" to category.trim().take(80),
                "subcategory" to subcategory.trim().take(80).ifBlank { "General" },
                "uploadSource" to uploadSource,
                "itemCount" to items.size.toLong(),
                "approvalStatus" to catStatus,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            catRef.set(catPayload).await()

            for (item in items) {
                val prodRef = db.collection("products").document()
                val mrp = item.mrpInr.coerceAtLeast(1.0)
                val selling = item.sellingPriceInr.coerceIn(1.0, mrp)
                val prodPayload = mapOf(
                    "sellerId" to uid,
                    "catalogueId" to catRef.id,
                    "storeSlug" to IndiaValidators.sanitizeSlug(storeSlug.ifBlank { sellerName }),
                    "storeName" to sellerName.trim().take(120).ifBlank { "Indian Seller" },
                    "title" to item.title.trim().take(160),
                    "description" to item.description.trim().take(1500),
                    "specifications" to item.specifications.trim().take(1000),
                    "category" to item.category.trim().take(80),
                    "subcategory" to item.subcategory.trim().take(80).ifBlank { "General" },
                    "sku" to item.sku.trim().take(64).ifBlank { "SKU-${prodRef.id.take(6)}" },
                    "hsnCode" to item.hsnCode.trim().take(12).ifBlank { "6204" },
                    "gstPercent" to item.gstPercent.coerceIn(0.0, 28.0),
                    "mrpInr" to mrp,
                    "sellingPriceInr" to selling,
                    "stockQty" to item.stockQty.coerceIn(0L, 1000000L),
                    "weightGrams" to item.weightGrams.coerceIn(10L, 500000L),
                    "dimensionsCm" to item.dimensionsCm.trim().take(60),
                    "variantsSummary" to item.variantsSummary.trim().take(300),
                    "imageUrl" to item.imageUrl.trim().take(500),
                    "pickupPinCode" to safePin,
                    "approvalStatus" to prodStatus,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                prodRef.set(prodPayload).await()
            }
            Result.success(catRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, catRef.path)
            Result.failure(e)
        }
    }

    suspend fun duplicateCatalogue(catalogue: Catalogue): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            val newCatRef = db.collection("catalogues").document()
            val payload = mapOf(
                "sellerId" to uid,
                "sellerName" to catalogue.sellerName,
                "storeSlug" to catalogue.storeSlug,
                "title" to "${catalogue.title} (Copy)".take(140),
                "category" to catalogue.category,
                "subcategory" to catalogue.subcategory,
                "uploadSource" to catalogue.uploadSource,
                "itemCount" to catalogue.itemCount,
                "approvalStatus" to "DRAFT",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            newCatRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "catalogues")
            Result.failure(e)
        }
    }

    suspend fun deleteCatalogue(catalogueId: String): Result<Unit> {
        val path = "catalogues/$catalogueId"
        return try {
            requireUserId()
            db.collection("catalogues").document(catalogueId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun approveCatalogueByAdmin(catalogueId: String, approvalStatus: String, notes: String): Result<Unit> {
        val path = "catalogues/$catalogueId"
        return try {
            requireUserId()
            db.collection("catalogues").document(catalogueId).update(
                mapOf(
                    "approvalStatus" to approvalStatus,
                    "adminNotes" to notes.trim().take(400),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val prodStatus = when (approvalStatus) {
                "APPROVED" -> "APPROVED"
                "REJECTED" -> "REJECTED"
                else -> "PENDING"
            }
            val linkedProducts = db.collection("products")
                .whereEqualTo("catalogueId", catalogueId)
                .get()
                .await()
            for (doc in linkedProducts.documents) {
                doc.reference.update(
                    mapOf("approvalStatus" to prodStatus, "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProductApprovalByAdmin(productId: String, approvalStatus: String): Result<Unit> {
        val path = "products/$productId"
        return try {
            requireUserId()
            db.collection("products").document(productId).update(
                mapOf("approvalStatus" to approvalStatus, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Orders, Shipping, Pickup Management ---

    fun observeCustomerOrders(customerId: String): Flow<List<MarketplaceOrder>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("orders")
                .whereEqualTo("customerId", customerId)
                .snapshots()
                .map { snap -> snap.toObjects(MarketplaceOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .withSafeErrorLogging("orders", uid)
        )
    }

    fun observeSellerOrders(sellerId: String): Flow<List<MarketplaceOrder>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("orders")
                .whereEqualTo("sellerId", sellerId)
                .snapshots()
                .map { snap -> snap.toObjects(MarketplaceOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .withSafeErrorLogging("orders", uid)
        )
    }

    fun observeAllOrdersForAdmin(): Flow<List<MarketplaceOrder>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("orders")
                .snapshots()
                .map { snap -> snap.toObjects(MarketplaceOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .withSafeErrorLogging("orders", uid)
        )
    }

    suspend fun createOrder(order: MarketplaceOrder): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("orders").document()
        return try {
            val payload = mapOf(
                "orderNumber" to order.orderNumber,
                "customerId" to uid,
                "customerName" to order.customerName.trim().take(100),
                "customerMobile" to order.customerMobile.trim(),
                "customerPinCode" to order.customerPinCode.trim(),
                "customerAddress" to order.customerAddress.trim().take(300),
                "customerCity" to order.customerCity.trim().take(80),
                "customerState" to order.customerState.trim().take(80),
                "sellerId" to order.sellerId,
                "sellerName" to order.sellerName.trim().take(120),
                "sellerPickupAddress" to order.sellerPickupAddress.trim().take(300),
                "sellerPickupPinCode" to order.sellerPickupPinCode.trim(),
                "productId" to order.productId,
                "productTitle" to order.productTitle.trim().take(160),
                "quantity" to order.quantity.coerceIn(1L, 1000L),
                "unitPriceInr" to order.unitPriceInr.coerceAtLeast(1.0),
                "shippingFeeInr" to order.shippingFeeInr.coerceAtLeast(0.0),
                "gstAmountInr" to order.gstAmountInr.coerceAtLeast(0.0),
                "totalAmountInr" to order.totalAmountInr.coerceAtLeast(1.0),
                "paymentMethod" to order.paymentMethod,
                "upiApp" to order.upiApp.take(32),
                "upiIdOrRef" to order.upiIdOrRef.take(100),
                "paymentStatus" to order.paymentStatus,
                "razorpayPaymentId" to order.razorpayPaymentId.take(100),
                "orderStatus" to "PLACED",
                "courierPartner" to order.courierPartner,
                "awbNumber" to order.awbNumber.take(64),
                "trackingUrl" to order.trackingUrl.take(300),
                "pickupStatus" to order.pickupStatus,
                "pickupDate" to order.pickupDate.take(40),
                "pickupBookingId" to order.pickupBookingId.take(80),
                "codRemitted" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateOrderWorkflow(
        orderId: String,
        orderStatus: String? = null,
        courierPartner: CourierPartner? = null,
        awbNumber: String? = null,
        trackingUrl: String? = null,
        pickupStatus: PickupStatus? = null,
        pickupDate: String? = null,
        pickupBookingId: String? = null,
        paymentStatus: String? = null,
        codRemitted: Boolean? = null
    ): Result<Unit> {
        val path = "orders/$orderId"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            orderStatus?.let { updates["orderStatus"] = it }
            courierPartner?.let { updates["courierPartner"] = it.code }
            awbNumber?.let { updates["awbNumber"] = it.take(64) }
            trackingUrl?.let { updates["trackingUrl"] = it.take(300) }
            pickupStatus?.let { updates["pickupStatus"] = it.code }
            pickupDate?.let { updates["pickupDate"] = it.take(40) }
            pickupBookingId?.let { updates["pickupBookingId"] = it.take(80) }
            paymentStatus?.let { updates["paymentStatus"] = it }
            codRemitted?.let { updates["codRemitted"] = it }

            db.collection("orders").document(orderId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Abandoned Checkouts & Admin SMS Logs (6204879354) ---

    suspend fun logAbandonedCheckout(
        customerName: String,
        customerMobile: String,
        productId: String,
        productTitle: String,
        amountInr: Double,
        paymentMethod: String,
        upiApp: String,
        stage: String,
        failureReason: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("abandonedCheckouts").document()
        return try {
            val payload = mapOf(
                "customerId" to uid,
                "customerName" to customerName.trim().take(100),
                "customerMobile" to customerMobile.trim(),
                "productId" to productId,
                "productTitle" to productTitle.trim().take(160),
                "amountInr" to amountInr.coerceAtLeast(1.0),
                "paymentMethod" to paymentMethod.take(20),
                "upiApp" to upiApp.take(32),
                "stage" to stage,
                "failureReason" to failureReason.take(240),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeAbandonedCheckoutsForAdmin(): Flow<List<AbandonedCheckout>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("abandonedCheckouts")
                .snapshots()
                .map { snap -> snap.toObjects(AbandonedCheckout::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .withSafeErrorLogging("abandonedCheckouts", uid)
        )
    }

    suspend fun recordAdminSmsLog(
        eventType: String,
        customerName: String,
        customerMobile: String,
        orderNumber: String,
        amountInr: Double,
        paymentStatus: String,
        messageBody: String,
        gatewayMode: String,
        deliveryStatus: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("adminSmsLogs").document()
        return try {
            val payload = mapOf(
                "actorUserId" to uid,
                "adminMobile" to AdminConfig.ADMIN_ALERT_MOBILE,
                "eventType" to eventType,
                "customerName" to customerName.trim().take(100).ifBlank { "Customer" },
                "customerMobile" to if (IndiaValidators.isValidIndianMobile(customerMobile)) customerMobile.trim() else "9876543210",
                "orderNumber" to orderNumber.trim().take(40).ifBlank { "ORD-NA" },
                "amountInr" to amountInr.coerceAtLeast(0.0),
                "paymentStatus" to paymentStatus.trim().take(40).ifBlank { "INFO" },
                "messageBody" to messageBody.trim().take(500),
                "gatewayMode" to gatewayMode,
                "deliveryStatus" to deliveryStatus,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeAdminSmsLogsForAdmin(): Flow<List<AdminSmsLog>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("adminSmsLogs")
                .snapshots()
                .map { snap -> snap.toObjects(AdminSmsLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .withSafeErrorLogging("adminSmsLogs", uid)
        )
    }

    // --- Complaints ---

    fun observeCustomerComplaints(customerId: String): Flow<List<Complaint>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("complaints")
                .whereEqualTo("customerId", customerId)
                .snapshots()
                .map { snap -> snap.toObjects(Complaint::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .withSafeErrorLogging("complaints", uid)
        )
    }

    fun observeAllComplaintsForAdmin(): Flow<List<Complaint>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("complaints")
                .snapshots()
                .map { snap -> snap.toObjects(Complaint::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .withSafeErrorLogging("complaints", uid)
        )
    }

    suspend fun createComplaint(customerName: String, orderNumber: String, subject: String, details: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("complaints").document()
        return try {
            val payload = mapOf(
                "customerId" to uid,
                "customerName" to customerName.trim().take(100),
                "orderNumber" to orderNumber.trim().take(40),
                "subject" to subject.trim().take(120),
                "details" to details.trim().take(1000),
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun resolveComplaintByAdmin(complaintId: String, status: String, adminReply: String): Result<Unit> {
        val path = "complaints/$complaintId"
        return try {
            requireUserId()
            db.collection("complaints").document(complaintId).update(
                mapOf(
                    "status" to status,
                    "adminReply" to adminReply.trim().take(600),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeAllUsersForAdmin(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap -> snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .withSafeErrorLogging("users", uid)
        )
    }
}
