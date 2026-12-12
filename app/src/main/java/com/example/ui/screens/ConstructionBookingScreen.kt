package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ConstructionWorkerOption
import com.example.data.ServiceArea
import com.example.data.ServiceCatalog
import com.example.ui.components.AreaFilterRow
import com.example.ui.components.BookingDatePickerField
import com.example.ui.components.StepperField
import com.example.ui.theme.ManaSevaGreen
import com.example.ui.theme.ManaSevaOrange
import com.example.util.WhatsAppHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConstructionBookingScreen(
    initialSubService: String?,
    initialArea: ServiceArea?,
    defaultCustomerName: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onSubmitBooking: (
        subService: String,
        area: ServiceArea,
        provider: ConstructionWorkerOption,
        bookingDate: String,
        days: Long,
        peopleCount: Long,
        unitPrice: Long,
        totalPrice: Long,
        materialIncluded: Boolean,
        customerName: String,
        notes: String
    ) -> Unit
) {
    BackHandler { onBack() }

    var selectedSubService by remember {
        mutableStateOf(
            initialSubService?.takeIf { it in ServiceCatalog.constructionTypes }
                ?: ServiceCatalog.constructionTypes.first()
        )
    }
    var selectedArea by remember {
        mutableStateOf(initialArea ?: ServiceArea.KOTHAGUDEM)
    }

    val matchingProviders = remember(selectedSubService, selectedArea) {
        val exact = ServiceCatalog.constructionWorkers.filter {
            it.subService == selectedSubService && it.area == selectedArea
        }
        exact.ifEmpty {
            ServiceCatalog.constructionWorkers.filter { it.subService == selectedSubService }.ifEmpty {
                ServiceCatalog.constructionWorkers
            }
        }
    }

    var selectedProvider by remember(matchingProviders) {
        mutableStateOf(matchingProviders.first())
    }

    var pricingMode by remember { mutableStateOf("Daily Wage") } // Daily Wage vs SqFt Quote
    var workersCount by remember { mutableLongStateOf(3L) }
    var daysCount by remember { mutableLongStateOf(5L) }
    var sqFtCount by remember { mutableLongStateOf(1000L) }
    var bookingDate by remember {
        mutableStateOf(SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date()))
    }
    var customerName by remember { mutableStateOf(defaultCustomerName) }
    var workNotes by remember { mutableStateOf("") }
    var materialIncluded by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val unitPrice = if (pricingMode == "Daily Wage") selectedProvider.dailyWage else selectedProvider.pricePerSqFt
    val totalPrice = if (pricingMode == "Daily Wage") {
        selectedProvider.dailyWage * workersCount * daysCount
    } else {
        selectedProvider.pricePerSqFt * sqFtCount
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                title = {
                    Column {
                        Text("Construction & Labour", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Masons, Contractors & Quotations • WhatsApp Alert",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("construction_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Total Estimate (5% Comm. incl.)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = WhatsAppHelper.formatInr(totalPrice),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = ManaSevaOrange
                        )
                    }
                    Button(
                        onClick = {
                            if (customerName.isBlank()) {
                                validationError = "Please enter customer name."
                                return@Button
                            }
                            onSubmitBooking(
                                selectedSubService,
                                selectedArea,
                                selectedProvider,
                                bookingDate,
                                if (pricingMode == "Daily Wage") daysCount else 1L,
                                if (pricingMode == "Daily Wage") workersCount else 1L,
                                unitPrice,
                                totalPrice,
                                materialIncluded,
                                customerName,
                                workNotes
                            )
                        },
                        enabled = !isSubmitting,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ManaSevaGreen,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("submit_construction_booking_button")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Booking...")
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Book & Alert",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Area Filter Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = ManaSevaOrange,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Select Service Area",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            AreaFilterRow(
                                selectedArea = selectedArea,
                                onAreaSelected = { area ->
                                    if (area != null) selectedArea = area
                                },
                                includeAllOption = false
                            )
                        }
                    }
                }

                // Sub-Service Type Chips (All 14 construction services)
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Engineering,
                                    contentDescription = null,
                                    tint = ManaSevaGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Construction Service / Labour Type",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ServiceCatalog.constructionTypes.forEach { type ->
                                    val selected = selectedSubService == type
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedSubService = type },
                                        label = { Text(type) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ManaSevaGreen,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("cons_type_${type.lowercase().replace(" ", "_")}")
                                    )
                                }
                            }
                        }
                    }
                }

                // Pricing Mode Selector Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Pricing Mode",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Daily Wage", "Sq.Ft Quotation").forEach { mode ->
                                    FilterChip(
                                        selected = pricingMode == mode,
                                        onClick = { pricingMode = mode },
                                        label = { Text(mode) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ManaSevaOrange,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Provider / Team List Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Available Masons, Contractors & Teams",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                matchingProviders.forEach { provider ->
                                    val isSelected = selectedProvider.id == provider.id
                                    Surface(
                                        onClick = { selectedProvider = provider },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) ManaSevaGreen.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceContainerLow,
                                        border = BorderStroke(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) ManaSevaGreen else MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("cons_card_${provider.id}")
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = provider.providerName,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    if (isSelected) {
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Icon(
                                                            imageVector = Icons.Filled.CheckCircle,
                                                            contentDescription = null,
                                                            tint = ManaSevaGreen,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = if (pricingMode == "Daily Wage") "${WhatsAppHelper.formatInr(provider.dailyWage)}/day" else "${WhatsAppHelper.formatInr(provider.pricePerSqFt)}/sq.ft",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ManaSevaOrange
                                                )
                                            }
                                            Text(
                                                text = provider.specialty,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = provider.portfolioDescription,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Filled.Star,
                                                    contentDescription = null,
                                                    tint = Color(0xFFFFB300),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Text(
                                                    text = "${provider.rating} (${provider.experienceYears} yrs exp) • Area: ${provider.area.displayName}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Steppers & Date Card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Work Extent & Schedule",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            if (pricingMode == "Daily Wage") {
                                StepperField(
                                    label = "Workers Count",
                                    subtitle = "Number of skilled workers / labourers",
                                    value = workersCount,
                                    minValue = 1L,
                                    maxValue = 100L,
                                    onValueChange = { workersCount = it },
                                    unitLabel = "Workers",
                                    testTagPrefix = "cons_workers"
                                )
                                StepperField(
                                    label = "Estimated Days",
                                    subtitle = "Duration of work",
                                    value = daysCount,
                                    minValue = 1L,
                                    maxValue = 180L,
                                    onValueChange = { daysCount = it },
                                    unitLabel = "Days",
                                    testTagPrefix = "cons_days"
                                )
                            } else {
                                StepperField(
                                    label = "Total Square Feet",
                                    subtitle = "Approximate built-up area",
                                    value = sqFtCount,
                                    minValue = 100L,
                                    maxValue = 50000L,
                                    onValueChange = { sqFtCount = it },
                                    unitLabel = "Sq.Ft",
                                    testTagPrefix = "cons_sqft"
                                )
                            }

                            BookingDatePickerField(
                                label = "Work Start Date",
                                selectedDate = bookingDate,
                                onDateSelected = { bookingDate = it },
                                testTag = "cons_date_picker"
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { materialIncluded = !materialIncluded }
                            ) {
                                Checkbox(
                                    checked = materialIncluded,
                                    onCheckedChange = { materialIncluded = it }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Material Included (Cement, Steel, Bricks supplied by Provider)",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            OutlinedTextField(
                                value = customerName,
                                onValueChange = { customerName = it },
                                label = { Text("Customer Name") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = workNotes,
                                onValueChange = { workNotes = it },
                                label = { Text("Site Location & Work Requirements (Optional)") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (validationError != null) {
                                Text(
                                    text = validationError ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            if (errorMessage != null) {
                                Text(
                                    text = errorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
