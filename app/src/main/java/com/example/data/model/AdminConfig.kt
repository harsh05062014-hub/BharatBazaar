package com.example.data.model

object AdminConfig {
    // Primary Owner Email requested in spec + Runtime AI Studio Owner Email
    val SUPER_ADMIN_EMAILS = setOf(
        "princrohit@gmail.com",
        "princerohit844@gmail.com"
    )

    const val PRIMARY_OWNER_EMAIL = "princrohit@gmail.com"
    const val ADMIN_ALERT_MOBILE = "6204879354"
    const val COUNTRY_NAME = "India"
    const val CURRENCY_SYMBOL = "₹"
    const val CURRENCY_CODE = "INR"
    const val MARKETPLACE_DOMAIN = "bharatbazaar.in"

    fun isSuperAdminEmail(email: String?): Boolean {
        if (email.isNullOrBlank()) return false
        return SUPER_ADMIN_EMAILS.contains(email.trim().lowercase())
    }

    val DEFAULT_SUBSCRIPTION_PLANS = listOf(
        SubscriptionPlanSeed("plan_starter", "STARTER", "Starter", 20.0, 30, 15, 3, 8.0, "Up to 15 products, 3 catalogues, UPI & COD checkout, standard courier access"),
        SubscriptionPlanSeed("plan_basic", "BASIC", "Basic", 40.0, 30, 40, 8, 7.0, "Up to 40 products, 8 catalogues, branded mini-store, CSV bulk upload"),
        SubscriptionPlanSeed("plan_standard", "STANDARD", "Standard", 49.0, 45, 100, 15, 6.0, "Up to 100 products, 15 catalogues, ZIP & Excel import, 5-courier auto-select"),
        SubscriptionPlanSeed("plan_premium", "PREMIUM", "Premium", 100.0, 90, 300, 40, 5.0, "Up to 300 products, 40 catalogues, priority pickups, custom store themes"),
        SubscriptionPlanSeed("plan_business", "BUSINESS", "Business", 200.0, 180, 1000, 120, 4.0, "Up to 1,000 products, 120 catalogues, GST reports, fastest COD remittance"),
        SubscriptionPlanSeed("plan_enterprise", "ENTERPRISE", "Enterprise", 300.0, 365, 10000, 1000, 2.5, "Unlimited scale, 10,000 products, featured homepage slots, dedicated pickup SLA")
    )

    val INDIA_STATES = listOf(
        "Andhra Pradesh", "Assam", "Bihar", "Chhattisgarh", "Delhi", "Goa",
        "Gujarat", "Haryana", "Himachal Pradesh", "Jharkhand", "Karnataka",
        "Kerala", "Madhya Pradesh", "Maharashtra", "Odisha", "Punjab",
        "Rajasthan", "Tamil Nadu", "Telangana", "Uttar Pradesh", "Uttarakhand", "West Bengal"
    )

    val MARKETPLACE_CATEGORIES = listOf(
        "Ethnic Fashion",
        "Handloom & Silk",
        "Electronics",
        "Home & Brass Decor",
        "Jewellery",
        "Footwear & Leather",
        "Beauty & Ayurveda",
        "Kitchen & Ceramics"
    )
}

data class SubscriptionPlanSeed(
    val id: String,
    val code: String,
    val name: String,
    val priceInr: Double,
    val validityDays: Long,
    val productLimit: Long,
    val catalogueLimit: Long,
    val commissionPercent: Double,
    val featuresSummary: String
)
