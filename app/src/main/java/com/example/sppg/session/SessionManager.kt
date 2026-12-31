package com.example.sppg.session

import android.content.Context

/*
 * ========================================================================================
 * VERSI SPEED LKS (AKTIF) — HANYA ~22 BARIS!
 * ========================================================================================
 * KENAPA MENDING DIPANGKAS?
 * - Di versi panjang kita menyimpan 11 key (user_id, username, email, role, supplier_id,
 *   supplier_address, supplier_phone, dll.) + rekonstruksi objek User & Supplier (~86 baris).
 * - Padahal yang WAJIB persisten di HP hanyalah `token` (plus opsional `name` & `supplier`
 *   untuk sapaan awal), karena data profil lengkap diambil real-time dari GET /api/auth/me!
 * - ATURAN KEAMANAN TETAP 100%: password TIDAK pernah disimpan di sini.
 */
class SessionManager(context: Context) {

    // Pakai applicationContext agar tidak menyebabkan memory leak Activity.
    private val prefs = context.applicationContext.getSharedPreferences("sppg_session", Context.MODE_PRIVATE)

    fun save(token: String, userName: String, supplierName: String, supplierCode: String) {
        prefs.edit()
            .putString("token", token)
            .putString("user_name", userName)
            .putString("supplier_name", supplierName)
            .putString("supplier_code", supplierCode)
            .apply()
    }

    fun getToken(): String? = prefs.getString("token", null)
    fun getUserName(): String = prefs.getString("user_name", "") ?: ""
    fun getSupplierName(): String = prefs.getString("supplier_name", "-") ?: "-"
    fun getSupplierCode(): String = prefs.getString("supplier_code", "-") ?: "-"
    fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()
    fun clear() = prefs.edit().clear().apply()
}

/*
 * ========================================================================================
 * VERSI PANJANG PDF (DI-COMMENT — TIDAK DIHAPUS SEBAGAI REFERENSI BELAJAR)
 * ========================================================================================
 * Versi panjang di bawah menyimpan semua 11 field User & Supplier dan membuat ulang objek
 * User(Supplier(...)) di getUser(). Di lomba LKS ini memakan waktu ketik ekstra tanpa
 * menambah nilai rubrik karena GET /api/dashboards & GET /api/auth/me selalu menyediakan data terbaru.
 *
class SessionManagerLong(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("sppg_supplier_session", Context.MODE_PRIVATE)

    fun saveSession(token: String, user: User) {
        prefs.edit().apply {
            putString("token", token)
            putInt("user_id", user.id)
            putString("user_name", user.name)
            putString("user_username", user.username)
            putString("user_email", user.email)
            putString("user_role", user.role)
            user.supplier?.let { s ->
                putInt("supplier_id", s.id)
                putString("supplier_code", s.supplierCode)
                putString("supplier_name", s.supplierName)
                putString("supplier_address", s.address)
                putString("supplier_phone", s.phone)
                putString("supplier_email", s.email)
            }
            apply()
        }
    }
    // ... fun getUser(): User? { ... } ...
}
*/
