package com.pritam.pocketflow

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity

/**
 * Entry point for the Samsung S23 Back-Tap intent.
 * This activity is transparent and immediately triggers the overlay service.
 */
class QuickLogActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Start the overlay service
        startService(Intent(this, QuickLogService::class.java))
        
        // Close the activity immediately to return to the previous state
        finish()
    }
}
