package com.harun.splitledger.ui.helper

import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormatterTest {

    @Test
    fun `formats 2-decimal USD and EUR amounts with grouping and leading zero`() {
        assertEquals("$67.00", MoneyFormatter.format("USD", 6_700L))
        assertEquals("$1,234.56", MoneyFormatter.format("USD", 123_456L))
        assertEquals("$0.50", MoneyFormatter.format("USD", 50L))
        assertEquals("€42.05", MoneyFormatter.format("EUR", 4_205L))
    }

    @Test
    fun `formats 0-decimal JPY KRW and IDR amounts without fraction digits`() {
        assertEquals("¥10,000", MoneyFormatter.format("JPY", 10_000L))
        assertEquals("₩5,500", MoneyFormatter.format("KRW", 5_500L))
        assertEquals("Rp.150,000", MoneyFormatter.format("IDR", 150_000L))
        assertEquals("¥0", MoneyFormatter.format("JPY", 0L))
    }

    @Test
    fun `formats signed positive negative and zero amounts accurately`() {
        assertEquals("+$42.50", MoneyFormatter.format("USD", 4_250L, signed = true))
        assertEquals("-$18.00", MoneyFormatter.format("USD", -1_800L, signed = true))
        assertEquals("$0.00", MoneyFormatter.format("USD", 0L, signed = true))
        assertEquals("+¥3,000", MoneyFormatter.format("JPY", 3_000L, signed = true))
        assertEquals("-¥1,200", MoneyFormatter.format("JPY", -1_200L, signed = true))
    }

    @Test
    fun `formats unsigned negative amount with leading minus sign`() {
        assertEquals("-$18.00", MoneyFormatter.format("USD", -1_800L, signed = false))
    }

    @Test
    fun `handles case-insensitive known codes and unknown currency fallback`() {
        assertEquals("$12.34", MoneyFormatter.format("usd", 1_234L))
        assertEquals("XYZ 12.34", MoneyFormatter.format("xyz", 1_234L))
    }
}
