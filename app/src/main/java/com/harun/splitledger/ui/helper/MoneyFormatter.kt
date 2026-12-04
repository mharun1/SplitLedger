package com.harun.splitledger.ui.helper

import com.harun.splitledger.domain.model.CurrencyCatalog
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object MoneyFormatter {
    fun format(
        currencyCode: String,
        amountMinor: Long,
        signed: Boolean = false,
    ): String {
        val currency = CurrencyCatalog.findByCode(currencyCode)
        val symbols = currency?.symbol ?: "${currencyCode.uppercase() } "
        val digits = CurrencyCatalog.minorUnitDigits(currencyCode)

        val amountMinorBigDecimal = BigDecimal.valueOf(amountMinor).movePointLeft(digits).abs()

        val formatter = if (digits == 2) {
            DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US))
        } else {
            DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.US))
        }

        val prefix = when {
            amountMinor < 0L -> "-"
            signed && amountMinor > 0L -> "+"
            else -> ""
        }

        return "$prefix$symbols${formatter.format(amountMinorBigDecimal)}"
    }
}