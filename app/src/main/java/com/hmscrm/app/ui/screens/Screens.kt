package com.hmscrm.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hmscrm.app.data.entity.*
import com.hmscrm.app.viewmodel.HmsViewModel

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 8.dp))
}

@Composable
fun DashboardScreen(vm: HmsViewModel) {
    val rooms by vm.rooms.collectAsState(initial = emptyList())
    val reservations by vm.reservations.collectAsState(initial = emptyList())
    val customers by vm.customers.collectAsState(initial = emptyList())
    val invoices by vm.invoices.collectAsState(initial = emptyList())
    val expenses by vm.expenses.collectAsState(initial = emptyList())
    val occupied = rooms.count { it.status == "Occupied" }
    val available = rooms.count { it.status == "Available" }
    val revenue = invoices.sumOf { it.paid }
    val pending = invoices.sumOf { (it.total - it.paid).coerceAtLeast(0.0) }
    val profit = revenue - expenses.sumOf { it.amount }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Hotel Operations Overview", style = MaterialTheme.typography.bodyLarge) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Rooms Occupied", "$occupied / ${rooms.size}", Modifier.weight(1f))
                    StatCard("Available", "$available", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Revenue", "₹${"%.0f".format(revenue)}", Modifier.weight(1f))
                    StatCard("Pending", "₹${"%.0f".format(pending)}", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Customers", "${customers.size}", Modifier.weight(1f))
                    StatCard("Net Profit", "₹${"%.0f".format(profit)}", Modifier.weight(1f))
                }
            }
        }
        item { SectionTitle("Recent Reservations") }
        items(reservations.take(5)) { r ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("${r.bookingCode} - ${r.customerName}", fontWeight = FontWeight.SemiBold)
                    Text("Room ${r.roomNumber} | ${r.checkIn} to ${r.checkOut} | ${r.status}")
                }
            }
        }
    }
}

@Composable
fun ReservationsScreen(vm: HmsViewModel) {
    val reservations by vm.reservations.collectAsState(initial = emptyList())
    var bookingCode by remember { mutableStateOf("") }
    var customer by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("") }
    var checkIn by remember { mutableStateOf("2026-11-29") }
    var checkOut by remember { mutableStateOf("2026-11-30") }
    var status by remember { mutableStateOf("Booked") }
    var amount by remember { mutableStateOf("") }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionTitle("New Reservation") }
        item { OutlinedTextField(bookingCode, { bookingCode = it }, label = { Text("Booking Code") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(customer, { customer = it }, label = { Text("Customer Name") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(room, { room = it }, label = { Text("Room Number") }, modifier = Modifier.fillMaxWidth()) }
        item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(checkIn, { checkIn = it }, label = { Text("Check-in") }, modifier = Modifier.weight(1f))
            OutlinedTextField(checkOut, { checkOut = it }, label = { Text("Check-out") }, modifier = Modifier.weight(1f))
        } }
        item { OutlinedTextField(status, { status = it }, label = { Text("Status (Booked/Checked-In/Checked-Out/Cancelled)") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(amount, { amount = it }, label = { Text("Total Amount") }, modifier = Modifier.fillMaxWidth()) }
        item {
            Button(onClick = {
                if (customer.isNotBlank() && room.isNotBlank()) {
                    vm.addReservation(ReservationEntity(bookingCode = bookingCode.ifBlank { "BK-${System.currentTimeMillis() % 100000}" }, customerName = customer, roomNumber = room, checkIn = checkIn, checkOut = checkOut, status = status, totalAmount = amount.toDoubleOrNull() ?: 0.0))
                    bookingCode = ""; customer = ""; room = ""; amount = ""
                }
            }) { Text("Add Reservation") }
        }
        item { SectionTitle("All Reservations") }
        items(reservations) { r ->
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                Text("${r.bookingCode} - ${r.customerName}", fontWeight = FontWeight.SemiBold)
                Text("Room ${r.roomNumber} • ${r.checkIn} to ${r.checkOut}")
                Text("Status: ${r.status} • ₹${"%.2f".format(r.totalAmount)}")
            } }
        }
    }
}

@Composable
fun CustomersScreen(vm: HmsViewModel) {
    val customers by vm.customers.collectAsState(initial = emptyList())
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var segment by remember { mutableStateOf("Regular") }
    var prefs by remember { mutableStateOf("") }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionTitle("Add Customer") }
        item { OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(phone, { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(segment, { segment = it }, label = { Text("Segment") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(prefs, { prefs = it }, label = { Text("Preferences") }, modifier = Modifier.fillMaxWidth()) }
        item { Button(onClick = { if (name.isNotBlank()) { vm.addCustomer(CustomerEntity(name = name, phone = phone, email = email, segment = segment, preferences = prefs)); name=""; phone=""; email=""; prefs="" } }) { Text("Save Customer") } }
        item { SectionTitle("Customer Profiles") }
        items(customers) { c ->
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                Text(c.name, fontWeight = FontWeight.SemiBold)
                Text("${c.phone} • ${c.email}")
                Text("Segment: ${c.segment} • Loyalty: ${c.loyaltyPoints}")
                if (c.preferences.isNotBlank()) Text("Prefs: ${c.preferences}")
            } }
        }
    }
}

@Composable
fun RoomsScreen(vm: HmsViewModel) {
    val rooms by vm.rooms.collectAsState(initial = emptyList())
    var number by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Standard") }
    var price by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Available") }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionTitle("Add Room") }
        item { OutlinedTextField(number, { number = it }, label = { Text("Room Number") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(type, { type = it }, label = { Text("Type") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(price, { price = it }, label = { Text("Price") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(status, { status = it }, label = { Text("Status") }, modifier = Modifier.fillMaxWidth()) }
        item { Button(onClick = { if (number.isNotBlank()) { vm.addRoom(RoomEntity(roomNumber = number, type = type, price = price.toDoubleOrNull() ?: 0.0, status = status)); number=""; price="" } }) { Text("Add Room") } }
        item { SectionTitle("Room Inventory") }
        items(rooms) { r ->
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                Text("Room ${r.roomNumber} - ${r.type}", fontWeight = FontWeight.SemiBold)
                Text("₹${"%.0f".format(r.price)} • ${r.status} • Floor ${r.floor}")
            } }
        }
    }
}

@Composable
fun BillingScreen(vm: HmsViewModel) {
    val invoices by vm.invoices.collectAsState(initial = emptyList())
    var invNo by remember { mutableStateOf("") }
    var customer by remember { mutableStateOf("") }
    var total by remember { mutableStateOf("") }
    var paid by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Pending") }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionTitle("Create Invoice") }
        item { OutlinedTextField(invNo, { invNo = it }, label = { Text("Invoice Number") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(customer, { customer = it }, label = { Text("Customer") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(total, { total = it }, label = { Text("Total") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(paid, { paid = it }, label = { Text("Paid") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(status, { status = it }, label = { Text("Status") }, modifier = Modifier.fillMaxWidth()) }
        item { Button(onClick = { if (customer.isNotBlank()) { vm.addInvoice(InvoiceEntity(invoiceNumber = invNo.ifBlank { "INV-${System.currentTimeMillis() % 100000}" }, customerName = customer, issueDate = "2026-11-29", total = total.toDoubleOrNull() ?: 0.0, paid = paid.toDoubleOrNull() ?: 0.0, status = status)); invNo=""; customer=""; total=""; paid="" } }) { Text("Save Invoice") } }
        item { SectionTitle("Invoices") }
        items(invoices) { i ->
            Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) {
                Text("${i.invoiceNumber} - ${i.customerName}", fontWeight = FontWeight.SemiBold)
                Text("Total: ₹${"%.2f".format(i.total)} • Paid: ₹${"%.2f".format(i.paid)} • ${i.status}")
            } }
        }
    }
}

@Composable
fun RestaurantScreen(vm: HmsViewModel) {
    val menu by vm.menuItems.collectAsState(initial = emptyList())
    val orders by vm.orders.collectAsState(initial = emptyList())
    var name by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("Main Course") }
    var price by remember { mutableStateOf("") }
    var table by remember { mutableStateOf("T1") }
    var itemsSummary by remember { mutableStateOf("") }
    var orderTotal by remember { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionTitle("Menu Item") }
        item { OutlinedTextField(name, { name = it }, label = { Text("Item Name") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(cat, { cat = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(price, { price = it }, label = { Text("Price") }, modifier = Modifier.fillMaxWidth()) }
        item { Button(onClick = { if (name.isNotBlank()) { vm.addMenuItem(MenuItemEntity(name = name, category = cat, price = price.toDoubleOrNull() ?: 0.0)); name=""; price="" } }) { Text("Add Menu Item") } }
        item { SectionTitle("New Order") }
        item { OutlinedTextField(table, { table = it }, label = { Text("Table") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(itemsSummary, { itemsSummary = it }, label = { Text("Items Summary") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(orderTotal, { orderTotal = it }, label = { Text("Total") }, modifier = Modifier.fillMaxWidth()) }
        item { Button(onClick = { if (itemsSummary.isNotBlank()) { vm.addOrder(RestaurantOrderEntity(orderNumber = "ORD-${System.currentTimeMillis()%100000}", tableNumber = table, itemsSummary = itemsSummary, total = orderTotal.toDoubleOrNull() ?: 0.0, status = "Placed")); itemsSummary=""; orderTotal="" } }) { Text("Create Order") } }
        item { SectionTitle("Menu") }
        items(menu) { m -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) { Text(m.name, fontWeight = FontWeight.SemiBold); Text("${m.category} • ₹${"%.2f".format(m.price)}") } } }
        item { SectionTitle("Orders") }
        items(orders) { o -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) { Text("${o.orderNumber} - ${o.tableNumber}", fontWeight = FontWeight.SemiBold); Text(o.itemsSummary); Text("${o.status} • ₹${"%.2f".format(o.total)}") } } }
    }
}

@Composable
fun StaffScreen(vm: HmsViewModel) {
    val staff by vm.staff.collectAsState(initial = emptyList())
    var name by remember { mutableStateOf("") }
    var dept by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var shift by remember { mutableStateOf("Morning") }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionTitle("Add Staff") }
        item { OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(dept, { dept = it }, label = { Text("Department") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(role, { role = it }, label = { Text("Role") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(shift, { shift = it }, label = { Text("Shift") }, modifier = Modifier.fillMaxWidth()) }
        item { Button(onClick = { if (name.isNotBlank()) { vm.addStaff(StaffEntity(employeeCode = "EMP-${System.currentTimeMillis()%100000}", name = name, department = dept, role = role, shift = shift, status = "Active")); name=""; dept=""; role="" } }) { Text("Add Staff") } }
        item { SectionTitle("Employees") }
        items(staff) { s -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) { Text("${s.employeeCode} - ${s.name}", fontWeight = FontWeight.SemiBold); Text("${s.role} • ${s.department} • ${s.shift} • ${s.status}") } } }
    }
}

@Composable
fun HousekeepingScreen(vm: HmsViewModel) {
    val tasks by vm.housekeeping.collectAsState(initial = emptyList())
    var room by remember { mutableStateOf("") }
    var task by remember { mutableStateOf("Cleaning") }
    var assignee by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Pending") }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionTitle("Add Housekeeping / Maintenance Task") }
        item { OutlinedTextField(room, { room = it }, label = { Text("Room Number") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(task, { task = it }, label = { Text("Task Type") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(assignee, { assignee = it }, label = { Text("Assigned To") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(status, { status = it }, label = { Text("Status") }, modifier = Modifier.fillMaxWidth()) }
        item { Button(onClick = { if (room.isNotBlank()) { vm.addHousekeeping(HousekeepingEntity(roomNumber = room, taskType = task, assignee = assignee, date = "2026-11-29", priority = "Medium", status = status)); room=""; assignee="" } }) { Text("Save Task") } }
        item { SectionTitle("Tasks") }
        items(tasks) { t -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) { Text("Room ${t.roomNumber} - ${t.taskType}", fontWeight = FontWeight.SemiBold); Text("${t.assignee} • ${t.date} • ${t.priority} • ${t.status}") } } }
    }
}

@Composable
fun MarketingScreen(vm: HmsViewModel) {
    val campaigns by vm.campaigns.collectAsState(initial = emptyList())
    val customers by vm.customers.collectAsState(initial = emptyList())
    var name by remember { mutableStateOf("") }
    var channel by remember { mutableStateOf("Email") }
    var segment by remember { mutableStateOf("Regular") }
    var budget by remember { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionTitle("Create Campaign") }
        item { OutlinedTextField(name, { name = it }, label = { Text("Campaign Name") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(channel, { channel = it }, label = { Text("Channel") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(segment, { segment = it }, label = { Text("Target Segment") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(budget, { budget = it }, label = { Text("Budget") }, modifier = Modifier.fillMaxWidth()) }
        item { Button(onClick = { if (name.isNotBlank()) { vm.addCampaign(CampaignEntity(name = name, channel = channel, targetSegment = segment, budget = budget.toDoubleOrNull() ?: 0.0, status = "Active")); name=""; budget="" } }) { Text("Save Campaign") } }
        item { SectionTitle("Campaigns") }
        items(campaigns) { c -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) { Text(c.name, fontWeight = FontWeight.SemiBold); Text("${c.channel} • ${c.targetSegment} • ₹${"%.0f".format(c.budget)} • ${c.status}") } } }
        item { SectionTitle("Loyalty / Segments") }
        items(customers) { c -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) { Text(c.name, fontWeight = FontWeight.SemiBold); Text("${c.segment} • ${c.loyaltyPoints} points") } } }
    }
}

@Composable
fun ReportsScreen(vm: HmsViewModel) {
    val invoices by vm.invoices.collectAsState(initial = emptyList())
    val rooms by vm.rooms.collectAsState(initial = emptyList())
    val customers by vm.customers.collectAsState(initial = emptyList())
    val expenses by vm.expenses.collectAsState(initial = emptyList())
    val revenue = invoices.sumOf { it.paid }
    val billed = invoices.sumOf { it.total }
    val expenseTotal = expenses.sumOf { it.amount }
    val occupied = rooms.count { it.status == "Occupied" }
    val occupancy = if (rooms.isEmpty()) 0.0 else occupied * 100.0 / rooms.size

    var expCat by remember { mutableStateOf("Utilities") }
    var expDesc by remember { mutableStateOf("") }
    var expAmt by remember { mutableStateOf("") }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionTitle("Reports & Analytics") }
        item { Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { StatCard("Billed", "₹${"%.0f".format(billed)}", Modifier.weight(1f)); StatCard("Collected", "₹${"%.0f".format(revenue)}", Modifier.weight(1f)) } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { StatCard("Expenses", "₹${"%.0f".format(expenseTotal)}", Modifier.weight(1f)); StatCard("Net Profit", "₹${"%.0f".format(revenue-expenseTotal)}", Modifier.weight(1f)) } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { StatCard("Occupancy", "${"%.1f".format(occupancy)}%", Modifier.weight(1f)); StatCard("Customers", "${customers.size}", Modifier.weight(1f)) } }
        item { SectionTitle("Add Expense") }
        item { OutlinedTextField(expCat, { expCat = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(expDesc, { expDesc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(expAmt, { expAmt = it }, label = { Text("Amount") }, modifier = Modifier.fillMaxWidth()) }
        item { Button(onClick = { val amt = expAmt.toDoubleOrNull() ?: 0.0; if (amt > 0) { vm.addExpense(ExpenseEntity(date = "2026-11-29", category = expCat, description = expDesc, amount = amt)); expDesc=""; expAmt="" } }) { Text("Add Expense") } }
        item { SectionTitle("Expense Report") }
        items(expenses) { e -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) { Text("${e.category} - ₹${"%.2f".format(e.amount)}", fontWeight = FontWeight.SemiBold); Text("${e.date} • ${e.description}") } } }
    }
}
