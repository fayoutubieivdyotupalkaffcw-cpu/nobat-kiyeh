package ir.nobatkiyeh.app

data class LedgerTotals(val income: Long, val expenses: Long) {
    val profit: Long get() = income - expenses
}

fun calculateLedgerTotals(entries: List<LedgerEntity>): LedgerTotals = LedgerTotals(
    income = entries.asSequence().filter { it.kind == "INCOME" }.sumOf { it.amount },
    expenses = entries.asSequence().filter { it.kind == "EXPENSE" }.sumOf { it.amount }
)
