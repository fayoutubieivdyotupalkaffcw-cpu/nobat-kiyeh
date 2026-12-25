package ir.nobatkiyeh.app

import org.junit.Assert.assertEquals
import org.junit.Test

class FinanceMathTest {
    @Test
    fun totalsSeparateIncomeExpensesAndCalculateNetProfit() {
        val totals = calculateLedgerTotals(
            listOf(
                LedgerEntity(kind = "INCOME", category = "Service", description = "Completed", amount = 120_000),
                LedgerEntity(kind = "INCOME", category = "Other", description = "Sale", amount = 30_000),
                LedgerEntity(kind = "EXPENSE", category = "Rent", description = "Monthly rent", amount = 50_000)
            )
        )

        assertEquals(150_000L, totals.income)
        assertEquals(50_000L, totals.expenses)
        assertEquals(100_000L, totals.profit)
    }

    @Test
    fun noTransactionsProduceZeroTotals() {
        assertEquals(LedgerTotals(0, 0), calculateLedgerTotals(emptyList()))
    }
}
