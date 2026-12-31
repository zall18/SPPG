package com.example.sppg

import com.example.sppg.utils.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Test

/** Memastikan format Rupiah, kuantitas desimal/bulat, dan tanggal Indonesia akurat 100%. */
class FormatUtilsTest {

    @Test
    fun formatRupiah_wholeAndDecimal_formatsIndonesianStyle() {
        assertEquals("Rp 3.420.000", FormatUtils.formatRupiah(3420000.0))
        assertEquals("Rp 0", FormatUtils.formatRupiah(0.0))
        assertEquals("Rp 12.500,5", FormatUtils.formatRupiah(12500.5))
    }

    @Test
    fun formatQuantity_removesTrailingZeroForWholeNumbers() {
        assertEquals("15", FormatUtils.formatQuantity(15.0))
        assertEquals("100", FormatUtils.formatQuantity(100.0))
        assertEquals("2,5", FormatUtils.formatQuantity(2.5))
    }

    @Test
    fun formatDate_convertsIsoDateToReadableIndonesianMonth() {
        assertEquals("14 Des 2026", FormatUtils.formatDate("2026-12-14"))
        assertEquals("5 Jan 2027", FormatUtils.formatDate("2027-01-05"))
        assertEquals("24 Des 2026", FormatUtils.formatDate("2026-12-24T10:21:53+00:00"))
        assertEquals("-", FormatUtils.formatDate("-"))
    }
}
