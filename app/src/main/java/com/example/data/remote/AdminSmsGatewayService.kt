package com.example.data.remote

import com.example.BuildConfig
import com.example.data.model.AdminConfig
import com.example.data.model.IndiaValidators
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

data class Fast2SmsRequest(
    val route: String = "q",
    val message: String,
    val language: String = "english",
    val flash: Int = 0,
    val numbers: String
)

data class Fast2SmsResponse(
    val return_status: Boolean? = null,
    val request_id: String? = null
)

interface Fast2SmsGatewayApi {
    @POST("bulkV2")
    suspend fun sendSms(
        @Header("authorization") apiKey: String,
        @Header("Content-Type") contentType: String = "application/json",
        @Body request: Fast2SmsRequest
    ): Response<Map<String, Any>>
}

data class SmsDispatchResult(
    val adminMobile: String,
    val messageBody: String,
    val gatewayMode: String,
    val deliveryStatus: String
)

class AdminSmsGatewayService {
    private val apiKey: String = BuildConfig.SMS_GATEWAY_API_KEY

    val isLiveConfigured: Boolean
        get() = apiKey.isNotBlank() && !apiKey.startsWith("YOUR_")

    private val api: Fast2SmsGatewayApi by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://www.fast2sms.com/dev/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(Fast2SmsGatewayApi::class.java)
    }

    /**
     * Dispatches SMS strictly to the registered Owner mobile number (6204879354)
     * with Customer Name, Mobile Number, Order ID, Payment Amount (INR), and Payment Status.
     */
    suspend fun notifyAdmin(
        eventType: String,
        customerName: String,
        customerMobile: String,
        orderNumber: String,
        amountInr: Double,
        paymentStatus: String
    ): SmsDispatchResult = withContext(Dispatchers.IO) {
        val targetMobile = AdminConfig.ADMIN_ALERT_MOBILE
        val header = when (eventType) {
            "PAYMENT_SUCCESS" -> "UPI PAYMENT SUCCESS"
            "PAYMENT_FAILED" -> "PAYMENT FAILED ALERT"
            "ORDER_CANCELLED" -> "ORDER CANCELLED ALERT"
            "ABANDONED_PAYMENT" -> "INCOMPLETE CHECKOUT"
            else -> "NEW ORDER ALERT"
        }
        val formattedAmt = IndiaValidators.formatInr(amountInr)
        val messageBody = buildString {
            append("[BharatBazaar $header] ")
            append("Customer: $customerName | ")
            append("Mobile: +91-$customerMobile | ")
            append("Order ID: $orderNumber | ")
            append("Amount: $formattedAmt | ")
            append("Payment Status: $paymentStatus")
        }

        if (isLiveConfigured) {
            val status = try {
                val resp = api.sendSms(
                    apiKey = apiKey,
                    request = Fast2SmsRequest(
                        message = messageBody,
                        numbers = targetMobile
                    )
                )
                if (resp.isSuccessful) "SENT" else "FAILED"
            } catch (_: Exception) {
                "FAILED"
            }
            return@withContext SmsDispatchResult(
                adminMobile = targetMobile,
                messageBody = messageBody,
                gatewayMode = "LIVE",
                deliveryStatus = status
            )
        }

        SmsDispatchResult(
            adminMobile = targetMobile,
            messageBody = messageBody,
            gatewayMode = "SANDBOX",
            deliveryStatus = "SANDBOX_LOGGED"
        )
    }
}
