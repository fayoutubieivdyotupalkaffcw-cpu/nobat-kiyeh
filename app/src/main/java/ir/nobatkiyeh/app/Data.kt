package ir.nobatkiyeh.app

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "business")
data class BusinessEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val category: String = "",
    val currency: String = "تومان",
    val language: String = "fa",
    val characterTheme: String = "people",
    val animationsEnabled: Boolean = true
)

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val price: Long,
    val durationMinutes: Int,
    val description: String = "",
    val active: Boolean = true
)

@Entity(tableName = "providers")
data class ProviderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val active: Boolean = true
)

@Entity(tableName = "number_sequence")
data class NumberSequenceEntity(@PrimaryKey val id: Int = 1, val nextNumber: Int = 1)

@Entity(
    tableName = "customers",
    indices = [Index(value = ["displayNumber"], unique = true)]
)
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val displayNumber: Int,
    val name: String,
    val phone: String = "",
    val serviceName: String = "",
    val price: Long = 0,
    val durationMinutes: Int = 30,
    val appointmentAt: Long = System.currentTimeMillis(),
    val notes: String = "",
    val providerId: Long? = null,
    val queueOrder: Long = 0,
    val status: String = "WAITING",
    val completedAt: Long? = null
)

@Entity(
    tableName = "ledger",
    indices = [Index(value = ["customerId"], unique = true)]
)
data class LedgerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String,
    val category: String,
    val description: String,
    val amount: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val customerId: Long? = null
)

@Dao
interface NobatDao {
    @Query("SELECT * FROM business WHERE id = 1")
    fun observeBusiness(): Flow<BusinessEntity?>

    @Query("SELECT * FROM business WHERE id = 1")
    suspend fun getBusiness(): BusinessEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBusiness(business: BusinessEntity)

    @Query("SELECT * FROM services WHERE active = 1 ORDER BY name")
    fun observeServices(): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM services ORDER BY name")
    suspend fun getServices(): List<ServiceEntity>

    @Insert
    suspend fun insertService(service: ServiceEntity): Long

    @Query("UPDATE services SET name=:name, price=:price, durationMinutes=:duration, description=:description, active=:active WHERE id=:id")
    suspend fun updateService(id: Long, name: String, price: Long, duration: Int, description: String, active: Boolean)

    @Query("SELECT * FROM providers WHERE active = 1 ORDER BY name")
    fun observeProviders(): Flow<List<ProviderEntity>>

    @Insert
    suspend fun insertProvider(provider: ProviderEntity): Long

    @Query("SELECT * FROM customers ORDER BY appointmentAt DESC")
    fun observeCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE status IN ('WAITING','SERVING') ORDER BY queueOrder, id")
    fun observeQueue(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE status IN ('WAITING','SERVING') ORDER BY queueOrder, id")
    suspend fun getQueue(): List<CustomerEntity>

    @Query("SELECT MAX(queueOrder) FROM customers WHERE status IN ('WAITING','SERVING')")
    suspend fun maxQueueOrder(): Long?

    @Query("SELECT * FROM customers WHERE id=:id")
    suspend fun getCustomer(id: Long): CustomerEntity?

    @Query("SELECT * FROM customers WHERE status='SERVING' ORDER BY queueOrder LIMIT 1")
    suspend fun getServing(): CustomerEntity?

    @Query("SELECT * FROM number_sequence WHERE id=1")
    suspend fun getSequence(): NumberSequenceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSequence(sequence: NumberSequenceEntity)

    @Insert
    suspend fun insertCustomer(customer: CustomerEntity): Long

    @Query("UPDATE customers SET status=:status, queueOrder=:order, completedAt=:completedAt WHERE id=:id")
    suspend fun updateCustomerState(id: Long, status: String, order: Long, completedAt: Long?): Int

    @Query("UPDATE customers SET name=:name, phone=:phone, serviceName=:serviceName, price=:price, durationMinutes=:duration, appointmentAt=:appointmentAt, notes=:notes WHERE id=:id")
    suspend fun editCustomer(id: Long, name: String, phone: String, serviceName: String, price: Long, duration: Int, appointmentAt: Long, notes: String): Int

    @Query("SELECT * FROM ledger ORDER BY createdAt DESC")
    fun observeLedger(): Flow<List<LedgerEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLedger(entry: LedgerEntity): Long

    @Query("SELECT EXISTS(SELECT 1 FROM ledger WHERE customerId=:customerId)")
    suspend fun hasIncomeForCustomer(customerId: Long): Boolean

    @Query("DELETE FROM customers WHERE status IN ('WAITING','SERVING')")
    suspend fun clearActiveQueue(): Int

    @Query("UPDATE customers SET status='CANCELLED' WHERE status IN ('WAITING','SERVING') AND appointmentAt >= :start AND appointmentAt < :end")
    suspend fun cancelAppointmentsForDay(start: Long, end: Long): Int
}

@Database(
    entities = [
        BusinessEntity::class, ServiceEntity::class, ProviderEntity::class,
        NumberSequenceEntity::class, CustomerEntity::class, LedgerEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class NobatDatabase : RoomDatabase() {
    abstract fun dao(): NobatDao

    companion object {
        @Volatile private var instance: NobatDatabase? = null

        fun get(context: Context): NobatDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                NobatDatabase::class.java,
                "nobat-kiyeh.db"
            ).build().also { instance = it }
        }
    }
}

class NobatRepository(private val db: NobatDatabase) {
    val dao = db.dao()

    suspend fun addCustomer(
        name: String,
        phone: String,
        serviceName: String,
        price: Long,
        duration: Int,
        appointmentAt: Long,
        notes: String
    ): Long = db.withTransaction {
        require(name.isNotBlank()) { "نام مشتری لازم است" }
        require(price >= 0 && duration > 0) { "مبلغ یا مدت نامعتبر است" }
        val sequence = dao.getSequence() ?: NumberSequenceEntity()
        val order = (dao.maxQueueOrder() ?: 0L) + 1
        val id = dao.insertCustomer(
            CustomerEntity(
                displayNumber = sequence.nextNumber,
                name = name.trim(),
                phone = phone.trim(),
                serviceName = serviceName.trim(),
                price = price,
                durationMinutes = duration,
                appointmentAt = appointmentAt,
                notes = notes.trim(),
                queueOrder = order
            )
        )
        dao.saveSequence(sequence.copy(nextNumber = sequence.nextNumber + 1))
        id
    }

    suspend fun startNext() = db.withTransaction {
        if (dao.getServing() == null) {
            dao.getQueue().firstOrNull { it.status == "WAITING" }?.let {
                dao.updateCustomerState(it.id, "SERVING", it.queueOrder, null)
            }
        }
    }

    suspend fun finishCurrent() = db.withTransaction {
        val current = dao.getServing() ?: return@withTransaction
        val changed = dao.updateCustomerState(
            current.id, "COMPLETED", current.queueOrder, System.currentTimeMillis()
        )
        if (changed > 0 && !dao.hasIncomeForCustomer(current.id)) {
            dao.insertLedger(
                LedgerEntity(
                    kind = "INCOME",
                    category = "خدمات",
                    description = current.serviceName.ifBlank { "خدمت ${current.displayNumber}" },
                    amount = current.price,
                    customerId = current.id
                )
            )
        }
        startNext()
    }

    suspend fun skipCurrent() = db.withTransaction {
        val current = dao.getServing() ?: return@withTransaction
        val newOrder = (dao.maxQueueOrder() ?: current.queueOrder) + 1
        dao.updateCustomerState(current.id, "WAITING", newOrder, null)
        startNext()
    }

    suspend fun moveCustomer(id: Long, direction: Int) = db.withTransaction {
        val queue = dao.getQueue().filter { it.status == "WAITING" }
        val index = queue.indexOfFirst { it.id == id }
        val target = index + direction
        if (index >= 0 && target in queue.indices) {
            val first = queue[index]
            val second = queue[target]
            dao.updateCustomerState(first.id, first.status, second.queueOrder, null)
            dao.updateCustomerState(second.id, second.status, first.queueOrder, null)
        }
    }

    suspend fun removeFromQueue(id: Long) = db.withTransaction {
        val customer = dao.getCustomer(id) ?: return@withTransaction
        dao.updateCustomerState(id, "CANCELLED", customer.queueOrder, null)
        if (customer.status == "SERVING") startNext()
    }

    suspend fun returnToQueue(id: Long) = db.withTransaction {
        val customer = dao.getCustomer(id) ?: return@withTransaction
        val order = (dao.maxQueueOrder() ?: 0L) + 1
        dao.updateCustomerState(id, "WAITING", order, null)
    }

    suspend fun updateCustomer(
        id: Long, name: String, phone: String, serviceName: String, price: Long,
        duration: Int, appointmentAt: Long, notes: String
    ) {
        require(name.isNotBlank()) { "نام مشتری لازم است" }
        require(price >= 0 && duration > 0) { "مبلغ یا مدت نامعتبر است" }
        dao.editCustomer(id, name.trim(), phone.trim(), serviceName.trim(), price, duration, appointmentAt, notes.trim())
    }

    suspend fun addExpense(description: String, amount: Long, category: String) {
        require(description.isNotBlank() && amount > 0) { "شرح و مبلغ معتبر وارد کنید" }
        dao.insertLedger(
            LedgerEntity(
                kind = "EXPENSE",
                category = category,
                description = description.trim(),
                amount = amount
            )
        )
    }

    suspend fun addService(name: String, price: Long, duration: Int, description: String = "") {
        require(name.isNotBlank() && price >= 0 && duration > 0) { "اطلاعات خدمت معتبر نیست" }
        dao.insertService(ServiceEntity(name = name.trim(), price = price, durationMinutes = duration, description = description.trim()))
    }

    suspend fun resetTodayQueue(): Int {
        val today = java.util.Calendar.getInstance()
        today.set(java.util.Calendar.HOUR_OF_DAY, 0)
        today.set(java.util.Calendar.MINUTE, 0)
        today.set(java.util.Calendar.SECOND, 0)
        today.set(java.util.Calendar.MILLISECOND, 0)
        val start = today.timeInMillis
        today.add(java.util.Calendar.DAY_OF_MONTH, 1)
        return dao.cancelAppointmentsForDay(start, today.timeInMillis)
    }

    suspend fun saveBusiness(name: String, category: String, language: String, theme: String, animations: Boolean) {
        val old = dao.getBusiness() ?: BusinessEntity()
        dao.saveBusiness(old.copy(name = name.trim(), category = category.trim(), language = language, characterTheme = theme, animationsEnabled = animations))
    }

    suspend fun initialize() = db.withTransaction {
        if (dao.getBusiness() == null) dao.saveBusiness(BusinessEntity())
        if (dao.getSequence() == null) dao.saveSequence(NumberSequenceEntity())
        if (dao.getServices().isEmpty()) {
            dao.insertService(ServiceEntity(name = "خدمت عمومی", price = 0, durationMinutes = 30))
        }
    }
}
