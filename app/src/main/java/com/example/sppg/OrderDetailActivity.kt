package com.example.sppg

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sppg.databinding.ActivityOrderDetailBinding
import com.example.sppg.databinding.ItemOrderItemBinding
import com.example.sppg.model.OrderStatus
import com.example.sppg.network.Api
import com.example.sppg.session.SessionManager
import com.example.sppg.utils.FormatUtils
import com.example.sppg.utils.str
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.json.JSONObject

/*
 * ========================================================================================
 * VERSI SPEED LKS (AKTIF) — DETAIL PESANAN + UPDATE STATUS HANYA ~130 BARIS (DARI 228 BARIS)!
 * ========================================================================================
 * KENAPA MENDING DIPANGKAS?
 * - Tidak perlu model OrderDetail + OrderItem + School + Supplier terpisah; cukup baca JSONObject
 *   `data` langsung dan tampilkan ringkas ke 3 blok teks (Info Pesanan, Sekolah, Supplier) +
 *   daftar bahan baku + tombol status dinamis!
 * - 3 ATURAN WAJIB LKS TETAP 100% TERJAGA:
 *   1. Tombol aksi HANYA dibentuk dari `allowed_next_statuses` milik server.
 *   2. Wajib tampilkan dialog konfirmasi sebelum PUT /api/orders/{id}/status.
 *   3. Status di UI HANYA berubah setelah server merespons 200 OK & success == true!
 */
class OrderDetailActivity : AppCompatActivity() {

    private lateinit var b: ActivityOrderDetailBinding
    private lateinit var session: SessionManager
    private var orderId = -1
    private var currentJson: JSONObject? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityOrderDetailBinding.inflate(layoutInflater)
        setContentView(b.root)
        session = SessionManager(this)

        if (!session.isLoggedIn()) {
            FormatUtils.toLogin(this, session)
            return
        }

        b.toolbar.setNavigationOnClickListener { finish() }
        b.btnRetry.setOnClickListener { loadDetail() }

        orderId = intent.getIntExtra("order_id", -1)
        if (orderId <= 0) {
            showError("ID pesanan tidak valid.")
            return
        }
        loadDetail()
    }

    private fun loadDetail() {
        val token = session.getToken() ?: return FormatUtils.toLogin(this, session)
        b.progress.visibility = View.VISIBLE
        b.layoutError.visibility = View.GONE
        b.scrollContent.visibility = View.GONE

        Api.call(
            method = "GET",
            path = "/orders/$orderId",
            token = token,
            onOk = { root ->
                if (isFinishing || isDestroyed) return@call
                b.progress.visibility = View.GONE
                b.scrollContent.visibility = View.VISIBLE
                renderDetail(root.getJSONObject("data"))
            },
            onErr = { code, msg ->
                if (isFinishing || isDestroyed) return@call
                b.progress.visibility = View.GONE
                if (code == 401) FormatUtils.toLogin(this, session, "Sesi tidak valid. Silakan login kembali.")
                else showError(msg)
            }
        )
    }

    private fun renderDetail(d: JSONObject) {
        currentJson = d
        val orderNumber = d.str("order_number")
        val status = d.str("status")
        val notes = d.str("notes").ifBlank { "-" }

        b.tvOrderNumber.text = orderNumber
        FormatUtils.applyBadge(b.tvStatus, status)
        b.tvOrderMeta.text =
            "Tanggal Pesan: ${FormatUtils.formatDate(d.str("order_date"))}\n" +
            "Tanggal Kirim: ${FormatUtils.formatDate(d.str("required_date"))}\n" +
            "Catatan: $notes"

        val sch = d.optJSONObject("school")
        b.tvSchoolInfo.text =
            "${sch?.str("school_name") ?: "-"} (${sch?.str("school_code") ?: "-"})\n" +
            (sch?.str("address", "-") ?: "-")

        val sup = d.optJSONObject("supplier")
        b.tvSupplierInfo.text =
            "${sup?.str("supplier_name") ?: "-"}\n" +
            "${sup?.str("supplier_code") ?: "-"} • ${sup?.str("phone", "-") ?: "-"}"

        // Render daftar bahan baku dinamis
        b.llItems.removeAllViews()
        val items = d.optJSONArray("items")
        val inflater = LayoutInflater.from(this)
        if (items != null) {
            for (i in 0 until items.length()) {
                val it = items.getJSONObject(i)
                val row = ItemOrderItemBinding.inflate(inflater, b.llItems, false)
                row.tvMaterialName.text = it.str("material_name")
                val qty = FormatUtils.formatQuantity(it.optDouble("quantity"))
                val price = FormatUtils.formatRupiah(it.optDouble("unit_price"))
                row.tvQtyPrice.text = "${it.str("material_code")} • $qty ${it.str("unit")} × $price"
                row.tvSubtotal.text = FormatUtils.formatRupiah(it.optDouble("subtotal"))
                b.llItems.addView(row.root)
            }
        }
        b.tvTotalSummary.text =
            "${d.optInt("total_items")} jenis bahan baku  •  Total: ${FormatUtils.formatRupiah(d.optDouble("total_amount"))}"

        // Render tombol ubah status HANYA dari array allowed_next_statuses server
        renderActions(orderNumber, status, d)
    }

    private fun renderActions(orderNumber: String, currentStatus: String, d: JSONObject) {
        b.llStatusActions.removeAllViews()
        val allowed = d.optJSONArray("allowed_next_statuses")
        if (allowed == null || allowed.length() == 0) {
            b.tvActionHint.text = "Status pesanan sudah final ($currentStatus) dan tidak dapat diubah kembali."
            return
        }

        b.tvActionHint.text = "Status berikutnya yang diizinkan oleh server:"
        for (i in 0 until allowed.length()) {
            val next = allowed.getString(i)
            val btn = MaterialButton(this).apply {
                text = when (next) {
                    OrderStatus.PROCESSING -> "Proses Pesanan (Diproses)"
                    OrderStatus.SHIPPED -> "Kirim Pesanan (Dikirim)"
                    else -> "Ubah ke $next"
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                setOnClickListener {
                    // Dialog konfirmasi WAJIB sebelum mengirim PUT /orders/{id}/status
                    FormatUtils.confirm(
                        this@OrderDetailActivity,
                        "Ubah Status Pesanan",
                        "Ubah status pesanan $orderNumber menjadi $next?",
                        "Ya, Ubah"
                    ) { updateStatus(next) }
                }
            }
            b.llStatusActions.addView(btn)
        }
    }

    private fun updateStatus(targetStatus: String) {
        val token = session.getToken() ?: return FormatUtils.toLogin(this, session)
        for (i in 0 until b.llStatusActions.childCount) b.llStatusActions.getChildAt(i).isEnabled = false
        b.tvActionHint.text = "Memperbarui status ke $targetStatus..."

        Api.call(
            method = "PUT",
            path = "/orders/$orderId/status",
            token = token,
            body = JSONObject().put("status", targetStatus),
            onOk = { root ->
                if (isFinishing || isDestroyed) return@call
                // Baru ubah tampilan setelah server balas 200 OK + success == true
                renderDetail(root.getJSONObject("data"))
                setResult(RESULT_OK) // Beri tahu OrderListActivity agar ikut refresh!
                Toast.makeText(this, root.str("message", "Status diperbarui ke $targetStatus."), Toast.LENGTH_SHORT).show()
            },
            onErr = { code, msg ->
                if (isFinishing || isDestroyed) return@call
                if (code == 401) {
                    FormatUtils.toLogin(this, session, "Sesi tidak valid. Silakan login kembali.")
                    return@call
                }
                // Jika gagal (422/403/500/offline), pertahankan data lama & aktifkan tombol lagi
                currentJson?.let { renderDetail(it) }
                MaterialAlertDialogBuilder(this)
                    .setTitle("Gagal Memperbarui Status")
                    .setMessage(msg)
                    .setPositiveButton("Tutup", null)
                    .show()
            }
        )
    }

    private fun showError(msg: String) {
        b.scrollContent.visibility = View.GONE
        b.layoutError.visibility = View.VISIBLE
        b.tvError.text = msg
    }
}

/*
 * ========================================================================================
 * VERSI PANJANG PDF (DI-COMMENT — TIDAK DIHAPUS SEBAGAI REFERENSI BELAJAR)
 * ========================================================================================
 * Di versi panjang sebelumnya setiap field (Tanggal Pesanan, Tanggal Dibutuhkan, Catatan,
 * Nama Sekolah, Kode Sekolah, Alamat Sekolah, Nama Supplier, Kontak Supplier) masing-masing
 * punya 2 TextView (Label + Value) sehingga activity_order_detail.xml mencapai 300 baris!
 * Menggabungkannya menjadi 3 blok teks rapi (`tvOrderMeta`, `tvSchoolInfo`, `tvSupplierInfo`)
 * memotong hampir 200 baris XML & ~100 baris Kotlin tanpa mengurangi 1 pun data yang tampil.
*/
