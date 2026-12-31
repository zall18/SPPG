package com.example.sppg.network

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.sppg.utils.str
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors

/*
 * ========================================================================================
 * VERSI SPEED LKS (AKTIF) — SEMUA HTTP ENGINE HANYA ~85 BARIS!
 * ========================================================================================
 * KENAPA MENDING DIPANGKAS?
 * - Di versi panjang kita buat: ApiConfig + enum ErrorType (10 nilai) + sealed class ApiResult
 *   + ApiClient + ApiService terpisah (~390 baris!).
 * - Di versi Speed LKS, cukup 1 object `Api` dengan 1 fungsi `call(...)` yang memakai 2 lambda:
 *     onOk  = { root: JSONObject -> ... }
 *     onErr = { code: Int, message: String -> ... }
 * - KENAPA TETAP AMAN & 100% LOLOS ATURAN LKS?
 *   1. Tetap 100% java.net.HttpURLConnection murni (NOL Retrofit/OkHttp/Volley/Ktor!).
 *   2. Tetap jalan di background thread (ExecutorService) & balik ke UI via Handler(MainLooper).
 *   3. Tetap baca errorStream saat HTTP >= 400 (tidak crash FileNotFoundException).
 *   4. Tetap pakai setFixedLengthStreamingMode(0) untuk POST kosong (/auth/logout).
 *   5. Tetap bedakan HTTP 500 (pesan lapor panitia tanpa stack trace) dan HTTP 422 (detail errors).
 *   6. Tetap kirim `code` ke onErr sehingga Activity cukup cek `if (code == 401)` -> logout!
 */
object Api {
    // Pilih salah satu sesuai cara tes:
    // 1. HP fisik via kabel USB + `adb reverse tcp:8000 tcp:8000` (PALING STABIL, anti ganti IP & anti Firewall!):
    const val BASE_URL = "http://127.0.0.1:8000/api"
    // 2. Android Emulator: "http://10.0.2.2:8000/api"
    // 3. HP fisik via Wi-Fi tanpa kabel: "http://192.168.111.173:8000/api" (sesuaikan hasil `ipconfig`)

    private val executor by lazy { Executors.newFixedThreadPool(4) }
    // Pakai `by lazy` agar Looper.getMainLooper() baru dipanggil saat request berjalan di Android
    // (tidak memicu error "Method getMainLooper not mocked" ketika Api.ordersQuery() diuji di JVM Unit Test).
    private val main by lazy { Handler(Looper.getMainLooper()) }

    /** Menyusun query string GET /orders dengan URLEncoder UTF-8 agar spasi tidak merusak URL. */
    fun ordersQuery(status: String? = null, search: String? = null, page: Int = 1, perPage: Int = 5): String =
        buildList {
            add("page=$page")
            add("per_page=$perPage")
            if (!status.isNullOrBlank()) add("status=${URLEncoder.encode(status.trim(), "UTF-8")}")
            if (!search.isNullOrBlank()) add("search=${URLEncoder.encode(search.trim(), "UTF-8")}")
        }.joinToString("&")

    fun call(
        method: String,
        path: String,
        token: String? = null,
        body: JSONObject? = null,
        onOk: (JSONObject) -> Unit,
        onErr: (code: Int, message: String) -> Unit
    ) {
        executor.execute {
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(BASE_URL + path).openConnection() as HttpURLConnection).apply {
                    requestMethod = method
                    connectTimeout = 15_000
                    readTimeout = 30_000
                    setRequestProperty("Accept", "application/json")
                    if (!token.isNullOrBlank()) setRequestProperty("Authorization", "Bearer $token")
                }

                // Kirim JSON body untuk POST/PUT; jika body null pada POST (/logout), kirim Content-Length: 0
                if (body != null) {
                    val bytes = body.toString().toByteArray(Charsets.UTF_8)
                    conn.doOutput = true
                    conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    conn.setFixedLengthStreamingMode(bytes.size)
                    conn.outputStream.use { it.write(bytes) }
                } else if (method == "POST" || method == "PUT") {
                    conn.doOutput = true
                    conn.setFixedLengthStreamingMode(0)
                    conn.outputStream.use { }
                }

                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                val root = runCatching { JSONObject(text) }.getOrNull()
                Log.d("Api", "$method $path -> HTTP $code")

                if (code in 200..299 && root != null && root.optBoolean("success", false)) {
                    main.post { onOk(root) }
                } else {
                    val msg = extractError(code, root)
                    main.post { onErr(code, msg) }
                }
            } catch (_: SocketTimeoutException) {
                main.post { onErr(0, "Server terlalu lama merespons (timeout). Silakan coba lagi.") }
            } catch (_: IOException) {
                main.post { onErr(0, "Tidak dapat terhubung ke server. Periksa koneksi & server API.") }
            } catch (_: Exception) {
                main.post { onErr(0, "Terjadi kesalahan saat memproses data server.") }
            } finally {
                conn?.disconnect()
            }
        }
    }

    /** Mengubah respons error HTTP 4xx/5xx menjadi pesan bahasa Indonesia yang aman bagi pengguna. */
    private fun extractError(code: Int, root: JSONObject?): String {
        // Soal LKS Bab 2.3: HTTP 500 wajib dilaporkan ke panitia & jangan tampilkan stack trace.
        if (code in 500..599) {
            return "Terjadi kesalahan pada server (HTTP $code). Laporkan kepada panitia/pengawas."
        }
        // HTTP 422 Laravel mengirim detail di objek "errors": {"field": ["pesan1", ...]}
        if (code == 422) {
            val errs = root?.optJSONObject("errors")
            if (errs != null) {
                val list = mutableListOf<String>()
                errs.keys().forEach { k ->
                    val arr = errs.optJSONArray(k)
                    if (arr != null) for (i in 0 until arr.length()) list.add(arr.optString(i))
                }
                if (list.isNotEmpty()) return list.distinct().joinToString("\n")
            }
        }
        return root?.str("message")?.ifBlank { null } ?: when (code) {
            401 -> "Sesi tidak valid. Silakan login kembali."
            403 -> "Anda tidak memiliki akses ke data ini."
            404 -> "Data yang diminta tidak ditemukan."
            else -> "Permintaan gagal (HTTP $code)."
        }
    }
}

/*
 * ========================================================================================
 * VERSI PANJANG PDF (DI-COMMENT — TIDAK DIHAPUS SEBAGAI REFERENSI BELAJAR)
 * ========================================================================================
 * Sebelumnya kita membuat ApiConfig + enum ErrorType + sealed class ApiResult + ApiClient
 * (~256 baris) untuk memisahkan setiap jenis error secara eksplisit + fieldErrors map.
 * Saat lomba LKS, menggantinya dengan `onOk` + `onErr(code, msg)` jauh lebih cepat diketik!
 *
object ApiConfig {
    const val DEFAULT_BASE_URL = "http://10.0.2.2:8000/api"
    const val LAN_BASE_URL = "http://192.168.1.17:8000/api"
    @Volatile var baseUrl: String = DEFAULT_BASE_URL
    const val CONNECT_TIMEOUT_MS = 15_000
    const val READ_TIMEOUT_MS = 30_000
}

enum class ErrorType {
    NETWORK, TIMEOUT, BAD_REQUEST, UNAUTHORIZED, FORBIDDEN, NOT_FOUND, VALIDATION, SERVER, PARSE, UNKNOWN
}

sealed class ApiResult<out T> {
    data class Success<out T>(val data: T, val message: String = "") : ApiResult<T>()
    data class Error(
        val type: ErrorType,
        val message: String,
        val httpCode: Int = 0,
        val fieldErrors: Map<String, List<String>> = emptyMap()
    ) : ApiResult<Nothing>()
}

// Versi panjang ApiClient.call(...) + parseFieldErrors(...) + defaultMessage(...)
// sudah diringkas menjadi object Api di atas dengan fungsionalitas HTTP yang 100% sama.
*/
