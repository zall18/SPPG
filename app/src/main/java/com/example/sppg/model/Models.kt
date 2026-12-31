package com.example.sppg.model

import com.example.sppg.utils.str
import org.json.JSONObject

/*
 * ========================================================================================
 * VERSI SPEED LKS (AKTIF) — HANYA ~20 BARIS!
 * ========================================================================================
 * KENAPA MENDING DIPANGKAS?
 * - Di versi penuh PDF kita membuat 10 data class + 10 fungsi fromJson() (~240 baris!).
 * - Padahal saat lomba LKS, halaman Login, Dashboard, dan Detail cuma menampilkan data sekali
 *   sehingga bisa langsung baca JSONObject (contoh: data.optInt("total_orders")).
 * - Kita HANYA butuh:
 *   1. OrderStatus -> konstanta string supaya tidak typo huruf besar/kecil ("Diproses" != "diproses").
 *   2. data class Order -> dipakai sebagai tipe List<Order> di RecyclerView OrderAdapter.
 * - Hemat ~220 baris kode tanpa mengurangi 1 pun fitur!
 */

object OrderStatus {
    const val PENDING = "Pending"
    const val PROCESSING = "Diproses"
    const val SHIPPED = "Dikirim"
    val ALL = listOf(PENDING, PROCESSING, SHIPPED)
}

/** Hanya 1 model yang benar-benar diperlukan untuk item RecyclerView di OrderAdapter. */
data class Order(
    val id: Int,
    val orderNumber: String,
    val orderDate: String,
    val requiredDate: String,
    val status: String,
    val totalItems: Int,
    val schoolName: String
) {
    companion object {
        fun fromJson(j: JSONObject) = Order(
            id = j.optInt("id"),
            orderNumber = j.str("order_number"),
            orderDate = j.str("order_date"),
            requiredDate = j.str("required_date"),
            status = j.str("status"),
            totalItems = j.optInt("total_items"),
            schoolName = j.optJSONObject("school")?.str("school_name").orEmpty().ifBlank { "-" }
        )
    }
}

/*
 * ========================================================================================
 * VERSI PANJANG PDF (DI-COMMENT — TIDAK DIHAPUS SEBAGAI REFERENSI BELAJAR)
 * ========================================================================================
 * Kapan pakai versi panjang ini?
 * - Cocok untuk proyek besar / tim / portofolio yang butuh strict typing di setiap layer.
 * - Saat lomba 180 menit, mengetik 9 data class di bawah memakan ~20-30 menit sendiri.
 *
data class School(
    val id: Int,
    val schoolCode: String,
    val schoolName: String,
    val address: String?
) {
    companion object {
        fun fromJson(j: JSONObject) = School(
            id = j.getInt("id"),
            schoolCode = j.getString("school_code"),
            schoolName = j.getString("school_name"),
            address = if (j.isNull("address")) null else j.getString("address")
        )
    }
}

data class Supplier(
    val id: Int,
    val supplierCode: String,
    val supplierName: String,
    val address: String?,
    val phone: String?,
    val email: String?
)

data class User(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val role: String,
    val isActive: Boolean,
    val supplier: Supplier?
)

data class LoginResponse(val token: String, val tokenType: String, val user: User)

data class OrderItem(
    val id: Int,
    val rawMaterialId: Int,
    val materialCode: String,
    val materialName: String,
    val quantity: Double,
    val unit: String,
    val unitPrice: Double,
    val subtotal: Double
)

data class OrderDetail(
    val id: Int,
    val orderNumber: String,
    val orderDate: String,
    val requiredDate: String,
    val status: String,
    val notes: String?,
    val allowedNextStatuses: List<String>,
    val supplier: Supplier?,
    val school: School?,
    val items: List<OrderItem>,
    val totalItems: Int,
    val totalAmount: Double
)

data class Dashboard(
    val supplier: Supplier,
    val totalOrders: Int,
    val pendingOrders: Int,
    val processingOrders: Int,
    val shippedOrders: Int,
    val recentOrders: List<Order>
)

data class PageMeta(val currentPage: Int, val perPage: Int, val total: Int, val lastPage: Int)
data class OrderListPage(val orders: List<Order>, val meta: PageMeta)
*/
