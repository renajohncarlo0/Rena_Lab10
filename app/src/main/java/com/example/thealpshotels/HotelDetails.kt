package com.example.thealpshotels

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.thealpshotels.ui.theme.TheAlpsHotelsTheme
import com.google.gson.Gson
import java.io.FileNotFoundException

// --- DATA CLASSES (Mula sa HotelDetails) ---
data class HotelDetailsJson(
    val hotel_name: String = "Hotel Not Found",
    val guest_reviews: GuestReviewsObject = GuestReviewsObject(),
    val rooms: List<RoomJson> = emptyList()
)

data class GuestReviewsObject(
    val ratings_categories: List<Map<String, Double>> = emptyList(),
    val reviews_objects: List<ReviewObject> = emptyList()
)

data class ReviewObject(
    val username: String,
    val country: String,
    val review_text: String
)

data class RoomJson(
    val room_type: String,
    val room_price_for_one_night: Double,
    val room_features: List<String>
)

data class HotelDetails(
    val hotel_name: String = "Hotel Not Found",
    val guest_reviews: List<GuestReview> = emptyList(),
    val room_selection: List<Room> = emptyList()
)

data class GuestReview(
    val guest_name: String,
    val review_score: Double,
    val review_text: String
)

data class Room(
    val room_type: String,
    val price_per_night: Double,
    val amenities: List<String>
)

// -----------------------------------------

class HotelDetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val hotelId = intent.getIntExtra("HOTEL_ID", -1)

        enableEdgeToEdge()
        setContent {
            TheAlpsHotelsTheme {
                // Tinawag ang bagong AppScreen
                HotelDetailsAppScreen(hotelId = hotelId, onBackToMain = { finish() })
            }
        }
    }
}

@Composable
fun HotelDetailsAppScreen(hotelId: Int, onBackToMain: () -> Unit) {
    val context = LocalContext.current
    var hotelDetails by remember { mutableStateOf<HotelDetails?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var selectedRoom by remember { mutableStateOf<Room?>(null) }

    // Data-loading logic mula sa original na HotelDetailsScreen
    LaunchedEffect(hotelId) {
        if (hotelId != -1) {
            val fileName = "hotels_details.$hotelId.json"
            try {
                val json = context.assets.open(fileName).bufferedReader().use { it.readText() }
                val parsedDetails = Gson().fromJson(json, HotelDetailsJson::class.java)

                hotelDetails = HotelDetails(
                    hotel_name = parsedDetails.hotel_name,
                    guest_reviews = parsedDetails.guest_reviews.reviews_objects.map { reviewObj ->
                        GuestReview(
                            guest_name = reviewObj.username,
                            review_score = 5.0, // Default score since not in JSON
                            review_text = reviewObj.review_text
                        )
                    },
                    room_selection = parsedDetails.rooms.map { roomJson ->
                        Room(
                            room_type = roomJson.room_type,
                            price_per_night = roomJson.room_price_for_one_night,
                            amenities = roomJson.room_features
                        )
                    }
                )
                errorMessage = null
            } catch (e: FileNotFoundException) {
                errorMessage = "ERROR: File not found in 'assets' folder.\n\nAttempted to load:\n'$fileName'"
                e.printStackTrace()
            } catch (e: Exception) {
                errorMessage = "An unexpected error occurred:\n${e.javaClass.simpleName}\n\nMessage: ${e.message}"
                e.printStackTrace()
            }
        } else {
            errorMessage = "Invalid Hotel ID passed from the previous screen. (ID = -1)"
        }
    }

    // Main UI Logic
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF5F5F5) // Light gray background
    ) {
        when {
            errorMessage != null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(32.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            hotelDetails == null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            // Kung may napiling room, ipakita ang "ExhibitPage" style
            selectedRoom != null -> {
                RoomDetailPage(
                    hotelName = hotelDetails!!.hotel_name,
                    room = selectedRoom!!,
                    onBackClick = { selectedRoom = null }
                )
            }
            // Kung wala pa, ipakita ang main list ng reviews at rooms
            else -> {
                HotelDetailsContent(
                    hotelDetails = hotelDetails!!,
                    onRoomClick = { room -> selectedRoom = room },
                    onBackToMain = onBackToMain
                )
            }
        }
    }
}

@Composable
fun HotelDetailsContent(hotelDetails: HotelDetails, onRoomClick: (Room) -> Unit, onBackToMain: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // --- HEADER ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackToMain) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Main")
            }
            Text(
                text = hotelDetails.hotel_name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            // Placeholder for balance
            Spacer(modifier = Modifier.size(48.dp))
        }

        Divider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 1.dp)

        // --- GUEST REVIEWS SECTION ---
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Guest Reviews",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            hotelDetails.guest_reviews.forEach { review ->
                GuestReviewCard(review)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Divider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 1.dp, modifier = Modifier.padding(horizontal = 16.dp))

        // --- ROOM SELECTION SECTION ---
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Room Selection",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            hotelDetails.room_selection.forEach { room ->
                // Pinapasa ang click event
                RoomSelectionCard(room, onClick = { onRoomClick(room) })
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun RoomDetailPage(hotelName: String, room: Room, onBackClick: () -> Unit) {
    val context = LocalContext.current
    val archedShape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF333333)) // Dark Background
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Placeholder for Room Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 30.dp)
                    .aspectRatio(1f / 1.2f)
                    .clip(archedShape)
                    .background(Color.DarkGray), // Placeholder background
                contentAlignment = Alignment.Center
            ) {
                // Pwedeng palitan ng actual na image
                Image(
                    painter = painterResource(id = R.drawable.avatar), // Paki-palit ng actual image
                    contentDescription = room.room_type,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Bottom banner na kamukha ng sa ArtistPage
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(Color(0xFFC7A747)), // Renaissance Gold
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.padding(start = 20.dp)) {
                        Text(
                            text = room.room_type,
                            color = Color.Black,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = hotelName,
                            color = Color.Black.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(Color.Black)
                            .clickable(onClick = onBackClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack, // Back arrow
                            contentDescription = "Go back to list",
                            tint = Color(0xFFC7A747) // Gold
                        )
                    }
                }
            }

            // Room Amenities section na parang "comment"
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 20.dp, bottom = 20.dp)
            ) {
                Text(
                    text = "Amenities Included:",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                room.amenities.forEach { amenity ->
                    Text(
                        text = "• $amenity",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 16.sp,
                        lineHeight = 24.sp
                    )
                }
            }

            // Book Now Button
            Button(
                onClick = {
                    val intent = Intent(context, BookingConfirmationActivity::class.java).apply {
                        putExtra("HOTEL_NAME", hotelName)
                        putExtra("ROOM_TYPE", room.room_type)
                        putExtra("PRICE_PER_NIGHT", room.price_per_night)
                    }
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Text("Book Now")
            }
        }
    }
}


// --- GUEST REVIEW CARD (Mula sa original) ---
@Composable
fun GuestReviewCard(review: GuestReview) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = review.guest_name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Rating",
                        tint = Color(0xFFFFD600),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "%.1f".format(review.review_score),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = review.review_text,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun RoomSelectionCard(room: Room, onClick: () -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick), // GINAWANG CLICKABLE
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = room.room_type,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$%.2f".format(room.price_per_night),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            // Pinalitan ng "Details"
            TextButton(onClick = onClick) {
                Text("Details")
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "View Details", modifier = Modifier.rotate(180f))
            }
        }
    }
}
