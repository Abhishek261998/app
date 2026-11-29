package com.hmscrm.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val password: String,
    val fullName: String,
    val role: String
)

@Entity(tableName = "rooms")
data class RoomEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val roomNumber: String,
    val type: String,
    val price: Double,
    val status: String, // Available, Occupied, Reserved, Cleaning, Maintenance
    val floor: Int = 1
)

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val email: String,
    val segment: String = "Regular",
    val preferences: String = "",
    val loyaltyPoints: Int = 0
)

@Entity(tableName = "reservations")
data class ReservationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookingCode: String,
    val customerName: String,
    val roomNumber: String,
    val checkIn: String,
    val checkOut: String,
    val status: String, // Booked, Checked-In, Checked-Out, Cancelled
    val totalAmount: Double,
    val advance: Double = 0.0
)

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceNumber: String,
    val customerName: String,
    val issueDate: String,
    val total: Double,
    val paid: Double,
    val status: String // Pending, Partial, Paid
)

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    val price: Double,
    val available: Boolean = true
)

@Entity(tableName = "restaurant_orders")
data class RestaurantOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderNumber: String,
    val tableNumber: String,
    val itemsSummary: String,
    val total: Double,
    val status: String // Placed, Preparing, Served, Billed
)

@Entity(tableName = "staff")
data class StaffEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val employeeCode: String,
    val name: String,
    val department: String,
    val role: String,
    val shift: String,
    val status: String
)

@Entity(tableName = "housekeeping")
data class HousekeepingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val roomNumber: String,
    val taskType: String,
    val assignee: String,
    val date: String,
    val priority: String,
    val status: String
)

@Entity(tableName = "campaigns")
data class CampaignEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val channel: String,
    val targetSegment: String,
    val budget: Double,
    val status: String
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val category: String,
    val description: String,
    val amount: Double
)
