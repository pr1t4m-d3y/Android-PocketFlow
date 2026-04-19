package com.pritam.pocketflow

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.glance.*
import androidx.glance.appwidget.*
import androidx.glance.layout.*
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.pritam.pocketflow.data.PocketFlowDatabase
import com.pritam.pocketflow.ui.theme.BlueiOS
import java.math.BigDecimal

/**
 * A minimalist pill-shaped widget showing the real-time balance.
 */
class BalanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = PocketFlowDatabase.getDatabase(context)
        val balanceFlow = db.transactionDao().observeBalance()

        provideContent {
            val balance by balanceFlow.collectAsState(initial = BigDecimal.ZERO)
            
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ImageProvider(R.drawable.widget_background))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Balance",
                    style = TextStyle(color = ColorProvider(androidx.compose.ui.graphics.Color.Gray))
                )
                Text(
                    text = "₹ ${balance.toInt()}",
                    style = TextStyle(
                        color = ColorProvider(androidx.compose.ui.graphics.Color.White),
                        fontSize = androidx.compose.ui.unit.TextUnit(24f, androidx.compose.ui.unit.TextUnitType.Sp)
                    )
                )
            }
        }
    }
}

class BalanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BalanceWidget()
}
