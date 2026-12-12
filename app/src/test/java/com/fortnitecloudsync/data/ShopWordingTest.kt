package com.fortnitecloudsync.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ShopWordingTest {

    @Test
    fun the_balance_is_said_with_its_separator() {
        assertEquals("1,500 V-Bucks", ShopWording.balance(1500))
        assertEquals("800 V-Bucks", ShopWording.balance(800))
    }

    @Test
    fun a_balance_that_could_not_be_read_says_so_and_names_no_number() {
        assertEquals("Balance could not be read", ShopWording.balance(null))
        assertEquals(ShopWording.BALANCE_UNKNOWN, ShopWording.balance(null))
    }

    @Test
    fun the_purchase_count_is_called_cancelled_or_refunded() {
        assertEquals("Cancelled or refunded: 15", ShopWording.cancelled(15))
        assertEquals("Cancelled or refunded: 0", ShopWording.cancelled(0))
    }

    @Test
    fun the_return_tickets_keep_their_own_label() {
        assertEquals("Return Tickets: 2", ShopWording.returnTickets(2))
    }

    @Test
    fun the_old_balance_line_is_gone() {
        val texts = listOf(
            ShopWording.BALANCE_UNKNOWN,
            ShopWording.cancelled(15),
            ShopWording.returnTickets(2),
            ShopWording.balance(1500)
        )
        assertEquals(false, texts.any { it == "Balance not available" })
        assertEquals(false, texts.any { it.startsWith("Refunds used") })
    }
}
