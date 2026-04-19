package com.pritam.pocketflow

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.lifecycle.*
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.pritam.pocketflow.data.PocketFlowDatabase
import com.pritam.pocketflow.data.TransactionEntity
import com.pritam.pocketflow.ui.theme.BlueiOS
import com.pritam.pocketflow.ui.theme.PocketFlowTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.math.BigDecimal

/**
 * Service that manages the floating "Notch Overlay" for rapid entry.
 */
class QuickLogService : Service(), LifecycleOwner {

    private lateinit var windowManager: WindowManager
    private var overlayView: View? = null
    
    private val lifecycleRegistry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle = lifecycleRegistry

    override fun onCreate() {
        super.onCreate()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showOverlay()
    }

    private fun showOverlay() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        }

        val composeView = ComposeView(this).apply {
            setContent {
                PocketFlowTheme {
                    QuickLogPill(onDismiss = { stopSelf() }, onSave = { amount, reason ->
                        saveQuickEntry(amount, reason)
                        stopSelf()
                    })
                }
            }
        }

        // Required for Jetpack Compose in a Service
        val viewModelStore = ViewModelStore()
        val lifecycleOwner = this
        composeView.setViewTreeLifecycleOwner(lifecycleOwner)
        composeView.setViewTreeSavedStateRegistryOwner(this as? androidx.savedstate.SavedStateRegistryOwner)
        composeView.setViewTreeViewModelStoreOwner(object : ViewModelStoreOwner {
            override val viewModelStore: ViewModelStore = viewModelStore
        })

        overlayView = composeView
        windowManager.addView(overlayView, params)
    }

    private fun saveQuickEntry(amount: String, reason: String) {
        val bdAmount = amount.toBigDecimalOrNull() ?: BigDecimal.ZERO
        if (bdAmount == BigDecimal.ZERO) return

        val db = PocketFlowDatabase.getDatabase(this)
        CoroutineScope(Dispatchers.IO).launch {
            db.transactionDao().insertTransaction(
                TransactionEntity(
                    category = "Misc",
                    amount = bdAmount,
                    isCredit = false,
                    note = reason
                )
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        overlayView?.let { windowManager.removeView(it) }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

@Composable
fun QuickLogPill(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var amount by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }

    // This UI is designed to look like it's expanding from the camera notch
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, start = 20.dp, end = 20.dp),
        shape = RoundedCornerShape(30.dp),
        color = Color.Black,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TextField(
                value = amount,
                onValueChange = { amount = it },
                placeholder = { Text("₹ 0", color = Color.Gray) },
                modifier = Modifier.weight(0.4f),
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White.copy(alpha = 0.1f),
                    focusedContainerColor = Color.White.copy(alpha = 0.1f),
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White
                )
            )
            TextField(
                value = reason,
                onValueChange = { reason = it },
                placeholder = { Text("Reason...", color = Color.Gray) },
                modifier = Modifier.weight(0.6f),
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White.copy(alpha = 0.1f),
                    focusedContainerColor = Color.White.copy(alpha = 0.1f),
                    unfocusedTextColor = Color.White,
                    focusedTextColor = Color.White
                )
            )
            Button(
                onClick = { onSave(amount, reason) },
                colors = ButtonDefaults.buttonColors(containerColor = BlueiOS)
            ) {
                Text("Log", color = Color.White)
            }
        }
    }
}
