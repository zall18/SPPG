package com.example.sppg

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import com.example.sppg.databinding.ActivityLoginBinding
import com.example.sppg.network.Api
import com.example.sppg.session.SessionManager
import com.example.sppg.utils.str
import org.json.JSONObject

/*
 * ========================================================================================
 * VERSI SPEED LKS (AKTIF) — LOGIN HANYA ~65 BARIS!
 * ========================================================================================
 * KENAPA MENDING DIPANGKAS DARI VERSI PANJANG?
 * - Tidak perlu bikin model LoginResponse/User/Supplier dan AuthService terpisah.
 * - Langsung kirim JSONObject ke Api.call("POST", "/auth/login") dan baca data.token + user!
 * - Validasi input kosong, error 401/403/422/500/offline, loading, dan tombol Enter keyboard
 *   SEMUANYA tetap berfungsi 100%!
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var b: ActivityLoginBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(b.root)
        session = SessionManager(this)

        if (session.isLoggedIn()) {
            goDashboard()
            return
        }

        b.btnLogin.setOnClickListener { doLogin() }
        b.etPassword.setOnEditorActionListener { _, id, _ ->
            if (id == EditorInfo.IME_ACTION_DONE) { doLogin(); true } else false
        }
    }

    private fun doLogin() {
        val login = b.etLogin.text?.toString()?.trim().orEmpty()
        val pass = b.etPassword.text?.toString().orEmpty()
        b.tvError.visibility = View.GONE

        // Validasi input kosong sebelum kirim request API
        if (login.isEmpty() || pass.isEmpty()) {
            b.tvError.text = "Email/username dan password wajib diisi."
            b.tvError.visibility = View.VISIBLE
            return
        }

        setLoading(true)
        val body = JSONObject().put("login", login).put("password", pass)
        Api.call(
            method = "POST",
            path = "/auth/login",
            body = body,
            onOk = { root ->
                if (isFinishing || isDestroyed) return@call
                val data = root.getJSONObject("data")
                val user = data.getJSONObject("user")
                val sup = user.optJSONObject("supplier")
                // Simpan token & identitas dasar (PASSWORD TIDAK PERNAH DISIMPAN!)
                session.save(
                    token = data.str("token"),
                    userName = user.str("name"),
                    supplierName = sup?.str("supplier_name") ?: "-",
                    supplierCode = sup?.str("supplier_code") ?: "-"
                )
                goDashboard()
            },
            onErr = { _, msg ->
                if (isFinishing || isDestroyed) return@call
                setLoading(false)
                b.tvError.text = msg
                b.tvError.visibility = View.VISIBLE
            }
        )
    }

    private fun setLoading(loading: Boolean) {
        b.btnLogin.isEnabled = !loading
        b.etLogin.isEnabled = !loading
        b.etPassword.isEnabled = !loading
        b.progress.visibility = if (loading) View.VISIBLE else View.GONE
    }

    private fun goDashboard() {
        startActivity(Intent(this, DashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}

/*
 * ========================================================================================
 * VERSI PANJANG PDF (DI-COMMENT — TIDAK DIHAPUS SEBAGAI REFERENSI BELAJAR)
 * ========================================================================================
 * Di versi panjang sebelumnya kita menaruh TextInputLayout error per-field (tilLogin.error,
 * tilPassword.error) + memetakan result.fieldErrors["login"] & result.fieldErrors["password"].
 * Di versi Speed LKS, Api.extractError() sudah otomatis menggabungkan error HTTP 422 ke
 * satu pesan rapi di tvError sehingga kode lebih pendek ~40 baris!
 *
    private fun attemptLoginLong() {
        binding.tilLogin.error = null
        binding.tilPassword.error = null
        binding.tvLoginError.visibility = View.GONE
        ...
        if (loginInput.isEmpty()) { binding.tilLogin.error = "Email atau username wajib diisi."; hasError = true }
        if (passwordInput.isEmpty()) { binding.tilPassword.error = "Password wajib diisi."; hasError = true }
        ...
        is ApiResult.Error -> {
            result.fieldErrors["login"]?.firstOrNull()?.let { binding.tilLogin.error = it }
            result.fieldErrors["password"]?.firstOrNull()?.let { binding.tilPassword.error = it }
            binding.tvLoginError.text = result.message
        }
    }
*/
