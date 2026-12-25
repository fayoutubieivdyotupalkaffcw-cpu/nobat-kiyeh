package ir.nobatkiyeh.app

import android.content.Context
import android.net.Uri
import androidx.room.Dao
import androidx.room.Database
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Entity(tableName = "business")
data class BusinessEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val category: String = "",
    val currency: String = "تومان",
    val language: String = "fa",
    val characterTheme: String = "people",
    val animationsEnabled: Boolean = true,
    @ColumnInfo(defaultValue = "127") val workingDaysMask: Int = 127,
    @ColumnInfo(defaultValue = "540") val opensAtMinute: Int = 540,
    @ColumnInfo(defaultValue = "1020") val closesAtMinute: Int = 1020,
    @ColumnInfo(defaultValue = "0") val dailyAppointmentCapacity: Int = 0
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
    val completedAt: Long? = null,
    @ColumnInfo(defaultValue = "0") val timerEnabled: Boolean = false,
    @ColumnInfo(defaultValue = "0") val timerRemainingMillis: Long = 0,
    val timerStartedAt: Long? = null,
    @ColumnInfo(defaultValue = "0") val isScheduled: Boolean = false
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
    suspend fun updateService(id: Long, name: String, price: Long, duration: Int, description: String, active: Boolean): Int

    @Query("UPDATE services SET active=:active WHERE id=:id")
    suspend fun setServiceActive(id: Long, active: Boolean): Int

    @Query("SELECT * FROM providers WHERE active = 1 ORDER BY name")
    fun observeProviders(): Flow<List<ProviderEntity>>

    @Insert
    suspend fun insertProvider(provider: ProviderEntity): Long

    @Query("UPDATE providers SET active=:active WHERE id=:id")
    suspend fun setProviderActive(id: Long, active: Boolean): Int

    @Query("SELECT * FROM customers ORDER BY appointmentAt DESC")
    fun observeCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE status IN ('WAITING','SERVING') ORDER BY queueOrder, id")
    fun observeQueue(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE status IN ('WAITING','SERVING') AND providerId IS :providerId ORDER BY queueOrder, id")
    fun observeQueue(providerId: Long?): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE status IN ('WAITING','SERVING') ORDER BY queueOrder, id")
    suspend fun getQueue(): List<CustomerEntity>

    @Query("SELECT * FROM customers WHERE status IN ('WAITING','SERVING') AND providerId IS :providerId ORDER BY queueOrder, id")
    suspend fun getQueue(providerId: Long?): List<CustomerEntity>

    @Query("SELECT MAX(queueOrder) FROM customers WHERE status IN ('WAITING','SERVING')")
    suspend fun maxQueueOrder(): Long?

    @Query("SELECT MAX(queueOrder) FROM customers WHERE status IN ('WAITING','SERVING') AND providerId IS :providerId")
    suspend fun maxQueueOrder(providerId: Long?): Long?

    @Query("SELECT * FROM customers WHERE id=:id")
    suspend fun getCustomer(id: Long): CustomerEntity?

    @Query("SELECT COUNT(*) FROM customers WHERE status IN ('WAITING','SERVING','COMPLETED') AND appointmentAt >= :start AND appointmentAt < :end")
    suspend fun countAppointments(start: Long, end: Long): Int

    @Query("SELECT * FROM customers WHERE status='SERVING' ORDER BY queueOrder LIMIT 1")
    suspend fun getServing(): CustomerEntity?

    @Query("SELECT * FROM customers WHERE status='SERVING' AND providerId IS :providerId ORDER BY queueOrder LIMIT 1")
    suspend fun getServing(providerId: Long?): CustomerEntity?

    @Query("SELECT * FROM number_sequence WHERE id=1")
    suspend fun getSequence(): NumberSequenceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSequence(sequence: NumberSequenceEntity)

    @Insert
    suspend fun insertCustomer(customer: CustomerEntity): Long

    @Query("UPDATE customers SET status=:status, queueOrder=:order, completedAt=:completedAt WHERE id=:id")
    suspend fun updateCustomerState(id: Long, status: String, order: Long, completedAt: Long?): Int

    @Query("UPDATE customers SET name=:name, phone=:phone, serviceName=:serviceName, price=:price, durationMinutes=:duration, appointmentAt=:appointmentAt, notes=:notes, providerId=:providerId, queueOrder=:queueOrder, isScheduled=:isScheduled WHERE id=:id")
    suspend fun editCustomer(id: Long, name: String, phone: String, serviceName: String, price: Long, duration: Int, appointmentAt: Long, notes: String, providerId: Long?, queueOrder: Long, isScheduled: Boolean): Int

    @Query("UPDATE customers SET timerEnabled=:enabled, timerRemainingMillis=:remaining, timerStartedAt=:startedAt WHERE id=:id")
    suspend fun updateTimer(id: Long, enabled: Boolean, remaining: Long, startedAt: Long?): Int

    @Query("SELECT * FROM ledger ORDER BY createdAt DESC")
    fun observeLedger(): Flow<List<LedgerEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLedger(entry: LedgerEntity): Long

    @Query("SELECT * FROM ledger WHERE id=:id")
    suspend fun getLedgerEntry(id: Long): LedgerEntity?

    @Query("UPDATE ledger SET kind=:kind, category=:category, description=:description, amount=:amount, createdAt=:createdAt WHERE id=:id AND customerId IS NULL")
    suspend fun updateManualLedgerEntry(id: Long, kind: String, category: String, description: String, amount: Long, createdAt: Long): Int

    @Query("DELETE FROM ledger WHERE id=:id AND customerId IS NULL")
    suspend fun deleteManualLedgerEntry(id: Long): Int

    @Query("SELECT EXISTS(SELECT 1 FROM ledger WHERE customerId=:customerId)")
    suspend fun hasIncomeForCustomer(customerId: Long): Boolean

    @Query("DELETE FROM customers WHERE status IN ('WAITING','SERVING')")
    suspend fun clearActiveQueue(): Int

    @Query("DELETE FROM customers WHERE id=:id AND status='CANCELLED' AND NOT EXISTS(SELECT 1 FROM ledger WHERE customerId=:id)")
    suspend fun deleteUnbilledCancelledCustomer(id: Long): Int

    @Query("UPDATE customers SET status='CANCELLED' WHERE status IN ('WAITING','SERVING') AND appointmentAt >= :start AND appointmentAt < :end")
    suspend fun cancelAppointmentsForDay(start: Long, end: Long): Int
}

@Database(
    entities = [
        BusinessEntity::class, ServiceEntity::class, ProviderEntity::class,
        NumberSequenceEntity::class, CustomerEntity::class, LedgerEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class NobatDatabase : RoomDatabase() {
    abstract fun dao(): NobatDao

    companion object {
        @Volatile private var instance: NobatDatabase? = null
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE customers ADD COLUMN timerEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE customers ADD COLUMN timerRemainingMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE customers ADD COLUMN timerStartedAt INTEGER")
            }
        }
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE business ADD COLUMN workingDaysMask INTEGER NOT NULL DEFAULT 127")
                db.execSQL("ALTER TABLE business ADD COLUMN opensAtMinute INTEGER NOT NULL DEFAULT 540")
                db.execSQL("ALTER TABLE business ADD COLUMN closesAtMinute INTEGER NOT NULL DEFAULT 1020")
                db.execSQL("ALTER TABLE business ADD COLUMN dailyAppointmentCapacity INTEGER NOT NULL DEFAULT 0")
            }
        }
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE customers ADD COLUMN isScheduled INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun get(context: Context): NobatDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                NobatDatabase::class.java,
                "nobat-kiyeh.db"
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build().also { instance = it }
        }

        fun closeInstance() = synchronized(this) {
            instance?.close()
            instance = null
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
        notes: String,
        providerId: Long? = null,
        isScheduled: Boolean = false
    ): Long = db.withTransaction {
        require(name.isNotBlank()) { "نام مشتری لازم است" }
        require(price >= 0 && duration > 0) { "مبلغ یا مدت نامعتبر است" }
        val business = dao.getBusiness()
        val dayStart = java.util.Calendar.getInstance().apply {
            timeInMillis = appointmentAt
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val dayEnd = (dayStart.clone() as java.util.Calendar).apply { add(java.util.Calendar.DAY_OF_MONTH, 1) }
        val capacity = business?.dailyAppointmentCapacity ?: 0
        require(capacity == 0 || dao.countAppointments(dayStart.timeInMillis, dayEnd.timeInMillis) < capacity) {
            "ظرفیت نوبت‌های این روز تکمیل شده است"
        }
        if (isScheduled && business != null) validateAppointment(business, appointmentAt, duration)
        val sequence = dao.getSequence() ?: NumberSequenceEntity()
        val order = (dao.maxQueueOrder(providerId) ?: 0L) + 1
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
                providerId = providerId,
                queueOrder = order,
                isScheduled = isScheduled
            )
        )
        dao.saveSequence(sequence.copy(nextNumber = sequence.nextNumber + 1))
        id
    }

    suspend fun startNext(providerId: Long? = null) = db.withTransaction {
        if (dao.getServing(providerId) == null) {
            dao.getQueue(providerId).firstOrNull {
                it.status == "WAITING" && (!it.isScheduled || it.appointmentAt <= System.currentTimeMillis())
            }?.let {
                dao.updateCustomerState(it.id, "SERVING", it.queueOrder, null)
            }
        }
    }

    suspend fun finishCurrent(providerId: Long? = null) = db.withTransaction {
        val current = dao.getServing(providerId) ?: return@withTransaction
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
        startNext(current.providerId)
    }

    suspend fun skipCurrent(providerId: Long? = null) = db.withTransaction {
        val current = dao.getServing(providerId) ?: return@withTransaction
        val newOrder = (dao.maxQueueOrder(current.providerId) ?: current.queueOrder) + 1
        dao.updateCustomerState(current.id, "WAITING", newOrder, null)
        startNext(current.providerId)
    }

    suspend fun moveCustomer(id: Long, direction: Int) = db.withTransaction {
        val customer = dao.getCustomer(id) ?: return@withTransaction
        val queue = dao.getQueue(customer.providerId).filter { it.status == "WAITING" }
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
        if (customer.status == "SERVING") startNext(customer.providerId)
    }

    suspend fun returnToQueue(id: Long) = db.withTransaction {
        val customer = dao.getCustomer(id) ?: return@withTransaction
        val order = (dao.maxQueueOrder(customer.providerId) ?: 0L) + 1
        dao.updateCustomerState(id, "WAITING", order, null)
    }

    suspend fun deleteCancelledCustomer(id: Long) {
        require(dao.deleteUnbilledCancelledCustomer(id) == 1) {
            "فقط مشتری لغوشدهٔ بدون تراکنش مالی قابل حذف است"
        }
    }

    suspend fun updateCustomer(
        id: Long, name: String, phone: String, serviceName: String, price: Long,
        duration: Int, appointmentAt: Long, notes: String, providerId: Long? = null,
        isScheduled: Boolean = false
    ) = db.withTransaction {
        require(name.isNotBlank()) { "نام مشتری لازم است" }
        require(price >= 0 && duration > 0) { "مبلغ یا مدت نامعتبر است" }
        val existing = dao.getCustomer(id) ?: error("مشتری پیدا نشد")
        val business = dao.getBusiness()
        if (isScheduled && business != null) validateAppointment(business, appointmentAt, duration)
        val dayStart = java.util.Calendar.getInstance().apply {
            timeInMillis = appointmentAt
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val dayEnd = (dayStart.clone() as java.util.Calendar).apply { add(java.util.Calendar.DAY_OF_MONTH, 1) }
        val capacity = business?.dailyAppointmentCapacity ?: 0
        val onSameDay = existing.appointmentAt >= dayStart.timeInMillis && existing.appointmentAt < dayEnd.timeInMillis
        require(capacity == 0 || onSameDay || dao.countAppointments(dayStart.timeInMillis, dayEnd.timeInMillis) < capacity) {
            "ظرفیت نوبت‌های این روز تکمیل شده است"
        }
        val order = if (existing.providerId == providerId) existing.queueOrder
        else (dao.maxQueueOrder(providerId) ?: 0L) + 1
        dao.editCustomer(id, name.trim(), phone.trim(), serviceName.trim(), price, duration, appointmentAt, notes.trim(), providerId, order, isScheduled)
    }

    suspend fun addLedgerEntry(kind: String, description: String, amount: Long, category: String, createdAt: Long = System.currentTimeMillis()) {
        require(kind in setOf("INCOME", "EXPENSE")) { "نوع تراکنش نامعتبر است" }
        require(description.isNotBlank() && category.isNotBlank() && amount > 0) { "شرح، دسته‌بندی و مبلغ معتبر وارد کنید" }
        dao.insertLedger(
            LedgerEntity(
                kind = kind,
                category = category,
                description = description.trim(),
                amount = amount,
                createdAt = createdAt
            )
        )
    }

    suspend fun updateManualLedgerEntry(id: Long, kind: String, description: String, amount: Long, category: String, createdAt: Long) {
        require(kind in setOf("INCOME", "EXPENSE")) { "نوع تراکنش نامعتبر است" }
        require(description.isNotBlank() && category.isNotBlank() && amount > 0) { "شرح، دسته‌بندی و مبلغ معتبر وارد کنید" }
        require(dao.updateManualLedgerEntry(id, kind, category.trim(), description.trim(), amount, createdAt) == 1) {
            "این تراکنش قابل ویرایش نیست"
        }
    }

    suspend fun deleteManualLedgerEntry(id: Long) {
        require(dao.deleteManualLedgerEntry(id) == 1) { "این تراکنش قابل حذف نیست" }
    }

    suspend fun addService(name: String, price: Long, duration: Int, description: String = "") {
        require(name.isNotBlank() && price >= 0 && duration > 0) { "اطلاعات خدمت معتبر نیست" }
        dao.insertService(ServiceEntity(name = name.trim(), price = price, durationMinutes = duration, description = description.trim()))
    }

    suspend fun updateService(id: Long, name: String, price: Long, duration: Int, description: String, active: Boolean) {
        require(name.isNotBlank() && price >= 0 && duration > 0) { "اطلاعات خدمت معتبر نیست" }
        require(dao.updateService(id, name.trim(), price, duration, description.trim(), active) == 1) { "خدمت پیدا نشد" }
    }

    suspend fun deactivateService(id: Long) {
        require(dao.setServiceActive(id, false) == 1) { "خدمت پیدا نشد" }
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

    suspend fun saveBusiness(
        name: String, category: String, language: String, theme: String, animations: Boolean,
        currency: String? = null
    ) {
        val old = dao.getBusiness() ?: BusinessEntity()
        dao.saveBusiness(old.copy(name = name.trim(), category = category.trim(), language = language, characterTheme = theme, animationsEnabled = animations, currency = currency ?: old.currency))
    }

    suspend fun saveBusinessSettings(business: BusinessEntity) {
        require(business.name.isNotBlank()) { "نام کسب‌وکار لازم است" }
        require(business.category.isNotBlank()) { "نوع کسب‌وکار را انتخاب کنید" }
        require(business.workingDaysMask in 1..127) { "حداقل یک روز کاری انتخاب کنید" }
        require(business.opensAtMinute in 0..1439 && business.closesAtMinute in 1..1440 && business.opensAtMinute < business.closesAtMinute) {
            "ساعت کاری معتبر نیست"
        }
        require(business.dailyAppointmentCapacity >= 0) { "ظرفیت نوبت معتبر نیست" }
        require(business.currency in setOf("تومان", "ریال")) { "واحد پول نامعتبر است" }
        dao.saveBusiness(business.copy(name = business.name.trim(), category = business.category.trim()))
    }

    suspend fun setProviderActive(id: Long, active: Boolean) {
        require(dao.setProviderActive(id, active) == 1) { "ارائه‌دهنده پیدا نشد" }
    }

    suspend fun setAppointmentTimer(id: Long, enabled: Boolean, running: Boolean) {
        val customer = dao.getCustomer(id) ?: return
        val now = System.currentTimeMillis()
        val remaining = if (customer.timerStartedAt != null) {
            (customer.timerRemainingMillis - (now - customer.timerStartedAt)).coerceAtLeast(0)
        } else customer.timerRemainingMillis.takeIf { it > 0 } ?: customer.durationMinutes * 60_000L
        val startedAt = if (running) now else null
        val savedRemaining = if (running) remaining else if (!enabled) 0 else remaining
        dao.updateTimer(id, enabled, savedRemaining, startedAt)
    }

    suspend fun resetAppointmentTimer(id: Long) {
        val customer = dao.getCustomer(id) ?: return
        dao.updateTimer(id, true, customer.durationMinutes * 60_000L, null)
    }

    suspend fun backupTo(context: Context, uri: Uri) = withContext(Dispatchers.IO) {
        db.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").use { }
        val source = context.getDatabasePath("nobat-kiyeh.db")
        require(source.isFile) { "پایگاه‌دادهٔ پشتیبان‌گیری پیدا نشد" }
        context.contentResolver.openOutputStream(uri, "wt")?.use { output ->
            source.inputStream().use { input -> input.copyTo(output) }
        } ?: error("فایل مقصد برای نوشتن باز نشد")
    }

    suspend fun restoreFrom(context: Context, uri: Uri) = withContext(Dispatchers.IO) {
        val destination = context.getDatabasePath("nobat-kiyeh.db")
        val temporary = File(context.cacheDir, "nobat-restore-${System.currentTimeMillis()}.db")
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                temporary.outputStream().use { output -> input.copyTo(output) }
            } ?: error("فایل پشتیبان برای خواندن باز نشد")
            require(temporary.length() > 0) { "فایل پشتیبان خالی است" }
            android.database.sqlite.SQLiteDatabase.openDatabase(
                temporary.absolutePath, null, android.database.sqlite.SQLiteDatabase.OPEN_READONLY
            ).use { restored ->
                val version = restored.version
                require(version in 1..4) { "نسخهٔ فایل پشتیبان پشتیبانی نمی‌شود" }
                restored.rawQuery("PRAGMA quick_check", null).use { cursor ->
                    require(cursor.moveToFirst() && cursor.getString(0) == "ok") { "فایل پشتیبان سالم نیست" }
                }
                require(
                    restored.rawQuery(
                        "SELECT COUNT(*) FROM sqlite_master WHERE type='table' AND name IN ('customers','business','services','ledger')",
                        null
                    ).use { cursor -> cursor.moveToFirst() && cursor.getInt(0) == 4 }
                ) { "این فایل نسخهٔ پشتیبان نوبت کیه؟ نیست" }
            }
            db.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").use { }
            NobatDatabase.closeInstance()
            val rollback = File(context.cacheDir, "nobat-before-restore-${System.currentTimeMillis()}.db")
            try {
                if (destination.exists()) destination.copyTo(rollback, overwrite = true)
                context.getDatabasePath("nobat-kiyeh.db-wal").delete()
                context.getDatabasePath("nobat-kiyeh.db-shm").delete()
                temporary.copyTo(destination, overwrite = true)
            } catch (error: Exception) {
                if (rollback.isFile) rollback.copyTo(destination, overwrite = true)
                throw error
            } finally {
                rollback.delete()
            }
        } finally {
            temporary.delete()
        }
    }

    suspend fun initialize() = db.withTransaction {
        if (dao.getBusiness() == null) dao.saveBusiness(BusinessEntity())
        if (dao.getSequence() == null) dao.saveSequence(NumberSequenceEntity())
        if (dao.getServices().isEmpty()) {
            dao.insertService(ServiceEntity(name = "خدمت عمومی", price = 0, durationMinutes = 30))
        }
    }
}

internal fun validateAppointment(business: BusinessEntity, appointmentAt: Long, durationMinutes: Int) {
    val calendar = java.util.Calendar.getInstance().apply { timeInMillis = appointmentAt }
    val minuteOfDay = calendar.get(java.util.Calendar.HOUR_OF_DAY) * 60 + calendar.get(java.util.Calendar.MINUTE)
    val weekdayBit = 1 shl (calendar.get(java.util.Calendar.DAY_OF_WEEK) - 1)
    require(business.workingDaysMask and weekdayBit != 0) { "این روز جزو روزهای کاری نیست" }
    require(minuteOfDay >= business.opensAtMinute && minuteOfDay + durationMinutes <= business.closesAtMinute) {
        "زمان انتخاب‌شده خارج از ساعت کاری است"
    }
}
