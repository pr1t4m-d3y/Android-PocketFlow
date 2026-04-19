package com.pritam.pocketflow.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CapsuleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pritam.pocketflow.ui.theme.*
import java.math.BigDecimal

@Composable
fun HomeScreen(viewModel: HomeViewModel) {
    val balance by viewModel.balance.collectAsState()
    val isExpanded by viewModel.isExpanded.collectAsState()
    val inputAmount by viewModel.inputAmount.collectAsState()
    val isCredit by viewModel.isCredit.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Heavy Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = "PocketFlow",
                style = MaterialTheme.typography.headlineLarge
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ),
            verticalArrangement = Arrangement.spacedBy(25.dp)
        ) {
            // Balance Capsule (Conditional visibility controlled by isExpanded)
            if (!isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CapsuleShape)
                        .background(BlueiOS.copy(alpha = 0.1f))
                        .padding(vertical = 25.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Available Balance",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "₹ ${balance.toInt()}",
                        style = MaterialTheme.typography.displayLarge,
                        color = if (balance < BigDecimal.ZERO) Color.Red else TextPrimary
                    )
                }
            }

            // Input Row / Display Row
            if (isExpanded) {
                // Return to amount editing button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CapsuleShape)
                        .background(Color.LightGray.copy(alpha = 0.2f))
                        .clickable { viewModel.cancelLogging() }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "₹ $inputAmount",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 36.sp),
                        color = if (isCredit) GreeniOS else Color.Red
                    )
                }
            } else {
                // Active Input Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    TextField(
                        value = inputAmount,
                        onValueChange = { viewModel.onAmountChange(it) },
                        placeholder = { Text("0") },
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedRectangle(15.dp)),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = Color.LightGray.copy(alpha = 0.2f),
                            focusedContainerColor = Color.LightGray.copy(alpha = 0.2f),
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent
                        ),
                        textStyle = MaterialTheme.typography.titleLarge
                    )
                    
                    // Small Type Picker
                    Row(
                        modifier = Modifier
                            .width(130.dp)
                            .height(56.dp)
                            .clip(RoundedRectangle(15.dp))
                            .background(Color.LightGray.copy(alpha = 0.2f))
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedRectangle(11.dp))
                                .background(if (!isCredit) Color.White else Color.Transparent)
                                .clickable { viewModel.toggleType(false) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Spend", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedRectangle(11.dp))
                                .background(if (isCredit) Color.White else Color.Transparent)
                                .clickable { viewModel.toggleType(true) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Credit", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Logging Action
            if (!isExpanded) {
                Button(
                    onClick = { viewModel.startLogging() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedRectangle(15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCredit) GreeniOS else Color.Red
                    ),
                    enabled = inputAmount.isNotEmpty()
                ) {
                    Text("Log Transaction", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }
            } else {
                // Secondary Expanded Details
                ExpandedLoggingForm(viewModel)
            }
        }
    }
}

@Composable
fun ExpandedLoggingForm(viewModel: HomeViewModel) {
    var category by remember { mutableStateOf("Select Category") }
    var note by remember { mutableStateOf("") }
    val categories = listOf("Food", "Travel", "Study", "Groceries", "Misc", "Other")

    Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            // Category Selector
            var showMenu by remember { mutableStateOf(false) }
            Box {
                Surface(
                    onClick = { showMenu = true },
                    shape = CapsuleShape,
                    color = BlueiOS.copy(alpha = 0.1f),
                    contentColor = BlueiOS
                ) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(category, fontWeight = FontWeight.Bold)
                    }
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    categories.forEach { cat ->
                        DropdownMenuItem(text = { Text(cat) }, onClick = { category = cat; showMenu = false })
                    }
                }
            }

            TextField(
                value = note,
                onValueChange = { note = it },
                placeholder = { Text("Description...") },
                modifier = Modifier.weight(1f),
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.LightGray.copy(alpha = 0.2f),
                    focusedContainerColor = Color.LightGray.copy(alpha = 0.2f),
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedRectangle(15.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { viewModel.saveTransaction(category, note) },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedRectangle(15.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BlueiOS)
        ) {
            Text("Done", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

private fun RoundedRectangle(radius: androidx.compose.ui.unit.Dp) = androidx.compose.foundation.shape.RoundedCornerShape(radius)
