package com.example.sppg.utils

/*
 * ========================================================================================
 * [DIPANGKAS DI VERSI SPEED LKS — FILE INI TIDAK DIPAKAI AKTIF, DISIMPAN SEBAGAI REFERENSI]
 * ========================================================================================
 * KENAPA MENDING DIPANGKAS SAAT LOMBA?
 * 1. `StatusUi` (yang butuh 4 file XML drawable bg_status_*.xml) sudah digantikan oleh
 *    `FormatUtils.applyBadge(tv, status)` yang memakai GradientDrawable langsung dari kode.
 * 2. `DialogUtils` sudah dipindah ke `FormatUtils.confirm(...)` agar semua helper ada di 1 file.
 * 3. `StateViewHelper` (yang butuh layout terpisah view_state.xml + <include>) digantikan
 *    cukup dengan `ProgressBar` + `TextView` status/error sederhana langsung di layout,
 *    sehingga jauh lebih cepat dibuat tanpa bolak-balik mengikat ViewStateBinding!
 *
 * --- KODE VERSI PANJANG SEBELUMNYA ---
object StatusUi {
    fun apply(textView: TextView, status: String) {
        val (bgRes, textRes) = when (status) {
            OrderStatus.PENDING -> R.drawable.bg_status_pending to R.color.status_pending_text
            OrderStatus.PROCESSING -> R.drawable.bg_status_processing to R.color.status_processing_text
            OrderStatus.SHIPPED -> R.drawable.bg_status_shipped to R.color.status_shipped_text
            else -> R.drawable.bg_status_unknown to R.color.status_unknown_text
        }
        textView.text = status
        textView.setBackgroundResource(bgRes)
        textView.setTextColor(ContextCompat.getColor(textView.context, textRes))
    }
}

object DialogUtils {
    fun confirm(context: Context, title: String, message: String, positiveText: String = "Ya", negativeText: String = "Batal", onConfirm: () -> Unit) {
        MaterialAlertDialogBuilder(context)
            .setTitle(title).setMessage(message)
            .setNegativeButton(negativeText, null)
            .setPositiveButton(positiveText) { _, _ -> onConfirm() }
            .show()
    }
}

class StateViewHelper(private val binding: ViewStateBinding) {
    fun showLoading(message: String = "Memuat data...") { ... }
    fun showEmpty(message: String) { ... }
    fun showError(message: String, onRetry: () -> Unit) { ... }
    fun hide() { binding.root.visibility = View.GONE }
}
*/
