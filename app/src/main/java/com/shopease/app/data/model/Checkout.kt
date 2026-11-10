package com.shopease.app.data.model

import kotlin.math.min
import kotlin.math.round

// Payment is simulated: no real money moves in this POC
enum class PaymentMethod(val label: String) {
    CASH_ON_DELIVERY("Cash on delivery"),
    UPI("UPI"),
    CARD("Credit / Debit card")
}

// Result of trying a coupon code
sealed interface CouponResult {
    data class Applied(
        val code: String,
        val discount: Double,
        val freeShipping: Boolean,
        val message: String
    ) : CouponResult

    data class Invalid(val message: String) : CouponResult
}

data class Coupon(val code: String, val description: String)

// Totals shown on the Checkout screen and saved with the order
data class CheckoutSummary(
    val itemCount: Int,
    val subtotal: Double,
    val discount: Double,
    val gst: Double,
    val shipping: Double
) {
    val grandTotal: Double get() = subtotal - discount + gst + shipping
}

// Everything the user chose on the Checkout screen
data class CheckoutDetails(
    val deliveryAddress: Address,
    val billingAddress: Address,
    val paymentMethod: PaymentMethod,
    val coupon: CouponResult.Applied?
)

// Business rules for coupons and checkout totals (plain Kotlin, easy to unit test)
object CouponCalculator {

    const val PERCENT_CODE = "SHOPEASE10"
    const val FLAT_CODE = "FLAT100"
    const val FREE_SHIPPING_CODE = "FREESHIP"

    private const val PERCENT_RATE = 0.10
    private const val PERCENT_MAX_DISCOUNT = 500.0
    private const val FLAT_DISCOUNT = 100.0
    private const val FLAT_MIN_ORDER = 999.0

    // Shown on the Checkout screen so the user knows which codes exist
    val availableCoupons = listOf(
        Coupon(PERCENT_CODE, "10% off, up to ₹500"),
        Coupon(FLAT_CODE, "₹100 off on orders of ₹999 or more"),
        Coupon(FREE_SHIPPING_CODE, "Free shipping on any order")
    )

    fun apply(code: String, subtotal: Double): CouponResult {
        val cleanCode = code.trim().uppercase()
        return when (cleanCode) {
            "" -> CouponResult.Invalid("Please enter a coupon code.")
            PERCENT_CODE -> {
                val discount = min(round(subtotal * PERCENT_RATE), PERCENT_MAX_DISCOUNT)
                CouponResult.Applied(
                    cleanCode,
                    discount,
                    freeShipping = false,
                    message = "10% discount applied."
                )
            }

            FLAT_CODE ->
                if (subtotal < FLAT_MIN_ORDER) {
                    CouponResult.Invalid("FLAT100 is valid on orders of ₹999 or more.")
                } else {
                    CouponResult.Applied(
                        cleanCode,
                        FLAT_DISCOUNT,
                        freeShipping = false,
                        message = "₹100 discount applied."
                    )
                }

            FREE_SHIPPING_CODE ->
                CouponResult.Applied(
                    cleanCode,
                    0.0,
                    freeShipping = true,
                    message = "Free shipping applied."
                )

            else -> CouponResult.Invalid("This coupon code is not valid.")
        }
    }

    // GST is charged on the price after the discount; free shipping still follows the ₹999 rule
    fun summarize(items: List<CartItem>, coupon: CouponResult.Applied?): CheckoutSummary {
        val cart = CartCalculator.summarize(items)
        val discount = min(coupon?.discount ?: 0.0, cart.totalPrice)
        val taxable = cart.totalPrice - discount
        val shipping = if (coupon?.freeShipping == true) 0.0 else CartCalculator.shippingFor(
            cart.totalPrice,
            cart.itemCount
        )
        return CheckoutSummary(
            itemCount = cart.itemCount,
            subtotal = cart.totalPrice,
            discount = discount,
            gst = CartCalculator.gstOn(taxable),
            shipping = shipping
        )
    }
}

// One line of text, saved with the order: "Raj Bose, 12 MG Road, Kolkata, West Bengal - 700001, Phone: 9876543210"
fun Address.toDisplayText(): String =
    "$fullName, $line, $city, $state - $pincode, Phone: $phone"
