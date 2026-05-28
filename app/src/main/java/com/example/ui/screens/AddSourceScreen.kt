package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EmfSource
import com.example.data.SourceCategory
import com.example.data.UsageState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSourceScreen(
    onNavigateBack: () -> Unit,
    onAddSource: (EmfSource) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(SourceCategory.PHONE) }
    var distance by remember { mutableStateOf("20") }
    var duration by remember { mutableStateOf("8.0") }
    var usageState by remember { mutableStateOf(UsageState.HEAVY) }
    var barrier by remember { mutableStateOf("None") }
    
    var categoryExpanded by remember { mutableStateOf(false) }
    var usageExpanded by remember { mutableStateOf(false) }

    val fieldShape = RoundedCornerShape(16.dp)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Add EMF Source", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Device Name/Model (e.g. iPhone 12)") },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                shape = fieldShape,
                singleLine = true
            )

            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = !categoryExpanded }
            ) {
                OutlinedTextField(
                    value = selectedCategory.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                    shape = fieldShape
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    SourceCategory.values().forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.displayName) },
                            onClick = {
                                selectedCategory = cat
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = distance,
                    onValueChange = { distance = it },
                    label = { Text("Distance (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = fieldShape
                )
                
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Duration (hours/day)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = fieldShape
                )
            }

            ExposedDropdownMenuBox(
                expanded = usageExpanded,
                onExpandedChange = { usageExpanded = !usageExpanded }
            ) {
                OutlinedTextField(
                    value = usageState.displayName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Usage State") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = usageExpanded) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                    shape = fieldShape
                )
                ExposedDropdownMenu(
                    expanded = usageExpanded,
                    onDismissRequest = { usageExpanded = false }
                ) {
                    UsageState.values().forEach { state ->
                        DropdownMenuItem(
                            text = { Text(state.displayName) },
                            onClick = {
                                usageState = state
                                usageExpanded = false
                            }
                        )
                    }
                }
            }
            
            OutlinedTextField(
                value = barrier,
                onValueChange = { barrier = it },
                label = { Text("Barrier (None, Wall, Pocket, Desk, Metal)") },
                modifier = Modifier.fillMaxWidth(),
                shape = fieldShape,
                singleLine = true
            )

            Button(
                onClick = {
                    val d = distance.toDoubleOrNull() ?: 20.0
                    val distMeters = d / 100.0
                    val dur = duration.toDoubleOrNull() ?: 8.0
                    
                    val newSource = EmfSource(
                        category = selectedCategory,
                        name = name.ifEmpty { selectedCategory.displayName },
                        distanceMeters = distMeters,
                        usageState = usageState,
                        durationHours = dur,
                        barrier = barrier,
                        confidence = "Estimated"
                    )
                    onAddSource(newSource)
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 32.dp),
                shape = fieldShape,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                contentPadding = PaddingValues(16.dp)
            ) {
                Text("ADD SOURCE", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }
    }
}
