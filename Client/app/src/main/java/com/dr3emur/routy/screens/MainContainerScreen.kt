package com.dr3emur.routy.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dr3emur.routy.RoutyBarraChiara
import com.dr3emur.routy.RoutyBarraScura
import com.dr3emur.routy.RoutyPetrolio
import com.dr3emur.routy.RoutyPetrolioScuro
import com.dr3emur.routy.RoutySfondoScuro
import com.dr3emur.routy.RoutyVerdeBosco
import com.dr3emur.routy.RoutyVerdeMenta
import com.dr3emur.routy.RoutyVerdeSalvia
import com.dr3emur.routy.models.RoutyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainerScreen(
    viewModel: RoutyViewModel,
    onNavigateToStartTrip: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    // 0 = Viaggi, 1 = Mappa (schermata iniziale), 2 = Utente
    var schedaSelezionata by remember { mutableIntStateOf(1) }
    var menuAperto by remember { mutableStateOf(false) }

    val isDark = MaterialTheme.colorScheme.background == RoutySfondoScuro
    val topBarColor = if (isDark) RoutyPetrolioScuro else RoutyPetrolio
    val bottomBarColor = if (isDark) RoutyBarraScura else RoutyBarraChiara

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(RoutyVerdeSalvia.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Explore,
                                    contentDescription = null,
                                    tint = RoutyVerdeMenta,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Routy",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = RoutyVerdeSalvia.copy(alpha = 0.20f)
                            ) {
                                Text(
                                    text = "GO EXPLORE",
                                    color = RoutyVerdeMenta,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { menuAperto = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Menu opzioni",
                                    tint = Color.White
                                )
                            }
                            DropdownMenu(
                                expanded = menuAperto,
                                onDismissRequest = { menuAperto = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Impostazioni") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Settings, contentDescription = null)
                                    },
                                    onClick = {
                                        menuAperto = false
                                        onNavigateToSettings()
                                    }
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = topBarColor
                    )
                )
                HorizontalDivider(
                    thickness = 2.dp,
                    color = RoutyVerdeSalvia.copy(alpha = 0.65f)
                )
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = RoutyVerdeBosco.copy(alpha = 0.25f)
                )
                NavigationBar(
                    containerColor = bottomBarColor,
                    tonalElevation = 4.dp
                ) {
                    val itemColors = NavigationBarItemDefaults.colors(
                        indicatorColor = if (isDark) RoutyVerdeBosco.copy(alpha = 0.45f) else RoutyVerdeSalvia.copy(alpha = 0.38f),
                        selectedIconColor = if (isDark) RoutyVerdeMenta else RoutyPetrolio,
                        selectedTextColor = if (isDark) RoutyVerdeMenta else RoutyPetrolio,
                        unselectedIconColor = if (isDark) Color(0xFF93ACA6) else RoutyVerdeBosco,
                        unselectedTextColor = if (isDark) Color(0xFF93ACA6) else RoutyVerdeBosco
                    )

                    NavigationBarItem(
                        selected = schedaSelezionata == 0,
                        onClick = { schedaSelezionata = 0 },
                        icon = { Icon(Icons.Default.Explore, contentDescription = "Viaggi") },
                        label = { Text("Viaggi", fontWeight = if (schedaSelezionata == 0) FontWeight.Bold else FontWeight.Medium) },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = schedaSelezionata == 1,
                        onClick = { schedaSelezionata = 1 },
                        icon = { Icon(Icons.Default.Map, contentDescription = "Mappa") },
                        label = { Text("Mappa", fontWeight = if (schedaSelezionata == 1) FontWeight.Bold else FontWeight.Medium) },
                        colors = itemColors
                    )
                    NavigationBarItem(
                        selected = schedaSelezionata == 2,
                        onClick = { schedaSelezionata = 2 },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Utente") },
                        label = { Text("Utente", fontWeight = if (schedaSelezionata == 2) FontWeight.Bold else FontWeight.Medium) },
                        colors = itemColors
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (schedaSelezionata) {
                0 -> ViaggiScreen(viewModel = viewModel)
                1 -> MappaScreen(viewModel = viewModel, onNavigateToStartTrip = onNavigateToStartTrip)
                2 -> ProfiloScreen(viewModel = viewModel)
            }
        }
    }
}