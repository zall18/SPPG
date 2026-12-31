package com.example.sppg

import com.example.sppg.model.OrderStatus
import com.example.sppg.network.Api
import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit test JVM untuk memverifikasi query string & URL encoding pencarian di Api.ordersQuery(). */
class ApiConfigAndQueryTest {

    @Test
    fun ordersQuery_encodesSearchAndIncludesFilters() {
        assertEquals(
            "page=1&per_page=5",
            Api.ordersQuery(status = null, search = null, page = 1, perPage = 5)
        )
        assertEquals(
            "page=2&per_page=5&status=Pending&search=SDN+01+Merdeka",
            Api.ordersQuery(
                status = OrderStatus.PENDING,
                search = "  SDN 01 Merdeka ",
                page = 2,
                perPage = 5
            )
        )
    }
}
