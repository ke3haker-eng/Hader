package com.hader.attendance

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.hader.attendance.ui.HaderRootApp
import com.hader.attendance.ui.HaderViewModel
import com.hader.attendance.ui.theme.HaderTheme

class MainActivity : AppCompatActivity() {
    private val viewModel: HaderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        intent?.dataString?.let { handleDeepLink(it) }
        setContent {
            HaderTheme {
                HaderRootApp(viewModel = viewModel, activity = this)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.dataString?.let { handleDeepLink(it) }
    }

    private fun handleDeepLink(url: String) {
        if (url.startsWith("hader://auth/callback")) {
            viewModel.handleOAuthCallback(url)
        }
    }
}
