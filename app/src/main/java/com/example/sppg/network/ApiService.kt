package com.example.sppg.network

/*
 * ========================================================================================
 * [DIPANGKAS DI VERSI SPEED LKS — FILE INI TIDAK DIPAKAI AKTIF, DISIMPAN SEBAGAI REFERENSI]
 * ========================================================================================
 * KENAPA MENDING DIPANGKAS SAAT LOMBA?
 * - Di versi Modul PDF, setiap endpoint dibuatkan fungsi wrapper di AuthService / DashboardService /
 *   OrderService (atau ApiService ~135 baris) yang hanya meneruskan ke ApiClient.call().
 * - Saat lomba LKS, setiap Activity bisa langsung memanggil `Api.call("GET", "/dashboards", token, ...)`
 *   dalam 1 langkah tanpa bikin file service perantara!
 * - Hemat ~130 baris dan tidak perlu loncat-loncat file saat debugging endpoint.
 *
 * KAPAN BOLEH DIPAKAI?
 * - Jika proyek punya puluhan layar yang memanggil endpoint yang sama berulang kali.
 *
 * --- KODE VERSI PANJANG SEBELUMNYA ---
object ApiService {
    fun login(login: String, password: String, onResult: (ApiResult<LoginResponse>) -> Unit) {
        val body = JSONObject().apply {
            put("login", login.trim())
            put("password", password)
        }
        ApiClient.call("POST", "/auth/login", null, body, { LoginResponse.fromJson(it.getJSONObject("data")) }, onResult)
    }

    fun getProfile(token: String, onResult: (ApiResult<User>) -> Unit) {
        ApiClient.call("GET", "/auth/me", token, null, { User.fromJson(it.getJSONObject("data")) }, onResult)
    }

    fun logout(token: String, onResult: (ApiResult<Unit>) -> Unit) {
        ApiClient.call("POST", "/auth/logout", token, null, { Unit }, onResult)
    }

    fun getDashboard(token: String, onResult: (ApiResult<Dashboard>) -> Unit) {
        ApiClient.call("GET", "/dashboards", token, null, { Dashboard.fromJson(it.getJSONObject("data")) }, onResult)
    }

    fun getOrders(token: String, status: String?, search: String?, page: Int, perPage: Int, onResult: (ApiResult<OrderListPage>) -> Unit) {
        // ... URLEncoder + Order.fromJson + PageMeta.fromJson ...
    }

    fun getOrderDetail(token: String, orderId: Int, onResult: (ApiResult<OrderDetail>) -> Unit) {
        ApiClient.call("GET", "/orders/$orderId", token, null, { OrderDetail.fromJson(it.getJSONObject("data")) }, onResult)
    }

    fun updateOrderStatus(token: String, orderId: Int, newStatus: String, onResult: (ApiResult<OrderDetail>) -> Unit) {
        val body = JSONObject().put("status", newStatus)
        ApiClient.call("PUT", "/orders/$orderId/status", token, body, { OrderDetail.fromJson(it.getJSONObject("data")) }, onResult)
    }
}
*/
