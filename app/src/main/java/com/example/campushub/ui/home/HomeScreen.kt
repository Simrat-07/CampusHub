package com.example.campushub.ui.home

import android.graphics.drawable.Icon
import android.net.Uri
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.campushub.data.local.ThemePreferences
import com.example.campushub.model.CampusEvent
import com.example.campushub.ui.auth.AuthViewModel
import kotlinx.coroutines.launch
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.background
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CardDefaults
import com.example.campushub.ui.profile.ProfileAvatar
import com.example.campushub.ui.feed.FullscreenImagePreviewDialog
import com.example.campushub.ui.notifications.NotificationViewModel


@Composable
fun HomeScreen(
    onEventClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    var previewImageUrl by remember { mutableStateOf<String?>(null) }


    var showCreateEventSheet by remember { mutableStateOf(false) }
    val filteredEvents = if (uiState.selectedCategory == "ALL") {
        uiState.events
    } else {
        uiState.events.filter {
            it.category.equals(uiState.selectedCategory, ignoreCase = true)
        }
    }
    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateEventSheet = true },
                text = { Text("Create Event", fontWeight = FontWeight.Bold) },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Create Event"
                    )
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (uiState.errorMessage != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("${uiState.errorMessage}")
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            viewModel.loadEvents()
                        }
                    ) {
                        Text("Retry")
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Hello ${authViewModel.currentUserName}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Discover campus events",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onProfileClick) {
                        ProfileAvatar(
                            photoUrl = authViewModel.currentUserPhotoUrl,
                            name = authViewModel.currentUserName,
                            size = 40.dp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        viewModel.onSearchQueryChanged(it)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    placeholder = { Text("Search events...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search"
                        )
                    },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp)
                ) {
                    items(uiState.categories) { category ->
                        FilterChip(
                            selected = uiState.selectedCategory == category,
                            onClick = {
                                viewModel.onCategorySelected(
                                    category
                                )
                            },
                            label = {
                                Text(
                                    text = category
                                )
                            }

                        )

                    }
                }

                if (filteredEvents.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "No events found",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap + Create Event to post the first one!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        items(filteredEvents, key = { it.id }) { event ->
                            ElevatedCard(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { onEventClick(event.id) },
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.elevatedCardElevation(
                                    defaultElevation = 3.dp
                                )
                            ) {
                                val banner = event.imageUrl?.ifBlank { null }
                                    ?: getEventBannerUrl(event.category)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    SubcomposeAsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(banner)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = event.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clickable { previewImageUrl = banner },
                                        loading = {
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(32.dp),
                                                    strokeWidth = 2.dp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    )
                                }
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        event.title,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        event.date,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        event.location,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    AssistChip(
                                        onClick = {},
                                        label = {
                                            Text(event.category)
                                        }
                                    )

                                }
                            }
                        }
                    }
                }
            }

        }

        if (showCreateEventSheet) {
            CreateEventBottomSheet(
                categories = uiState.categories.filter { it != "ALL" },
                isSubmitting = uiState.isCreatingEvent,
                onDismiss = { showCreateEventSheet = false },
                onCreateEvent = { title, date, location, category, description, posterUri ->
                    viewModel.createEvent(title, date, location, category, description, posterUri) {
                        showCreateEventSheet = false
                    }
                }
            )
        }
    }
    if (previewImageUrl != null) {
        FullscreenImagePreviewDialog(
            imageUrl = previewImageUrl,
            onDismiss = { previewImageUrl = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEventBottomSheet(
    categories: List<String>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onCreateEvent: (title: String, date: String, location: String, category: String, description: String, posterUri: Uri?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf<Calendar?>(null) }
    var selectedTime by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var location by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(EventCategory.GENERAL) }
    var description by remember { mutableStateOf("") }
    val context = LocalContext.current
    val eventTime = selectedDate?.clone() as? Calendar
    selectedTime?.let { (hour, minute) ->
        eventTime?.apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    val dateIsValid = eventTime != null && selectedTime != null &&
        eventTime.timeInMillis > System.currentTimeMillis()
    val formIsValid = EventFormValidation.isValid(title, location, description) &&
        dateIsValid && !isSubmitting
    var selectedPosterUri by remember { mutableStateOf<Uri?>(null) }
    val photoPicker =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri ->
            selectedPosterUri = uri
        }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(
                    rememberScrollState()
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Create Campus Event",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(EventFormValidation.TITLE_LIMIT) },
                label = { Text("Event Title *") },
                placeholder = { Text("e.g. Hackathon 2026") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            EventPickerField(
                label = "Date *",
                value = selectedDate?.let {
                    SimpleDateFormat("MMM d, yyyy", Locale.US).format(it.time)
                }.orEmpty(),
                onClick = {
                    val initial = selectedDate ?: Calendar.getInstance()
                    DatePickerDialog(context, { _, year, month, day ->
                        selectedDate = Calendar.getInstance().apply {
                            set(year, month, day, 0, 0, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                    }, initial.get(Calendar.YEAR), initial.get(Calendar.MONTH),
                        initial.get(Calendar.DAY_OF_MONTH)).apply {
                        datePicker.minDate = System.currentTimeMillis()
                    }.show()
                }
            )
            EventPickerField(
                label = "Time *",
                value = selectedTime?.let { (hour, minute) ->
                    String.format(Locale.US, "%02d:%02d %s",
                        (hour + 11) % 12 + 1, minute, if (hour < 12) "AM" else "PM")
                }.orEmpty(),
                onClick = {
                    val now = Calendar.getInstance()
                    TimePickerDialog(context, { _, hour, minute ->
                        selectedTime = hour to minute
                    }, selectedTime?.first ?: now.get(Calendar.HOUR_OF_DAY),
                        selectedTime?.second ?: now.get(Calendar.MINUTE), false).show()
                }
            )
            if (eventTime != null && selectedTime != null && !dateIsValid) {
                Text("Choose a future date and time", color = MaterialTheme.colorScheme.error)
            }
            OutlinedTextField(
                value = location,
                onValueChange = { location = it.take(EventFormValidation.LOCATION_LIMIT) },
                label = { Text("Location *") },
                placeholder = { Text("e.g. Main Auditorium") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Text(
                "Select Category",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(EventCategory.values().toList()) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label) }
                    )
                }
            }
            OutlinedTextField(
                value = description,
                onValueChange = { description = it.take(EventFormValidation.DESCRIPTION_LIMIT) },
                label = { Text("Description") },
                placeholder = { Text("Describe what this event is about...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5
            )
            if (selectedPosterUri != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .size(160.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    AsyncImage(
                        model = selectedPosterUri,
                        contentDescription = "Event Poster",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = { selectedPosterUri = null },
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove",
                            tint = Color.White
                        )
                    }
                }
            } else {
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.AddPhotoAlternate, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Event Poster (Gallery)")
                }
            }
            Button(
                onClick = {
                    if (formIsValid && eventTime != null && eventTime.timeInMillis > System.currentTimeMillis()) {
                        val date = SimpleDateFormat("MMM d, yyyy '|' h:mm a", Locale.US)
                            .format(eventTime.time)
                        onCreateEvent(title.trim(), date, location.trim(),
                            selectedCategory.label, description.trim(), selectedPosterUri)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = formIsValid
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Publish Event", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

}




fun getEventBannerUrl(category: String): String {
    return when (category.lowercase()) {
        "technology" -> "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=800&q=80"
        "sports" -> "https://images.unsplash.com/photo-1530549387789-4c1017266635?w=800&q=80"
        "cultural" -> "https://images.unsplash.com/photo-1492684223066-81342ee5ff30?w=800&q=80"
        "career" -> "https://images.unsplash.com/photo-1515187029135-18ee286d815b?w=800&q=80"
        "seminar" -> "https://images.unsplash.com/photo-1475721027785-f74eccf877e2?w=800&q=80"
        else -> "https://images.unsplash.com/photo-1523240795612-9a054b0db644?w=800&q=80"
    }
}
@Composable
private fun EventPickerField(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true,
            singleLine = true
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .semantics { contentDescription = label }
                .clickable(role = Role.Button, onClick = onClick)
        )
    }
}
