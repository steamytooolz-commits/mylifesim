package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.*
import com.example.domain.models.*
import com.example.domain.engine.*
import androidx.compose.ui.draw.shadow
import com.example.ui.viewmodel.GameViewModel
import kotlin.random.Random

// COLOR PALETTE FOR GLASSMORPHISM DARK MODE
val NeonCyan = Color(0xFF00E5FF)
val NeonPink = Color(0xFFFF007F)
val NeonGreen = Color(0xFF39FF14)
val DarkBackground = Color(0xFF0A0A10)
val SurfaceFrosted = Color(0x18FFFFFF)
val BorderFrosted = Color(0x28FFFFFF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainGameScreen(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableStateOf("DASHBOARD") }
    val scrollState = rememberScrollState()

    // Handle toast messages
    val context = LocalContext.current
    LaunchedEffect(state.messageToast) {
        state.messageToast?.let {
            viewModel.clearToast()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            BottomNavigationBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                isPrisoner = (state.player?.yearsInPrison ?: 0) > 0
            )
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(DarkBackground, Color(0xFF140C24), DarkBackground)
                    )
                )
        ) {
            // Check if player exists
            val player = state.player
            if (player == null) {
                NewLifeCreatorScreen(
                    onStart = { name, gender, country ->
                        viewModel.startNewLife(name, gender, country)
                    }
                )
            } else {
                // Main content
                Column(modifier = Modifier.fillMaxSize()) {
                    TopStatusBanner(player)
                    
                    Box(modifier = Modifier.weight(1f)) {
                        when (selectedTab) {
                            "DASHBOARD" -> DashboardTab(player, state.logs, viewModel)
                            "WORLD_MAP" -> WorldMapTab(player, viewModel)
                            "NPCs" -> NpcTab(player, state.npcs, viewModel)
                            "CRIME" -> CrimeTab(player, state.prisonRecord, viewModel)
                            "FINANCE" -> FinanceTab(player, state.stocks, state.assets, viewModel)
                            "BABY_MAKING" -> BabyTab(player, viewModel)
                            "ROUTINES" -> RoutinesTab(state.routines, viewModel)
                            "INVENTORY" -> InventoryTab(state.inventory, viewModel)
                        }
                    }
                }
                
                // Floating Age Up Button (FAB)
                if (!player.isDead && player.yearsInPrison == 0) {
                    FloatingActionButton(
                        onClick = { viewModel.triggerAgeUp() },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(24.dp)
                            .testTag("age_up_fab"),
                        containerColor = NeonPink,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Age Up")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "AGE UP", 
                                fontWeight = FontWeight.Bold, 
                                fontFamily = FontFamily.Monospace,
                                fontSize = 15.sp
                            )
                        }
                    }
                } else if (player.yearsInPrison > 0) {
                    // Prison serving age up
                    FloatingActionButton(
                        onClick = { viewModel.triggerAgeUp() },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(24.dp)
                            .testTag("serve_prison_fab"),
                        containerColor = Color.Red,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = "Serve Sentence")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "SERVE YEAR", 
                                fontWeight = FontWeight.Bold, 
                                fontFamily = FontFamily.Monospace,
                                fontSize = 15.sp
                            )
                        }
                    }
                }

                // Event dialogue Overlay
                if (state.showEventDialog && state.activeEvent != null) {
                    EventDialog(
                        event = state.activeEvent!!,
                        selectedChoiceIndex = state.selectedChoiceIndex,
                        resultText = state.eventResultText,
                        onChoiceSelected = { choice, idx -> viewModel.makeChoice(choice, idx) },
                        onDismiss = { viewModel.clearActiveEvent() }
                    )
                }

                // Death screen Overlay
                if (player.isDead) {
                    DeathScreen(player) {
                        viewModel.startNewLife(player.name, player.gender, player.countryOfBirth)
                    }
                }
            }
        }
    }
}

// BOTTOM NAVIGATION BAR WITH GLASS DESIGN
@Composable
fun BottomNavigationBar(selectedTab: String, onTabSelected: (String) -> Unit, isPrisoner: Boolean) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .border(1.dp, BorderFrosted, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        color = Color(0x20000000),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(
                title = "Dashboard",
                icon = Icons.Filled.Person,
                selected = selectedTab == "DASHBOARD",
                onClick = { onTabSelected("DASHBOARD") }
            )
            if (!isPrisoner) {
                NavItem(
                    title = "Routines",
                    icon = Icons.Filled.List,
                    selected = selectedTab == "ROUTINES",
                    onClick = { onTabSelected("ROUTINES") }
                )
                NavItem(
                    title = "Inventory",
                    icon = Icons.Filled.ShoppingCart,
                    selected = selectedTab == "INVENTORY",
                    onClick = { onTabSelected("INVENTORY") }
                )
                NavItem(
                    title = "Map",
                    icon = Icons.Filled.Place,
                    selected = selectedTab == "WORLD_MAP",
                    onClick = { onTabSelected("WORLD_MAP") }
                )
                NavItem(
                    title = "NPCs",
                    icon = Icons.Filled.Favorite,
                    selected = selectedTab == "NPCs",
                    onClick = { onTabSelected("NPCs") }
                )
            }
            NavItem(
                title = "Underworld",
                icon = Icons.Filled.Lock,
                selected = selectedTab == "CRIME",
                onClick = { onTabSelected("CRIME") }
            )
            if (!isPrisoner) {
                NavItem(
                    title = "Assets",
                    icon = Icons.Filled.Star,
                    selected = selectedTab == "FINANCE",
                    onClick = { onTabSelected("FINANCE") }
                )
                NavItem(
                    title = "Biology",
                    icon = Icons.Filled.Refresh,
                    selected = selectedTab == "BABY_MAKING",
                    onClick = { onTabSelected("BABY_MAKING") }
                )
            }
        }
    }
}

@Composable
fun RowScope.NavItem(title: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val animatedColor by animateColorAsState(if (selected) NeonCyan else Color.White.copy(alpha = 0.5f))
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .testTag("nav_tab_$title")
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icon, contentDescription = title, tint = animatedColor)
            Text(
                text = title, 
                fontSize = 10.sp, 
                color = animatedColor,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}

// TOP BANNER SHOWING BASIC STATS
@Composable
fun TopStatusBanner(player: PlayerEntity) {
    GlassBox(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = player.name, 
                    color = Color.White, 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 20.sp,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = "Nobility: ${player.nobilityStatus} | ${player.currentCity}, ${player.currentCountry}", 
                    color = NeonCyan, 
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$${player.money}", 
                    color = NeonGreen, 
                    fontWeight = FontWeight.Black, 
                    fontSize = 22.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Age: ${player.age} Years", 
                    color = Color.White.copy(alpha = 0.7f), 
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

// DASHBOARD TAB (HEALTH BARS, STATS, LOGS)
@Composable
fun DashboardTab(player: PlayerEntity, logs: List<EventLogEntity>, viewModel: GameViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "BIOLOGICAL VITALS & CAPABILITIES", 
                color = Color.White, 
                fontWeight = FontWeight.Bold, 
                fontSize = 14.sp,
                letterSpacing = 1.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        item {
            GlassBox(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatBar(name = "Smarts (Brain IQ)", value = player.smarts, color = NeonCyan)
                    StatBar(name = "Looks (Esthetics)", value = player.looks, color = NeonPink)
                    StatBar(name = "Athletic (Stamina)", value = player.athletic, color = NeonGreen)
                    StatBar(name = "Happiness Index", value = player.happiness, color = Color(0xFFFFEB3B))
                }
            }
        }

        item {
            Text(
                "ORGAN SYSTEMS HEALTH", 
                color = Color.White, 
                fontWeight = FontWeight.Bold, 
                fontSize = 14.sp,
                letterSpacing = 1.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        item {
            GlassBox(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatBar(name = "Cardio Health (Heart)", value = player.healthHeart, color = Color.Red)
                    StatBar(name = "Hepatic Health (Liver)", value = player.healthLiver, color = Color(0xFF8D6E63))
                    StatBar(name = "Respiratory Health (Lungs)", value = player.healthLungs, color = Color(0xFF81C784))
                    StatBar(name = "Neurological Health (Brain)", value = player.healthBrain, color = Color(0xFFBA68C8))
                }
            }
        }

        item {
            Text(
                "HISTORIC EVENT CHRONICLES", 
                color = Color.White, 
                fontWeight = FontWeight.Bold, 
                fontSize = 14.sp,
                letterSpacing = 1.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        items(logs.take(12)) { log ->
            GlassBox(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "AGE ${log.age} - ${log.title}", 
                            fontWeight = FontWeight.Bold, 
                            color = NeonCyan, 
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = log.description, 
                        color = Color.White.copy(alpha = 0.8f), 
                        fontSize = 12.sp,
                        fontFamily = FontFamily.SansSerif
                    )
                    if (log.choiceMade.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Decision: ${log.choiceMade}", 
                            color = NeonPink, 
                            fontSize = 11.sp, 
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

// GEOPOLITICAL WORLD MAP TAB
@Composable
fun WorldMapTab(player: PlayerEntity, viewModel: GameViewModel) {
    val countries = CountryData.countries
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "GEOPOLITICAL OPEN WORLD", 
                color = Color.White, 
                fontWeight = FontWeight.Bold, 
                fontSize = 14.sp,
                letterSpacing = 1.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        items(countries) { country ->
            val isCurrent = player.currentCountry == country.id
            val travelCost = WorldMapEngine.getTravelCost(player.currentCountry, country.id)

            GlassBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp, 
                        if (isCurrent) NeonCyan else Color.Transparent, 
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = country.name + " (${country.id})", 
                                color = Color.White, 
                                fontWeight = FontWeight.Bold, 
                                fontSize = 16.sp,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = "Government: ${country.formOfGovernment} | Currency: ${country.currencyName}", 
                                color = Color.White.copy(alpha = 0.6f), 
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        if (isCurrent) {
                            Badge(containerColor = NeonCyan, contentColor = Color.Black) {
                                Text("CURRENTLY HERE", fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Tax Rate: ${(country.taxRate * 100).toInt()}%", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                            Text("Crime Index: ${(country.crimeRate * 100).toInt()}%", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Healthcare: ${(country.healthIndex * 100).toInt()}%", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                            Text("Cost Living Index: x${country.costOfLivingMultiplier}", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                        }
                    }

                    if (!isCurrent) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { 
                                viewModel.travelTo(country.id, country.cities.first())
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("travel_btn_${country.id}"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x3000E5FF)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = "Travel")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "TRAVEL FLIGHT (Cost: $$travelCost)", 
                                color = NeonCyan, 
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// RELATIONSHIPS & NPCs TAB
@Composable
fun NpcTab(player: PlayerEntity, npcs: List<NPCEntity>, viewModel: GameViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "SOCIAL RELATIONSHIPS", 
                color = Color.White, 
                fontWeight = FontWeight.Bold, 
                fontSize = 14.sp,
                letterSpacing = 1.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        if (npcs.isEmpty()) {
            item {
                Text(
                    "You have no active social contacts. Try traveling or starting school to meet people.", 
                    color = Color.White.copy(alpha = 0.6f), 
                    textAlign = TextAlign.Center, 
                    modifier = Modifier.fillMaxWidth().padding(32.dp)
                )
            }
        }

        items(npcs) { npc ->
            GlassBox(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = npc.name, 
                                color = Color.White, 
                                fontWeight = FontWeight.Bold, 
                                fontSize = 16.sp,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = "${npc.relationshipType} | Age: ${npc.age} Years", 
                                color = NeonCyan, 
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        if (npc.isDead) {
                            Badge(containerColor = Color.Red, contentColor = Color.White) {
                                Text("DECEASED", fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                        }
                    }

                    if (!npc.isDead) {
                        Spacer(modifier = Modifier.height(8.dp))
                        StatBar(name = "Friendship Meter", value = npc.friendship, color = NeonPink)
                        StatBar(name = "Trust Index", value = npc.trust, color = NeonGreen)
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.interactWithNPC(npc)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("interact_btn_${npc.id}"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x20FFFFFF)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Spend Time", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    viewModel.disownNPC(npc)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("insult_btn_${npc.id}"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x20FF007F)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Disown / Remove", color = NeonPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// UNDERWORLD, CRIME, & PRISON EXPERIENCE TAB
@Composable
fun CrimeTab(player: PlayerEntity, prison: PrisonRecordEntity?, viewModel: GameViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (player.yearsInPrison > 0) {
            // PRISON INTERFACE
            item {
                Text(
                    "FEDERAL PRISON CORRECTIONAL STATE", 
                    color = Color.Red, 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 14.sp,
                    letterSpacing = 1.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            // 1. Profile card
            item {
                GlassBox(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "CONVICT PROFILE", 
                            color = Color.Red, 
                            fontWeight = FontWeight.Bold, 
                            fontSize = 15.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Years Sentence Remaining: ${player.yearsInPrison} Years", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Cell Number: ${prison?.cellNumber ?: "Cell 12C"}", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        Text("Cellmate: ${prison?.cellmateName ?: "Slash Gordon"}", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        Text("Active Prison Job: ${prison?.jobName ?: "Laundry Duty"}", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Allied Gang: ${prison?.prisonGang ?: "NONE"}", color = if (prison?.prisonGang != "NONE") NeonGreen else Color.White.copy(alpha = 0.5f), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Commissary Balance: ${prison?.behaviorScore ?: 100} Credits", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }

            // 2. Prison Labor Work Station
            item {
                Text("PRISON LABOR WORK STATION", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.setPrisonJob("Laundry duty") },
                        modifier = Modifier.weight(1f).testTag("job_laundry_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x20FFFFFF)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Laundry Duty", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { viewModel.setPrisonJob("Kitchen cleanup") },
                        modifier = Modifier.weight(1f).testTag("job_kitchen_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x20FFFFFF)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Kitchen Help", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { viewModel.setPrisonJob("Infirmary assistant") },
                        modifier = Modifier.weight(1f).testTag("job_infirmary_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x20FFFFFF)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Infirmary", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 3. Cellblock interactions
            item {
                Text("CELLBLOCK CELLMATE ACTIONS", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.interactWithCellmateAction("SOCIALIZE") },
                        modifier = Modifier.weight(1f).testTag("cellmate_social_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x3039FF14)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Socialize / Chat", color = NeonGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { viewModel.interactWithCellmateAction("EXTORT") },
                        modifier = Modifier.weight(1f).testTag("cellmate_extort_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x30FF007F)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Extort Credits", color = NeonPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 4. Gang alliances
            item {
                Text("GANG RECRUITING & PROTECTION", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.joinPrisonGang("Iron Skulls") },
                        modifier = Modifier.weight(1f).testTag("gang_skulls_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x15FFFFFF)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Iron Skulls", color = Color.LightGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { viewModel.joinPrisonGang("Shadow Syndicate") },
                        modifier = Modifier.weight(1f).testTag("gang_shadow_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x15FFFFFF)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Shadows", color = NeonPink, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { viewModel.joinPrisonGang("Neon Dragons") },
                        modifier = Modifier.weight(1f).testTag("gang_dragons_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x15FFFFFF)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Neon Dragons", color = NeonCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 5. Commissary shop
            item {
                Text("COMMISSARY BLACK MARKET", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.buyPrisonCommissaryItem("Shank", 50) },
                        modifier = Modifier.weight(1f).testTag("commissary_shank_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x20FF007F)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("BUY SHANK (50c)", color = NeonPink, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { viewModel.buyPrisonCommissaryItem("Cigarettes", 30) },
                        modifier = Modifier.weight(1f).testTag("commissary_cigs_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x2000FFFF)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("BUY SMOKES (30c)", color = NeonCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 6. Escape plans
            item {
                Text("TACTICAL ESCAPE OPERATIONAL PLANS", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.attemptPrisonEscapePlans("TUNNEL") },
                        modifier = Modifier.weight(1f).testTag("escape_tunnel_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("DIG TUNNEL RUN", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { viewModel.attemptPrisonEscapePlans("BRIBE") },
                        modifier = Modifier.weight(1f).testTag("escape_bribe_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A0DAD)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("BRIBE GUARD", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text("Note: Shank gives tunnel bonus. Cigarettes or $500 cash required for bribing.", color = Color.White.copy(alpha = 0.5f), fontSize = 9.sp, modifier = Modifier.padding(top = 4.dp))
            }
        } else {
            // CIVILIAN CRIME ACTIONS
            item {
                Text(
                    "UNDERWORLD CRIME TRACK", 
                    color = Color.White, 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 14.sp,
                    letterSpacing = 1.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            item {
                GlassBox(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Criminal Heat (Police Search)", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                            Text("${player.criminalHeat}%", color = Color.Red, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = player.criminalHeat / 100f,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = Color.Red,
                            trackColor = Color.Red.copy(alpha = 0.2f)
                        )
                    }
                }
            }

            item {
                CrimeActionCard(
                    title = "Shoplift Boutiques (Risk: Low)",
                    description = "Slip premium perfumes or jewelry items into your pockets. Quick flip payout.",
                    onAction = { viewModel.commitPettyCrime() },
                    tag = "petty_crime_btn"
                )
            }

            item {
                CrimeActionCard(
                    title = "Grand Theft Auto (Risk: High)",
                    description = "Hotwire high-end sports cars and transfer them directly to chop shops.",
                    onAction = { viewModel.commitAutoTheft() },
                    tag = "auto_theft_btn"
                )
            }
        }
    }
}

@Composable
fun CrimeActionCard(title: String, description: String, onAction: () -> Unit, tag: String) {
    GlassBox(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(description, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(tag),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0x30FF007F)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("EXECUTE CAPER", color = NeonPink, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

// REAL ESTATE & FINANCIAL STOCKS TAB
@Composable
fun FinanceTab(
    player: PlayerEntity, 
    stocks: List<StockMarketEntity>, 
    assets: List<AssetEntity>, 
    viewModel: GameViewModel
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Margin and Account Debt Summary Header
        item {
            GlassBox(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "MARGIN & DEBT REGULATORY ACCOUNT", 
                        color = Color.White, 
                        fontWeight = FontWeight.Bold, 
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Total Outstanding Liabilities: $${player.debt}", color = if (player.debt > 0) Color.Red else Color.White.copy(alpha = 0.6f), fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    Text("Available Liquid Cash: $${player.money}", color = NeonGreen, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.borrowOnMargin(10000L) },
                            modifier = Modifier.weight(1f).testTag("borrow_10k_margin"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x30FF9900)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("BORROW $10K", color = Color(0xFFFF9900), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.repayMargin(10000L) },
                            modifier = Modifier.weight(1f).testTag("repay_10k_margin"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x3000FFFF)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("REPAY $10K", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(
                "STOCK BROKERAGE EXCHANGE", 
                color = Color.White, 
                fontWeight = FontWeight.Bold, 
                fontSize = 14.sp,
                letterSpacing = 1.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        items(stocks) { stock ->
            val percentChange = ((stock.price - stock.prevPrice) / stock.prevPrice * 100.0)
            val isPositive = percentChange >= 0.0

            GlassBox(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${stock.name} (${stock.symbol})", color = Color.White, fontWeight = FontWeight.Bold)
                            Text("Sector: ${stock.sector} | Volatility: ${(stock.volatility * 100).toInt()}%", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("$${stock.price}", color = Color.White, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            Text(
                                String.format(if (isPositive) "+%.2f%%" else "%.2f%%", percentChange),
                                color = if (isPositive) NeonGreen else Color.Red,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Display ownership or short positions
                    if (stock.sharesOwned > 0) {
                        Text("Shares Owned: ${stock.sharesOwned} (Value: $${(stock.sharesOwned * stock.price).toLong()})", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    } else if (stock.sharesOwned < 0) {
                        Text("SHORT POSITION: ${-stock.sharesOwned} shares (Liability: $${(-stock.sharesOwned * stock.price).toLong()})", color = Color(0xFFFF9900), fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    } else {
                        Text("No active positions held", color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp)
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Standard Long Buying & Selling Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.buyStocks(stock.symbol, 10) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("buy_10_${stock.symbol}"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x3039FF14)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("BUY 10", color = NeonGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.sellStocks(stock.symbol, 10) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sell_10_${stock.symbol}"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x30FF007F)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("SELL 10", color = NeonPink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Speculative Short Selling & Covering Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.shortStocks(stock.symbol, 10) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("short_10_${stock.symbol}"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x20FF9900)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("SHORT 10", color = Color(0xFFFF9900), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.coverShort(stock.symbol, 10) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cover_10_${stock.symbol}"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x2000FFFF)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("COVER 10", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Leveraged Derivatives Row (Calls & Puts)
                    val strikeCall = Math.round(stock.price * 1.15 * 10.0) / 10.0
                    val strikePut = Math.round(stock.price * 0.85 * 10.0) / 10.0
                    val optionPremium = Math.round(stock.price * 0.10 * 100.0) / 100.0

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.buyCallOption(stock.symbol, 100, strikeCall, optionPremium) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("buy_call_100_${stock.symbol}"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x1539FF14)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("BUY CALL @$strikeCall", color = NeonGreen, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.buyPutOption(stock.symbol, 100, strikePut, optionPremium) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("buy_put_100_${stock.symbol}"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x15FF007F)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("BUY PUT @$strikePut", color = NeonPink, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text("Option Cost: Premium $$optionPremium per share (expires next age up)", color = Color.White.copy(alpha = 0.5f), fontSize = 9.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp))
                }
            }
        }

        item {
            Text(
                "REAL ESTATE & ASSETS", 
                color = Color.White, 
                fontWeight = FontWeight.Bold, 
                fontSize = 14.sp,
                letterSpacing = 1.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        item {
            Button(
                onClick = { 
                    viewModel.purchaseAsset(
                        assetName = "Neon Penthouse " + Random.nextInt(100),
                        assetType = "RESIDENTIAL",
                        value = 150000L,
                        country = player.currentCountry
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("buy_real_estate_penthouse"),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Home, contentDescription = "Real Estate")
                Spacer(modifier = Modifier.width(8.dp))
                Text("BUY NEON PENTHOUSE ($150,000)", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }

        items(assets) { asset ->
            GlassBox(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(asset.name, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Type: ${asset.type} | Quality: ${asset.quality}%", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Estimated Value: $${asset.value}", color = NeonGreen, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    if (asset.rentAmount > 0) {
                        Text("Active Rent: $${asset.rentAmount}/yr (Tenant: ${asset.currentTenantName})", color = NeonCyan, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.sellAsset(asset) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sell_asset_${asset.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x30FF007F)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("LIQUIDATE PROPERTY", color = NeonPink, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// BIOLOGY & BREEDING TAB
@Composable
fun BabyTab(player: PlayerEntity, viewModel: GameViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "BIOLOGICAL PROPAGATION", 
                color = Color.White, 
                fontWeight = FontWeight.Bold, 
                fontSize = 14.sp,
                letterSpacing = 1.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        item {
            GlassBox(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("REPRODUCTIVE SUMMARY", fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Fertility Rating Index: ${player.fertility}%", color = NeonCyan, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Pregnancy Trimester status: " + if (player.activePregnancyTrimester > 0) "ACTIVE (Trimester ${player.activePregnancyTrimester}/3)" else "INACTIVE",
                        color = if (player.activePregnancyTrimester > 0) NeonGreen else Color.White.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (player.activePregnancyTrimester == 0) {
            item {
                Button(
                    onClick = { viewModel.tryConception() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("try_conceive_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonPink),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("ATTEMPT NATURAL CONCEPTION", fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }

            item {
                Button(
                    onClick = { viewModel.tryIVF() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ivf_procedure_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9C27B0)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("UNDERGO CLINICAL IVF CYCLE ($12,000)", fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            }
        } else {
            item {
                GlassBox(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            progress = player.activePregnancyTrimester / 3f,
                            color = NeonGreen,
                            modifier = Modifier.size(72.dp),
                            strokeWidth = 6.dp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Gestation proceeds. Complete years to give birth!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

// THE CUSTOM REUSABLE GLASS CARD COMPOSABLE
@Composable
fun GlassBox(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .border(1.dp, BorderFrosted, RoundedCornerShape(16.dp))
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        color = SurfaceFrosted,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column { content() }
    }
}

// CUSTOM STAT METER WITH TEXT
@Composable
fun StatBar(name: String, value: Int, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(name, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontFamily = FontFamily.SansSerif)
            Text("${value}%", color = color, fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = value / 100f,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.2f)
        )
    }
}

// REUSABLE EVENT CHROME DIALOGUE BOX
@Composable
fun EventDialog(
    event: GameEvent,
    selectedChoiceIndex: Int?,
    resultText: String?,
    onChoiceSelected: (GameEventChoice, Int) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = {}) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, NeonCyan, RoundedCornerShape(24.dp)),
            color = DarkBackground,
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .animateContentSize()
            ) {
                Text(
                    text = event.title,
                    color = NeonCyan,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.SansSerif
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = event.description,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontFamily = FontFamily.SansSerif
                )
                Spacer(modifier = Modifier.height(20.dp))

                if (resultText == null) {
                    // Choices list
                    event.choices.forEachIndexed { idx, choice ->
                        Button(
                            onClick = { onChoiceSelected(choice, idx) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .testTag("choice_${event.id}_$idx"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x18FFFFFF)),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderFrosted)
                        ) {
                            Text(
                                text = choice.text, 
                                color = Color.White, 
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    // Result Display
                    GlassBox(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = resultText,
                            color = NeonGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dismiss_event_dialog"),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("CONTINUE LIFE", color = Color.Black, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

// CREATOR INTERFACE TO SETUP PROFILE
@Composable
fun NewLifeCreatorScreen(onStart: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("Johnny Cage") }
    var gender by remember { mutableStateOf("MALE") }
    var selectedCountryId by remember { mutableStateOf("USA") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "OMNI LIFE",
            color = NeonCyan,
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 2.sp
        )
        Text(
            text = "THE OPEN-WORLD LIFE SANDBOX",
            color = NeonPink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Profile Avatar Name") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("avatar_name_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = BorderFrosted,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = { gender = "MALE" },
                modifier = Modifier
                    .weight(1f)
                    .testTag("gender_male_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = if (gender == "MALE") NeonCyan else Color(0x18FFFFFF))
            ) {
                Text("MALE", color = if (gender == "MALE") Color.Black else Color.White)
            }
            Button(
                onClick = { gender = "FEMALE" },
                modifier = Modifier
                    .weight(1f)
                    .testTag("gender_female_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = if (gender == "FEMALE") NeonPink else Color(0x18FFFFFF))
            ) {
                Text("FEMALE", color = if (gender == "FEMALE") Color.Black else Color.White)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Text("SELECT COUNTRY OF BIRTH", color = Color.White, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
        Spacer(modifier = Modifier.height(8.dp))

        // Basic selection of countries
        val basicCountries = listOf("USA", "GBR", "JPN", "BRA", "CHE")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            basicCountries.forEach { cId ->
                val selected = selectedCountryId == cId
                Button(
                    onClick = { selectedCountryId = cId },
                    colors = ButtonDefaults.buttonColors(containerColor = if (selected) NeonGreen else Color(0x18FFFFFF)),
                    modifier = Modifier.testTag("country_select_$cId")
                ) {
                    Text(cId, color = if (selected) Color.Black else Color.White, fontSize = 10.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { onStart(name, gender, selectedCountryId) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("start_life_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("GENERATE INCUBATED LIFE", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

// DEATH GAME OVER WINDOW
@Composable
fun DeathScreen(player: PlayerEntity, onRestart: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.95f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "YOUR JOURNEY HAS ENDED",
                color = Color.Red,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Deceased at Age ${player.age} Years due to ${player.causeOfDeath}",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 14.sp,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))

            GlassBox(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("EPILOGUE", color = NeonCyan, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "You passed away peacefully in ${player.currentCity}. Your remaining net cash worth was $${player.money}. Your historical chronicles have been permanently encoded in local archives.",
                        color = Color.White,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
            Button(
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("restart_life_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("REINCARNATE A NEW LIFE", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun RoutinesTab(routines: List<RoutineTaskEntity>, viewModel: GameViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "DAILY ROUTINE BUILDER",
                color = NeonCyan,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = "Configure your lifestyle habits. Every decision shifts your biological aging, financial cashflow, and emotional state.",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }

        items(routines) { routine ->
            GlassBox(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = routine.taskName,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Current Intensity: ${routine.intensity}",
                                color = NeonGreen,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Switch(
                            checked = routine.isEnabled,
                            onCheckedChange = { viewModel.toggleRoutineEnabled(routine.taskName, it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = NeonGreen,
                                uncheckedThumbColor = Color.White.copy(alpha = 0.5f),
                                uncheckedTrackColor = Color.White.copy(alpha = 0.1f)
                            )
                        )
                    }

                    if (routine.isEnabled) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Choose Routine Intensity:",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val options = when (routine.taskName) {
                            "SLEEP" -> listOf("RAMEN", "COMFORT", "VIP")
                            "DIET" -> listOf("RAMEN", "STANDARD", "COMFORT", "VIP")
                            "GYM" -> listOf("LIGHT", "MEDIUM", "HARDCORE")
                            "WORK" -> listOf("SLACK_OFF", "STANDARD", "OVERTIME")
                            "CLUB" -> listOf("DIVE_BAR", "VIP")
                            else -> emptyList()
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            options.forEach { opt ->
                                val isSelected = routine.intensity == opt
                                Button(
                                    onClick = { viewModel.setRoutineIntensity(routine.taskName, opt) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .testTag("routine_${routine.taskName}_intensity_$opt"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSelected) NeonCyan else Color.White.copy(alpha = 0.08f)
                                    ),
                                    contentPadding = PaddingValues(0.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = opt,
                                        color = if (isSelected) Color.Black else Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        // Show contextual details
                        val explanation = when (routine.taskName) {
                            "SLEEP" -> when (routine.intensity) {
                                "RAMEN" -> "Poor sleep & sleep deprivation. Decays health (-4) and happiness (-6) annually."
                                "COMFORT" -> "Standard restful rest. Improves biological heart (+3) and happiness (+2) annually."
                                "VIP" -> "Premium high-grade recovery. Boosts health (+5), happiness (+5). Cost: $300/yr."
                                else -> ""
                            }
                            "DIET" -> when (routine.intensity) {
                                "RAMEN" -> "Low grade cheap food. Heavy health decay (-8), looks decay (-4). Cost: $40/yr."
                                "STANDARD" -> "Healthy standard foods. Improves health (+2). Cost: $180/yr."
                                "COMFORT" -> "High organic foods. Improves health (+6), looks (+5), happiness (+3). Cost: $800/yr."
                                "VIP" -> "Ultra premium chef/gourmet. Improves health (+10), looks (+8), happiness (+7). Cost: $4,000/yr."
                                else -> ""
                            }
                            "GYM" -> when (routine.intensity) {
                                "LIGHT" -> "Basic cardio. Boosts health (+3), looks (+2). Cost: $80/yr."
                                "MEDIUM" -> "Full weight training. Boosts health (+7), looks (+4). Cost: $250/yr."
                                "HARDCORE" -> "Bodybuilding routines. Boosts health (+11), looks (+8). Cost: $700/yr."
                                else -> ""
                            }
                            "WORK" -> when (routine.intensity) {
                                "SLACK_OFF" -> "Do minimal work. Boosts happiness (+10), scales salary to 60%, brain smarts (-1)."
                                "STANDARD" -> "Standard dedication and contribution. Normal salary (100%)."
                                "OVERTIME" -> "Heavy hustle hours. Scales salary to 140%, reduces happiness (-10), cardiac health (-4), improves smarts (+4)."
                                else -> ""
                            }
                            "CLUB" -> when (routine.intensity) {
                                "DIVE_BAR" -> "Shady local bars. Improves happiness (+7), decays health (-3). Cost: $120/yr."
                                "VIP" -> "Sovereign VIP night lounges. Boosts happiness (+18), looks (+2), decays health (-5). Cost: $1,200/yr."
                                else -> ""
                            }
                            else -> ""
                        }
                        Text(
                            text = explanation,
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    } else {
                        Text(
                            text = "This routine habit is suspended. No cost or benefit will be applied during the next age-up cycle.",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InventoryTab(inventory: List<InventoryItemEntity>, viewModel: GameViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "INVENTORY & COMMERCE",
                color = NeonCyan,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = "Stock up on food, medicine, and high-stakes commodities. Use items directly to shift your biological health stats.",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }

        item {
            Text(
                text = "MY CURRENT INVENTORY",
                color = NeonGreen,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        if (inventory.isEmpty()) {
            item {
                GlassBox(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Your inventory is currently empty. Visit the local pharmacy/convenience shelves below.",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(inventory) { item ->
                GlassBox(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = item.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Qty: ${item.quantity} | Category: ${item.category}",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )
                        }
                        Button(
                            onClick = { viewModel.useInventoryItem(item) },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("use_item_${item.name}")
                        ) {
                            Text("USE / EAT", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "CONVENIENCE STORE SHELVES",
                color = NeonPink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
            )
        }

        // List of shop items to buy
        val shopItems = listOf(
            Triple("Instant Ramen", "FOOD", 12L),
            Triple("Premium Vitamin Serum", "MEDICAL", 150L),
            Triple("Surgical Antibiotics", "MEDICAL", 600L),
            Triple("Underworld Contraband Syringe", "CONTRABAND", 2500L)
        )

        items(shopItems) { shopItem ->
            val name = shopItem.first
            val cat = shopItem.second
            val price = shopItem.third
            
            GlassBox(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Type: $cat | Price: $$price",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 12.sp
                        )
                    }
                    Button(
                        onClick = { viewModel.buyInventoryItem(name, 1, cat, price) },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("buy_item_${name}")
                    ) {
                        Text("BUY ($$price)", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
