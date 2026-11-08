package com.shopease.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.shopease.app.data.model.Order
import com.shopease.app.data.model.OrderItem

// Each order belongs to one user (by email) and keeps a snapshot of the items bought.
@Entity(tableName = "orders", indices = [Index(value = ["userEmail"])])
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userEmail: String,
    val items: List<OrderItem>,
    val itemCount: Int,
    val subtotal: Double,
    val gst: Double,
    val shipping: Double,
    val total: Double,
    val placedAt: Long,
    val discount: Double = 0.0,
    val couponCode: String? = null,
    val deliveryAddress: String = "",
    val billingAddress: String = "",
    val paymentMethod: String = ""
)

fun OrderEntity.toOrder(): Order = Order(
    orderId = id,
    items = items,
    itemCount = itemCount,
    subtotal = subtotal,
    gst = gst,
    shipping = shipping,
    total = total,
    placedAt = placedAt,
    discount = discount,
    couponCode = couponCode,
    deliveryAddress = deliveryAddress,
    billingAddress = billingAddress,
    paymentMethod = paymentMethod
)

// Room stores only simple types, so the item list is saved as a JSON string.
class OrderItemsConverter {

    private val gson = Gson()
    private val listType = object : TypeToken<List<OrderItem>>() {}.type

    @TypeConverter
    fun fromItems(items: List<OrderItem>): String = gson.toJson(items)

    @TypeConverter
    fun toItems(json: String): List<OrderItem> = gson.fromJson(json, listType) ?: emptyList()
}
