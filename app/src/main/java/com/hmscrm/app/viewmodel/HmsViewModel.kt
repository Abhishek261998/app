package com.hmscrm.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hmscrm.app.data.db.HmsDatabase
import com.hmscrm.app.data.entity.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HmsViewModel(app: Application) : AndroidViewModel(app) {
    private val db = HmsDatabase.get(app)

    val rooms = db.roomDao().getAll()
    val customers = db.customerDao().getAll()
    val reservations = db.reservationDao().getAll()
    val invoices = db.invoiceDao().getAll()
    val menuItems = db.menuDao().getAll()
    val orders = db.restaurantOrderDao().getAll()
    val staff = db.staffDao().getAll()
    val housekeeping = db.housekeepingDao().getAll()
    val campaigns = db.campaignDao().getAll()
    val expenses = db.expenseDao().getAll()

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser

    init {
        viewModelScope.launch { HmsDatabase.ensureSeeded(db) }
    }

    fun login(username: String, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val user = db.userDao().login(username.trim(), password)
            _currentUser.value = user
            onResult(user != null)
        }
    }

    fun logout() { _currentUser.value = null }

    fun addRoom(item: RoomEntity) = viewModelScope.launch { db.roomDao().insert(item) }
    fun updateRoom(item: RoomEntity) = viewModelScope.launch { db.roomDao().update(item) }
    fun addCustomer(item: CustomerEntity) = viewModelScope.launch { db.customerDao().insert(item) }
    fun addReservation(item: ReservationEntity) = viewModelScope.launch { db.reservationDao().insert(item) }
    fun updateReservation(item: ReservationEntity) = viewModelScope.launch { db.reservationDao().update(item) }
    fun addInvoice(item: InvoiceEntity) = viewModelScope.launch { db.invoiceDao().insert(item) }
    fun addMenuItem(item: MenuItemEntity) = viewModelScope.launch { db.menuDao().insert(item) }
    fun addOrder(item: RestaurantOrderEntity) = viewModelScope.launch { db.restaurantOrderDao().insert(item) }
    fun addStaff(item: StaffEntity) = viewModelScope.launch { db.staffDao().insert(item) }
    fun addHousekeeping(item: HousekeepingEntity) = viewModelScope.launch { db.housekeepingDao().insert(item) }
    fun addCampaign(item: CampaignEntity) = viewModelScope.launch { db.campaignDao().insert(item) }
    fun addExpense(item: ExpenseEntity) = viewModelScope.launch { db.expenseDao().insert(item) }
}
