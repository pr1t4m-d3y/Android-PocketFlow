package com.pritam.pocketflow.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pritam.pocketflow.ui.theme.getCategoryColor
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(viewModel: HistoryViewModel) {
    val transactions by viewModel.transactions.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = "History",
                style = MaterialTheme.typography.headlineLarge
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(transactions) { uiModel ->
                TransactionRow(uiModel)
            }
        }
    }
}

@Composable
fun TransactionRow(uiModel: TransactionUiModel) {
    val tx = uiModel.transaction
    val categoryColor = getCategoryColor(tx.category)
    val dateFormat = SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault())

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = uiModel.canEdit) {
                // Future: Open Edit Bottom Sheet
            },
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Amount and Category Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "₹ ${tx.amount.toInt()}",
                    style = MaterialTheme.typography.titleLarge
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = tx.category,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                    
                    if (tx.note.isNotEmpty()) {
                        Text("•", color = Color.Gray)
                        Text(
                            text = tx.note,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                    } else if (!tx.isCredit) {
                        Text("• Pending", color = Color.DarkGray, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            // Date and Edit Status
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = dateFormat.format(tx.date),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray,
                    fontSize = 12.sp
                )
                if (!uiModel.canEdit) {
                    Text(
                        text = "Read-Only",
                        color = Color.Red.copy(alpha = 0.6f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
