package com.hmscrm.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.hmscrm.app.data.dao.*
import com.hmscrm.app.data.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class, RoomEntity::class, CustomerEntity::class, ReservationEntity::class,
        InvoiceEntity::class, MenuItemEntity::class, RestaurantOrderEntity::class, StaffEntity::class,
        HousekeepingEntity::class, CampaignEntity::class, ExpenseEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HmsDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun roomDao(): RoomDao
    abstract fun customerDao(): CustomerDao
    abstract fun reservationDao(): ReservationDao
    abstract fun invoiceDao(): InvoiceDao
    abstract fun menuDao(): MenuDao
    abstract fun restaurantOrderDao(): RestaurantOrderDao
    abstract fun staffDao(): StaffDao
    abstract fun housekeepingDao(): HousekeepingDao
    abstract fun campaignDao(): CampaignDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile private var INSTANCE: HmsDatabase? = null

        fun get(context: Context): HmsDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, HmsDatabase::class.java, "hms_crm.db")
                .fallbackToDestructiveMigration()
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        INSTANCE?.let { database ->
                            CoroutineScope(Dispatchers.IO).launch { seed(database) }
                        }
                    }
                })
                .build().also { INSTANCE = it }
        }

        suspend fun ensureSeeded(db: HmsDatabase) {
            if (db.userDao().count() == 0) seed(db)
        }

        private suspend fun seed(db: HmsDatabase) {
            if (db.userDao().count() > 0) return
            db.userDao().insertAll(listOf(
                UserEntity(username = "admin", password = "admin123", fullName = "System Admin", role = "Admin"),
                UserEntity(username = "reception", password = "reception123", fullName = "Front Desk", role = "Reception"),
                UserEntity(username = "manager", password = "manager123", fullName = "Hotel Manager", role = "Manager")
            ))
            db.roomDao().insertAll(listOf(
                RoomEntity(roomNumber = "101", type = "Standard", price = 2500.0, status = "Available", floor = 1),
                RoomEntity(roomNumber = "102", type = "Standard", price = 2500.0, status = "Occupied", floor = 1),
                RoomEntity(roomNumber = "201", type = "Deluxe", price = 4000.0, status = "Available", floor = 2),
                RoomEntity(roomNumber = "202", type = "Deluxe", price = 4000.0, status = "Cleaning", floor = 2),
                RoomEntity(roomNumber = "301", type = "Suite", price = 7000.0, status = "Reserved", floor = 3),
                RoomEntity(roomNumber = "401", type = "Family", price = 5500.0, status = "Available", floor = 4)
            ))
            db.customerDao().insertAll(listOf(
                CustomerEntity(name = "Aarav Sharma", phone = "9876543210", email = "aarav@example.com", segment = "Loyal", preferences = "High floor", loyaltyPoints = 120),
                CustomerEntity(name = "Priya Verma", phone = "9876543211", email = "priya@example.com", segment = "Regular", preferences = "Vegetarian", loyaltyPoints = 40),
                CustomerEntity(name = "Rahul Mehta", phone = "9876543212", email = "rahul@example.com", segment = "VIP", preferences = "Late checkout", loyaltyPoints = 200)
            ))
            db.reservationDao().insertAll(listOf(
                ReservationEntity(bookingCode = "BK-1001", customerName = "Aarav Sharma", roomNumber = "102", checkIn = "2026-11-28", checkOut = "2026-12-01", status = "Checked-In", totalAmount = 7500.0, advance = 2000.0),
                ReservationEntity(bookingCode = "BK-1002", customerName = "Rahul Mehta", roomNumber = "301", checkIn = "2026-11-29", checkOut = "2026-12-02", status = "Booked", totalAmount = 21000.0, advance = 5000.0)
            ))
            db.invoiceDao().insertAll(listOf(
                InvoiceEntity(invoiceNumber = "INV-1001", customerName = "Aarav Sharma", issueDate = "2026-11-29", total = 8400.0, paid = 2000.0, status = "Partial"),
                InvoiceEntity(invoiceNumber = "INV-1002", customerName = "Priya Verma", issueDate = "2026-11-27", total = 5000.0, paid = 5000.0, status = "Paid")
            ))
            db.menuDao().insertAll(listOf(
                MenuItemEntity(name = "Masala Dosa", category = "Breakfast", price = 180.0),
                MenuItemEntity(name = "Paneer Butter Masala", category = "Main Course", price = 320.0),
                MenuItemEntity(name = "Coffee", category = "Beverages", price = 120.0),
                MenuItemEntity(name = "Gulab Jamun", category = "Dessert", price = 140.0)
            ))
            db.restaurantOrderDao().insertAll(listOf(
                RestaurantOrderEntity(orderNumber = "ORD-1001", tableNumber = "T2", itemsSummary = "Paneer Butter Masala, Coffee", total = 440.0, status = "Served")
            ))
            db.staffDao().insertAll(listOf(
                StaffEntity(employeeCode = "EMP-001", name = "Riya Kapoor", department = "Front Office", role = "Receptionist", shift = "Morning", status = "Active"),
                StaffEntity(employeeCode = "EMP-002", name = "Amit Kumar", department = "Housekeeping", role = "Supervisor", shift = "Morning", status = "Active"),
                StaffEntity(employeeCode = "EMP-003", name = "Sana Ali", department = "Kitchen", role = "Chef", shift = "Evening", status = "Active")
            ))
            db.housekeepingDao().insertAll(listOf(
                HousekeepingEntity(roomNumber = "202", taskType = "Cleaning", assignee = "Amit Kumar", date = "2026-11-29", priority = "High", status = "In Progress"),
                HousekeepingEntity(roomNumber = "101", taskType = "Inspection", assignee = "Amit Kumar", date = "2026-11-30", priority = "Medium", status = "Pending")
            ))
            db.campaignDao().insertAll(listOf(
                CampaignEntity(name = "Summer Escape", channel = "Email", targetSegment = "Regular", budget = 25000.0, status = "Active"),
                CampaignEntity(name = "VIP Loyalty", channel = "WhatsApp", targetSegment = "VIP", budget = 15000.0, status = "Planned")
            ))
            db.expenseDao().insertAll(listOf(
                ExpenseEntity(date = "2026-11-29", category = "Utilities", description = "Electricity bill", amount = 18000.0),
                ExpenseEntity(date = "2026-11-28", category = "Supplies", description = "Kitchen supplies", amount = 5200.0)
            ))
        }
    }
}
