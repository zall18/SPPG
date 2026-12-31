package com.example.sppg.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sppg.databinding.ItemOrderBinding
import com.example.sppg.model.Order
import com.example.sppg.utils.FormatUtils

/*
 * ========================================================================================
 * VERSI SPEED LKS (AKTIF) — RECYCLERVIEW ADAPTER HANYA ~35 BARIS!
 * ========================================================================================
 * KENAPA tetap pakai RecyclerView + ViewBinding?
 * - Daftar pesanan adalah fitur inti LKS; RecyclerView wajib dipakai agar list scrollable rapi.
 * - Menggabungkan info tanggal & jumlah item ke 1 baris `tvMeta` membuat binding & XML
 *   jauh lebih ringkas tanpa mengurangi informasi yang tampil ke user/juri.
 */
class OrderAdapter(
    private val onClick: (Order) -> Unit
) : RecyclerView.Adapter<OrderAdapter.VH>() {

    private var list = emptyList<Order>()

    fun submit(orders: List<Order>) {
        list = orders
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val o = list[position]
        holder.b.tvOrderNumber.text = o.orderNumber
        FormatUtils.applyBadge(holder.b.tvStatus, o.status)
        holder.b.tvSchoolName.text = o.schoolName
        holder.b.tvMeta.text =
            "Pesan: ${FormatUtils.formatDate(o.orderDate)} • Kirim: ${FormatUtils.formatDate(o.requiredDate)} • ${o.totalItems} bahan baku"
        holder.b.root.setOnClickListener { onClick(o) }
    }

    override fun getItemCount() = list.size

    class VH(val b: ItemOrderBinding) : RecyclerView.ViewHolder(b.root)
}
