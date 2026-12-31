package com.example.sppg.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.widget.TextView
import android.widget.Toast
import com.example.sppg.LoginActivity
import com.example.sppg.model.OrderStatus
import com.example.sppg.session.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols

/*
 * ========================================================================================
 * VERSI SPEED LKS (AKTIF) — SEMUA HELPER RINGKAS DALAM 1 FILE (~65 BARIS)!
 * ========================================================================================
 * KENAPA DIGABUNG KE SINI (FormatUtils + Badge + Confirm + Redirect)?
 * 1. Tidak perlu bikin 4 file XML `bg_status_*.xml`! Cukup 5 baris GradientDrawable di
 *    applyStatusBadge() -> langsung menghasilkan pill badge warna membulat persis seperti PDF!
 * 2. Tidak perlu file UiHelpers.kt / DialogUtils.kt / StatusUi.kt terpisah.
 * 3. Format Rupiah, kuantitas, tanggal, dialog konfirmasi, dan redirect 401 semua ada di 1 tempat.
 */
object FormatUtils {

    private val idSymbols = DecimalFormatSymbols().apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    private val months = arrayOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")

    /** 3420000.0 -> "Rp 3.420.000", 12500.5 -> "Rp 12.500,5" */
    fun formatRupiah(amount: Double): String {
        val pattern = if (amount % 1.0 == 0.0) "#,##0" else "#,##0.##"
        return "Rp ${DecimalFormat(pattern, idSymbols).format(amount)}"
    }

    /** 15.0 -> "15", 2.5 -> "2,5" */
    fun formatQuantity(qty: Double): String =
        if (qty % 1.0 == 0.0) qty.toLong().toString()
        else DecimalFormat("#,##0.##", idSymbols).format(qty)

    /** "2026-12-14" atau "2026-12-24T10:21:53+00:00" -> "14 Des 2026" */
    fun formatDate(isoDate: String): String {
        val p = isoDate.take(10).split("-")
        if (p.size != 3) return isoDate
        val m = p[1].toIntOrNull()?.minus(1) ?: return isoDate
        val d = p[2].toIntOrNull() ?: return isoDate
        return if (m in 0..11) "$d ${months[m]} ${p[0]}" else isoDate
    }

    /**
     * Mewarnai badge status langsung dari kode memakai GradientDrawable (rounded 16dp).
     * KENAPA pakai ini? Menghemat pembuatan 4 file XML drawable (bg_status_*.xml) saat lomba!
     */
    fun applyBadge(tv: TextView, status: String) {
        val (bgHex, txtHex) = when (status) {
            OrderStatus.PENDING -> "#FFF1CC" to "#8A5A00"
            OrderStatus.PROCESSING -> "#DCEBFF" to "#0D47A1"
            OrderStatus.SHIPPED -> "#DDF3DF" to "#1B5E20"
            else -> "#E0E0E0" to "#424242"
        }
        tv.text = status
        tv.setTextColor(Color.parseColor(txtHex))
        tv.background = GradientDrawable().apply {
            setColor(Color.parseColor(bgHex))
            cornerRadius = 16f * tv.resources.displayMetrics.density
        }
    }

    /** Dialog konfirmasi 1 baris untuk Update Status & Logout. */
    fun confirm(context: Context, title: String, msg: String, yesText: String = "Ya", onYes: () -> Unit) {
        MaterialAlertDialogBuilder(context)
            .setTitle(title)
            .setMessage(msg)
            .setNegativeButton("Batal", null)
            .setPositiveButton(yesText) { _, _ -> onYes() }
            .show()
    }

    /** Hapus sesi & lempar ke Login dengan back-stack bersih (tombol Back tidak bisa balik). */
    fun toLogin(activity: Activity, session: SessionManager, msg: String? = null) {
        session.clear()
        if (!msg.isNullOrBlank()) Toast.makeText(activity, msg, Toast.LENGTH_LONG).show()
        val intent = Intent(activity, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        activity.startActivity(intent)
        activity.finish()
    }
}
