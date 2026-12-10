package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.NumberFormat
import java.util.Locale

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val mobileVerified: Boolean = false,
    val role: String = "CUSTOMER",
    val addressLine: String = "",
    val city: String = "",
    val state: String = "",
    val pinCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SellerProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val businessName: String = "",
    val fullName: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val gstNumber: String = "",
    val panNumber: String = "",
    val aadhaarLast4: String = "",
    val kycStatus: String = "PENDING",
    val businessAddress: String = "",
    val pickupPinCode: String = "",
    val pickupCity: String = "",
    val pickupState: String = "",
    val bankAccountHolder: String = "",
    val bankAccountNumber: String = "",
    val ifscCode: String = "",
    val subscriptionPlanId: String = "",
    val subscriptionPlanName: String = "",
    val subscriptionPriceInr: Double = 0.0,
    val subscriptionPaid: Boolean = false,
    val approvalStatus: String = "PENDING",
    val otpVerified: Boolean = false,
    val totalEarningsInr: Double = 0.0,
    val pendingSettlementInr: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SellerStore(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val storeSlug: String = "",
    val storeName: String = "",
    val tagline: String = "",
    val description: String = "",
    val themePreset: String = "ROYAL_INDIGO",
    val logoUri: String = "",
    val bannerUri: String = "",
    val contactPhone: String = "",
    val contactEmail: String = "",
    val city: String = "",
    val state: String = "",
    val published: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val shareableUrl: String
        get() = "https://${AdminConfig.MARKETPLACE_DOMAIN}/store/$storeSlug"
}

@Keep
@IgnoreExtraProperties
data class SubscriptionPlan(
    @DocumentId val id: String = "",
    val code: String = "",
    val name: String = "",
    val priceInr: Double = 0.0,
    val validityDays: Long = 30L,
    val productLimit: Long = 15L,
    val catalogueLimit: Long = 3L,
    val commissionPercent: Double = 5.0,
    val featuresSummary: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Catalogue(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val storeSlug: String = "",
    val title: String = "",
    val category: String = "",
    val subcategory: String = "",
    val uploadSource: String = "MANUAL",
    val itemCount: Long = 0L,
    val approvalStatus: String = "DRAFT",
    val adminNotes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val catalogueId: String = "",
    val storeSlug: String = "",
    val storeName: String = "",
    val title: String = "",
    val description: String = "",
    val specifications: String = "",
    val category: String = "",
    val subcategory: String = "",
    val sku: String = "",
    val hsnCode: String = "",
    val gstPercent: Double = 12.0,
    val mrpInr: Double = 0.0,
    val sellingPriceInr: Double = 0.0,
    val stockQty: Long = 0L,
    val weightGrams: Long = 500L,
    val dimensionsCm: String = "20x15x10",
    val variantsSummary: String = "",
    val imageUrl: String = "",
    val pickupPinCode: String = "110001",
    val approvalStatus: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val discountPercent: Int
        get() = if (mrpInr > sellingPriceInr && mrpInr > 0) {
            (((mrpInr - sellingPriceInr) / mrpInr) * 100).toInt()
        } else 0
}

@Keep
@IgnoreExtraProperties
data class MarketplaceOrder(
    @DocumentId val id: String = "",
    val orderNumber: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerMobile: String = "",
    val customerPinCode: String = "",
    val customerAddress: String = "",
    val customerCity: String = "",
    val customerState: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val sellerPickupAddress: String = "",
    val sellerPickupPinCode: String = "",
    val productId: String = "",
    val productTitle: String = "",
    val quantity: Long = 1L,
    val unitPriceInr: Double = 0.0,
    val shippingFeeInr: Double = 0.0,
    val gstAmountInr: Double = 0.0,
    val totalAmountInr: Double = 0.0,
    val paymentMethod: String = "UPI",
    val upiApp: String = "NONE",
    val upiIdOrRef: String = "",
    val paymentStatus: String = "INITIATED",
    val razorpayPaymentId: String = "",
    val orderStatus: String = "PLACED",
    val courierPartner: String = "UNASSIGNED",
    val awbNumber: String = "",
    val trackingUrl: String = "",
    val pickupStatus: String = "PICKUP_PENDING",
    val pickupDate: String = "",
    val pickupBookingId: String = "",
    val codRemitted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AbandonedCheckout(
    @DocumentId val id: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerMobile: String = "",
    val productId: String = "",
    val productTitle: String = "",
    val amountInr: Double = 0.0,
    val paymentMethod: String = "UPI",
    val upiApp: String = "",
    val stage: String = "PAYMENT_INITIATED",
    val failureReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminSmsLog(
    @DocumentId val id: String = "",
    val actorUserId: String = "",
    val adminMobile: String = AdminConfig.ADMIN_ALERT_MOBILE,
    val eventType: String = "NEW_ORDER",
    val customerName: String = "",
    val customerMobile: String = "",
    val orderNumber: String = "",
    val amountInr: Double = 0.0,
    val paymentStatus: String = "",
    val messageBody: String = "",
    val gatewayMode: String = "SANDBOX",
    val deliveryStatus: String = "SANDBOX_LOGGED",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Complaint(
    @DocumentId val id: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val orderNumber: String = "",
    val subject: String = "",
    val details: String = "",
    val status: String = "OPEN",
    val adminReply: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlatformConfig(
    @DocumentId val id: String = "config",
    val heroBannerTitle: String = "Curated Indian Craft & Commerce",
    val heroBannerSubtitle: String = "Verified Indian sellers • Instant UPI & COD • Pan-India 5-Courier Express Delivery",
    val promoStripText: String = "100% India Marketplace • INR (₹) Only • GST Verified Sellers",
    val defaultCommissionPercent: Double = 5.0,
    val autoCourierMode: String = "BALANCED",
    val sandboxMode: Boolean = true,
    val adminAlertMobile: String = AdminConfig.ADMIN_ALERT_MOBILE,
    val featuredCategories: List<String> = AdminConfig.MARKETPLACE_CATEGORIES,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class CourierPartner(val code: String, val displayName: String, val baseRateInr: Double, val etaDays: Int, val slaRating: Double) {
    SHIPROCKET("SHIPROCKET", "Shiprocket", 48.0, 3, 4.7),
    ECOM_EXPRESS("ECOM_EXPRESS", "Ecom Express", 52.0, 4, 4.5),
    XPRESSBEES("XPRESSBEES", "Xpressbees", 45.0, 3, 4.6),
    BLUEDART("BLUEDART", "Blue Dart", 78.0, 2, 4.9),
    DELHIVERY("DELHIVERY", "Delhivery", 50.0, 3, 4.8);

    companion object {
        fun fromCode(code: String): CourierPartner? =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
    }
}

enum class PickupStatus(val code: String, val label: String) {
    PICKUP_PENDING("PICKUP_PENDING", "Pickup Pending"),
    PICKUP_SCHEDULED("PICKUP_SCHEDULED", "Pickup Scheduled"),
    PICKUP_ASSIGNED("PICKUP_ASSIGNED", "Pickup Assigned"),
    PICKUP_ARRIVED("PICKUP_ARRIVED", "Pickup Arrived"),
    PARCEL_PICKED_UP("PARCEL_PICKED_UP", "Parcel Picked Up"),
    PICKUP_FAILED("PICKUP_FAILED", "Pickup Failed"),
    RESCHEDULE_PICKUP("RESCHEDULE_PICKUP", "Reschedule Pickup");

    companion object {
        fun fromCode(code: String): PickupStatus =
            entries.firstOrNull { it.code == code } ?: PICKUP_PENDING
    }
}

object IndiaValidators {
    private val mobileRegex = Regex("^[6-9][0-9]{9}$")
    private val pinRegex = Regex("^[1-9][0-9]{5}$")
    private val gstRegex = Regex("^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$")
    private val panRegex = Regex("^[A-Z]{5}[0-9]{4}[A-Z]$")
    private val ifscRegex = Regex("^[A-Z]{4}0[A-Z0-9]{6}$")
    private val slugRegex = Regex("^[a-z0-9-]+$")
    private val inrFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    fun isValidIndianMobile(mobile: String): Boolean = mobileRegex.matches(mobile.trim())
    fun isValidIndianPin(pin: String): Boolean = pinRegex.matches(pin.trim())
    fun isValidGst(gst: String): Boolean = gst.trim().uppercase().let { it.length in 10..20 && (gstRegex.matches(it) || it.length == 15) }
    fun isValidPan(pan: String): Boolean = panRegex.matches(pan.trim().uppercase())
    fun isValidIfsc(ifsc: String): Boolean = ifscRegex.matches(ifsc.trim().uppercase())
    fun sanitizeSlug(input: String): String =
        input.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').take(50).ifBlank { "store" }

    fun isValidSlug(slug: String): Boolean = slug.length in 2..60 && slugRegex.matches(slug)

    fun formatInr(amount: Double): String {
        return try {
            inrFormat.format(amount).replace("INR", "₹").replace(".00", "")
        } catch (_: Exception) {
            "₹${"%.2f".format(amount)}"
        }
    }

    fun cityStateForPin(pin: String): Pair<String, String> {
        if (!isValidIndianPin(pin)) return "India" to "India"
        return when (pin.take(2)) {
            "11" -> "New Delhi" to "Delhi"
            "12", "13" -> "Gurugram" to "Haryana"
            "14", "15" -> "Ludhiana" to "Punjab"
            "20", "22" -> "Lucknow" to "Uttar Pradesh"
            "30", "31" -> "Jaipur" to "Rajasthan"
            "38", "39" -> "Ahmedabad" to "Gujarat"
            "40", "41" -> "Mumbai" to "Maharashtra"
            "45", "46" -> "Indore" to "Madhya Pradesh"
            "50", "51" -> "Hyderabad" to "Telangana"
            "56", "57" -> "Bengaluru" to "Karnataka"
            "60", "62" -> "Chennai" to "Tamil Nadu"
            "68", "69" -> "Kochi" to "Kerala"
            "70", "71" -> "Kolkata" to "West Bengal"
            "75" -> "Bhubaneswar" to "Odisha"
            "80", "81", "82", "83" -> "Patna" to "Bihar"
            else -> "Tier-2 City ($pin)" to "India"
        }
    }
}
