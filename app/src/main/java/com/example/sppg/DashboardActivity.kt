package com.example.sppg

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sppg.databinding.ActivityDashboardBinding
import com.example.sppg.network.Api
import com.example.sppg.session.SessionManager
import com.example.sppg.utils.FormatUtils
import com.example.sppg.utils.str
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/*
 * ========================================================================================
 * VERSI SPEED LKS (AKTIF) — DASHBOARD HANYA ~105 BARIS (DARI 273 BARIS)!
 * ========================================================================================
 * KENAPA MENDING DIPANGKAS?
 * 1. Menu toolbar (Segarkan, Profil, Keluar) cukup ditambahkan lewat 3 baris Kotlin
 *    `toolbar.menu.add(...)` -> TIDAK perlu bikin file res/menu/menu_dashboard.xml!
 * 2. Tidak perlu menduplikasi daftar 5 pesanan terbaru secara manual di LinearLayout
 *    (yang tadi butuh ~40 baris + layout ulang item_order.xml), karena semua pesanan sudah
 *    ada lengkap di OrderListActivity lewat 1 ketukan tombol "Lihat Daftar Pesanan".
 * 3. Statistik Total, Pending, Diproses, Dikirim + auto-refresh onResume() + Profil (/auth/me)
 *    + Logout (/auth/logout) + handling 401 SEMUANYA tetap jalan 100%!
 */
class DashboardActivity : AppCompatActivity() {

    private lateinit var b: ActivityDashboardBinding
    private lateinit var session: SessionManager
    private var loadedOnce = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(b.root)
        session = SessionManager(this)

        if (!session.isLoggedIn()) {
            FormatUtils.toLogin(this, session)
            return
        }

        // Menu 3 titik di toolbar cukup 3 baris (tanpa perlu file menu_dashboard.xml!)
        b.toolbar.menu.add("Segarkan").setOnMenuItemClickListener { loadDashboard(true); true }
        b.toolbar.menu.add("Profil").setOnMenuItemClickListener { loadProfile(); true }
        b.toolbar.menu.add("Keluar").setOnMenuItemClickListener { confirmLogout(); true }

        b.tvHeader.text = "Selamat datang, ${session.getUserName()}\n${session.getSupplierName()} (${session.getSupplierCode()})"
        b.btnRetry.setOnClickListener { loadDashboard(true) }
        b.btnOpenOrders.setOnClickListener {
            startActivity(Intent(this, OrderListActivity::class.java))
        }

        loadDashboard(true)
    }

    /** Refresh angka statistik otomatis setiap kali balik dari Daftar/Detail Pesanan. */
    override fun onResume() {
        super.onResume()
        if (loadedOnce && session.isLoggedIn()) loadDashboard(false)
    }

    private fun loadDashboard(showLoading: Boolean) {
        val token = session.getToken() ?: return FormatUtils.toLogin(this, session)
        if (showLoading) {
            b.progress.visibility = View.VISIBLE
            b.layoutError.visibility = View.GONE
        }

        Api.call(
            method = "GET",
            path = "/dashboards",
            token = token,
            onOk = { root ->
                if (isFinishing || isDestroyed) return@call
                loadedOnce = true
                b.progress.visibility = View.GONE
                b.layoutError.visibility = View.GONE
                b.contentLayout.visibility = View.VISIBLE

                val d = root.getJSONObject("data")
                val sup = d.optJSONObject("supplier")
                if (sup != null) {
                    b.tvHeader.text = "Selamat datang, ${session.getUserName()}\n${sup.str("supplier_name")} (${sup.str("supplier_code")})"
                }
                b.tvTotal.text = d.optInt("total_orders").toString()
                b.tvPending.text = d.optInt("pending_orders").toString()
                b.tvProcessing.text = d.optInt("processing_orders").toString()
                b.tvShipped.text = d.optInt("shipped_orders").toString()
            },
            onErr = { code, msg ->
                if (isFinishing || isDestroyed) return@call
                b.progress.visibility = View.GONE
                if (code == 401) {
                    FormatUtils.toLogin(this, session, "Sesi Anda telah berakhir. Silakan login kembali.")
                    return@call
                }
                b.contentLayout.visibility = View.GONE
                b.layoutError.visibility = View.VISIBLE
                b.tvError.text = msg
            }
        )
    }

    private fun loadProfile() {
        val token = session.getToken() ?: return
        Toast.makeText(this, "Mengambil profil...", Toast.LENGTH_SHORT).show()
        Api.call(
            method = "GET",
            path = "/auth/me",
            token = token,
            onOk = { root ->
                if (isFinishing || isDestroyed) return@call
                val u = root.getJSONObject("data")
                val s = u.optJSONObject("supplier")
                val info = buildString {
                    appendLine("Nama       : ${u.str("name")}")
                    appendLine("Username   : ${u.str("username")}")
                    appendLine("Email      : ${u.str("email")}")
                    appendLine("Peran      : ${u.str("role")}")
                    if (s != null) {
                        appendLine()
                        appendLine("Kode       : ${s.str("supplier_code")}")
                        appendLine("Perusahaan : ${s.str("supplier_name")}")
                        appendLine("Telepon    : ${s.str("phone", "-")}")
                        append("Alamat     : ${s.str("address", "-")}")
                    }
                }
                MaterialAlertDialogBuilder(this)
                    .setTitle("Profil Supplier")
                    .setMessage(info)
                    .setPositiveButton("Tutup", null)
                    .show()
            },
            onErr = { code, msg ->
                if (isFinishing || isDestroyed) return@call
                if (code == 401) FormatUtils.toLogin(this, session, msg)
                else Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
            }
        )
    }

    private fun confirmLogout() {
        FormatUtils.confirm(this, "Keluar Aplikasi", "Token sesi akan dicabut dari server. Lanjutkan?", "Ya, Keluar") {
            val token = session.getToken() ?: return@confirm FormatUtils.toLogin(this, session)
            b.progress.visibility = View.VISIBLE
            Api.call(
                method = "POST",
                path = "/auth/logout",
                token = token,
                onOk = { FormatUtils.toLogin(this, session, "Logout berhasil.") },
                onErr = { code, msg ->
                    if (isFinishing || isDestroyed) return@call
                    b.progress.visibility = View.GONE
                    if (code == 401) {
                        FormatUtils.toLogin(this, session, "Sesi telah berakhir.")
                    } else {
                        MaterialAlertDialogBuilder(this)
                            .setTitle("Gagal Logout")
                            .setMessage("$msg\n\nTetap keluar dari perangkat ini?")
                            .setNegativeButton("Batal", null)
                            .setPositiveButton("Keluar Lokal") { _, _ -> FormatUtils.toLogin(this, session) }
                            .show()
                    }
                }
            )
        }
    }
}

/*
 * ========================================================================================
 * VERSI PANJANG PDF (DI-COMMENT — TIDAK DIHAPUS SEBAGAI REFERENSI BELAJAR)
 * ========================================================================================
 * Di versi panjang sebelumnya ada fungsi renderRecentOrders() yang meng-inflate 5 kartu
 * item_order.xml ke dalam LinearLayout llRecentOrders di Dashboard + pakai menu_dashboard.xml
 * + pakai StateViewHelper (view_state.xml).
 *
 * Kapan pakai versi panjang? Jika masih ada sisa waktu > 30 menit saat lomba dan ingin
 * menampilkan 5 pesanan terbaru langsung di halaman Dashboard juga.
 *
    private fun renderRecentOrdersLong(orders: List<Order>) {
        binding.llRecentOrders.removeAllViews()
        if (orders.isEmpty()) { binding.tvRecentEmpty.visibility = View.VISIBLE; return }
        binding.tvRecentEmpty.visibility = View.GONE
        val inflater = LayoutInflater.from(this)
        for (order in orders) {
            val itemBinding = ItemOrderBinding.inflate(inflater, binding.llRecentOrders, false)
            itemBinding.tvOrderNumber.text = order.orderNumber
            StatusUi.apply(itemBinding.tvStatus, order.status)
            itemBinding.tvSchoolName.text = order.school?.schoolName ?: "-"
            itemBinding.root.setOnClickListener { openOrderDetail(order.id) }
            binding.llRecentOrders.addView(itemBinding.root)
        }
    }
*/
