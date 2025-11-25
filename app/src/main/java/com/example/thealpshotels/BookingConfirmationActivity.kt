package com.example.thealpshotels

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.thealpshotels.ui.theme.TheAlpsHotelsTheme
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.ceil

// Data class for Booking
data class Booking(
    val firstName: String,
    val lastName: String,
    val checkInDate: String,
    val checkOutDate: String,
    val adults: Int,
    val children: Int,
    val rooms: Int,
    val travelPurpose: String,
    val paymentMethod: String,
    val totalPrice: Double,
    val hotelName: String,
    val roomType: String
)

// Static storage for bookings (in a real app, use database)
object BookingStorage {
    val bookings = mutableListOf<Booking>()
}

class BookingConfirmationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val hotelName = intent.getStringExtra("HOTEL_NAME") ?: "Unknown Hotel"
        val roomType = intent.getStringExtra("ROOM_TYPE") ?: "Unknown Room"
        val pricePerNight = intent.getDoubleExtra("PRICE_PER_NIGHT", 0.0)

        enableEdgeToEdge()
        setContent {
            TheAlpsHotelsTheme {
                BookingConfirmationScreen(
                    hotelName = hotelName,
                    roomType = roomType,
                    pricePerNight = pricePerNight,
                    onBack = { finish() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingConfirmationScreen(
    hotelName: String,
    roomType: String,
    pricePerNight: Double,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    // Form states
    var firstName by remember { mutableStateOf(TextFieldValue("")) }
    var lastName by remember { mutableStateOf(TextFieldValue("")) }
    var checkInDate by remember { mutableStateOf(TextFieldValue("")) }
    var checkOutDate by remember { mutableStateOf(TextFieldValue("")) }
    var adults by remember { mutableStateOf(TextFieldValue("1")) }
    var children by remember { mutableStateOf(TextFieldValue("0")) }
    var travelPurpose by remember { mutableStateOf("For sightseeing") }
    var paymentMethod by remember { mutableStateOf("Cash") }

    // Calculations
    val totalPeople = (adults.text.toIntOrNull() ?: 0) + (children.text.toIntOrNull() ?: 0)
    val numRooms = if (totalPeople > 0) ceil(totalPeople / 2.0).toInt() else 1

    val checkInCal = parseDate(checkInDate.text)
    val checkOutCal = parseDate(checkOutDate.text)
    val numNights = if (checkInCal != null && checkOutCal != null && checkOutCal.after(checkInCal)) {
        ((checkOutCal.timeInMillis - checkInCal.timeInMillis) / (1000 * 60 * 60 * 24)).toInt()
    } else 0

    val basePrice = numRooms * pricePerNight * numNights
    val businessExtra = if (travelPurpose.contains("business")) 150.0 * numRooms else 0.0
    val totalPrice = basePrice + businessExtra

    var showDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Booking Confirm") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("You are going to reserve:", style = MaterialTheme.typography.headlineSmall)

            Spacer(modifier = Modifier.height(16.dp))

            // Hotel and Room Info
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Hotel: $hotelName", style = MaterialTheme.typography.titleMedium)
                    Text("Room: $roomType", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Form
            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("First Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Last Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = checkInDate,
                onValueChange = { checkInDate = it },
                label = { Text("Check-in date") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("e.g. 09/10/2024") }
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = checkOutDate,
                onValueChange = { checkOutDate = it },
                label = { Text("Check-out date") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("e.g. 09/12/2024") }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text("Room type: $roomType")

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = adults,
                    onValueChange = { adults = it },
                    label = { Text("Adults") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = children,
                    onValueChange = { children = it },
                    label = { Text("Children") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Rooms: $numRooms")

            Spacer(modifier = Modifier.height(16.dp))

            // Travel purpose
            Text("Travel for business?")
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = travelPurpose == "For sightseeing",
                    onClick = { travelPurpose = "For sightseeing" }
                )
                Text("For sightseeing")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = travelPurpose == "For business with a meeting room",
                    onClick = { travelPurpose = "For business with a meeting room" }
                )
                Text("+ €150 For business with a meeting room")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Payment method
            Text("Which way to pay?")
            listOf("Cash", "Credit card", "E-Pay").forEach { method ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = paymentMethod == method,
                        onClick = { paymentMethod = method }
                    )
                    Text(method)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Price
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("€")
                Spacer(modifier = Modifier.width(8.dp))
                Text("%.2f".format(totalPrice), style = MaterialTheme.typography.headlineMedium)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    // Validation
                    errorMessage = when {
                        firstName.text.isBlank() -> "First name is required"
                        lastName.text.isBlank() -> "Last name is required"
                        checkInDate.text.isBlank() -> "Check-in date is required"
                        checkOutDate.text.isBlank() -> "Check-out date is required"
                        parseDate(checkInDate.text) == null -> "Invalid check-in date format"
                        parseDate(checkOutDate.text) == null -> "Invalid check-out date format"
                        numNights <= 0 -> "Check-out must be after check-in"
                        adults.text.toIntOrNull() ?: 0 <= 0 -> "At least 1 adult required"
                        else -> null
                    }
                    if (errorMessage == null) {
                        showDialog = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Book now")
            }

            // Error message
            errorMessage?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error)
            }
        }
    }

    // Confirmation dialog
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Confirm Booking") },
            text = { Text("Are you going to book this room?") },
            confirmButton = {
                TextButton(onClick = {
                    showDialog = false
                    // Save booking
                    val booking = Booking(
                        firstName = firstName.text,
                        lastName = lastName.text,
                        checkInDate = checkInDate.text,
                        checkOutDate = checkOutDate.text,
                        adults = adults.text.toIntOrNull() ?: 0,
                        children = children.text.toIntOrNull() ?: 0,
                        rooms = numRooms,
                        travelPurpose = travelPurpose,
                        paymentMethod = paymentMethod,
                        totalPrice = totalPrice,
                        hotelName = hotelName,
                        roomType = roomType
                    )
                    BookingStorage.bookings.add(booking)
                    // Navigate to My Bookings
                    val intent = Intent(context, MyBookingsActivity::class.java)
                    context.startActivity(intent)
                    onBack()
                }) {
                    Text("Yes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("No")
                }
            }
        )
    }
}

fun parseDate(dateStr: String): Calendar? {
    val formats = listOf("MM/dd/yyyy", "MM-dd-yyyy", "MMM dd yyyy")
    for (format in formats) {
        try {
            val sdf = SimpleDateFormat(format, Locale.US)
            val date = sdf.parse(dateStr)
            if (date != null) {
                val cal = Calendar.getInstance()
                cal.time = date
                return cal
            }
        } catch (e: Exception) {
            // Continue to next format
        }
    }
    return null
}