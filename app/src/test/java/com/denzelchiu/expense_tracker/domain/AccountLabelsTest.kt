package com.denzelchiu.expense_tracker.domain

import com.denzelchiu.expense_tracker.domain.TestData.ecobankRwf
import com.denzelchiu.expense_tracker.domain.TestData.ecobankUsd
import com.denzelchiu.expense_tracker.domain.TestData.momo
import org.junit.Assert.assertEquals
import org.junit.Test

class AccountLabelsTest {
    @Test
    fun `accounts that share a name get their currency added`() {
        val labels = AccountLabels.of(listOf(momo, ecobankRwf, ecobankUsd))
        assertEquals("MTN Mobile Money", labels[momo.id])
        assertEquals("Ecobank Rwanda RWF", labels[ecobankRwf.id])
        assertEquals("Ecobank Rwanda USD", labels[ecobankUsd.id])
    }
}
