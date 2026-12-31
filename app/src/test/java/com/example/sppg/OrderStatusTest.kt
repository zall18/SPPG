package com.example.sppg

import com.example.sppg.model.OrderStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/** Memastikan konstanta status persis sama (case-sensitive) dengan backend Laravel. */
class OrderStatusTest {

    @Test
    fun orderStatusConstants_matchBackendContract() {
        assertEquals("Pending", OrderStatus.PENDING)
        assertEquals("Diproses", OrderStatus.PROCESSING)
        assertEquals("Dikirim", OrderStatus.SHIPPED)
        assertEquals(listOf("Pending", "Diproses", "Dikirim"), OrderStatus.ALL)
    }

    @Test
    fun orderStatusAll_containsNoBlankOrLowercaseValues() {
        assertFalse(OrderStatus.ALL.any { it.isBlank() })
        assertFalse(OrderStatus.ALL.contains("pending"))
        assertFalse(OrderStatus.ALL.contains("diproses"))
        assertFalse(OrderStatus.ALL.contains("dikirim"))
    }
}
