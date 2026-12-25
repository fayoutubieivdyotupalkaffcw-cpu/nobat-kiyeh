package ir.nobatkiyeh.app

import android.content.Context
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocalDatabasePersistenceTest {
    @Test
    fun queueAndFinancialHistoryPersistAfterDatabaseReopen() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "persistence-${System.nanoTime()}.db"
        var database: NobatDatabase? = null
        try {
            val initialDatabase = openDatabase(context, databaseName)
            database = initialDatabase
            val repository = NobatRepository(initialDatabase)
            repository.initialize()
            val completedId = repository.addCustomer(
                name = "Customer One",
                phone = "09120000000",
                serviceName = "Consultation",
                price = 75_000,
                duration = 30,
                appointmentAt = System.currentTimeMillis(),
                notes = "Keep this locally"
            )
            assertEquals(listOf(1), initialDatabase.dao().getQueue().map { it.displayNumber })
            repository.startNext()
            repository.finishCurrent()
            repository.finishCurrent()
            assertEquals(1, initialDatabase.dao().observeLedger().first().size)

            initialDatabase.close()
            val reopenedDatabase = openDatabase(context, databaseName)
            database = reopenedDatabase

            val restoredCustomers = reopenedDatabase.dao().observeCustomers().first().associateBy { it.id }
            assertEquals("COMPLETED", restoredCustomers[completedId]?.status)
            assertEquals("Keep this locally", restoredCustomers[completedId]?.notes)
            assertEquals(1, reopenedDatabase.dao().observeLedger().first().size)
            assertEquals(2, reopenedDatabase.dao().getSequence()?.nextNumber)
        } finally {
            database?.close()
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun cancelledCustomerCreatesNoIncomeAndCanBeDeletedButBilledHistoryCannot() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "customer-management-${System.nanoTime()}.db"
        var database: NobatDatabase? = null
        try {
            val testDatabase = openDatabase(context, databaseName)
            database = testDatabase
            val repository = NobatRepository(testDatabase)
            repository.initialize()
            val cancelledId = repository.addCustomer(
                "Cancelled", "", "Service", 10_000, 30,
                System.currentTimeMillis(), ""
            )
            repository.removeFromQueue(cancelledId)
            assertEquals(0, testDatabase.dao().observeLedger().first().size)
            repository.deleteCancelledCustomer(cancelledId)
            assertNull(testDatabase.dao().getCustomer(cancelledId))

            val billedId = repository.addCustomer(
                "Billed", "", "Service", 10_000, 30,
                System.currentTimeMillis(), ""
            )
            repository.startNext()
            repository.finishCurrent()
            assertNotNull(testDatabase.dao().getCustomer(billedId))
            try {
                repository.deleteCancelledCustomer(billedId)
                throw AssertionError("Billed customer must not be deleted")
            } catch (_: IllegalArgumentException) {
                assertNotNull(testDatabase.dao().getCustomer(billedId))
            }
        } finally {
            database?.close()
            context.deleteDatabase(databaseName)
        }
    }

    private fun openDatabase(context: Context, name: String) =
        Room.databaseBuilder(context, NobatDatabase::class.java, name)
            .allowMainThreadQueries()
            .build()
}
