package com.denzelchiu.expense_tracker.core.money

/** Currencies the app supports. Amounts are stored as Long in minor units. */
enum class AppCurrency(val code: String, val decimals: Int) {
    RWF("RWF", 0),
    USD("USD", 2),
    ;

    /** 10^decimals: how many minor units make one major unit. */
    val factor: Long = pow10(decimals)

    companion object {
        fun fromCode(code: String): AppCurrency? = entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
    }
}

private fun pow10(n: Int): Long {
    var result = 1L
    repeat(n) { result *= 10 }
    return result
}
