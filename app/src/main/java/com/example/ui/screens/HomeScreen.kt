package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import com.example.ui.components.AiAssistantDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ServiceArea
import com.example.data.ServiceCatalog
import com.example.data.ServiceCategory
import com.example.ui.theme.ManaSevaGreen
import com.example.ui.theme.ManaSevaOrange
import com.example.util.WhatsAppHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    userName: String,
    selectedArea: ServiceArea?,
    bookingCount: Int,
    onAreaSelected: (ServiceArea?) -> Unit,
    onOpenDrivers: (String?) -> Unit,
    onOpenLabourers: (String?) -> Unit,
    onOpenAyyagaru: (String?) -> Unit,
    onOpenElectricians: (String?) -> Unit = {},
    onOpenConstruction: (String?) -> Unit = {},
    onOpenBookings: () -> Unit,
    onSignOutClick: () -> Unit
) {
    var showAiDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Crisp Elevated Header Bar
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.5.dp, ManaSevaOrange),
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.manaseva_app_icon),
                                        contentDescription = "Mana Seva Logo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Mana Seva",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            color = ManaSevaGreen.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(999.dp)
                                        ) {
                                            Text(
                                                text = "Mee Area, Mee Seva",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = ManaSevaGreen,
                                                modifier = Modifier
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                                    .testTag("home_tagline_text")
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Welcome, ${userName.substringBefore(" ").ifBlank { "Friend" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(
                                onClick = onSignOutClick,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("sign_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Sign out",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        // All 3 Service Areas Clearly Visible: Kothagudem / Bhadrachalam / Paloncha
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = ManaSevaOrange,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Service Areas",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "Kothagudem • Bhadrachalam • Paloncha",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = selectedArea == null,
                                    onClick = { onAreaSelected(null) },
                                    label = { Text("All Areas") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ManaSevaGreen,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("home_area_all")
                                )
                                ServiceArea.entries.forEach { area ->
                                    val selected = selectedArea == area
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onAreaSelected(area) },
                                        label = { Text(area.displayName) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ManaSevaOrange,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("home_area_${area.displayName.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sleek Editorial Hero Banner
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_revseva),
                            contentDescription = "Mana Seva local services banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xE0111827),
                                            Color(0x55111827)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = ManaSevaGreen,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "VERIFIED LOCAL PROS • WHATSAPP ALERT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFD1FAE5)
                                )
                            }
                            Text(
                                text = "Book Trusted Services in Minutes",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "Transparent daily rates & instant confirmation",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // AI Advisor Banner Card
            item {
                Card(
                    onClick = { showAiDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("ai_advisor_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Ask Mana Seva AI Advisor",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Get instant help with rates, materials & bookings",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }

            // Section Title
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Explore Services",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Choose a category to book",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (bookingCount > 0) {
                        Surface(
                            color = ManaSevaOrange.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .clickable(onClick = onOpenBookings)
                                .testTag("home_view_bookings_button")
                        ) {
                            Text(
                                text = "$bookingCount Bookings",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = ManaSevaOrange,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // 1. Drivers Card with Structured 2x2 Sub-Service Grid
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    StructuredCategoryCard(
                        title = ServiceCategory.DRIVERS.displayName,
                        subtitle = "From Place, To Place, Date & Days",
                        priceBadge = "From ${WhatsAppHelper.formatInr(600)}/day",
                        icon = Icons.Filled.DirectionsCar,
                        accentColor = ManaSevaOrange,
                        subServices = ServiceCatalog.driverTypes,
                        onCardClick = { onOpenDrivers(null) },
                        onSubServiceClick = { sub -> onOpenDrivers(sub) },
                        testTag = "category_card_drivers"
                    )
                }
            }

            // 2. Labourers Card with Structured 2x2 Sub-Service Grid
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    StructuredCategoryCard(
                        title = ServiceCategory.LABOURERS.displayName,
                        subtitle = "Entha Mandi, Enni Rojulu & Area",
                        priceBadge = "From ${WhatsAppHelper.formatInr(550)}/person",
                        icon = Icons.Filled.Build,
                        accentColor = ManaSevaGreen,
                        subServices = ServiceCatalog.labourTypes,
                        onCardClick = { onOpenLabourers(null) },
                        onSubServiceClick = { sub -> onOpenLabourers(sub) },
                        testTag = "category_card_labourers"
                    )
                }
            }

            // 3. Ayyagaru / Purohit Card with Structured 2x2 Sub-Service Grid
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    StructuredCategoryCard(
                        title = ServiceCategory.AYYAGARU.displayName,
                        subtitle = "Peru, Photo, Fee & Available Dates",
                        priceBadge = "From ${WhatsAppHelper.formatInr(1116)}/pooja",
                        icon = Icons.Filled.SelfImprovement,
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        subServices = ServiceCatalog.ayyagaruRituals,
                        onCardClick = { onOpenAyyagaru(null) },
                        onSubServiceClick = { sub -> onOpenAyyagaru(sub) },
                        testTag = "category_card_ayyagaru"
                    )
                }
            }

            // 4. Electricians Card with Structured 2x2 Sub-Service Grid
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    StructuredCategoryCard(
                        title = ServiceCategory.ELECTRICIANS.displayName,
                        subtitle = "House Wiring, Fan, AC & MCB Repair",
                        priceBadge = "From ${WhatsAppHelper.formatInr(300)}/visit",
                        icon = Icons.Filled.ElectricalServices,
                        accentColor = ManaSevaOrange,
                        subServices = ServiceCatalog.electricianTypes,
                        onCardClick = { onOpenElectricians(null) },
                        onSubServiceClick = { sub -> onOpenElectricians(sub) },
                        testTag = "category_card_electricians"
                    )
                }
            }

            // 5. Construction & Labour Card with Structured 2x2 Sub-Service Grid
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    StructuredCategoryCard(
                        title = ServiceCategory.CONSTRUCTION.displayName,
                        subtitle = "Masons, Painters, Contractors & Heavy Machinery",
                        priceBadge = "From ${WhatsAppHelper.formatInr(700)}/day",
                        icon = Icons.Filled.Engineering,
                        accentColor = ManaSevaGreen,
                        subServices = ServiceCatalog.constructionTypes.take(4),
                        onCardClick = { onOpenConstruction(null) },
                        onSubServiceClick = { sub -> onOpenConstruction(sub) },
                        testTag = "category_card_construction"
                    )
                }
            }

            // Featured Ayyagaru Horizontal Showcase
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Featured Ayyagaru / Purohit",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Verified Vedic scholars in your area",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { onOpenAyyagaru(null) }) {
                            Text("View All")
                        }
                    }

                    val filteredAyyagaru = ServiceCatalog.ayyagaruList.filter {
                        selectedArea == null || it.area == selectedArea
                    }.ifEmpty { ServiceCatalog.ayyagaruList }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredAyyagaru, key = { it.id }) { purohit ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .width(248.dp)
                                    .clickable { onOpenAyyagaru(null) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = purohit.photoRes),
                                            contentDescription = purohit.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(52.dp)
                                                .clip(CircleShape)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = purohit.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = purohit.area.displayName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.Star,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.tertiary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = "${purohit.rating} • ${purohit.experienceYears}y",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                        Text(
                                            text = "From ${WhatsAppHelper.formatInr(purohit.ritualFees["Pooja"] ?: 1116L)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = ManaSevaOrange
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showAiDialog) {
            AiAssistantDialog(onDismiss = { showAiDialog = false })
        }
    }
}

@Composable
private fun StructuredCategoryCard(
    title: String,
    subtitle: String,
    priceBadge: String,
    icon: ImageVector,
    accentColor: Color,
    subServices: List<String>,
    onCardClick: () -> Unit,
    onSubServiceClick: (String) -> Unit,
    testTag: String
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    color = accentColor.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = priceBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Clean 2x2 grid for the 4 sub-services
            val rows = subServices.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { sub ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onSubServiceClick(sub) }
                                    .testTag("sub_chip_${sub.lowercase().replace(" ", "_")}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = getSubServiceIcon(sub),
                                        contentDescription = null,
                                        tint = accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = sub,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = accentColor.copy(alpha = 0.7f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

private fun getSubServiceIcon(sub: String): ImageVector {
    return when {
        sub.contains("Car", true) -> Icons.Filled.DirectionsCar
        sub.contains("Truck", true) -> Icons.Filled.LocalShipping
        sub.contains("Auto", true) -> Icons.Filled.DirectionsCar
        sub.contains("JCB", true) -> Icons.Filled.Engineering
        sub.contains("Construction Labour", true) -> Icons.Filled.Group
        sub.contains("Farm", true) -> Icons.Filled.Agriculture
        sub.contains("Loading", true) -> Icons.Filled.Inventory2
        sub.contains("House Shifting", true) -> Icons.Filled.LocalShipping
        sub.contains("Pelli", true) -> Icons.Filled.Favorite
        sub.contains("Gruha", true) -> Icons.Filled.Home
        sub.contains("Satyanarayana", true) -> Icons.Filled.SelfImprovement
        sub.contains("Pooja", true) -> Icons.Filled.Spa
        sub.contains("Wiring", true) -> Icons.Filled.ElectricalServices
        sub.contains("Fan", true) -> Icons.Filled.Lightbulb
        sub.contains("Inverter", true) -> Icons.Filled.BatteryChargingFull
        sub.contains("MCB", true) -> Icons.Filled.Bolt
        sub.contains("Mason", true) -> Icons.Filled.Engineering
        sub.contains("Contractors", true) -> Icons.Filled.Business
        sub.contains("Painting", true) -> Icons.Filled.FormatPaint
        sub.contains("Tiles", true) -> Icons.Filled.GridView
        else -> Icons.Filled.Build
    }
}
