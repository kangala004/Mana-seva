package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HomeRepairService
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.HomeRepairService
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.BookingRepository
import com.example.data.ServiceCategory
import com.example.data.UiState
import com.example.ui.RevSevaViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOut
import com.example.ui.components.WhatsAppAlertDialog
import com.example.ui.screens.AyyagaruBookingScreen
import com.example.ui.screens.BookingsScreen
import com.example.ui.screens.ConstructionBookingScreen
import com.example.ui.screens.DriverBookingScreen
import com.example.ui.screens.ElectricianBookingScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LabourBookingScreen
import com.example.ui.theme.RevSevaTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

private enum class RevSevaTab {
    HOME,
    BOOKINGS,
    SERVICES,
    PROFILE
}

private sealed interface ActiveRoute {
    data object MainTabs : ActiveRoute
    data class BookDrivers(val subService: String?) : ActiveRoute
    data class BookLabourers(val subService: String?) : ActiveRoute
    data class BookAyyagaru(val ritual: String?) : ActiveRoute
    data class BookElectricians(val subService: String?) : ActiveRoute
    data class BookConstruction(val subService: String?) : ActiveRoute
}

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RevSevaTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        val uid = user.uid
        val displayName = user.displayName ?: user.email?.substringBefore("@") ?: "Mana Seva User"
        key(uid) {
            RevSevaAuthenticatedApp(
                currentUserId = uid,
                currentUserName = displayName
            )
        }
    }
}

@Composable
private fun RevSevaAuthenticatedApp(
    currentUserId: String,
    currentUserName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: RevSevaViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                RevSevaViewModel(
                    repository = BookingRepository(db),
                    currentUserId = currentUserId,
                    currentUserName = currentUserName
                )
            }
        }
    )

    val selectedHomeArea by viewModel.selectedHomeArea.collectAsStateWithLifecycle()
    val bookingsState by viewModel.bookingsState.collectAsStateWithLifecycle()
    val filteredBookingsState by viewModel.filteredBookingsState.collectAsStateWithLifecycle()
    val bookingAreaFilter by viewModel.bookingAreaFilter.collectAsStateWithLifecycle()
    val bookingCategoryFilter by viewModel.bookingCategoryFilter.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()
    val whatsappAlertBooking by viewModel.whatsappAlertBooking.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(RevSevaTab.SERVICES) }
    var activeRoute by remember { mutableStateOf<ActiveRoute>(ActiveRoute.MainTabs) }

    val totalBookingsCount = (bookingsState as? UiState.Success)?.data?.size ?: 0

    when (val route = activeRoute) {
        is ActiveRoute.BookDrivers -> {
            DriverBookingScreen(
                initialSubService = route.subService,
                initialArea = selectedHomeArea,
                defaultCustomerName = currentUserName,
                isSubmitting = isSubmitting,
                errorMessage = actionError,
                onBack = {
                    viewModel.clearError()
                    activeRoute = ActiveRoute.MainTabs
                },
                onSubmitBooking = { subService, area, driver, fromPlace, toPlace, date, days, customer, notes ->
                    viewModel.submitBooking(
                        category = ServiceCategory.DRIVERS,
                        subService = subService,
                        area = area,
                        providerName = driver.driverName,
                        providerPhone = driver.whatsappPhone,
                        fromPlace = fromPlace,
                        toPlace = toPlace,
                        bookingDate = date,
                        days = days,
                        peopleCount = 1L,
                        unitPrice = driver.dailyPrice,
                        totalPrice = driver.dailyPrice * days,
                        customerName = customer,
                        notes = notes,
                        onBooked = {
                            currentTab = RevSevaTab.BOOKINGS
                            activeRoute = ActiveRoute.MainTabs
                        }
                    )
                }
            )
        }

        is ActiveRoute.BookLabourers -> {
            LabourBookingScreen(
                initialSubService = route.subService,
                initialArea = selectedHomeArea,
                defaultCustomerName = currentUserName,
                isSubmitting = isSubmitting,
                errorMessage = actionError,
                onBack = {
                    viewModel.clearError()
                    activeRoute = ActiveRoute.MainTabs
                },
                onSubmitBooking = { subService, area, team, date, peopleCount, days, customer, notes ->
                    viewModel.submitBooking(
                        category = ServiceCategory.LABOURERS,
                        subService = subService,
                        area = area,
                        providerName = team.teamName,
                        providerPhone = team.whatsappPhone,
                        fromPlace = "",
                        toPlace = "",
                        bookingDate = date,
                        days = days,
                        peopleCount = peopleCount,
                        unitPrice = team.pricePerPersonPerDay,
                        totalPrice = team.pricePerPersonPerDay * peopleCount * days,
                        customerName = customer,
                        notes = notes,
                        onBooked = {
                            currentTab = RevSevaTab.BOOKINGS
                            activeRoute = ActiveRoute.MainTabs
                        }
                    )
                }
            )
        }

        is ActiveRoute.BookAyyagaru -> {
            AyyagaruBookingScreen(
                initialRitual = route.ritual,
                initialArea = selectedHomeArea,
                defaultCustomerName = currentUserName,
                isSubmitting = isSubmitting,
                errorMessage = actionError,
                onBack = {
                    viewModel.clearError()
                    activeRoute = ActiveRoute.MainTabs
                },
                onSubmitBooking = { ritual, area, ayyagaru, date, fee, customer, venueNotes ->
                    viewModel.submitBooking(
                        category = ServiceCategory.AYYAGARU,
                        subService = ritual,
                        area = area,
                        providerName = ayyagaru.name,
                        providerPhone = ayyagaru.whatsappPhone,
                        fromPlace = "",
                        toPlace = "",
                        bookingDate = date,
                        days = 1L,
                        peopleCount = 1L,
                        unitPrice = fee,
                        totalPrice = fee,
                        customerName = customer,
                        notes = venueNotes,
                        onBooked = {
                            currentTab = RevSevaTab.BOOKINGS
                            activeRoute = ActiveRoute.MainTabs
                        }
                    )
                }
            )
        }

        is ActiveRoute.BookElectricians -> {
            ElectricianBookingScreen(
                initialSubService = route.subService,
                initialArea = selectedHomeArea,
                defaultCustomerName = currentUserName,
                isSubmitting = isSubmitting,
                errorMessage = actionError,
                onBack = {
                    viewModel.clearError()
                    activeRoute = ActiveRoute.MainTabs
                },
                onSubmitBooking = { subService, area, electrician, date, customer, notes ->
                    viewModel.submitBooking(
                        category = ServiceCategory.ELECTRICIANS,
                        subService = subService,
                        area = area,
                        providerName = electrician.electricianName,
                        providerPhone = electrician.whatsappPhone,
                        fromPlace = "",
                        toPlace = "",
                        bookingDate = date,
                        days = 1L,
                        peopleCount = 1L,
                        unitPrice = electrician.visitFee,
                        totalPrice = electrician.visitFee,
                        customerName = customer,
                        notes = notes,
                        onBooked = {
                            currentTab = RevSevaTab.BOOKINGS
                            activeRoute = ActiveRoute.MainTabs
                        }
                    )
                }
            )
        }

        is ActiveRoute.BookConstruction -> {
            ConstructionBookingScreen(
                initialSubService = route.subService,
                initialArea = selectedHomeArea,
                defaultCustomerName = currentUserName,
                isSubmitting = isSubmitting,
                errorMessage = actionError,
                onBack = {
                    viewModel.clearError()
                    activeRoute = ActiveRoute.MainTabs
                },
                onSubmitBooking = { subService, area, provider, date, days, peopleCount, unitPrice, totalPrice, materialIncluded, customer, notes ->
                    viewModel.submitBooking(
                        category = ServiceCategory.CONSTRUCTION,
                        subService = subService,
                        area = area,
                        providerName = provider.providerName,
                        providerPhone = provider.whatsappPhone,
                        fromPlace = "",
                        toPlace = "",
                        bookingDate = date,
                        days = days,
                        peopleCount = peopleCount,
                        unitPrice = unitPrice,
                        totalPrice = totalPrice,
                        customerName = customer,
                        notes = notes,
                        onBooked = {
                            currentTab = RevSevaTab.BOOKINGS
                            activeRoute = ActiveRoute.MainTabs
                        }
                    )
                }
            )
        }

        ActiveRoute.MainTabs -> {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        if (!useNavRail) {
                            Column {
                                HorizontalDivider(
                                    thickness = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 0.dp
                                ) {
                                    NavigationBarItem(
                                        selected = currentTab == RevSevaTab.HOME,
                                        onClick = { currentTab = RevSevaTab.HOME },
                                        icon = {
                                            Icon(
                                                imageVector = if (currentTab == RevSevaTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                                                contentDescription = "Home"
                                            )
                                        },
                                        label = { Text("Home") },
                                        modifier = Modifier.testTag("nav_home")
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == RevSevaTab.BOOKINGS,
                                        onClick = { currentTab = RevSevaTab.BOOKINGS },
                                        icon = {
                                            BadgedBox(
                                                badge = {
                                                    if (totalBookingsCount > 0) {
                                                        Badge { Text(totalBookingsCount.toString()) }
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (currentTab == RevSevaTab.BOOKINGS) Icons.Filled.Bookmarks else Icons.Outlined.Bookmarks,
                                                    contentDescription = "Bookings"
                                                )
                                            }
                                        },
                                        label = { Text("Bookings") },
                                        modifier = Modifier.testTag("nav_bookings")
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == RevSevaTab.SERVICES,
                                        onClick = { currentTab = RevSevaTab.SERVICES },
                                        icon = {
                                            Icon(
                                                imageVector = if (currentTab == RevSevaTab.SERVICES) Icons.Filled.HomeRepairService else Icons.Outlined.HomeRepairService,
                                                contentDescription = "Services"
                                            )
                                        },
                                        label = { Text("Services") },
                                        modifier = Modifier.testTag("nav_services")
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == RevSevaTab.PROFILE,
                                        onClick = { currentTab = RevSevaTab.PROFILE },
                                        icon = {
                                            Icon(
                                                imageVector = if (currentTab == RevSevaTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                                                contentDescription = "Profile"
                                            )
                                        },
                                        label = { Text("Profile") },
                                        modifier = Modifier.testTag("nav_profile")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                NavigationRailItem(
                                    selected = currentTab == RevSevaTab.HOME,
                                    onClick = { currentTab = RevSevaTab.HOME },
                                    icon = { Icon(if (currentTab == RevSevaTab.HOME) Icons.Filled.Home else Icons.Outlined.Home, contentDescription = "Home") },
                                    label = { Text("Home") }
                                )
                                NavigationRailItem(
                                    selected = currentTab == RevSevaTab.BOOKINGS,
                                    onClick = { currentTab == RevSevaTab.BOOKINGS },
                                    icon = { Icon(if (currentTab == RevSevaTab.BOOKINGS) Icons.Filled.Bookmarks else Icons.Outlined.Bookmarks, contentDescription = "Bookings") },
                                    label = { Text("Bookings") }
                                )
                                NavigationRailItem(
                                    selected = currentTab == RevSevaTab.SERVICES,
                                    onClick = { currentTab = RevSevaTab.SERVICES },
                                    icon = { Icon(if (currentTab == RevSevaTab.SERVICES) Icons.Filled.HomeRepairService else Icons.Outlined.HomeRepairService, contentDescription = "Services") },
                                    label = { Text("Services") }
                                )
                                NavigationRailItem(
                                    selected = currentTab == RevSevaTab.PROFILE,
                                    onClick = { currentTab = RevSevaTab.PROFILE },
                                    icon = { Icon(if (currentTab == RevSevaTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person, contentDescription = "Profile") },
                                    label = { Text("Profile") }
                                )
                            }
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            when (currentTab) {
                                RevSevaTab.HOME, RevSevaTab.SERVICES -> {
                                    HomeScreen(
                                        userName = currentUserName,
                                        selectedArea = selectedHomeArea,
                                        bookingCount = totalBookingsCount,
                                        onAreaSelected = viewModel::setHomeArea,
                                        onOpenDrivers = { sub ->
                                            viewModel.clearError()
                                            activeRoute = ActiveRoute.BookDrivers(sub)
                                        },
                                        onOpenLabourers = { sub ->
                                            viewModel.clearError()
                                            activeRoute = ActiveRoute.BookLabourers(sub)
                                        },
                                        onOpenAyyagaru = { ritual ->
                                            viewModel.clearError()
                                            activeRoute = ActiveRoute.BookAyyagaru(ritual)
                                        },
                                        onOpenBookings = { currentTab = RevSevaTab.BOOKINGS },
                                        onSignOutClick = {
                                            signOut(
                                                credentialManager = credentialManager,
                                                scope = scope
                                            )
                                        }
                                    )
                                }

                                RevSevaTab.BOOKINGS -> {
                                    BookingsScreen(
                                        bookingsState = filteredBookingsState,
                                        selectedAreaFilter = bookingAreaFilter,
                                        selectedCategoryFilter = bookingCategoryFilter,
                                        onAreaFilterSelected = viewModel::setBookingAreaFilter,
                                        onCategoryFilterSelected = viewModel::setBookingCategoryFilter,
                                        onSendWhatsAppAlert = viewModel::showWhatsAppDialog,
                                        onCancelBooking = viewModel::cancelBooking,
                                        onDeleteBooking = viewModel::deleteBooking,
                                        onExploreServices = { currentTab = RevSevaTab.SERVICES }
                                    )
                                }

                                RevSevaTab.PROFILE -> {
                                    androidx.compose.foundation.layout.Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(24.dp),
                                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp),
                                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                                    ) {
                                        Spacer(modifier = Modifier.height(32.dp))
                                        androidx.compose.material3.Surface(
                                            shape = androidx.compose.foundation.shape.CircleShape,
                                            color = com.example.ui.theme.ManaSevaOrange.copy(alpha = 0.15f),
                                            modifier = Modifier.size(80.dp)
                                        ) {
                                            Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.Person,
                                                    contentDescription = null,
                                                    tint = com.example.ui.theme.ManaSevaOrange,
                                                    modifier = Modifier.size(40.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = currentUserName,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                        )
                                        Text(
                                            text = "Connected Account",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        androidx.compose.material3.Button(
                                            onClick = {
                                                signOut(
                                                    credentialManager = credentialManager,
                                                    scope = scope
                                                )
                                            },
                                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.error
                                            ),
                                            modifier = Modifier.fillMaxWidth().testTag("profile_sign_out_button")
                                        ) {
                                            Text("Sign Out")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val alertBooking = whatsappAlertBooking
    if (alertBooking != null) {
        WhatsAppAlertDialog(
            booking = alertBooking,
            onDismiss = viewModel::dismissWhatsAppDialog,
            onAlertDispatched = { id -> viewModel.markWhatsappAlertSent(id) }
        )
    }
}
