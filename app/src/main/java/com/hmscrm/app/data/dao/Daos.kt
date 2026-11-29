package com.hmscrm.app.data.dao

import androidx.room.*
import com.hmscrm.app.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    suspend fun login(username: String, password: String): UserEntity?
    @Query("SELECT COUNT(*) FROM users")
    suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(users: List<UserEntity>)
}

@Dao
interface RoomDao {
    @Query("SELECT * FROM rooms ORDER BY roomNumber")
    fun getAll(): Flow<List<RoomEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(room: RoomEntity)
    @Update
    suspend fun update(room: RoomEntity)
    @Delete
    suspend fun delete(room: RoomEntity)
    @Query("SELECT COUNT(*) FROM rooms")
    suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<RoomEntity>)
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY id DESC")
    fun getAll(): Flow<List<CustomerEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(customer: CustomerEntity)
    @Update
    suspend fun update(customer: CustomerEntity)
    @Delete
    suspend fun delete(customer: CustomerEntity)
    @Query("SELECT COUNT(*) FROM customers")
    suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CustomerEntity>)
}

@Dao
interface ReservationDao {
    @Query("SELECT * FROM reservations ORDER BY id DESC")
    fun getAll(): Flow<List<ReservationEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reservation: ReservationEntity)
    @Update
    suspend fun update(reservation: ReservationEntity)
    @Delete
    suspend fun delete(reservation: ReservationEntity)
    @Query("SELECT COUNT(*) FROM reservations")
    suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ReservationEntity>)
}

@Dao
interface InvoiceDao {
    @Query("SELECT * FROM invoices ORDER BY id DESC")
    fun getAll(): Flow<List<InvoiceEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(invoice: InvoiceEntity)
    @Query("SELECT COUNT(*) FROM invoices")
    suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<InvoiceEntity>)
}

@Dao
interface MenuDao {
    @Query("SELECT * FROM menu_items ORDER BY category, name")
    fun getAll(): Flow<List<MenuItemEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: MenuItemEntity)
    @Query("SELECT COUNT(*) FROM menu_items")
    suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MenuItemEntity>)
}

@Dao
interface RestaurantOrderDao {
    @Query("SELECT * FROM restaurant_orders ORDER BY id DESC")
    fun getAll(): Flow<List<RestaurantOrderEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: RestaurantOrderEntity)
    @Query("SELECT COUNT(*) FROM restaurant_orders")
    suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<RestaurantOrderEntity>)
}

@Dao
interface StaffDao {
    @Query("SELECT * FROM staff ORDER BY id DESC")
    fun getAll(): Flow<List<StaffEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(staff: StaffEntity)
    @Query("SELECT COUNT(*) FROM staff")
    suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<StaffEntity>)
}

@Dao
interface HousekeepingDao {
    @Query("SELECT * FROM housekeeping ORDER BY id DESC")
    fun getAll(): Flow<List<HousekeepingEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: HousekeepingEntity)
    @Query("SELECT COUNT(*) FROM housekeeping")
    suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<HousekeepingEntity>)
}

@Dao
interface CampaignDao {
    @Query("SELECT * FROM campaigns ORDER BY id DESC")
    fun getAll(): Flow<List<CampaignEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(campaign: CampaignEntity)
    @Query("SELECT COUNT(*) FROM campaigns")
    suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CampaignEntity>)
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY id DESC")
    fun getAll(): Flow<List<ExpenseEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: ExpenseEntity)
    @Query("SELECT COUNT(*) FROM expenses")
    suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ExpenseEntity>)
}
